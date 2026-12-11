package ch.sonnhalde.fotobox

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Log
import android.media.ExifInterface
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ch.sonnhalde.fotobox.kiosk.Kiosk
import ch.sonnhalde.fotobox.photo.BackgroundLibrary
import ch.sonnhalde.fotobox.photo.BackgroundRemover
import ch.sonnhalde.fotobox.photo.BannerStyle
import ch.sonnhalde.fotobox.photo.HistoryEntry
import ch.sonnhalde.fotobox.photo.PhotoHistory
import ch.sonnhalde.fotobox.photo.ZipExport
import ch.sonnhalde.fotobox.photo.PhotoComposer
import ch.sonnhalde.fotobox.print.IppPrinter
import ch.sonnhalde.fotobox.print.PrintTimings
import ch.sonnhalde.fotobox.print.PrinterNetwork
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import ch.sonnhalde.fotobox.qr.QrCode
import ch.sonnhalde.fotobox.upload.NextcloudUploader
import ch.sonnhalde.fotobox.upload.SharePointUploader
import ch.sonnhalde.fotobox.upload.UploadQueue
import ch.sonnhalde.fotobox.wcm.WcmClient
import ch.sonnhalde.fotobox.wcm.WcmConfig
import ch.sonnhalde.fotobox.wcm.WcmSettings
import ch.sonnhalde.fotobox.wcm.WcmStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

/** Splash -> Overview (Setup) <-> Settings; Welcome/Start/Result gehoeren zum Retail-Modus (Kiosk). */
enum class Screen { Splash, Overview, Settings, Welcome, Start, Result }

sealed interface UploadState {
    data object Idle : UploadState
    data object Uploading : UploadState
    data class Done(val url: String) : UploadState
    data class Failed(val reason: String) : UploadState
}

sealed interface PrintState {
    data object Idle : PrintState
    /** stage: aktueller Schritt, z. B. «Verbinde mit Drucker-WLAN …». */
    data class Printing(val stage: String = "Foto wird gedruckt …") : PrintState
    data class Done(val text: String) : PrintState
    data class Failed(val reason: String) : PrintState
}

data class UiState(
    val config: WcmConfig = WcmConfig(),
    val status: WcmStatus = WcmStatus.Unknown,
    val screen: Screen = Screen.Splash,
    /** Druck-Version (3:2 mit Logo-Banner) und digitale Version (mit Text-Sticker, fuer QR/Download). */
    val photo: Bitmap? = null,
    val digital: Bitmap? = null,
    val upload: UploadState = UploadState.Idle,
    val print: PrintState = PrintState.Idle,
    /** Retail-Modus aktiv: Kiosk fuer Gaeste (Foto, Timer, Drucken, QR). Sonst Setup-Modus. */
    val retail: Boolean = false,
    val copies: Int = 1,
    /** Zaehler, der sich beim Wechsel des Startbildschirm-Hintergrunds erhoeht (zum Neuladen). */
    val bgVersion: Int = 0,
    /** Zaehler, der sich erhoeht, wenn Foto-Hintergruende hinzukommen oder geloescht werden (Vorschaubilder neu laden). */
    val backgroundsVersion: Int = 0,
    /** Hintergrund, den der Gast beim Fotografieren gewaehlt hat («» = Original); null = Standard aus den Einstellungen. */
    val guestBackgroundId: String? = null,
    /** Hinweis zum Foto-Hintergrund auf dem Ergebnis-Bildschirm, z. B. wenn die Freistellung nicht geklappt hat. */
    val backgroundNote: String? = null,
    /** Fotos, die noch nicht nach SharePoint hochgeladen werden konnten. */
    val queueCount: Int = 0,
    /** Platz der wartenden Uploads (Bytes) und Zeit des aeltesten (0 = leer); Reiter «QR & Upload». */
    val queueBytes: Long = 0L,
    val queueOldestAt: Long = 0L,
    /** Platz, den der Foto-Verlauf belegt, und freier Platz auf dem Tablet (Bytes; -1 = noch nicht gemessen). */
    val historyBytes: Long = -1L,
    val freeBytes: Long = -1L,
    /** Fortschrittsfenster (z. B. ZIP-Export laeuft) und Ergebnisfenster mit «OK» im Setup; null = nichts. */
    val busy: String? = null,
    val resultDialog: String? = null,
    val printerTest: String? = null,
    /** Drucker im Wartungsmodus (Traktandum 20): es wird nichts gesendet, Auftraege warten im Verlauf. Bleibt nach einem Neustart erhalten. */
    val printerPaused: Boolean = false,
    /** true, sobald nach dem Pausieren nichts mehr in Arbeit ist (Drucker darf ausgeschaltet werden). */
    val printerPauseIdle: Boolean = false,
    /** Fortschritt oder Ergebnis von «Drucker freigeben» (z. B. «Sende 2 von 5 …»); null = nichts. */
    val printerResume: String? = null,
    /** Ergebnis der Druck-Zeitmessung ohne Papier (Setup, Reiter «Drucker»). */
    val printSpeedTest: String? = null,
    /** Ergebnis des Upload-Tests im Setup (Text und QR-Code zum Link). */
    val uploadTestText: String? = null,
    val uploadTestQr: Bitmap? = null,
    /** Gefundene Druckwarteschlangen des WCMPlus (eine pro Papierformat, z. B. QW410-4x6), zum Auswaehlen im Setup. */
    val printerQueues: List<String> = emptyList(),
    val qrInput: String = "",
    val qrBitmap: Bitmap? = null,
    val savedUri: Uri? = null,
    val message: String? = null,
    /** Text, solange nach dem Ausloesen das Foto verarbeitet wird (null = nichts in Arbeit); der Kamera-Bildschirm zeigt ihn an. */
    val processing: String? = null,
    /** Foto im Verlauf, das gerade auf dem Ergebnis-Bildschirm steht (null = keins); Druck und Upload melden sich damit zurueck. */
    val historyId: String? = null,
    /** Abzuege, die fuer das angezeigte Foto schon gedruckt wurden; pro Foto sind insgesamt hoechstens [MAX_COPIES] moeglich. */
    val printedCopies: Int = 0,
    /** Foto-Verlauf (neueste zuerst) fuer den Reiter «Fotos» im Setup. */
    val history: List<HistoryEntry> = emptyList(),
)

const val MAX_COPIES = 3
/** IPP-printer-state-reasons (Anfang des Schluesselworts), bei denen «Drucker freigeben» nicht sendet (Traktandum 20; Annahme, WCMPlus nicht geprueft). */
private val BLOCKING_REASONS = listOf("media-empty", "media-needed", "media-jam", "door-open", "cover-open", "offline", "marker-supply-empty", "stopped", "shutdown")
private const val TAG = "Fotobox"
/** Wiederholungen nach einem fehlgeschlagenen Druck, je mit nur einem Abzug (Papier ist knapp, keine doppelten Mengen). */
private const val PRINT_RETRIES = 2
private const val PRINT_RETRY_PAUSE_MS = 3_000L
/** Abstand der automatischen Pruefung der Upload-Warteschlange (Traktandum 7). */
private const val QUEUE_AUTO_INTERVAL_MS = 2 * 60_000L

