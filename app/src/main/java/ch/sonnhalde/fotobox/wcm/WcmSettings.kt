package ch.sonnhalde.fotobox.wcm

import android.content.Context
import ch.sonnhalde.fotobox.photo.Graphemes

/** Einstellungen (WCMPlus-Drucker und SharePoint-Upload), lokal auf dem Geraet gespeichert. */
data class WcmConfig(
    val baseUrl: String = DEFAULT_BASE_URL,
    /** Pfad, der fuer den Verbindungstest per GET aufgerufen wird. */
    val statusPath: String = "/",
    /** Optionaler Bearer-Token; leer = keine Authentifizierung. */
    val token: String = "",
    /** HTTPS-Link des Power-Automate-Flows, der Fotos in SharePoint ablegt (leer = kein Upload). */
    val flowUrl: String = "",
    /** Optionale IPP-Adresse des Druckers (z. B. ipp://192.168.4.1:631/ipp/print); leer = automatisch suchen. */
    val printerUri: String = "",
    /** Foto nach der Aufnahme sofort drucken (ohne Tippen auf «Drucken»). */
    val autoPrint: Boolean = false,
    /** Frontkamera (Selfie) statt Rueckkamera verwenden. */
    val useFrontCamera: Boolean = true,
    /** Text im Banner unten rechts auf dem Foto (max. 28 Zeichen), z. B. «Personalfest 2027». */
    val bannerText: String = "",
    /** Text im Banner unten links (max. 28 Zeichen). */
    val bannerTextLeft: String = "",
    /** Textfarbe im Banner: black | gold | navy | rainbow. */
    val bannerColor: String = "navy",
    /** Deckkraft des Banner-Hintergrunds in Prozent (100 = deckend, 0 = durchsichtig). */
    val bannerAlpha: Int = 100,
    /** Banner auch auf der digitalen Version (QR-Code/Download) einblenden. */
    val bannerDigital: Boolean = true,
    /** Hintergrund hinter den Personen: leer = Originalhintergrund, sonst ID aus der BackgroundLibrary («asset:…» / «file:…»). */
    val backgroundId: String = "",
    /** Gaeste waehlen den Hintergrund selbst beim Fotografieren (sonst gilt immer [backgroundId]). */
    val backgroundGuestChoice: Boolean = true,
    /** Diagnose-Zeile zum Foto-Hintergrund auf dem Ergebnis-Bildschirm (fuer Tests; im Einsatz ausschalten). */
    val backgroundDiagnostics: Boolean = false,
    /** Die drei mitgelieferten Hintergruende anbieten (aus = nur eigene Bilder; Original bleibt immer waehlbar). */
    val showBuiltInBackgrounds: Boolean = true,
    /** Toene fuer Countdown, Ausloesen und fertiges Foto. */
    val soundsEnabled: Boolean = true,
    /** Haarmodell bei der Freistellung: aus, bisheriges, besseres (MediaPipe multiclass) oder bestes (MODNet); genauer = mehr Rechenzeit. */
    val hairModelLevel: HairModelLevel = HairModelLevel.CURRENT,
    /** Countdown vor der Aufnahme in Sekunden. */
    val timerSeconds: Int = 3,
    /** Kamera: Belichtungskorrektur (Index) und Zoom, wie bei UpReach «Camera settings». */
    val exposureIndex: Int = 0,
    val zoomRatio: Float = 1f,
    /** Druckformat: Warteschlange, Skalierung, Ausrichtung und Drehung des Bildes. */
    /** Gewuenschte Druckwarteschlange (Teil des Namens, z. B. «4x6»); leer = automatisch 4x6. */
    val printerQueue: String = "",
    /** Zum Drucken automatisch ins Drucker-WLAN (WCMPlus-Hotspot) wechseln und danach zurueck ins Internet-WLAN. */
    val printerWifiSwitch: Boolean = false,
    val printerWifiSsid: String = "",
    val printerWifiPassword: String = "dnp12345",
    val printerWifiHost: String = "192.168.4.1",
    val printScaling: String = "fit",      // fit | fill | auto (Drucker entscheidet)
    val printOrientation: String = "auto", // auto | landscape | portrait | none
    val printRotation: Int = 0,            // 0 | 90 | 180 | 270 Grad vor dem Senden
    /** Upload-Ziel: «flow» (Power Automate/SharePoint) oder «nextcloud». */
    val uploadTarget: String = "flow",
    val ncUrl: String = "",
    val ncUser: String = "",
    val ncPassword: String = "",
    /** Gueltigkeit des Download-Links (QR-Code) in Stunden; 0 = kein Ablauf. Nextcloud kennt nur ganze Tage, siehe [NextcloudUploader]. */
    val ncShareHours: Int = DEFAULT_SHARE_HOURS,
    /** Freigabe-Links nach Ablauf der Gueltigkeit widerrufen (Link loeschen, Foto bleibt); macht die Frist stundengenau. */
    val ncRevokeLinks: Boolean = true,
    val ncFolder: String = "Fotobox",
    /** Ueberschrift und Knopf-Text auf dem Startbildschirm des Retail-Modus. */
    val startTitle: String = "Ein Moment für Sie und Ihre Liebsten",
    val startButton: String = "jetzt starten",
    /** Zeit ohne Eingabe auf dem Ergebnis-Bildschirm, nach der es zurueck zum Start geht (pausiert waehrend des Druckens). */
    val resultTimeoutSeconds: Int = 90,
    /** Foto-Verlauf: so viele Fotos bleiben auf dem Tablet (0 = «Alle», keine Anzahlgrenze; Traktandum 38) ... */
    val historyCount: Int = 6,
    /** ... hoechstens so viele Stunden (aelteres wird geloescht; 0 = unbegrenzt). */
    val historyHours: Int = 24,
    /** Upload samt QR-Code insgesamt ein (Traktandum 36); aus = kein Hochladen, kein QR-Code, keine Warteschlange. */
    val uploadEnabled: Boolean = true,
    /** Wartende Uploads automatisch senden, sobald das Internet wieder da ist (Traktandum 7). */
    val queueAutoSend: Boolean = true,
    /** Wartende Uploads hoechstens so viele Tage aufbewahren (0 = unbegrenzt; Traktandum 19). */
    val queueDays: Int = 7,
    /** Messung (Traktandum 40): nach dem Senden den Auftragsstatus des Druckers abfragen, bis er fertig ist. Haelt das Tablet laenger im Drucker-WLAN. */
    val printMeasureJob: Boolean = false,
    /** Nach dem Druck nicht fest 2,5 s warten, sondern nur, bis das Internet-WLAN wieder da ist (hoechstens 8 s); Traktandum 40, zum Vergleichen mit der Messung. */
    val printFastReturn: Boolean = false,
) {
    companion object {
        /** Standardadresse des WCMPlus-Portals (laut Anleitung 192.168.4.1). */
        const val DEFAULT_BASE_URL = "http://192.168.4.1"
        /** Standard-Gueltigkeit der Nextcloud-Freigabe in Stunden. */
        const val DEFAULT_SHARE_HOURS = 12
    }
}

