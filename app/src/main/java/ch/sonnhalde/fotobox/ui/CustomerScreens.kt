package ch.sonnhalde.fotobox.ui

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ch.sonnhalde.fotobox.AppVersion
import ch.sonnhalde.fotobox.MAX_COPIES
import ch.sonnhalde.fotobox.PrintState
import ch.sonnhalde.fotobox.R
import ch.sonnhalde.fotobox.UiState
import ch.sonnhalde.fotobox.UploadState
import ch.sonnhalde.fotobox.print.PhotoPrinter
import ch.sonnhalde.fotobox.sound.Sounds
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay

/**
 * Das Zeitlimit des Ergebnis-Bildschirms ist einstellbar (Setup). Solange gedruckt wird, laeuft es nicht ab; haengt ein Druckschritt,
 * gilt spaetestens nach dieser Zeit trotzdem das Limit (jeder neue Schritt startet sie neu).
 */
private const val PRINT_PAUSE_CAP_MS = 300_000L

/** Startbild beim Oeffnen der App: Sonnhalde-Logo, «FOTOBOX» und Versionsanzeige. */
@Composable
fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) { delay(1800); onDone() }
    Box(Modifier.fillMaxSize().background(Sonn.Navy), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
            // Echtes Sonnhalde-Logo (weiss, fuer dunklen Grund) statt der frueher gezeichneten Sonne mit Text.
            Image(
                painter = painterResource(R.drawable.sonnhalde_logo_zusatz_neg),
                contentDescription = "Sonnhalde, Pflege- und Betreuungszentrum",
                modifier = Modifier.fillMaxWidth(0.55f),
            )
            Text("FOTOBOX", color = Sonn.Sun, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
        }
        Text(
            AppVersion.label, color = Sonn.BannerMuted, fontSize = 14.sp,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(24.dp),
        )
    }
}

