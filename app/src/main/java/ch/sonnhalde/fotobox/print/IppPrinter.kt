package ch.sonnhalde.fotobox.print

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import ch.sonnhalde.fotobox.wcm.WcmConfig
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.net.Inet4Address
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * Druckt ein JPEG direkt per IPP auf den Drucker hinter WCMPlus, ohne Android-Druckdialog.
 *
 * Die genaue IPP-Adresse des QW410 ist nicht dokumentiert (im Android-Dialog erscheint er als
 * «QW410-4x6 @ dnpimage», IP 192.168.4.1). Deshalb wird entweder die in den Einstellungen eingetragene
 * Adresse verwendet oder eine Liste ueblicher Pfade durchprobiert; der erste Treffer wird gemerkt.
 */
class IppPrinter(
    private val context: Context,
    /** false im Drucker-WLAN: kein mDNS, feste Adresse des WCMPlus (printerWifiHost). */
    private val useMdns: Boolean = true,
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build(),
    /** Zuletzt erfolgreich benutzte IPP-Adresse (Traktandum 40): wird zuerst allein abgefragt, bevor alle Pfade durchprobiert werden. */
    private val hintIppUri: String? = null,
) {
    /** IPP-Adresse des letzten erfolgreichen Auftrags; null, solange nichts gedruckt wurde. */
    @Volatile var lastGoodIppUri: String? = null
        private set

    data class Found(val ippUri: String, val httpUrl: String, val info: Ipp.Response) {
        /** z. B. «QW410-4x6»: Beim WCMPlus gibt es pro Papierformat eine eigene Warteschlange. */
        val queueName: String get() = ippUri.substringAfterLast('/')
    }

    @Volatile private var cachedAll: List<Found> = emptyList()

    /** Namen der zuletzt gefundenen Druckwarteschlangen. */
    fun queueNames(): List<String> = cachedAll.map { it.queueName }

    /** Adresse des zuletzt gefundenen Druckers, z. B. 172.16.220.211. */
    fun foundHost(): String? = cachedAll.firstOrNull()?.httpUrl?.let { runCatching { URI(it).host }.getOrNull() }

    /** Waehlt die Warteschlange: gewuenschter Name aus dem Setup, sonst «4x6», sonst die erste. */
    fun pick(list: List<Found>, config: WcmConfig): Found {
        val want = config.printerQueue.trim()
        return list.firstOrNull { want.isNotBlank() && it.queueName.contains(want, ignoreCase = true) }
            ?: list.firstOrNull { it.queueName.contains("4x6", ignoreCase = true) }
            ?: list.first()
    }

    /** Sucht ALLE Druckwarteschlangen (mDNS + uebliche Pfade) parallel; Fehlschlag mit Auflistung der Versuche. */
    suspend fun discoverAll(config: WcmConfig, timings: PrintTimings? = null): Result<List<Found>> = withContext(Dispatchers.IO) {
        if (config.printerUri.isBlank()) cachedAll.takeIf { it.isNotEmpty() }?.let {
            timings?.note("Suche: Warteschlange aus dem Zwischenspeicher (keine Abfrage)")
            return@withContext Result.success(it)
        }
        if (config.printerUri.isBlank() && !hintIppUri.isNullOrBlank()) {
            val t0 = android.os.SystemClock.elapsedRealtime()
            val (ipp, httpUrl) = normalize(hintIppUri)
            val resp = runCatching { post(httpUrl, Ipp.getPrinterAttributes(ipp)) }.getOrNull()
            val ms = android.os.SystemClock.elapsedRealtime() - t0
            if (resp != null && resp.ok) {
                timings?.note("Suche: gemerkte Warteschlange ${ipp.substringAfter("631")} antwortete nach $ms ms, übrige Pfade nicht abgefragt")
                return@withContext Result.success(listOf(Found(ipp, httpUrl, resp)).also { cachedAll = it })
            }
            timings?.note("Suche: gemerkte Warteschlange ${ipp.substringAfter("631")} antwortete nicht ($ms ms), volle Suche folgt")
        }
        val tried = java.util.concurrent.CopyOnWriteArrayList<String>()
        val probes = java.util.concurrent.CopyOnWriteArrayList<String>()
        val searchStart = android.os.SystemClock.elapsedRealtime()
        val candidateList = candidates(config).distinct()
        timings?.note("Suche: Kandidatenliste nach ${android.os.SystemClock.elapsedRealtime() - searchStart} ms (mDNS ${if (useMdns) "an" else "aus"}), ${candidateList.size} Pfade")
        val found = coroutineScope {
            candidateList.map { candidate ->
                async {
                    val (ipp, httpUrl) = normalize(candidate)
                    val t0 = android.os.SystemClock.elapsedRealtime()
                    val attempt = runCatching { post(httpUrl, Ipp.getPrinterAttributes(ipp)) }
                    val resp = attempt.getOrNull()
                    probes += "${ipp.substringAfter("631")} ${android.os.SystemClock.elapsedRealtime() - t0} ms " +
                        (if (resp != null && resp.ok) "ok" else (resp?.statusText() ?: attempt.exceptionOrNull()?.javaClass?.simpleName ?: "Fehler"))
                    if (resp != null && resp.ok) {
                        Found(ipp, httpUrl, resp)
                    } else {
                        tried += "$ipp → " + (resp?.statusText() ?: attempt.exceptionOrNull()?.message ?: "keine Antwort")
                        null
                    }
                }
            }.awaitAll().filterNotNull().distinctBy { it.ippUri }
        }
        timings?.note("Suche je Pfad: " + probes.sorted().joinToString("; "))
        if (found.isEmpty()) {
            Result.failure(IllegalStateException("Drucker nicht gefunden:\n" + tried.sorted().joinToString("\n")))
        } else {
            Result.success(found.sortedBy { it.queueName }.also { cachedAll = it })
        }
    }

    suspend fun discover(config: WcmConfig, timings: PrintTimings? = null): Result<Found> = discoverAll(config, timings).map { pick(it, config) }

    /** Antwortzeit des Druckers: [n] mal Get-Printer-Attributes auf der gewaehlten Warteschlange, je in Millisekunden (-1 = Fehler). */
    suspend fun roundTrips(found: Found, n: Int): List<Long> = withContext(Dispatchers.IO) {
        List(n) {
            val t0 = android.os.SystemClock.elapsedRealtime()
            val ok = runCatching { post(found.httpUrl, Ipp.getPrinterAttributes(found.ippUri)).ok }.getOrDefault(false)
            if (ok) android.os.SystemClock.elapsedRealtime() - t0 else -1L
        }
    }

    /**
     * Druckt das Foto. Welches Format der Druckserver annimmt, steht in «document-format-supported»:
     * JPEG direkt, sonst als PDF verpackt, sonst als octet-stream (Server erkennt den Typ selbst).
     */
    suspend fun printJpeg(
        config: WcmConfig, jpeg: ByteArray, imgW: Int, imgH: Int, copies: Int = 1,
        timings: PrintTimings? = null,
    ): Result<String> {
        val printer = discover(config, timings).also { timings?.mark("Suche Drucker") }.getOrElse { return Result.failure(it) }
        val formats = printer.info.attrs["document-format-supported"].orEmpty()
        val (mime, data) = when {
            formats.isEmpty() || "image/jpeg" in formats -> "image/jpeg" to jpeg
            "application/pdf" in formats -> "application/pdf" to PdfWrap.jpegToPdf(jpeg, imgW, imgH).also { timings?.mark("PDF verpacken") }
            "application/octet-stream" in formats -> "application/octet-stream" to jpeg
            else -> return Result.failure(IllegalStateException("Drucker nimmt weder JPEG noch PDF an (unterstützt: ${formats.joinToString()})"))
        }
        // «media-supported» ist beim WCMPlus «unknown»: das Format steckt in der Warteschlange, nicht im Auftrag.
        val scaling = config.printScaling.takeIf { it == "fit" || it == "fill" }
        val landscape = imgW >= imgH
        val orientation = when (config.printOrientation) {
            "landscape" -> 4
            "portrait" -> 3
            "none" -> null
            else -> if (mime == "application/pdf") null else if (landscape) 4 else 3
        }
        // Vom genauesten zum einfachsten Auftrag; manche Drucker lehnen einzelne Attribute ab.
        val attempts = listOf(
            Ipp.JobOptions(scaling = scaling, orientation = orientation, copies = copies),
            Ipp.JobOptions(copies = copies),
        ).distinct()
        var lastError = "unbekannt"
        timings?.note("Gesendet: ${printer.queueName}, $mime, ${data.size / 1024} kB (JPEG ${jpeg.size / 1024} kB, ${imgW}x$imgH), $copies Abzug/Abzüge")
        for (options in attempts) {
            val result = withContext(Dispatchers.IO) {
                runCatching { post(printer.httpUrl, Ipp.printJob(printer.ippUri, "Sonnhalde Foto", mime, options, data)) }
            }
            val resp = result.getOrNull()
            timings?.mark("Senden (bis Antwort des Druckers)")
            if (resp != null && resp.ok) {
                if (config.printMeasureJob && timings != null) pollJob(printer, resp.attrs["job-id"]?.firstOrNull()?.toIntOrNull(), timings)
                lastGoodIppUri = printer.ippUri
                val what = "${printer.queueName} ($mime)"
                return Result.success(if (copies > 1) "$copies Abzüge an $what gesendet." else "Foto an $what gesendet.")
            }
            lastError = resp?.statusText() ?: result.exceptionOrNull()?.message ?: lastError
            // Doppeldruck-Schutz (Issue #46): Brach die Verbindung erst nach dem Senden ab (Antwort verloren, Zeitueberschreitung beim Lesen),
            // kann der Drucker den Auftrag schon angenommen haben. Dann weder vereinfachte Optionen noch die App wiederholen.
            val error = result.exceptionOrNull()
            if (resp == null && error != null && !certainlyNotSent(error)) {
                cachedAll = emptyList()
                return Result.failure(UncertainPrintException("Antwort des Druckers blieb aus (${error.message ?: error.javaClass.simpleName}); ein Abzug kann trotzdem kommen"))
            }
        }
        cachedAll = emptyList() // Adresse neu suchen, falls sich der Drucker bewegt hat
        return Result.failure(IllegalStateException("Drucker hat den Auftrag abgelehnt ($lastError)"))
    }

    /**
     * Nur fuer die Messung: fragt den Auftragsstatus ab, bis er fertig ist (hoechstens 3 Minuten), und notiert, wann der Drucker
     * welchen Zustand gemeldet hat (Sekunden seit der Antwort auf das Senden). Kennt der WCMPlus den Befehl nicht, steht das als Hinweis.
     */
    private suspend fun pollJob(printer: Found, jobId: Int?, timings: PrintTimings) {
        if (jobId == null) { timings.note("Auftragsstatus: Drucker nannte keine Auftragsnummer"); return }
        val t0 = android.os.SystemClock.elapsedRealtime()
        val seen = mutableListOf<String>()
        var lastState = ""
        while (android.os.SystemClock.elapsedRealtime() - t0 < 180_000L) {
            val resp = withContext(Dispatchers.IO) { runCatching { post(printer.httpUrl, Ipp.getJobAttributes(printer.ippUri, jobId)) } }.getOrNull()
            if (resp == null || !resp.ok) {
                seen += "Abfrage nicht möglich (${resp?.statusText() ?: "keine Antwort"})"
                break
            }
            val state = resp.attrs["job-state"]?.firstOrNull().orEmpty()
            val reasons = resp.attrs["job-state-reasons"].orEmpty().joinToString(",")
            val label = "${jobStateName(state)}${if (reasons.isNotBlank() && reasons != "none") " ($reasons)" else ""}"
            if (label != lastState) {
                seen += "$label nach ${PrintTimings.sec(android.os.SystemClock.elapsedRealtime() - t0)} s"
                lastState = label
            }
            if (state in listOf("7", "8", "9")) break
            delay(500)
        }
        timings.mark("Auftrag im Drucker (bis fertig gemeldet)")
        timings.note("Auftrag #$jobId: " + seen.joinToString(" → "))
    }

    private fun jobStateName(state: String) = when (state) {
        "3" -> "wartet"; "4" -> "angehalten"; "5" -> "wird gedruckt"; "6" -> "gestoppt"
        "7" -> "abgebrochen"; "8" -> "abgebrochen (Drucker)"; "9" -> "fertig"; else -> "Zustand $state"
    }

    /** true, wenn der Fehler vor dem Senden des Auftrags auftrat (keine Verbindung); HTTP-Fehlercodes des Servers gelten als abgelehnt. */
    private fun certainlyNotSent(e: Throwable): Boolean {
        var t: Throwable? = e
        while (t != null) {
            if (t is java.net.ConnectException || t is java.net.UnknownHostException || t is java.net.NoRouteToHostException) return true
            // 4xx = der Server hat den Auftrag klar abgelehnt; 5xx (z. B. 504 vom Gateway) kann nach der Annahme kommen = ungewiss.
            if (t is IllegalStateException && t.message?.startsWith("HTTP ") == true) return t.message?.removePrefix("HTTP ")?.trim()?.firstOrNull() == '4'
            t = t.cause
        }
        return false
    }

    private fun post(httpUrl: String, body: ByteArray): Ipp.Response {
        val request = Request.Builder().url(httpUrl)
            .post(body.toRequestBody("application/ipp".toMediaType())).build()
        http.newCall(request).execute().use { r ->
            if (!r.isSuccessful) error("HTTP ${r.code}")
            return Ipp.parse(r.body?.bytes() ?: error("leere Antwort"))
        }
    }

    /**
     * Wie Mopria: Drucker per mDNS/Bonjour (_ipp._tcp) im WLAN suchen. Das liefert die echte Adresse inkl. Pfad,
     * auch wenn WCMPlus nicht unter 192.168.4.1 erreichbar ist (z. B. wenn es im lokalen WLAN haengt).
     */
    private suspend fun discoverMdns(): List<String> {
        val nsd = context.getSystemService(Context.NSD_SERVICE) as NsdManager
        val found = java.util.concurrent.CopyOnWriteArrayList<NsdServiceInfo>()
        val listener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(serviceType: String) {}
            override fun onServiceFound(service: NsdServiceInfo) { found += service }
            override fun onServiceLost(service: NsdServiceInfo) {}
            override fun onDiscoveryStopped(serviceType: String) {}
            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
        }
        if (runCatching { nsd.discoverServices("_ipp._tcp", NsdManager.PROTOCOL_DNS_SD, listener) }.isFailure) return emptyList()
        delay(3000)
        runCatching { nsd.stopServiceDiscovery(listener) }
        val result = mutableListOf<String>()
        // QW410/DNP/WCM zuerst; Aufloesungen nacheinander (Android erlaubt nur eine gleichzeitig).
        val ordered = found.sortedByDescending { it.serviceName.contains("QW410", true) || it.serviceName.contains("DNP", true) || it.serviceName.contains("WCM", true) }
        for (service in ordered.take(5)) resolve(nsd, service)?.let { result += it }
        return result
    }

    @Suppress("DEPRECATION")
    private suspend fun resolve(nsd: NsdManager, service: NsdServiceInfo): String? =
        withTimeoutOrNull(2500) {
            suspendCancellableCoroutine { cont ->
                nsd.resolveService(service, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) { if (cont.isActive) cont.resume(null) }
                    override fun onServiceResolved(info: NsdServiceInfo) {
                        val host = (info.host as? Inet4Address)?.hostAddress
                        val rp = info.attributes["rp"]?.let { String(it) }.orEmpty().trim('/')
                        if (cont.isActive) cont.resume(host?.let { "ipp://$it:${info.port}/$rp" })
                    }
                })
            }
        }

    private suspend fun candidates(config: WcmConfig): List<String> {
        if (config.printerUri.isNotBlank()) return listOf(config.printerUri.trim())
        val mdns = if (useMdns) discoverMdns() else emptyList()
        val host = (if (useMdns) runCatching { URI(config.baseUrl.trim()).host }.getOrNull() else config.printerWifiHost.trim().ifBlank { null }) ?: return mdns
        return mdns + listOf("/printers/QW410-4x6", "/printers/QW410-4x4", "/ipp/print", "/printers/dnpimage", "/printers/QW410", "/ipp", "/")
            .map { "ipp://$host:631$it" }
    }

    /** ipp://host[:port]/pfad -> (IPP-URI, HTTP-URL); Standardport 631. */
    private fun normalize(raw: String): Pair<String, String> {
        val uri = URI(raw.replace(Regex("^ipps?://", RegexOption.IGNORE_CASE), "http://"))
        val port = if (uri.port == -1) 631 else uri.port
        val path = uri.rawPath.ifEmpty { "/" }
        return "ipp://${uri.host}:$port$path" to "http://${uri.host}:$port$path"
    }
}

/** Der Drucker hat den Auftrag evtl. angenommen, die Antwort ging aber verloren: nicht automatisch wiederholen (Doppeldruck). */
class UncertainPrintException(message: String) : IllegalStateException(message)