class WcmSettings(context: Context) {
    private val prefs = context.getSharedPreferences("wcmplus", Context.MODE_PRIVATE)

    fun load() = WcmConfig(
        baseUrl = prefs.getString("baseUrl", WcmConfig.DEFAULT_BASE_URL).orEmpty(),
        statusPath = prefs.getString("statusPath", "/").orEmpty(),
        token = prefs.getString("token", "").orEmpty(),
        flowUrl = prefs.getString("flowUrl", "").orEmpty(),
        printerUri = prefs.getString("printerUri", "").orEmpty(),
        autoPrint = prefs.getBoolean("autoPrint", false),
        useFrontCamera = prefs.getBoolean("useFrontCamera", true),
        bannerText = prefs.getString("bannerText", "").orEmpty(),
        bannerTextLeft = prefs.getString("bannerTextLeft", "").orEmpty(),
        bannerColor = prefs.getString("bannerColor", "navy").orEmpty(),
        bannerAlpha = prefs.getInt("bannerAlpha", 100),
        bannerDigital = prefs.getBoolean("bannerDigital", true),
        backgroundId = prefs.getString("backgroundId", "").orEmpty(),
        backgroundGuestChoice = prefs.getBoolean("backgroundGuestChoice", true),
        // Neuer Schluessel seit 11.12.: Standard ist jetzt «aus»; ein frueher gespeicherter Wert gilt nicht mehr.
        backgroundDiagnostics = prefs.getBoolean("backgroundDiagnosticsV2", false),
        showBuiltInBackgrounds = prefs.getBoolean("showBuiltInBackgrounds", true),
        soundsEnabled = prefs.getBoolean("soundsEnabled", true),
        // Alter Schalter «Haarmodell verwenden» (an/aus) gilt weiter, solange die neue Stufe nie gespeichert wurde.
        hairModelLevel = HairModelLevel.fromKey(prefs.getString("hairModelLevel", null))
            ?: if (prefs.getBoolean("backgroundHairModel", true)) HairModelLevel.CURRENT else HairModelLevel.NONE,
        timerSeconds = prefs.getInt("timerSeconds", 3),
        exposureIndex = prefs.getInt("exposureIndex", 0),
        zoomRatio = prefs.getFloat("zoomRatio", 1f),
        printerQueue = prefs.getString("printerQueue", "").orEmpty(),
        printerWifiSwitch = prefs.getBoolean("printerWifiSwitch", false),
        printerWifiSsid = prefs.getString("printerWifiSsid", "").orEmpty(),
        printerWifiPassword = prefs.getString("printerWifiPassword", "dnp12345").orEmpty(),
        printerWifiHost = prefs.getString("printerWifiHost", "192.168.4.1").orEmpty(),
        printScaling = prefs.getString("printScaling", "fit").orEmpty(),
        printOrientation = prefs.getString("printOrientation", "auto").orEmpty(),
        printRotation = prefs.getInt("printRotation", 0),
        uploadTarget = prefs.getString("uploadTarget", "flow").orEmpty(),
        ncUrl = prefs.getString("ncUrl", "").orEmpty(),
        ncUser = prefs.getString("ncUser", "").orEmpty(),
        ncPassword = prefs.getString("ncPassword", "").orEmpty(),
        ncShareHours = prefs.getInt("ncShareHours", WcmConfig.DEFAULT_SHARE_HOURS).coerceIn(0, 24 * 365),
        ncRevokeLinks = prefs.getBoolean("ncRevokeLinks", true),
        ncFolder = prefs.getString("ncFolder", "Fotobox").orEmpty(),
        startTitle = prefs.getString("startTitle", WcmConfig().startTitle).orEmpty(),
        startButton = prefs.getString("startButton", WcmConfig().startButton).orEmpty(),
        resultTimeoutSeconds = prefs.getInt("resultTimeoutSeconds", 90).coerceIn(20, 600),
        historyCount = prefs.getInt("historyCount", 6).coerceIn(0, 500),
        historyHours = prefs.getInt("historyHours", 24).coerceIn(0, 720),
        uploadEnabled = prefs.getBoolean("uploadEnabled", true),
        queueAutoSend = prefs.getBoolean("queueAutoSend", true),
        queueDays = prefs.getInt("queueDays", 7).coerceIn(0, 365),
        printMeasureJob = prefs.getBoolean("printMeasureJob", false),
        printFastReturn = prefs.getBoolean("printFastReturn", false),
    )

