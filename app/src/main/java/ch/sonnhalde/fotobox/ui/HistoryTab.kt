package ch.sonnhalde.fotobox.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.sonnhalde.fotobox.MAX_COPIES
import ch.sonnhalde.fotobox.UiState
import ch.sonnhalde.fotobox.photo.HistoryEntry
import ch.sonnhalde.fotobox.photo.PhotoHistory
import ch.sonnhalde.fotobox.qr.QrCode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Reiter «Fotos» im Setup: die letzten Fotos mit Vorschau, erneutem Drucken und Hochladen, Export und Loeschen.
 * Die Gaeste sehen diese Liste nie.
 */
@Composable
internal fun HistoryTab(state: UiState, actions: Actions) {
    val context = LocalContext.current
    val store = remember { PhotoHistory(context) }
    val cfg = state.config
    // Beim Oeffnen und nach Aenderung der Grenzen: aufraeumen und neu einlesen.
    LaunchedEffect(cfg.historyCount, cfg.historyHours) { actions.onRefreshHistory() }
    LaunchedEffect(Unit) { actions.onRefreshQueue() }

    var openId by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    var revokeLinks by remember { mutableStateOf(true) }
    var pinAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var selected by remember { mutableStateOf(setOf<String>()) }
    var zipContent by remember { mutableStateOf("both") }
    // Nur Fotos, die es noch gibt (nach dem Aufraeumen oder Loeschen).
    val chosen = state.history.map { it.id }.filter { it in selected }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OpenJobs(state, actions)
        SectionTitle("Fotos", "Alle Fotos")
        val countText = if (cfg.historyCount == 0) "Alle Fotos" else "Die letzten ${cfg.historyCount} Fotos"
        val hoursText = if (cfg.historyHours == 0) "ohne Zeitlimit" else "höchstens ${cfg.historyHours} Stunden"
        Text(
            "$countText (Druck- und digitale Version) bleiben $hoursText auf dem Tablet, " +
                "damit ein Foto bei einem Druckfehler oder nach dem Zeitlimit noch einmal gedruckt oder hochgeladen werden kann. " +
                (if (cfg.historyCount == 0) "Bei «Alle» gilt keine Anzahlgrenze, nur die Aufbewahrung. " else "Ist die Anzahl erreicht, wird mit jedem neuen Foto das älteste gelöscht. ") +
                "Gäste sehen diese Liste nicht.",
            color = Sonn.Stone, fontSize = 13.sp,
        )
        ChoiceRow("Anzahl Fotos im Verlauf", listOf("3" to 3, "6" to 6, "10" to 10, "20" to 20, "Alle" to 0), cfg.historyCount) { actions.onConfigQuiet(cfg.copy(historyCount = it)) }
        ChoiceRow("Aufbewahrung in Stunden", listOf("6 h" to 6, "12 h" to 12, "24 h" to 24, "48 h" to 48, "72 h" to 72, "unbegrenzt" to 0), cfg.historyHours) { actions.onConfigQuiet(cfg.copy(historyHours = it)) }
        // Speicher (Traktandum 5): messen statt raten.
        val rt = Runtime.getRuntime()
        val heapUsed = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024)
        val heapMax = rt.maxMemory() / (1024 * 1024)
        val low = state.freeBytes in 0 until PhotoHistory.MIN_FREE_BYTES
        Text(
            "Speicher: Verlauf ${formatBytes(state.historyBytes)} (${state.history.size} Fotos), wartende Uploads ${formatBytes(state.queueBytes)}, " +
                "frei auf dem Tablet ${formatBytes(state.freeBytes)}. Arbeitsspeicher der App: $heapUsed von $heapMax MB.",
            color = if (low) Sonn.Error else Sonn.Stone, fontSize = 12.sp,
        )
        if (cfg.historyCount == 0 || cfg.historyHours == 0) {
            Text(
                "Ohne Grenze füllt sich der Speicher. Wird der freie Platz kleiner als ${formatBytes(PhotoHistory.MIN_FREE_BYTES)}, löscht die App von sich aus " +
                    "die ältesten Fotos (die neuesten ${PhotoHistory.KEEP_WHEN_FULL} und wartende Druckaufträge bleiben). Vorher am besten als ZIP sichern.",
                color = Sonn.Stone, fontSize = 12.sp,
            )
        }

        if (state.history.isEmpty()) Text("Noch keine Fotos im Verlauf.", color = Sonn.Stone)
        if (state.history.isNotEmpty()) {
            ChoiceRow("ZIP-Export enthält", listOf("Druck und digital" to "both", "nur Druck" to "print", "nur digital" to "digital"), zipContent) { zipContent = it }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SonnButton("Alle als ZIP exportieren", primary = true, onClick = { actions.onExportZip(state.history.map { it.id }, zipContent) })
                SonnButton("Auswahl als ZIP (${chosen.size})", primary = false, enabled = chosen.isNotEmpty(), onClick = { actions.onExportZip(chosen, zipContent) })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SonnButton("Alle auswählen", primary = false, onClick = { selected = state.history.map { it.id }.toSet() })
                SonnButton("Auswahl aufheben", primary = false, enabled = chosen.isNotEmpty(), onClick = { selected = emptySet() })
            }
            Text("Die ZIP-Datei liegt danach im Ordner «Downloads/Fotobox» (Dateimanager oder per USB).", color = Sonn.Stone, fontSize = 12.sp)
            // «Alle löschen» in einer roten Box, beim ZIP-Export (am besten vorher sichern).
            Column(
                Modifier.fillMaxWidth()
                    .background(Sonn.Error.copy(alpha = 0.08f), androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .border(1.5.dp, Sonn.Error, androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Achtung: löscht alle Fotos im Verlauf vom Tablet. Vorher am besten als ZIP sichern.", color = Sonn.Error, fontSize = 12.sp)
                androidx.compose.material3.Button(
                    onClick = { confirmClear = true },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = Sonn.Error, contentColor = Color.White),
                ) { Text("Alle löschen …", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) }
            }
        }
        for (e in state.history) HistoryRow(
            e, store, showUpload = cfg.uploadEnabled || e.uploadUrl.isNotBlank(),
            checked = e.id in selected, onCheck = { on -> selected = if (on) selected + e.id else selected - e.id },
        ) { openId = e.id }
    }

    val open = state.history.firstOrNull { it.id == openId }
    if (open != null) {
        HistoryDetail(open, store, actions, uploadEnabled = cfg.uploadEnabled, onClose = { openId = null }, askPin = { pinAction = it })
    }

    if (confirmClear) {
        val withLinks = state.history.any { it.uploadUrl.isNotBlank() }
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Alle Fotos im Verlauf löschen?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Druck- und digitale Version aller Fotos werden vom Tablet gelöscht. Das lässt sich nicht rückgängig machen. Wartende Druckaufträge bleiben erhalten.")
                    if (withLinks) {
                        Row(Modifier.fillMaxWidth().clickable { revokeLinks = !revokeLinks }, verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = revokeLinks, onCheckedChange = { revokeLinks = it })
                            Text("Download-Links in Nextcloud gleichzeitig widerrufen")
                        }
                        Text(
                            if (revokeLinks) "Die QR-Codes/Links funktionieren danach nicht mehr. Die Fotodateien bleiben als Backup in Nextcloud."
                            else "Die Links bleiben in Nextcloud gültig (bis zum Ablauf). Die Fotodateien bleiben als Backup in Nextcloud.",
                            color = Sonn.Stone, fontSize = 12.sp,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { confirmClear = false; val r = revokeLinks && withLinks; pinAction = { actions.onClearHistory(r) } }) { Text("Löschen") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Abbrechen") } },
        )
    }
    pinAction?.let { action ->
        PinDialog(title = "PIN eingeben", onDismiss = { pinAction = null },
            onSubmit = { pin -> actions.onCheckPin(pin).also { ok -> if (ok) { pinAction = null; action() } } })
    }
}