/** Kundenansicht nach dem Foto (wie UpReach): digitale Version mit QR-Code und Druck-Version mit Drucken. */
@Composable
fun ResultScreen(state: UiState, actions: Actions, onAdmin: () -> Unit) {
    val context = LocalContext.current
    // Zurueck zum Start, wenn niemand mehr tippt; jede Zustandsaenderung startet die Frist neu, waehrend des Druckens ist sie pausiert.
    val timeoutMs = state.config.resultTimeoutSeconds * 1000L
    val printing = state.print is PrintState.Printing
    // Vorwarnung (V2 der UX-Analyse): in den letzten 15 s erscheint ein Hinweis; ein Tipp darauf verlaengert die Zeit.
    var warn by remember { mutableStateOf(false) }
    var extended by remember { mutableStateOf(0) }
    LaunchedEffect(state.photo, state.print, state.upload, timeoutMs, extended) {
        warn = false
        val total = if (printing) maxOf(timeoutMs, PRINT_PAUSE_CAP_MS) else timeoutMs
        val warnMs = if (total > 30_000L) 15_000L else 0L
        delay(total - warnMs)
        if (warnMs > 0) { warn = true; delay(warnMs) }
        actions.onHome()
    }
    // Gelber Hinweis wegklicken (Traktandum 46): bis zum naechsten Foto weg.
    var noteClosed by remember(state.photo) { mutableStateOf(false) }
    // Tonrueckmeldung nur bei Druckfehler; der «Fertig»-Ton beim Wechsel zum Ergebnis entfaellt (Rueckmeldung 11.12.).
    LaunchedEffect(state.print) { if (state.config.soundsEnabled && state.print is PrintState.Failed) Sounds.play(context, Sounds.Kind.Error) }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val uploadOn = state.config.uploadEnabled

    // Bild eines Blocks: im Querformat (fit) bekommt es nur den Platz, der neben QR-Code bzw. Druckknopf bleibt,
    // und wird massstabsgetreu verkleinert, damit nichts gescrollt werden muss; sonst volle Breite.
    fun ColumnScope.imageModifier(fit: Boolean) =
        (if (fit) Modifier.weight(1f, fill = false) else Modifier.fillMaxWidth()).border(1.dp, Sonn.Line, MaterialShape)

    @Composable
    fun digitalBlock(modifier: Modifier, fit: Boolean = false) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("DIGITALE VERSION", color = Sonn.Stone, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            state.digital?.let {
                Image(it.asImageBitmap(), contentDescription = "Digitale Version", modifier = imageModifier(fit))
            }
            when (val u = state.upload) {
                // Ladeanzeige in der Groesse des QR-Codes (V3), damit nichts springt, wenn er erscheint.
                UploadState.Idle, UploadState.Uploading -> {
                    Box(Modifier.size(170.dp).border(1.dp, Sonn.Line, MaterialShape).background(Color.White), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator(color = Sonn.Sun, strokeWidth = 5.dp, modifier = Modifier.size(56.dp))
                    }
                    Text("QR-Code wird erstellt …", color = Sonn.Stone, fontSize = 16.sp)
                }
                is UploadState.Failed -> {
                    // Fuer Gaeste ohne technische Meldung (UX-Analyse 11.12.); der Grund steht im Log, das Foto im Verlauf («Fotos»).
                    Notice("Der Download-Link konnte gerade nicht erstellt werden. Bitte «Nochmals versuchen» tippen oder das Personal fragen. Der Ausdruck ist davon nicht betroffen.")
                    SonnButton("Nochmals versuchen", primary = false, onClick = actions.onRetryUpload)
                }
                is UploadState.Done -> state.qrBitmap?.let { bmp ->
                    Box(Modifier.border(1.dp, Sonn.Line, MaterialShape).background(Color.White).padding(10.dp)) {
                        Image(bmp.asImageBitmap(), contentDescription = "QR-Code", modifier = Modifier.size(150.dp))
                    }
                    Text("ZUM HERUNTERLADEN SCANNEN", color = Sonn.Navy, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        }
    }

    @Composable
    fun printBlock(modifier: Modifier, fit: Boolean = false) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("DRUCK-VERSION", color = Sonn.Stone, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            state.photo?.let {
                Image(it.asImageBitmap(), contentDescription = "Druck-Version", modifier = imageModifier(fit))
            }
            // Pro Foto sind insgesamt hoechstens MAX_COPIES Abzuege moeglich; waehrend des Druckens und danach ist der Knopf grau.
            val remaining = MAX_COPIES - state.printedCopies
            val busy = state.print is PrintState.Printing
            if (remaining > 0) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StepButton("−", enabled = !busy && state.copies > 1, onClick = { actions.onCopies(state.copies - 1) })
                    Text("${state.copies} ${if (state.copies == 1) "Abzug" else "Abzüge"}", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    StepButton("+", enabled = !busy && state.copies < remaining, onClick = { actions.onCopies(state.copies + 1) })
                }
            }
            // Feste Hoehe fuer Hinweis- und Statuszeilen: Erscheint nach dem Druecken «Druckauftrag wartet …», verschiebt sich nichts mehr (Rueckmeldung 11.12.).
            Column(Modifier.fillMaxWidth().height(96.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (remaining > 0 && state.print !is PrintState.Done) {
                    Text("Anzahl wählen, dann unten rechts «Drucken» ✓ tippen.", color = Sonn.Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
                if (remaining <= 0) {
                    Text("Es sind höchstens $MAX_COPIES Abzüge pro Foto möglich.", color = Sonn.Stone, fontSize = 14.sp)
                } else if (state.printedCopies > 0) {
                    Text("Noch $remaining ${if (remaining == 1) "Abzug" else "Abzüge"} möglich.", color = Sonn.Stone, fontSize = 14.sp)
                }
                when (val pr = state.print) {
                    is PrintState.Printing -> Text(pr.stage, color = Sonn.Navy, fontSize = 18.sp, textAlign = TextAlign.Center)
                    is PrintState.Done -> Text(if (remaining > 0) "Dein Foto wird gedruckt. Noch eine Kopie? Tippe «+» und dann «Drucken». Sonst tippe «Fertig» ✓." else "Dein Foto wird gedruckt. Mit «Fertig» ✓ geht es zurück zum Start.", color = Sonn.Ok, fontSize = 16.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    else -> Unit
                }
            }
            (state.print as? PrintState.Failed)?.let {
                // Technische Meldung nur fuer das Personal (Verlauf, Reiter «Fotos»); Gaeste sehen einen verstaendlichen Satz.
                Notice("Das Foto konnte nicht gedruckt werden. Bitte den Haken ✓ nochmals tippen oder das Personal fragen.")
                SonnButton("Über Android-Druckdialog drucken", primary = false,
                    onClick = { state.photo?.let { PhotoPrinter.print(context, it) } })
            }
        }
    }

    // Statusleiste hell wie im Setup, passend zum cremefarbenen Kopf.
    LightStatusBar()
    Column(Modifier.fillMaxSize().background(Sonn.Cream)) {
        SonnhaldeBanner(title = "Ihr Foto", onLongPress = onAdmin)
        state.backgroundNote?.let { note -> if (!noteClosed) Notice(note, onDismiss = { noteClosed = true }) }
        if (warn) {
            Box(
                Modifier.fillMaxWidth().background(Sonn.Sun).clickable { extended++ }.padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Der Bildschirm schliesst gleich. Jetzt den QR-Code scannen oder hier tippen für mehr Zeit.",
                    color = Sonn.Anthrazit, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (landscape) {
                // Querformat (Tablet): alles auf einem Bildschirm, ohne Scrollen. Der Haken unten rechts ueberdeckt nur den freien Rand.
                Row(
                    // Unten bleibt Platz fuer Haken und Haus, damit Hinweise nicht darunter verschwinden (Befund aus dem Video vom 10.12.).
                    Modifier.fillMaxSize().navigationBarsPadding().padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 120.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    // Upload aus (Traktandum 36): kein QR-Code, nur die Druck-Version, in der Mitte.
                    if (uploadOn) digitalBlock(Modifier.weight(1f).fillMaxHeight(), fit = true)
                    else Box(Modifier.weight(0.25f))
                    printBlock(Modifier.weight(1f).fillMaxHeight(), fit = true)
                    if (!uploadOn) Box(Modifier.weight(0.25f))
                }
            } else {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    if (uploadOn) digitalBlock(Modifier.fillMaxWidth())
                    printBlock(Modifier.fillMaxWidth())
                }
            }
            // Haken unten rechts (Traktandum 44): druckt die gewaehlte Anzahl. Nach dem Druck bedeutet er «fertig» (zurueck zum Start);
            // aendert man danach die Anzahl, druckt er wieder. Waehrend des Druckens ist er gesperrt (kein Doppeldruck).
            val remainingCopies = MAX_COPIES - state.printedCopies
            val druckLaeuft = state.print is PrintState.Printing
            val hakenDruckt = remainingCopies > 0 && state.print !is PrintState.Done
            // Beschriftet, weil der Haken zwei Bedeutungen hat: «Drucken» vor dem Druck, danach «Fertig» (UX-Analyse 11.12.).
            Row(
                Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(28.dp).height(84.dp).widthIn(min = 240.dp)
                    .clip(RoundedCornerShape(42.dp)).background(if (druckLaeuft) Sonn.Line else Sonn.Sun)
                    .clickable(enabled = !druckLaeuft, onClick = if (hakenDruckt) actions.onPrint else actions.onHome)
                    .padding(horizontal = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            ) {
                Text("✓", color = if (druckLaeuft) Sonn.Stone else Sonn.Anthrazit, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (druckLaeuft) "Bitte warten" else if (hakenDruckt) "Drucken" else "Fertig",
                    color = if (druckLaeuft) Sonn.Stone else Sonn.Anthrazit, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                )
            }
            // Haus unten links als Pille, gleich gross wie der Haken: zurueck zum Start ohne Druck.
            Row(
                Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(28.dp).height(84.dp).widthIn(min = 240.dp)
                    .clip(RoundedCornerShape(42.dp)).border(2.dp, Sonn.Navy, RoundedCornerShape(42.dp)).background(Sonn.Cream)
                    .clickable(onClick = actions.onHome).padding(horizontal = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            ) {
                HouseIcon(Sonn.Navy, Modifier.size(40.dp))
                Text("Zum Start", color = Sonn.Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Haus-Symbol als Linienzeichnung (Dach mit Ueberstand, Wand, Tuer), ohne Schriftzeichen, damit es auf jedem Geraet gleich aussieht. */
@Composable
private fun HouseIcon(color: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width; val h = size.height
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = w * 0.09f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round,
        )
        val house = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.04f, h * 0.50f); lineTo(w * 0.5f, h * 0.08f); lineTo(w * 0.96f, h * 0.50f) // Dach
            moveTo(w * 0.18f, h * 0.42f); lineTo(w * 0.18f, h * 0.92f); lineTo(w * 0.82f, h * 0.92f); lineTo(w * 0.82f, h * 0.42f) // Wand
            moveTo(w * 0.42f, h * 0.92f); lineTo(w * 0.42f, h * 0.64f); lineTo(w * 0.58f, h * 0.64f); lineTo(w * 0.58f, h * 0.92f) // Tuer
        }
        drawPath(house, color, style = stroke)
    }
}

/** Grosser runder Knopf fuer «−» und «+» (Abzuege): 64 dp statt der kleinen Standardknoepfe, gut treffbar fuer alle Gaeste. */
@Composable
private fun StepButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(64.dp).clip(CircleShape).border(2.dp, if (enabled) Sonn.Navy else Sonn.Line, CircleShape)
            .background(if (enabled) Sonn.Surface else Sonn.CreamSink).clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = if (enabled) Sonn.Navy else Sonn.Stone, fontSize = 34.sp, fontWeight = FontWeight.Bold) }
}