    fun save(config: WcmConfig) {
        prefs.edit()
            .putString("baseUrl", config.baseUrl.trim())
            .putString("statusPath", config.statusPath.trim())
            .putString("token", config.token.trim())
            .putString("flowUrl", config.flowUrl.trim())
            .putString("printerUri", config.printerUri.trim())
            .putBoolean("autoPrint", config.autoPrint)
            .putBoolean("useFrontCamera", config.useFrontCamera)
            .putString("bannerText", Graphemes.take(config.bannerText, 28))
            .putString("bannerTextLeft", Graphemes.take(config.bannerTextLeft, 28))
            .putString("bannerColor", config.bannerColor)
            .putInt("bannerAlpha", config.bannerAlpha.coerceIn(0, 100))
            .putBoolean("bannerDigital", config.bannerDigital)
            .putString("backgroundId", config.backgroundId)
            .putBoolean("backgroundGuestChoice", config.backgroundGuestChoice)
            .putBoolean("backgroundDiagnosticsV2", config.backgroundDiagnostics)
            .putBoolean("showBuiltInBackgrounds", config.showBuiltInBackgrounds)
            .putBoolean("soundsEnabled", config.soundsEnabled)
            .putString("hairModelLevel", config.hairModelLevel.key)
            .putInt("timerSeconds", config.timerSeconds)
            .putInt("exposureIndex", config.exposureIndex)
            .putFloat("zoomRatio", config.zoomRatio)
            .putString("printerQueue", config.printerQueue.trim())
            .putBoolean("printerWifiSwitch", config.printerWifiSwitch)
            .putString("printerWifiSsid", config.printerWifiSsid.trim())
            .putString("printerWifiPassword", config.printerWifiPassword)
            .putString("printerWifiHost", config.printerWifiHost.trim())
            .putString("printScaling", config.printScaling)
            .putString("printOrientation", config.printOrientation)
            .putInt("printRotation", config.printRotation)
            .putString("uploadTarget", config.uploadTarget)
            .putString("ncUrl", config.ncUrl.trim())
            .putString("ncUser", config.ncUser.trim())
            .putString("ncPassword", config.ncPassword)
            .putInt("ncShareHours", config.ncShareHours.coerceIn(0, 24 * 365))
            .putBoolean("ncRevokeLinks", config.ncRevokeLinks)
            .putString("ncFolder", config.ncFolder.trim().trim('/'))
            .putString("startTitle", Graphemes.take(config.startTitle, 60))
            .putString("startButton", Graphemes.take(config.startButton, 24))
            .putInt("resultTimeoutSeconds", config.resultTimeoutSeconds.coerceIn(20, 600))
            .putInt("historyCount", config.historyCount.coerceIn(0, 500))
            .putInt("historyHours", config.historyHours.coerceIn(0, 720))
            .putBoolean("uploadEnabled", config.uploadEnabled)
            .putBoolean("queueAutoSend", config.queueAutoSend)
            .putInt("queueDays", config.queueDays.coerceIn(0, 365))
            .putBoolean("printMeasureJob", config.printMeasureJob)
            .putBoolean("printFastReturn", config.printFastReturn)
            .apply()
    }
}

/** Stufe der Haar-Erkennung bei der Freistellung (Einstellung «Haarmodell»). */
enum class HairModelLevel(val key: String) {
    /** Nur die Personen-Erkennung (ML Kit): am schnellsten, spart Leistung und Akku. */
    NONE("none"),
    /** Das bisherige Modell (MediaPipe «hair_segmenter», 0,8 MB). */
    CURRENT("current"),
    /** Besseres Modell: zusätzlich MediaPipe «selfie_multiclass» (16 MB, Haar-Klasse), beide Ergebnisse werden vereint. */
    BETTER("better"),
    /** Bestes Modell: MODNet (Portrait-Matting, 26 MB, weiche Alpha-Maske mit feinen Haaren) plus das jetzige Modell. */
    BEST("modnet");

    companion object {
        fun fromKey(key: String?): HairModelLevel? = entries.firstOrNull { it.key == key }
    }
}