@Composable
private fun HistoryRow(e: HistoryEntry, store: PhotoHistory, showUpload: Boolean, checked: Boolean, onCheck: (Boolean) -> Unit, onClick: () -> Unit) {
    val thumb = remember(e.id) { store.thumbnail(e.id) }
    Row(
        Modifier.fillMaxWidth().border(1.dp, Sonn.Line, MaterialShape).background(Sonn.Surface).clickable(onClick = onClick).padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheck)
        Box(Modifier.size(width = 120.dp, height = 80.dp).clip(MaterialShape).background(Sonn.Line)) {
            if (thumb != null) Image(thumb.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1f)) {
            Text(timeText(e.createdAt), fontWeight = FontWeight.Bold)
            val (printColor, printText) = printLabel(e)
            Text(printText, color = printColor, fontSize = 14.sp)
            if (showUpload) {
                val (uploadColor, uploadText) = uploadLabel(e)
                Text(uploadText, color = uploadColor, fontSize = 14.sp)
            }
        }
        Text("›", color = Sonn.Stone, fontSize = 24.sp)
    }
}

@Composable
private fun HistoryDetail(e: HistoryEntry, store: PhotoHistory, actions: Actions, uploadEnabled: Boolean, onClose: () -> Unit, askPin: (() -> Unit) -> Unit) {
    val big = remember(e.id) { store.image(e.id, 1400) }
    var copies by remember(e.id) { mutableIntStateOf(1) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(timeText(e.createdAt)) },
        confirmButton = { TextButton(onClick = onClose) { Text("Schliessen") } },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (big != null) Image(big.asImageBitmap(), contentDescription = "Druck-Version", modifier = Modifier.fillMaxWidth().border(1.dp, Sonn.Line, MaterialShape))
                val (printColor, printText) = printLabel(e)
                Text("Druck: $printText", color = printColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                if (e.printDetail.isNotBlank()) Text(e.printDetail, color = Sonn.Stone, fontSize = 12.sp)
                if (e.printTimings.isNotBlank()) Text("Druckzeiten (Sekunden):\n" + e.printTimings, color = Sonn.Stone, fontSize = 11.sp)
                if (uploadEnabled || e.uploadUrl.isNotBlank()) {
                    val (uploadColor, uploadText) = uploadLabel(e)
                    Text("Download: $uploadText", color = uploadColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                if (e.uploadUrl.isNotBlank()) {
                    val qr = remember(e.uploadUrl) { QrCode.generate(e.uploadUrl, 400) }
                    Box(Modifier.border(1.dp, Sonn.Line, MaterialShape).background(Color.White).padding(8.dp)) {
                        Image(qr.asImageBitmap(), contentDescription = "QR-Code", modifier = Modifier.size(180.dp))
                    }
                    Text(e.uploadUrl, color = Sonn.Stone, fontSize = 11.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SonnButton("−", primary = false, onClick = { copies = (copies - 1).coerceIn(1, MAX_COPIES) })
                    Text("$copies ${if (copies == 1) "Abzug" else "Abzüge"}", fontWeight = FontWeight.Bold)
                    SonnButton("+", primary = false, onClick = { copies = (copies + 1).coerceIn(1, MAX_COPIES) })
                }
                SonnButton("Erneut drucken", primary = true, onClick = { actions.onReprint(e.id, copies); onClose() })
                Text("Bei einem Fehler wird bis zu zweimal mit je 1 Abzug neu versucht.", color = Sonn.Stone, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Auch bei ausgeschaltetem Upload von Hand moeglich (Entwicklermodus, Wunsch 11.12.); Gaeste sehen davon nichts.
                    SonnButton(if (uploadEnabled) "Erneut hochladen" else "Hochladen (Upload ist aus)", primary = false, onClick = { actions.onReupload(e.id); onClose() })
                    SonnButton("Exportieren", primary = false, onClick = { actions.onExportEntry(e.id); onClose() })
                }
                SonnButton("Löschen …", primary = false, onClick = { askPin { actions.onDeleteEntry(e.id); onClose() } })
            }
        },
    )
}

private fun printLabel(e: HistoryEntry): Pair<Color, String> = when (e.printStatus) {
    "done" -> Sonn.Ok to "gedruckt"
    "printing" -> Sonn.Stone to "Druck läuft …"
    "pending" -> Sonn.Stone to "Druckauftrag wartet"
    "failed" -> Sonn.Error to "NICHT gedruckt (Fehler)"
    else -> Sonn.Stone to "nicht gedruckt"
}

private fun uploadLabel(e: HistoryEntry): Pair<Color, String> = when (e.uploadStatus) {
    "done" -> Sonn.Ok to "hochgeladen"
    "failed" -> Sonn.Error to "Upload fehlgeschlagen"
    "off" -> Sonn.Stone to "ohne Upload (ausgeschaltet)"
    else -> Sonn.Stone to "Upload offen"
}

private fun timeText(millis: Long): String = SimpleDateFormat("dd.MM.yyyy, HH:mm:ss", Locale.GERMAN).format(Date(millis))

/**
 * Oben im Reiter «Aufträge»: was noch Aufmerksamkeit braucht, nach Dringlichkeit gruppiert (Wunsch 11.12.):
 * 1. Druck fehlgeschlagen, 2. Druck wartet, 3. Upload offen. Darunter folgen alle Fotos mit ZIP-Export.
 */
@Composable
private fun OpenJobs(state: UiState, actions: Actions) {
    val failedPrints = state.history.filter { it.printStatus == "failed" }
    val waitingPrints = state.history.filter { it.printStatus == "pending" || it.printStatus == "printing" }
    val failedUploads = state.history.filter { it.uploadStatus == "failed" }
    val uploadsOn = state.config.uploadEnabled
    val time = SimpleDateFormat("dd.MM. HH:mm", Locale.GERMAN)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Aufträge", "Was noch offen ist")
        val nothing = failedPrints.isEmpty() && waitingPrints.isEmpty() && failedUploads.isEmpty() && (state.queueCount == 0 || !uploadsOn)
        if (nothing) Text("✓ Nichts offen.", color = Sonn.Ok, fontWeight = FontWeight.Bold)
        if (failedPrints.isNotEmpty()) {
            Text("Druck fehlgeschlagen (${failedPrints.size})", color = Sonn.Error, fontWeight = FontWeight.Bold)
            for (e in failedPrints) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${time.format(Date(e.createdAt))}  ${e.printDetail.take(70)}", color = Sonn.Stone, fontSize = 12.sp, modifier = Modifier.weight(1f))
                SonnButton("Erneut drucken", primary = false, onClick = { actions.onReprint(e.id, e.copies) })
            }
        }
        if (waitingPrints.isNotEmpty()) {
            Text("Druck wartet (${waitingPrints.size})", color = Sonn.Navy, fontWeight = FontWeight.Bold)
            Text(if (state.printerPaused) "Der Drucker ist pausiert. Gib ihn im Reiter «Drucker» frei." else "Die Aufträge werden der Reihe nach gedruckt.", color = Sonn.Stone, fontSize = 12.sp)
        }
        if (uploadsOn && (state.queueCount > 0 || failedUploads.isNotEmpty())) {
            Text("Upload offen (${state.queueCount + failedUploads.size})", color = Sonn.Navy, fontWeight = FontWeight.Bold)
            if (state.queueCount > 0) {
                Text("${state.queueCount} Foto(s) warten in der Upload-Warteschlange.", color = Sonn.Stone, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SonnButton("Jetzt senden", primary = false, onClick = actions.onRetryQueue)
                    SonnButton("Als ZIP sichern", primary = false, onClick = actions.onExportQueue)
                }
            }
            for (e in failedUploads) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("${time.format(Date(e.createdAt))}  Upload fehlgeschlagen", color = Sonn.Stone, fontSize = 12.sp, modifier = Modifier.weight(1f))
                SonnButton("Erneut hochladen", primary = false, onClick = { actions.onReupload(e.id) })
            }
        }
    }
}