private class Prepared(val print: Bitmap, val digital: Bitmap, val digitalJpeg: ByteArray, val entry: HistoryEntry)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val settings = WcmSettings(app)
    private val client = WcmClient()
    private val uploader = SharePointUploader()
    private val nextcloud = NextcloudUploader()
    private val queue = UploadQueue(app)
    private val printer = IppPrinter(app)
    private val printerNetwork = PrinterNetwork(app)
    private val backgrounds = BackgroundLibrary(app)
    /** Gemeinsamer Einstieg fuer beide Upload-Ziele. */
    private suspend fun uploadTo(config: WcmConfig, name: String, jpeg: ByteArray): Result<String> =
        if (config.uploadTarget == "nextcloud") nextcloud.upload(config, name, jpeg) else uploader.upload(config.flowUrl, name, jpeg)

    private fun uploadConfigured(c: WcmConfig) =
        if (c.uploadTarget == "nextcloud") c.ncUrl.isNotBlank() && c.ncUser.isNotBlank() && c.ncPassword.isNotBlank() else c.flowUrl.isNotBlank()

    private val history = PhotoHistory(app)
    /** Druckauftraege laufen nacheinander: der WLAN-Wechsel zum Drucker vertraegt keine zwei gleichzeitig. */
    private val printLock = Mutex()
    private val printerPrefs = app.getSharedPreferences("printer_state", android.content.Context.MODE_PRIVATE)
    /** Wartungsmodus: gesetzt, bevor ein neuer Auftrag den Drucker erreicht; ueberlebt einen Neustart. */
    @Volatile private var printerPaused = printerPrefs.getBoolean("paused", false)
    /** Zuletzt erfolgreich benutzte IPP-Adresse im Drucker-WLAN (Traktandum 40): spart die Suche ueber alle Pfade. */
    @Volatile private var lastGoodIpp: Pair<String, String>? = null // (eingestelltes Druckformat, IPP-Adresse)
    /** Auftraege, die enqueuePrint angenommen, aber noch nicht an der Pausen-Pruefung vorbei sind (Schutz gegen Doppel beim Freigeben). */
    private val inFlight = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    /** Verhindert, dass zwei Durchgaenge die Upload-Warteschlange gleichzeitig senden (von Hand und automatisch). */
    private val queueLock = Mutex()
    private var digitalJpeg: ByteArray? = null

    private val _state = MutableStateFlow(UiState(config = settings.load(), retail = Kiosk.isEnabled(app), queueCount = UploadQueue(app).count(), printerPaused = printerPaused))
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        runConnectionCheck(viaPrinterWifi = false)
        viewModelScope.launch {
            withContext(Dispatchers.IO) { history.recoverInterrupted() }
            refreshHistory()
            // Auftraege, die vor einem Neustart noch warteten, gehen nicht verloren: aeltester zuerst.
            val waiting = withContext(Dispatchers.IO) { history.list().filter { it.printStatus == "pending" }.reversed() }
            for (e in waiting) enqueuePrint(e.id, e.copies)
            // Alte Fotos auch dann entfernen, wenn lange kein neues Foto gemacht wird.
            while (true) {
                kotlinx.coroutines.delay(30 * 60_000L)
                refreshHistory()
            }
        }
        // Wartende Uploads automatisch senden, sobald das Internet da ist (Traktandum 7), und nach der Loeschregel aufraeumen (19).
        viewModelScope.launch {
            withContext(Dispatchers.IO) { queue.prune(_state.value.config.queueDays) }
            refreshQueue()
            kotlinx.coroutines.delay(20_000L)
            while (true) {
                autoSendQueue()
                kotlinx.coroutines.delay(QUEUE_AUTO_INTERVAL_MS)
            }
        }
    }

    fun updateConfig(config: WcmConfig) {
        settings.save(config)
        _state.update { it.copy(config = config) }
        runConnectionCheck(viaPrinterWifi = false)
    }

    /** Speichert Einstellungen ohne Verbindungstest (z. B. Banner-Text beim Tippen). */
    fun updateConfigQuiet(config: WcmConfig) {
        settings.save(config)
        _state.update { it.copy(config = config) }
    }

    /** «Erneut prüfen»: verbindet bei aktivem Drucker-WLAN zuerst damit (Android fragt ggf. um Erlaubnis). */
    fun checkConnection() = runConnectionCheck(viaPrinterWifi = true)

    private fun runConnectionCheck(viaPrinterWifi: Boolean) {
        _state.update { it.copy(status = WcmStatus.Checking) }
        viewModelScope.launch {
            val config = _state.value.config
            val status: WcmStatus
            if (viaPrinterWifi && printerWifiActive(config)) {
                status = withPrinter(config, 20, ::testStage) { p -> p.discoverAll(config).getOrThrow() to p.foundHost() }.fold(
                    onSuccess = { (_, host) -> WcmStatus.Online(200, via = "Drucker-WLAN «${config.printerWifiSsid}»" + (host?.let { " · $it" } ?: "")) },
                    onFailure = { e -> WcmStatus.Offline(e.message ?: "Drucker-WLAN nicht erreichbar") },
                )
                _state.update { it.copy(printerTest = null) }
            } else {
                var st = client.checkConnection(config)
                if (st is WcmStatus.Offline) {
                    // WCMPlus haengt oft im lokalen WLAN (andere IP als 192.168.4.1): per mDNS suchen wie Mopria.
                    val found = printer.discover(config).getOrNull()
                    if (found != null) st = WcmStatus.Online(200, via = printer.foundHost())
                }
                status = st
            }
            _state.update { it.copy(status = status) }
        }
    }

    private fun testStage(text: String) = _state.update { it.copy(printerTest = text) }

    /**
     * Fuehrt einen Druckertest aus: ist «Drucker-WLAN automatisch» aktiv, wird zuerst ins Drucker-WLAN gewechselt
     * (und danach freigegeben), sonst direkt im aktuellen WLAN. Tests laufen nie gleichzeitig mit Druckauftraegen.
     */
    private suspend fun <T> withPrinter(config: WcmConfig, readTimeoutS: Long, stage: (String) -> Unit, block: suspend (IppPrinter) -> T): Result<T> =
        printLock.withLock {
            if (!printerWifiActive(config)) return@withLock runCatching { block(printer) }
            stage("Verbinde mit «${config.printerWifiSsid}» … (bitte ggf. «Verbinden» bestätigen)")
            val result = printerNetwork.use(config.printerWifiSsid, config.printerWifiPassword) { network ->
                val http = OkHttpClient.Builder().socketFactory(network.socketFactory)
                    .connectTimeout(5, TimeUnit.SECONDS).readTimeout(readTimeoutS, TimeUnit.SECONDS).build()
                block(IppPrinter(getApplication(), useMdns = false, http = http))
            }
            stage("Zurück ins Internet-WLAN …")
            kotlinx.coroutines.delay(2500)
            result
        }

    // ---- Foto-Ablauf: Kamera -> Ergebnis (Upload, QR, Druck) ----

    fun finishSplash() = _state.update {
        if (it.screen != Screen.Splash) it else it.copy(screen = if (it.retail) Screen.Welcome else Screen.Overview)
    }

    fun startRetail() = _state.update { it.copy(retail = true, screen = Screen.Welcome, message = null) }

    /** «jetzt starten»: Kamera mit Live-Bild. */
    fun startCapture() = _state.update { it.copy(screen = Screen.Start, message = null) }

    fun exitRetail() {
        digitalJpeg = null
        _state.update { it.copy(retail = false, screen = Screen.Overview, historyId = null, printedCopies = 0, photo = null, digital = null, upload = UploadState.Idle, print = PrintState.Idle, copies = 1, qrBitmap = null, message = null) }
    }

    // ---- Startbildschirm-Hintergrund (Bild aus der Galerie) ----

    fun setStartBackground(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = getApplication<Application>().contentResolver
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    var sample = 1
                    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 2400) sample *= 2
                    val bmp = resolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                    } ?: error("Bild nicht lesbar")
                    startBackgroundFile().outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
                }.isSuccess
            }
            _state.update { it.copy(bgVersion = it.bgVersion + 1, message = if (ok) "Hintergrundbild gespeichert." else "Hintergrundbild konnte nicht geladen werden.") }
        }
    }

    fun clearStartBackground() {
        startBackgroundFile().delete()
        _state.update { it.copy(bgVersion = it.bgVersion + 1, message = "Hintergrundbild entfernt.") }
    }

    // ---- Banner-Logo (PNG oder JPG aus der Galerie, wird als PNG gespeichert) ----

    fun setBannerLogo(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val resolver = getApplication<Application>().contentResolver
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    var sample = 1
                    while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1200) sample *= 2
                    val bmp = resolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                    } ?: error("Bild nicht lesbar")
                    PhotoComposer.logoFile(getApplication()).outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                }.isSuccess
            }
            _state.update { it.copy(message = if (ok) "Logo gespeichert." else "Logo konnte nicht geladen werden.") }
        }
    }

    fun clearBannerLogo() {
        PhotoComposer.logoFile(getApplication()).delete()
        _state.update { it.copy(message = "Standard-Logo wird wieder verwendet.") }
    }

    // ---- Foto-Hintergrund (Personen freistellen und vor ein gewaehltes Bild setzen) ----

    fun addBackground(uri: Uri) {
        viewModelScope.launch {
            val id = withContext(Dispatchers.IO) { backgrounds.add(uri) }
            if (id != null) {
                // Neues Bild gleich auswaehlen.
                updateConfigQuiet(_state.value.config.copy(backgroundId = id))
            }
            _state.update { it.copy(backgroundsVersion = it.backgroundsVersion + 1, message = if (id != null) "Hintergrund hinzugefügt und ausgewählt." else "Bild konnte nicht geladen werden.") }
        }
    }

    /** Gast waehlt beim Fotografieren einen Hintergrund (gilt bis zurueck zum Startbildschirm). */
    fun selectBackground(id: String) = _state.update { it.copy(guestBackgroundId = id) }

    fun deleteBackground(id: String) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) { backgrounds.delete(id) }
            if (ok && _state.value.config.backgroundId == id) updateConfigQuiet(_state.value.config.copy(backgroundId = ""))
            _state.update { it.copy(backgroundsVersion = it.backgroundsVersion + 1, message = if (ok) "Hintergrund gelöscht." else null) }
        }
    }

    /**
     * Setzt die Personen auf dem Foto vor den gewaehlten Hintergrund. Ohne Auswahl, bei fehlendem Bild oder wenn die
     * Erkennung scheitert, bleibt das Originalfoto: ein Gast verliert nie sein Foto.
     */
    private suspend fun applyBackground(photo: Bitmap, backgroundId: String, diagnostics: Boolean, hairLevel: ch.sonnhalde.fotobox.wcm.HairModelLevel): Bitmap {
        backgroundNote = null
        if (backgroundId.isBlank()) {
            if (diagnostics) backgroundNote = "Hintergrund: keiner gewählt (Original)."
            return photo
        }
        val label = backgrounds.all().firstOrNull { it.id == backgroundId }?.label ?: backgroundId
        val background = backgrounds.load(backgroundId)
        if (background == null) {
            Log.w(TAG, "Hintergrund $backgroundId nicht lesbar")
            if (diagnostics) backgroundNote = "Hintergrund konnte nicht geladen werden, es gilt das Originalfoto."
            return photo
        }
        return runCatching { BackgroundRemover.replace(getApplication<Application>(), photo, background, hairLevel) }.fold(
            onSuccess = { r ->
                Log.i(TAG, "Hintergrund ersetzt, Personenanteil %.3f".format(r.personShare))
                // Fast nichts oder fast alles als Person erkannt: fuer die Fehlersuche sichtbar machen.
                // Gaeste sehen diese Hinweise nur bei eingeschalteter Diagnose; sonst nur Log (Traktandum 24).
                backgroundNote = when {
                    r.personShare < 0.01f -> "Keine Person erkannt: das Foto zeigt nur den Hintergrund.".takeIf { diagnostics }
                    r.personShare > 0.97f -> "Der Hintergrund wurde nicht erkannt (ganzes Bild als Person): das Foto bleibt fast unverändert.".takeIf { diagnostics }
                    else -> if (diagnostics) "Hintergrund «$label»: ${(r.personShare * 100).toInt()} % des Bildes als Person erkannt, Freistellung ${"%.1f".format(r.millis / 1000f)} s." else null
                }
                r.image
            },
            onFailure = { e ->
                Log.e(TAG, "Hintergrund ersetzen fehlgeschlagen", e)
                if (diagnostics) backgroundNote = "Hintergrund konnte nicht ersetzt werden (${e.javaClass.simpleName}: ${e.message}), es gilt das Originalfoto."
                photo
            },
        )
    }

    /** Ergebnis des letzten Hintergrund-Schritts (wird beim Anzeigen des Ergebnisses in den Zustand uebernommen). */
    private var backgroundNote: String? = null

    fun startBackgroundFile() = File(getApplication<Application>().filesDir, "start_bg.jpg")

    fun openSettings() = _state.update { it.copy(screen = Screen.Settings, message = null) }
    fun closeSettings() = _state.update { it.copy(screen = Screen.Overview, printerTest = null, message = null) }

    fun checkPin(pin: String) = pin == Kiosk.pin(getApplication())

    /** Neue Anzahl waehlen; nach einem Druck macht das den Haken wieder zum Druck-Knopf (Traktandum 44). */
    fun setCopies(n: Int) = _state.update {
        it.copy(copies = n.coerceIn(1, maxOf(1, MAX_COPIES - it.printedCopies)), print = if (it.print is PrintState.Done) PrintState.Idle else it.print)
    }

    fun dismissResult() = _state.update { it.copy(resultDialog = null) }

    /** Gelben Hinweis wegklicken (Traktandum 46). */
    fun dismissMessage() = _state.update { it.copy(message = null) }

    fun backToHome() {
        // Upload fehlgeschlagen und Kunde geht weiter: Foto in die Warteschlange, nichts geht verloren.
        val leavingId = _state.value.historyId
        digitalJpeg?.let { if (_state.value.upload is UploadState.Failed && _state.value.config.uploadEnabled) { queue.add(it, leavingId); refreshQueue() } }
        digitalJpeg = null
        _state.update {
            it.copy(screen = Screen.Welcome, processing = null, historyId = null, printedCopies = 0, guestBackgroundId = null, backgroundNote = null, photo = null, digital = null, upload = UploadState.Idle, print = PrintState.Idle, copies = 1, qrBitmap = null, savedUri = null, message = null)
        }
    }

    fun showError(text: String) {
        _state.update { it.copy(screen = Screen.Welcome, message = text, processing = null) }
        // Meldung nach einigen Sekunden ausblenden, damit der Startbildschirm sauber bleibt.
        viewModelScope.launch {
            kotlinx.coroutines.delay(8000)
            _state.update { if (it.message == text) it.copy(message = null) else it }
        }
    }

    fun onPhotoCaptured(file: File) {
        // Rueckmeldung fuer den Gast: das Foto ist gemacht, jetzt wird es verarbeitet (dauert einige Sekunden).
        _state.update { it.copy(processing = "Ihr Foto wird vorbereitet …") }
        viewModelScope.launch {
            val prepared = withContext(Dispatchers.Default) {
                runCatching {
                    val captured = decodeUpright(file)
                    val config = _state.value.config
                    val chosenId = if (config.backgroundGuestChoice) _state.value.guestBackgroundId ?: config.backgroundId else config.backgroundId
                    // Ein ausgeblendetes mitgeliefertes Bild gilt nicht mehr (Traktandum 25): dann Original.
                    val backgroundId = if (!config.showBuiltInBackgrounds && chosenId.startsWith("asset:")) "" else chosenId
                    if (backgroundId.isNotBlank()) _state.update { it.copy(processing = "Sie werden freigestellt und vor Ihren Hintergrund gesetzt …") }
                    val upright = applyBackground(captured, backgroundId, config.backgroundDiagnostics, config.hairModelLevel)
                    _state.update { it.copy(processing = "Ihr Foto wird fertiggestellt …") }
                    val style = BannerStyle.from(config)
                    val print = PhotoComposer.compose(getApplication(), upright, style)
                    val digital = PhotoComposer.composeDigital(getApplication(), upright, style)
                    fun jpeg(b: Bitmap, quality: Int = 92) = ByteArrayOutputStream().also { b.compress(Bitmap.CompressFormat.JPEG, quality, it) }.toByteArray()
                    // Digitale Version: volle Aufloesung und hoechste JPEG-Qualitaet (Wunsch 11.12.).
                    val digitalBytes = jpeg(digital, 100)
                    // Zuerst auf den Speicher: Druck und erneutes Drucken lesen das Foto von dort, es geht nicht mehr verloren.
                    val entry = history.add(jpeg(print), digitalBytes)
                    history.prune(config.historyCount, config.historyHours)
                    Prepared(print, digital, digitalBytes, entry)
                }
            }
            file.delete()
            prepared.fold(
                onSuccess = { p ->
                    digitalJpeg = p.digitalJpeg
                    _state.update {
                        it.copy(screen = Screen.Result, processing = null, historyId = p.entry.id, printedCopies = 0, backgroundNote = backgroundNote, photo = p.print, digital = p.digital, upload = UploadState.Idle, print = PrintState.Idle, copies = 1, qrBitmap = null, savedUri = null, message = null)
                    }
                    refreshHistory()
                    val upload = startUpload()
                    // Beim Wechsel ins Drucker-WLAN zuerst hochladen (braucht Internet), dann drucken.
                    if (_state.value.config.autoPrint) {
                        viewModelScope.launch { if (printerWifiActive()) upload?.join(); printPhoto() }
                    }
                },
                onFailure = { e -> showError("Foto konnte nicht verarbeitet werden: ${e.message}") },
            )
        }
    }

    fun uploadPhoto() { startUpload() }

    private fun startUpload(): Job? {
        val jpeg = digitalJpeg ?: return null
        val id = _state.value.historyId
        val config = _state.value.config
        if (!config.uploadEnabled) {
            // Upload ausgeschaltet (Traktandum 36): kein Hochladen, kein QR-Code, nichts in der Warteschlange.
            if (id != null) markUpload(id, "off", "")
            return null
        }
        if (!uploadConfigured(config)) {
            _state.update { it.copy(upload = UploadState.Failed("Upload ist nicht eingerichtet (Setup → Konfiguration).")) }
            if (id != null) markUpload(id, "failed", "")
            return null
        }
        _state.update { it.copy(upload = UploadState.Uploading) }
        return viewModelScope.launch {
            val result = uploadTo(config, "foto-${System.currentTimeMillis()}.jpg", jpeg)
            // Nur der Bildschirm dieses Fotos darf den Zustand aendern: ein spaet fertiger Upload darf dem naechsten Gast keinen fremden QR-Code zeigen.
            result.fold(
                onSuccess = { url ->
                    val qr = withContext(Dispatchers.Default) { QrCode.generate(url) }
                    if (_state.value.historyId == id) _state.update { it.copy(upload = UploadState.Done(url), qrBitmap = qr, qrInput = url) }
                    if (id != null) markUpload(id, "done", url)
                },
                onFailure = { e ->
                    // Hat der Kunde den Ergebnis-Bildschirm schon verlassen, geht das Foto in die Warteschlange.
                    if (_state.value.historyId != id) { queue.add(jpeg, id); refreshQueue() }
                    else _state.update { it.copy(upload = UploadState.Failed(e.message ?: "Upload fehlgeschlagen")) }
                    if (id != null) markUpload(id, "failed", "")
                },
            )
        }
    }

    private fun markUpload(id: String, status: String, url: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { history.update(id) { it.copy(uploadStatus = status, uploadUrl = url) } }
            refreshHistory()
        }
    }

    /** Direktdruck per IPP; bei Fehler zeigt die Oberflaeche den Android-Druckdialog als Ausweg an. */
    private fun printerWifiActive(c: WcmConfig = _state.value.config) = c.printerWifiSwitch && c.printerWifiSsid.isNotBlank()

    /** Verbindet voruebergehend mit dem Drucker-WLAN, druckt und gibt es wieder frei (Android kehrt ins Internet-WLAN zurueck). */
    private suspend fun printViaPrinterWifi(config: WcmConfig, img: PrintImage, copies: Int, stage: (String) -> Unit, timings: PrintTimings): Result<String> {
        stage("Verbinde mit Drucker-WLAN … (bitte ggf. «Verbinden» bestätigen)")
        val result = printerNetwork.use(config.printerWifiSsid, config.printerWifiPassword) { network ->
            timings.mark("WLAN-Wechsel (bis verbunden, inkl. «Verbinden»-Abfrage)")
            timings.note(printerNetwork.describe(network))
            stage("Foto wird gedruckt …")
            val client = OkHttpClient.Builder().socketFactory(network.socketFactory)
                .connectTimeout(5, TimeUnit.SECONDS).readTimeout(90, TimeUnit.SECONDS).build()
            // Eigene Instanz: ohne mDNS, feste Adresse des WCMPlus im Drucker-WLAN. Die zuletzt erfolgreiche Warteschlange wird
            // zuerst allein abgefragt (nur wenn sie zur eingestellten Adresse des Druckers gehoert).
            // Nur, wenn das eingestellte Druckformat seit dem letzten Erfolg gleich blieb (sonst koennte die alte Warteschlange das neue Format uebersteuern).
            val hint = lastGoodIpp?.takeIf { (fmt, uri) -> fmt == config.printerQueue && config.printerWifiHost.isNotBlank() && uri.contains(config.printerWifiHost.trim()) }?.second
            val p = IppPrinter(getApplication(), useMdns = false, http = client, hintIppUri = hint)
            p.printJpeg(config, img.bytes, img.width, img.height, copies, timings).getOrThrow().also { p.lastGoodIppUri?.let { u -> lastGoodIpp = config.printerQueue to u } }
        }
        timings.mark(if (result.isSuccess) "Netz freigeben" else "WLAN-Wechsel oder Druck fehlgeschlagen")
        stage("Zurück ins Internet-WLAN …")
        if (config.printFastReturn) {
            // Statt fester Pause: weiter, sobald Android wieder Internet meldet (hoechstens 8 s; ohne Internet im Gast-WLAN gilt das Zeitlimit).
            val back = printerNetwork.awaitInternet(8_000)
            timings.note("Schnelle Rückkehr: Internet " + (back?.let { if (it == 0L) "sofort da" else "nach ${PrintTimings.sec(it)} s da" } ?: "nach 8 s nicht da, weiter"))
            timings.mark("Warten auf Internet statt fester Pause (höchstens 8 s)")
        } else {
            kotlinx.coroutines.delay(2500)
            timings.mark("Feste Pause «Zurück ins Internet-WLAN» (2,5 s)")
        }
        if (config.printMeasureJob && !config.printFastReturn) {
            val back = printerNetwork.awaitInternet(20_000)
            timings.note("Internet nach der festen Pause: " + (back?.let { if (it == 0L) "schon wieder da" else "noch ${PrintTimings.sec(it)} s gewartet" } ?: "nach 20 s nicht wieder da"))
            timings.mark("Messung: Warten auf Internet")
        }
        return result
    }

    /** «DRUCKEN» auf dem Ergebnis-Bildschirm (und Auto-Druck): das aktuelle Foto mit der gewaehlten Zahl Abzuege. */
    fun printPhoto() {
        val s = _state.value
        val id = s.historyId ?: return
        if (s.print is PrintState.Printing) return // Doppeltippen startet keinen zweiten Auftrag
        val remaining = MAX_COPIES - s.printedCopies
        if (remaining <= 0) return // alle erlaubten Abzuege dieses Fotos sind gedruckt
        // Sofort (noch vor dem Speichern) auf «laeuft» stellen, damit auch sehr schnelle Taps nichts Zweites starten.
        _state.update { it.copy(print = PrintState.Printing("Druckauftrag wartet …")) }
        enqueuePrint(id, minOf(s.copies, remaining), accumulate = true)
    }

    /** Erneut drucken aus dem Foto-Verlauf (Setup). */
    fun printEntry(id: String, copies: Int) {
        val busy = _state.value.history.firstOrNull { it.id == id }?.printStatus in listOf("pending", "printing")
        if (busy) { _state.update { it.copy(message = "Für dieses Foto läuft schon ein Druckauftrag.") }; return }
        enqueuePrint(id, copies)
        _state.update { it.copy(message = if (printerPaused) "Der Drucker ist pausiert: Der Auftrag wartet und geht nach «Drucker freigeben» raus." else "Druckauftrag gesendet (bei Fehlern bis zu $PRINT_RETRIES Wiederholungen mit je 1 Abzug).") }
    }

    /**
     * Legt den Auftrag dauerhaft ab (Status «pending» im Verlauf) und fuehrt ihn aus, sobald kein anderer Druck laeuft.
     * Ist der Drucker pausiert (Traktandum 20), bleibt der Auftrag «pending», ohne etwas zu senden; der Gast sieht dasselbe wie
     * bei einem normalen Auftrag (Entscheid: «der Gast braucht das nicht zu wissen»).
     */
    private fun enqueuePrint(id: String, copies: Int, accumulate: Boolean = false): Job {
        val n = copies.coerceIn(1, MAX_COPIES)
        inFlight += id
        return viewModelScope.launch {
            val timings = PrintTimings() // laeuft ab dem Tippen
            try {
            // accumulate: ein zweiter Wunsch fuer dasselbe Foto waehrend der Pause ergaenzt den ersten (statt ihn zu ueberschreiben).
            withContext(Dispatchers.IO) {
                history.update(id) {
                    val total = if (accumulate && it.printStatus == "pending") (it.copies + n).coerceAtMost(MAX_COPIES) else n
                    it.copy(copies = total, printStatus = "pending", printDetail = "Auftrag wartet", printTimings = "")
                }
            }
            refreshHistory()
            if (_state.value.historyId == id) _state.update { it.copy(print = PrintState.Printing("Druckauftrag wartet …")) }
            timings.mark("Auftrag speichern")
            printLock.withLock {
                // Erst hier pruefen: ein Auftrag, der auf einen laufenden Druck gewartet hat, darf nach dem Pausieren nicht mehr los.
                // Die Menge kommt aus dem Verlauf (bei mehreren Wuenschen waehrend der Pause die Summe).
                val total = withContext(Dispatchers.IO) { history.get(id)?.copies } ?: n
                if (printerPaused) { deferForPause(id, n); return@withLock }
                timings.mark("Warten auf frühere Aufträge")
                runPrintJob(id, total, timings)
            }
            } finally {
                inFlight -= id
            }
        }
    }

    /** Auftrag bleibt wartend, weil der Drucker pausiert ist; der Gast sieht den normalen Text «Ihr Foto wird gedruckt». */
    private suspend fun deferForPause(id: String, copies: Int) {
        withContext(Dispatchers.IO) { history.update(id) { it.copy(printStatus = "pending", printDetail = "Wartet: Drucker ist pausiert") } }
        if (_state.value.historyId == id) _state.update {
            val printed = it.printedCopies + copies
            it.copy(print = PrintState.Done("Auftrag gespeichert"), printedCopies = printed, copies = it.copies.coerceIn(1, maxOf(1, MAX_COPIES - printed)))
        }
        refreshHistory()
    }

    private fun setPaused(paused: Boolean) {
        printerPaused = paused
        printerPrefs.edit().putBoolean("paused", paused).apply()
        _state.update { it.copy(printerPaused = paused, printerPauseIdle = false) }
    }

    /**
     * «Drucker pausieren» (Traktandum 20): ab sofort wird nichts mehr gesendet, neue Auftraege warten im Verlauf. Ein laufender Auftrag
     * wird noch fertig gedruckt (hoechstens 5 Minuten); danach meldet die App, dass der Drucker abgekoppelt werden darf.
     */
    fun pausePrinter() {
        if (printerPaused) return
        setPaused(true)
        _state.update { it.copy(printerResume = null) }
        viewModelScope.launch {
            val idle = kotlinx.coroutines.withTimeoutOrNull(5 * 60_000L) { printLock.withLock { true } } == true
            if (printerPaused) _state.update { it.copy(printerPauseIdle = idle) }
            refreshHistory()
        }
    }

    /**
     * «Drucker freigeben»: prueft zuerst den Druckerstatus (Papier, Deckel, gestoppt) und sendet dann die wartenden Auftraege der Reihe nach,
     * aeltester zuerst. Bei einem Fehler bleibt der Drucker pausiert und die restlichen Auftraege warten (kein Doppeldruck durch Nachsenden).
     * [force] ueberspringt die Statusprufung (Knopf «Trotzdem freigeben»).
     */
    fun resumePrinter(force: Boolean = false) {
        if (!printerPaused || _state.value.printerResume?.startsWith("Prüfe") == true || _state.value.printerResume?.startsWith("Sende") == true) return
        viewModelScope.launch {
            val config = _state.value.config
            if (!force) {
                _state.update { it.copy(printerResume = "Prüfe Drucker …") }
                val check = withPrinter(config, 20, { t -> _state.update { it.copy(printerResume = "Prüfe Drucker … $t") } }) { p ->
                    p.pick(p.discoverAll(config).getOrThrow(), config)
                }
                val found = check.getOrElse { e ->
                    Log.w(TAG, "Freigeben: Drucker nicht erreichbar: ${e.message}")
                    _state.update { it.copy(printerResume = "✗ Drucker nicht erreichbar. Er bleibt pausiert. Schalte ihn ein und versuche es nochmals.") }
                    return@launch
                }
                val state = found.info.attrs["printer-state"]?.firstOrNull()
                val reasons = found.info.attrs["printer-state-reasons"].orEmpty()
                val blockers = reasons.filter { r -> !r.endsWith("-report") && BLOCKING_REASONS.any { r.startsWith(it) } }
                if (state == "5" || blockers.isNotEmpty()) {
                    _state.update {
                        it.copy(printerResume = "✗ Der Drucker meldet: " + (if (state == "5") "gestoppt" else "bereit") +
                            ", Gründe: ${reasons.joinToString(", ").ifBlank { "keine" }}. Er bleibt pausiert. Prüfe Papier und Deckel.")
                    }
                    return@launch
                }
            }
            // Freigeben und Liste der wartenden Auftraege unter derselben Sperre wie die Pausen-Pruefung der Auftraege: jeder Auftrag
            // ist entweder schon zurueckgestellt (steht in der Liste) oder prueft erst danach und laeuft von selbst (steht in inFlight).
            val waiting = printLock.withLock {
                setPaused(false)
                withContext(Dispatchers.IO) { history.list().filter { it.printStatus == "pending" && it.id !in inFlight }.reversed() }
            }
            if (waiting.isEmpty()) { _state.update { it.copy(printerResume = "✓ Drucker freigegeben. Keine wartenden Aufträge.") }; return@launch }
            var done = 0
            for ((i, e) in waiting.withIndex()) {
                _state.update { it.copy(printerResume = "Sende ${i + 1} von ${waiting.size} …") }
                enqueuePrint(e.id, e.copies).join()
                val status = withContext(Dispatchers.IO) { history.get(e.id)?.printStatus }
                if (status == "failed") {
                    // Drucker offenbar nicht in Ordnung: restliche Auftraege nicht blind nachsenden.
                    setPaused(true)
                    _state.update { it.copy(printerResume = "✗ Auftrag ${i + 1} von ${waiting.size} ist fehlgeschlagen ($done gedruckt). Der Drucker ist wieder pausiert, die übrigen Aufträge warten. Grund beim Foto im Reiter «Fotos».") }
                    refreshHistory()
                    return@launch
                }
                done++
            }
            _state.update { it.copy(printerResume = "✓ Drucker freigegeben, $done von ${waiting.size} wartenden Aufträgen gedruckt.") }
            refreshHistory()
        }
    }

    fun dismissResume() = _state.update { it.copy(printerResume = null) }

    /**
     * Druckt das Foto aus dem Verlauf. Schlaegt der erste Versuch fehl, folgen bis zu [PRINT_RETRIES] Wiederholungen mit je
     * einem Abzug (nicht noch einmal die ganze Menge). Das Ergebnis steht im Verlauf; der Ergebnis-Bildschirm zeigt es nur,
     * solange dieses Foto noch angezeigt wird.
     */
    private suspend fun runPrintJob(id: String, copies: Int, timings: PrintTimings) {
        val config = _state.value.config
        fun ui(change: (UiState) -> UiState) { if (_state.value.historyId == id) _state.update(change) }
        fun stage(text: String) = ui { it.copy(print = PrintState.Printing(text)) }
        suspend fun finish(ok: Boolean, detail: String, sent: Int = 0, measured: Boolean = false) {
            val timingText = if (measured) timings.summary().also { timings.logSummary() } else ""
            withContext(Dispatchers.IO) {
                history.update(id) { it.copy(printStatus = if (ok) "done" else "failed", printDetail = detail, printedAt = System.currentTimeMillis(), printTimings = timingText) }
            }
            ui {
                val printed = it.printedCopies + sent
                it.copy(
                    print = if (ok) PrintState.Done(detail) else PrintState.Failed(detail),
                    printedCopies = printed,
                    copies = it.copies.coerceIn(1, maxOf(1, MAX_COPIES - printed)),
                )
            }
            refreshHistory()
        }

        val jpeg = withContext(Dispatchers.IO) { history.printFile(id).takeIf { it.exists() }?.readBytes() }
        if (jpeg == null) { finish(false, "Das Foto ist nicht mehr gespeichert."); return }
        withContext(Dispatchers.IO) { history.update(id) { it.copy(printStatus = "printing", printDetail = "Druck läuft") } }
        refreshHistory()
        timings.mark("Foto lesen und Status setzen")
        stage("Foto wird gedruckt …")

        val useWifi = printerWifiActive(config)
        if (useWifi) {
            // Upload braucht Internet: erst fertig werden lassen, bevor das WLAN gewechselt wird.
            kotlinx.coroutines.withTimeoutOrNull(30_000) { _state.first { it.upload !is UploadState.Uploading } }
            timings.mark("Warten auf Upload (vor dem WLAN-Wechsel)")
        }
        val img = withContext(Dispatchers.Default) { encodeJpegForPrint(jpeg, config.printRotation) }
        timings.mark("Bild vorbereiten (drehen, kodieren)")

        val attempts = 1 + PRINT_RETRIES
        var result: Result<String> = Result.failure(IllegalStateException("kein Versuch"))
        var attempt = 0
        var sent = 0
        var uncertain = false
        var uncertainCopies = 0
        while (attempt < attempts) {
            attempt++
            val n = if (attempt == 1) copies else 1
            if (attempt > 1 && printerPaused) {
                // Pausiert nach einem Fehlversuch: der Auftrag war abgelehnt, nichts kam raus; er wartet und geht nach dem Freigeben nochmals raus.
                deferForPause(id, copies)
                withContext(Dispatchers.IO) { history.update(id) { it.copy(printDetail = "Wartet: Drucker pausiert (Versuch ${attempt - 1} fehlgeschlagen)") } }
                return
            }
            if (attempt > 1) {
                stage("Neuer Versuch $attempt von $attempts … (1 Abzug)")
                kotlinx.coroutines.delay(PRINT_RETRY_PAUSE_MS)
                timings.mark("Pause vor Versuch $attempt")
            }
            result = if (useWifi) printViaPrinterWifi(config, img, n, ::stage, timings)
            else printer.printJpeg(config, img.bytes, img.width, img.height, n, timings)
            if (result.isSuccess) { sent = n; break }
            if (result.exceptionOrNull() is ch.sonnhalde.fotobox.print.UncertainPrintException) { uncertain = true; uncertainCopies = n; break }
            Log.w(TAG, "Druck Versuch $attempt von $attempts fehlgeschlagen: ${result.exceptionOrNull()?.message}")
        }
        result.fold(
            onSuccess = { text ->
                finish(true, if (attempt == 1) text else "$text (nach Versuch $attempt, nur 1 Abzug; gewünscht waren $copies)", sent, measured = true)
            },
            onFailure = { e ->
                if (uncertain) finish(false, "Ungewiss: ${e.message}. Nicht automatisch wiederholt. Bitte am Drucker prüfen, ob ein Abzug kam, und nur dann erneut drucken.", sent = uncertainCopies, measured = true)
                else finish(false, "${e.message ?: "Drucken fehlgeschlagen"} (nach $attempt Versuchen)", measured = true)
            },
        )
        if (useWifi) refreshQueue()
    }

    /**
     * Messung ohne Papier (Traktandum 40): WLAN-Wechsel, Druckersuche und Antwortzeit des Druckers (Get-Printer-Attributes),
     * dazu Signal im Drucker-WLAN und Rueckkehr ins Internet. Es wird nichts gedruckt. Laeuft nicht gleichzeitig mit einem Druck.
     */
    fun testPrintSpeed() {
        _state.update { it.copy(printSpeedTest = "Messung läuft … (es wird nichts gedruckt)") }
        viewModelScope.launch {
            val (ok, text) = measureOnce()
            _state.update { it.copy(printSpeedTest = (if (ok) "✓ " else "✗ ") + text) }
        }
    }

    /**
     * Dauertest ohne Papier (Traktandum 40/13): [runs] Messungen hintereinander mit je 20 s Pause, danach Zusammenfassung
     * (gelungen, Fehler, Gesamtzeit je Durchgang kleinster/mittlerer/groesster Wert). Es wird nichts gedruckt. Mit «Abbrechen» stoppbar.
     */
    fun testPrintEndurance(runs: Int) {
        if (enduranceJob?.isActive == true) return
        enduranceJob = viewModelScope.launch {
            val totals = mutableListOf<Long>()
            var failed = 0
            val errors = linkedSetOf<String>()
            try {
                for (i in 1..runs) {
                    _state.update { it.copy(printSpeedTest = "Dauertest: Durchgang $i von $runs … (gelungen ${totals.size}, Fehler $failed; es wird nichts gedruckt)") }
                    val t0 = android.os.SystemClock.elapsedRealtime()
                    val (ok, text) = measureOnce()
                    if (ok) totals += android.os.SystemClock.elapsedRealtime() - t0 else { failed++; errors += text.lineSequence().first().take(120) }
                    if (i < runs) kotlinx.coroutines.delay(20_000L)
                }
            } finally {
                val s = if (totals.isEmpty()) "keine gelungene Messung"
                else "Gesamtzeit je Durchgang: kleinster ${PrintTimings.sec(totals.min())} s, Mittel ${PrintTimings.sec(totals.average().toLong())} s, grösster ${PrintTimings.sec(totals.max())} s"
                val line = "Dauertest ohne Papier: ${totals.size} gelungen, $failed Fehler von höchstens $runs Durchgängen. $s." + (if (errors.isNotEmpty()) "\nFehler: " + errors.joinToString("; ") else "")
                Log.i(TAG, line.replace("\n", " "))
                _state.update { it.copy(printSpeedTest = (if (failed == 0 && totals.isNotEmpty()) "✓ " else "✗ ") + line) }
            }
        }
    }

    fun cancelPrintEndurance() { enduranceJob?.cancel() }

    private var enduranceJob: Job? = null

    /** Eine Messung ohne Papier; liefert (gelungen, Text). */
    private suspend fun measureOnce(): Pair<Boolean, String> {
        val config = _state.value.config
        val t = PrintTimings()
        val text = printLock.withLock {
            t.mark("Warten auf laufenden Druck")
            suspend fun measure(p: IppPrinter) {
                    val all = p.discoverAll(config, t).also { t.mark("Suche Drucker") }.getOrThrow()
                    val used = p.pick(all, config)
                    val rtt = p.roundTrips(used, 5)
                    t.mark("5 Abfragen an den Drucker")
                    t.note("Antwortzeit Get-Printer-Attributes in ms: " + rtt.joinToString(", ") { if (it < 0) "Fehler" else "$it" })
                    val state = used.info.attrs["printer-state"]?.firstOrNull()
                    t.note("Drucker «${used.queueName}»: " + (when (state) { "3" -> "bereit"; "4" -> "druckt"; "5" -> "gestoppt"; else -> "Zustand ${state ?: "?"}" }) +
                        ", Gründe: " + used.info.attrs["printer-state-reasons"].orEmpty().joinToString(", ").ifBlank { "keine" })
                }
                val outcome = runCatching {
                    if (printerWifiActive(config)) {
                        printerNetwork.use(config.printerWifiSsid, config.printerWifiPassword) { network ->
                            t.mark("WLAN-Wechsel (bis verbunden, inkl. «Verbinden»-Abfrage)")
                            t.note(printerNetwork.describe(network))
                            val client = OkHttpClient.Builder().socketFactory(network.socketFactory)
                                .connectTimeout(5, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).build()
                            measure(IppPrinter(getApplication(), useMdns = false, http = client))
                        }.getOrThrow()
                        t.mark("Netz freigeben")
                        val back = printerNetwork.awaitInternet(30_000)
                        t.mark("Rückkehr ins Internet-WLAN")
                        t.note("Internet wieder da " + (back?.let { "nach ${PrintTimings.sec(it)} s (gerechnet ab Freigabe des Drucker-WLANs, ohne feste Pause)" } ?: "nach 30 s nicht"))
                    } else {
                        t.note("WLAN-Wechsel ist aus: Messung im aktuellen WLAN")
                        measure(IppPrinter(getApplication()))
                    }
                }
            t.logSummary()
            (if (outcome.isFailure) "${outcome.exceptionOrNull()?.message}\n" else "") + t.summary()
        }
        return (text.startsWith("Gesamt")) to text
    }

    /** «Drucker testen»: Warteschlangen suchen (bei aktivem Drucker-WLAN zuerst dorthin wechseln). */
    fun testPrinter() {
        val config = _state.value.config
        _state.update { it.copy(printerTest = "Suche Drucker …") }
        viewModelScope.launch {
            val result = withPrinter(config, 20, ::testStage) { p ->
                val list = p.discoverAll(config).getOrThrow()
                list to p.pick(list, config)
            }
            val all = result.getOrNull()?.first.orEmpty()
            _state.update { it.copy(printerQueues = all.map { f -> f.queueName }) }
            val text = result.fold(
                onSuccess = { (list, used) ->
                    (if (printerWifiActive(config)) "✓ Drucker-WLAN erreichbar.\n" else "") +
                        "Gefundene Druckwarteschlangen:\n" + list.joinToString("\n") { f -> "• ${f.queueName}  (${f.ippUri})" } +
                        "\nVerwendet wird: ${used.queueName}\n" +
                        listOf("printer-state", "printer-state-reasons", "document-format-supported")
                            .joinToString("\n") { k -> "$k: " + used.info.attrs[k].orEmpty().joinToString(", ").take(300) }
                },
                onFailure = { e -> "✗ " + (e.message ?: "Fehler") },
            )
            _state.update { it.copy(printerTest = text) }
        }
    }

    /** Upload-Test mit Platzhalterfoto; zeigt Link + QR-Code (zum Gegenpruefen mit dem Handy) oder den genauen Fehler. */
    fun testUpload() {
        val config = _state.value.config
        if (!uploadConfigured(config)) {
            _state.update { it.copy(uploadTestText = "✗ Upload ist nicht eingerichtet: bitte die Felder oben ausfüllen.", uploadTestQr = null) }
            return
        }
        _state.update { it.copy(uploadTestText = "Test läuft …", uploadTestQr = null) }
        viewModelScope.launch {
            val jpeg = withContext(Dispatchers.Default) {
                val style = BannerStyle.from(config).let { if (it.textLeft.isBlank() && it.textRight.isBlank()) it.copy(textRight = "Test") else it }
                val bmp = PhotoComposer.previewDigital(getApplication(), style, 900)
                ByteArrayOutputStream().also { bmp.compress(Bitmap.CompressFormat.JPEG, 90, it) }.toByteArray()
            }
            val result = uploadTo(config, "test-${System.currentTimeMillis()}.jpg", jpeg)
            result.fold(
                onSuccess = { url ->
                    val qr = withContext(Dispatchers.Default) { QrCode.generate(url, 600) }
                    _state.update {
                        it.copy(uploadTestText = "✓ Upload erfolgreich\n$url\nQR-Code mit dem Handy scannen: er öffnet das Testfoto.", uploadTestQr = qr)
                    }
                },
                onFailure = { e -> _state.update { it.copy(uploadTestText = "✗ ${e.message ?: "Upload fehlgeschlagen"}", uploadTestQr = null) } },
            )
        }
    }

    class PrintImage(val bytes: ByteArray, val width: Int, val height: Int)

    /** Druck-Bild nach Einstellung drehen und als JPEG kodieren (mit Bildmassen fuer das PDF). */
    private fun encodeForPrint(bmp: Bitmap, rotation: Int, original: ByteArray?): PrintImage {
        if (rotation % 360 == 0 && original != null) return PrintImage(original, bmp.width, bmp.height)
        val rotated = if (rotation % 360 == 0) bmp else Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(rotation.toFloat()) }, true)
        val jpeg = ByteArrayOutputStream().also { rotated.compress(Bitmap.CompressFormat.JPEG, 92, it) }.toByteArray()
        return PrintImage(jpeg, rotated.width, rotated.height)
    }

    /** Wie [encodeForPrint], aber ab dem gespeicherten JPEG des Verlaufs. */
    private fun encodeJpegForPrint(jpeg: ByteArray, rotation: Int): PrintImage {
        if (rotation % 360 == 0) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, bounds)
            return PrintImage(jpeg, bounds.outWidth, bounds.outHeight)
        }
        val bmp = BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size) ?: error("Bild nicht lesbar")
        return encodeForPrint(bmp, rotation, null)
    }

    // ---- Foto-Verlauf (Setup, Reiter «Fotos») ----

    /** Raeumt nach Anzahl und Alter auf und liest den Verlauf neu ein. */
    fun refreshHistory() {
        viewModelScope.launch {
            val config = _state.value.config
            val list = withContext(Dispatchers.IO) {
                history.prune(config.historyCount, config.historyHours)
                history.list()
            }
            val (used, free) = withContext(Dispatchers.IO) { history.sizeBytes() to history.freeBytes() }
            _state.update { it.copy(history = list, historyBytes = used, freeBytes = free) }
        }
    }

    fun reuploadEntry(id: String) {
        val config = _state.value.config
        // Von Hand auch bei ausgeschaltetem Upload erlaubt (nur der automatische Ablauf fuer Gaeste ist aus).
        if (!uploadConfigured(config)) { _state.update { it.copy(message = "Upload ist nicht eingerichtet (Reiter «QR & Upload»).") }; return }
        viewModelScope.launch {
            _state.update { it.copy(message = "Foto wird hochgeladen …") }
            val jpeg = withContext(Dispatchers.IO) { history.digitalFile(id).takeIf { it.exists() }?.readBytes() }
            if (jpeg == null) { _state.update { it.copy(message = "Das Foto ist nicht mehr gespeichert.") }; return@launch }
            uploadTo(config, "foto-${System.currentTimeMillis()}.jpg", jpeg).fold(
                onSuccess = { url ->
                    withContext(Dispatchers.IO) { history.update(id) { it.copy(uploadStatus = "done", uploadUrl = url) }; queue.remove(id) }
                    refreshQueue()
                    _state.update { it.copy(message = "Hochgeladen. Der neue QR-Code steht bei diesem Foto.") }
                },
                onFailure = { e ->
                    withContext(Dispatchers.IO) { history.update(id) { it.copy(uploadStatus = "failed") } }
                    _state.update { it.copy(message = "Upload fehlgeschlagen: ${e.message ?: "unbekannt"}") }
                },
            )
            refreshHistory()
        }
    }

    fun exportEntry(id: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { history.exportToDownloads(id) } }
            _state.update {
                it.copy(resultDialog = result.fold(
                    onSuccess = { n -> "✓ $n Dateien im Ordner «Downloads/Fotobox» gespeichert." },
                    onFailure = { e -> "✗ Exportieren fehlgeschlagen: ${e.message}" },
                ))
            }
        }
    }

    /** Mehrere Fotos des Verlaufs als ZIP nach «Downloads/Fotobox» (Traktandum 37); [content]: «both», «print» oder «digital». */
    fun exportHistoryZip(ids: List<String>, content: String) {
        if (ids.isEmpty()) { _state.update { it.copy(message = "Keine Fotos zum Exportieren.") }; return }
        viewModelScope.launch {
            _state.update { it.copy(busy = "ZIP-Export läuft … (${ids.size} Fotos), bitte kurz warten.") }
            val result = withContext(Dispatchers.IO) {
                runCatching { history.exportZip(ids, print = content != "digital", digital = content != "print") }
            }
            _state.update {
                it.copy(busy = null, resultDialog = result.fold(
                    onSuccess = { (name, n) -> "✓ ZIP fertig: $n Dateien als «$name» im Ordner «Downloads/Fotobox» gespeichert." },
                    onFailure = { e -> "✗ ZIP-Export fehlgeschlagen: ${e.message}" },
                ))
            }
        }
    }

    fun deleteEntry(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { history.delete(id) }
            refreshHistory()
        }
    }

    /** Loescht den Verlauf auf dem Tablet; mit [revokeLinks] zusaetzlich die Nextcloud-Links (Dateien bleiben in Nextcloud). */
    fun clearHistory(revokeLinks: Boolean) {
        viewModelScope.launch {
            val config = _state.value.config
            // Wartende oder laufende Druckauftraege bleiben (der Druck ist Pflicht).
            val doomed = withContext(Dispatchers.IO) {
                history.list().filter { it.printStatus != "pending" && it.printStatus != "printing" }
            }
            var note: String? = null
            if (revokeLinks) {
                val urls = doomed.map { it.uploadUrl }.filter { it.isNotBlank() }
                if (urls.isNotEmpty()) {
                    if (config.uploadTarget != "nextcloud" || !uploadConfigured(config)) {
                        note = "Links nicht widerrufen: Nextcloud ist nicht eingerichtet."
                    } else {
                        nextcloud.revokeLinks(config, urls).fold(
                            onSuccess = { n -> note = "$n Nextcloud-Link${if (n == 1) "" else "s"} widerrufen." },
                            onFailure = { e -> note = "Links in Nextcloud NICHT widerrufen (${e.message}). Die Fotos wurden trotzdem vom Tablet gelöscht." },
                        )
                    }
                }
            }
            withContext(Dispatchers.IO) { doomed.forEach { history.delete(it.id) } }
            refreshHistory()
            note?.let { n -> _state.update { it.copy(message = n) } }
        }
    }

    // ---- Upload-Warteschlange ----

    fun refreshQueue() {
        viewModelScope.launch {
            val (count, bytes, oldest) = withContext(Dispatchers.IO) { Triple(queue.count(), queue.sizeBytes(), queue.oldestAt()) }
            _state.update { it.copy(queueCount = count, queueBytes = bytes, queueOldestAt = oldest) }
        }
    }

    /** «Jetzt senden» im Setup. */
    fun retryQueue() {
        viewModelScope.launch { sendQueue(manual = true) }
    }

    /** Automatischer Durchgang (Traktandum 7): nur wenn etwas wartet, der Upload an ist und weder fotografiert noch gedruckt wird. */
    private suspend fun autoSendQueue() {
        val s = _state.value
        val config = s.config
        withContext(Dispatchers.IO) { queue.prune(config.queueDays) }
        if (!config.uploadEnabled || !config.queueAutoSend || !uploadConfigured(config)) { refreshQueue(); return }
        if (queue.count() == 0) { refreshQueue(); return }
        // Nicht mitten im Fotografieren oder Drucken (Drucker-WLAN hat kein Internet, der Druck darf nicht gestoert werden).
        if (s.processing != null || s.screen == Screen.Start || s.upload is UploadState.Uploading || printLock.isLocked) return
        sendQueue(manual = false)
    }

    /** Sendet die wartenden Fotos der Reihe nach; beim ersten Fehler Schluss (kein Internet), der Rest bleibt liegen. */
    private suspend fun sendQueue(manual: Boolean) {
        val config = _state.value.config
        if (!config.uploadEnabled && !manual) return
        if (!uploadConfigured(config)) { if (manual) _state.update { it.copy(message = "Upload ist nicht eingerichtet.") }; return }
        if (!queueLock.tryLock()) { if (manual) _state.update { it.copy(message = "Die Warteschlange wird gerade gesendet.") }; return }
        try {
            val files = withContext(Dispatchers.IO) { queue.files() }
            var sent = 0
            for (f in files) {
                val bytes = withContext(Dispatchers.IO) { runCatching { f.readBytes() }.getOrNull() } ?: break
                val result = uploadTo(config, f.name, bytes)
                val url = result.getOrNull() ?: break
                withContext(Dispatchers.IO) {
                    f.delete()
                    // Ist das Foto noch im Verlauf, steht dort jetzt «hochgeladen» mit dem neuen Link.
                    queue.historyIdOf(f)?.let { id -> history.update(id) { it.copy(uploadStatus = "done", uploadUrl = url) } }
                }
                sent++
            }
            refreshQueue()
            if (sent > 0) refreshHistory()
            if (manual) _state.update { it.copy(message = "$sent von ${files.size} Fotos gesendet.") }
            else if (sent > 0) Log.i(TAG, "Upload-Warteschlange automatisch gesendet: $sent von ${files.size} Fotos")
        } finally {
            queueLock.unlock()
        }
    }

    fun clearQueue() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { queue.clear() }
            refreshQueue()
        }
    }

    /** Wartende Fotos als ZIP nach «Downloads/Fotobox» sichern (Traktandum 19), z. B. vor dem Leeren. */
    fun exportQueue() {
        viewModelScope.launch {
            _state.update { it.copy(busy = "Wartende Fotos werden als ZIP gespeichert …") }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val stamp = java.text.SimpleDateFormat("yyyyMMdd-HHmmss", java.util.Locale.GERMAN).format(java.util.Date())
                    ZipExport.toDownloads(getApplication(), "fotobox-warteschlange-$stamp", queue.files().map { it.name to it })
                }
            }
            _state.update {
                it.copy(busy = null, resultDialog = result.fold(
                    onSuccess = { (name, n) -> "✓ $n Fotos als «$name» im Ordner «Downloads/Fotobox» gespeichert." },
                    onFailure = { e -> "✗ Exportieren fehlgeschlagen: ${e.message}" },
                ))
            }
        }
    }

    /** Testdruck mit Platzhalterfoto und Banner, um Drucker und Layout zu pruefen. */
    fun testPrint() {
        if (printerPaused) { _state.update { it.copy(printerTest = "Der Drucker ist pausiert. Erst «Drucker freigeben».") }; return }
        _state.update { it.copy(printerTest = "Testdruck wird gesendet …") }
        viewModelScope.launch {
            val img = withContext(Dispatchers.Default) {
                val style = BannerStyle.from(_state.value.config).let { if (it.textLeft.isBlank() && it.textRight.isBlank()) it.copy(textRight = "Testdruck") else it }
                val bmp = PhotoComposer.preview(getApplication(), style, width = 1800)
                encodeForPrint(bmp, _state.value.config.printRotation, null)
            }
            val config = _state.value.config
            val result = withPrinter(config, 90, ::testStage) { p -> p.printJpeg(config, img.bytes, img.width, img.height, copies = 1).getOrThrow() }
            _state.update { it.copy(printerTest = result.fold({ it }, { e -> "✗ " + (e.message ?: "Testdruck fehlgeschlagen") })) }
        }
    }

    // ---- Setup ----

    fun setPin(pin: String) {
        if (pin.length >= 4) Kiosk.setPin(getApplication(), pin)
        _state.update { it.copy(message = if (pin.length >= 4) "PIN gespeichert." else "PIN braucht mindestens 4 Zeichen.") }
    }

    private fun decodeUpright(file: File): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 3000) sample *= 2
        val bmp = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: error("Bild nicht lesbar")
        val degrees = when (ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bmp
        return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(degrees) }, true)
    }

    // ---- QR-Code aus manuell eingefuegtem SharePoint-Link ----

    fun setQrInput(text: String) =
        _state.update { it.copy(qrInput = text, qrBitmap = null, savedUri = null, message = null) }

    /** Wird aufgerufen, wenn ein Link per "Teilen" (z. B. aus SharePoint) uebergeben wird. */
    fun receiveSharedText(text: String) {
        setQrInput(text.trim())
        generateQr()
    }

    fun generateQr() {
        val text = _state.value.qrInput.trim()
        if (text.isEmpty()) {
            _state.update { it.copy(message = "Bitte zuerst einen SharePoint-Link einfügen.") }
            return
        }
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.Default) { QrCode.generate(text) }
            _state.update { it.copy(qrBitmap = bmp, savedUri = null, message = null) }
        }
    }

    fun downloadQr() {
        val bmp = _state.value.qrBitmap ?: return
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { QrCode.saveToDownloads(getApplication(), bmp) }
            }
            _state.update {
                result.fold(
                    onSuccess = { uri -> it.copy(savedUri = uri, message = "QR-Code im Ordner «Downloads» gespeichert.") },
                    onFailure = { e -> it.copy(message = "Speichern fehlgeschlagen: ${e.message}") },
                )
            }
        }
    }
}
