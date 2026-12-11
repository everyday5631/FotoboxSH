package ch.sonnhalde.fotobox.camera

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import ch.sonnhalde.fotobox.R
import ch.sonnhalde.fotobox.photo.BackgroundLibrary
import ch.sonnhalde.fotobox.sound.Sounds
import ch.sonnhalde.fotobox.photo.PhotoComposer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import ch.sonnhalde.fotobox.ui.Notice
import ch.sonnhalde.fotobox.ui.Sonn
import ch.sonnhalde.fotobox.ui.SonnhaldeBanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal suspend fun cameraProvider(context: android.content.Context): ProcessCameraProvider =
    suspendCancellableCoroutine { cont ->
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener(
            { runCatching { future.get() }.fold(cont::resume, cont::resumeWithException) },
            ContextCompat.getMainExecutor(context),
        )
    }

/**
 * Startbildschirm der Fotobox: Live-Kamerabild im Hintergrund, ein Tipp irgendwo startet
 * Countdown und Foto. Langer Druck auf den Banner oeffnet die Verwaltung.
 */
@Composable
fun CameraScreen(
    useFront: Boolean,
    timerSeconds: Int,
    exposureIndex: Int,
    zoomRatio: Float,
    message: String?,
    onDismissMessage: () -> Unit,
    soundsEnabled: Boolean,
    showBuiltInBackgrounds: Boolean,
    /** Text, solange nach dem Ausloesen das Foto verarbeitet wird (null = nichts in Arbeit). */
    processingText: String?,
    showBackgroundPicker: Boolean,
    selectedBackground: String,
    backgroundsVersion: Int,
    onSelectBackground: (String) -> Unit,
    onCaptured: (File) -> Unit,
    onFailure: (String) -> Unit,
    onAdmin: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }
    LaunchedEffect(Unit) { if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA) }

    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val imageCapture = remember { ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build() }
    var countdown by remember { mutableStateOf<Int?>(null) }
    // Der Ausloeser ist gedrueckt (Aufnahme laeuft); ab hier zeigt der Bildschirm «Foto gemacht, bitte warten».
    var shot by remember { mutableStateOf(false) }
    // Niemand tippt mehr: zurueck zum Startbildschirm.
    LaunchedEffect(Unit) { delay(60_000); if (countdown == null) onBack() }

    LaunchedEffect(hasPermission, useFront) {
        if (!hasPermission) return@LaunchedEffect
        try {
            val p = cameraProvider(context)
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            p.unbindAll()
            val selector = if (useFront) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
            val camera = try {
                p.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
            } catch (e: IllegalArgumentException) {
                // Gewuenschte Kamera fehlt (z. B. Tablet ohne Frontkamera): andere Kamera versuchen.
                val other = if (useFront) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                p.bindToLifecycle(lifecycleOwner, other, preview, imageCapture)
            }
            // Einstellungen aus dem Setup (Reiter «Kamera») anwenden.
            runCatching {
                if (camera.cameraInfo.exposureState.isExposureCompensationSupported) camera.cameraControl.setExposureCompensationIndex(exposureIndex)
                camera.cameraControl.setZoomRatio(zoomRatio)
            }
        } catch (e: Exception) {
            onFailure("Kamera konnte nicht gestartet werden: ${e.message}")
        }
    }
    // Kamera freigeben, sobald der Startbildschirm verlassen wird.
    // Nur beim Verlassen des Bildschirms (Key = Unit). Wichtig: NICHT an einen State koppeln, sonst loest die
    // Freigabe direkt nach dem Start der Kamera aus und der Ausloeser meldet «Not bound to a valid Camera».
    DisposableEffect(Unit) {
        onDispose { runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() } }
    }

    fun shoot() {
        if (countdown != null || shot || processingText != null || !hasPermission) return
        scope.launch {
            for (i in timerSeconds downTo 1) {
                countdown = i
                if (soundsEnabled) Sounds.play(context, Sounds.Kind.Tick)
                delay(1000)
            }
            countdown = null
            if (soundsEnabled) Sounds.play(context, Sounds.Kind.Shutter)
            shot = true
            val file = File.createTempFile("foto", ".jpg", context.cacheDir)
            imageCapture.takePicture(
                ImageCapture.OutputFileOptions.Builder(file).build(),
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(output: ImageCapture.OutputFileResults) = onCaptured(file)
                    override fun onError(exc: ImageCaptureException) { shot = false; onFailure("Foto fehlgeschlagen: ${exc.message}") }
                },
            )
        }
    }

    val library = remember { BackgroundLibrary(context) }
    val items = remember(backgroundsVersion, showBuiltInBackgrounds) { library.all(showBuiltInBackgrounds) }
    val selected = selectedBackground.takeIf { id -> items.any { it.id == id } }.orEmpty()
    // Halbtransparente Andeutung des gewaehlten Hintergrunds ueber dem Live-Bild (kein echtes Freistellen im Live-Bild).
    val overlay by produceState<android.graphics.Bitmap?>(null, selected, backgroundsVersion) {
        value = if (selected.isEmpty()) null else withContext(Dispatchers.IO) { library.load(selected, 1280) }
    }

    Box(
        Modifier.fillMaxSize().background(Sonn.NavyDeep)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { shoot() },
    ) {
        if (hasPermission) {
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        } else {
            Text(
                "Bitte Kamera-Zugriff erlauben.",
                color = Sonn.Cream, fontSize = 20.sp, textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
            )
        }

        // Vorschau: gewaehlter Hintergrund halbtransparent ueber dem Live-Bild. Beruehrungen gehen durch (Tippen loest weiter aus).
        overlay?.let {
            Image(it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, alpha = 0.5f, modifier = Modifier.fillMaxSize())
        }

        // Oben links: Logo (langer Druck = Verwaltung) und Zurueck-Knopf
        Column(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(start = 24.dp, top = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                Modifier.width(120.dp).background(Color(0xCCFFFFFF)).padding(8.dp)
                    .pointerInput(Unit) { detectTapGestures(onLongPress = { onAdmin() }) },
            ) {
                Image(painterResource(R.drawable.sonnhalde_logo_vertical), contentDescription = "Sonnhalde", modifier = Modifier.fillMaxWidth())
            }
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Color.Black).clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) { Text("‹", color = Color.White, fontSize = 34.sp) }
        }

        message?.let { Box(Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 96.dp).width(420.dp)) { Notice(it, onDismiss = onDismissMessage) } }

        // Hinweis vor dem Ausloesen: bisher stand nirgends, wie man ein Foto macht (UX-Analyse 11.12.).
        if (countdown == null && !shot && processingText == null) {
            Text(
                "Zum Fotografieren tippen: auf den runden Auslöser oder irgendwo auf den Bildschirm",
                color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 24.dp).widthIn(max = 560.dp)
                    .clip(RoundedCornerShape(12.dp)).background(Color(0x99000000)).padding(horizontal = 20.dp, vertical = 10.dp),
            )
        }

        // Rechts: runder Ausloeser
        Box(
            Modifier.align(Alignment.CenterEnd).padding(end = 32.dp).size(88.dp)
                .clip(CircleShape).background(Color.White).border(5.dp, Color(0x55000000), CircleShape)
                .clickable { shoot() },
        )

        // Unten Mitte: Hintergrund waehlen (wie bei Teams); das Ergebnis erscheint im fertigen Foto.
        if (showBackgroundPicker && countdown == null) {
            if (items.isNotEmpty()) {
                Column(
                    Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(12.dp)).background(Color(0xB3000000)).padding(10.dp)
                        // Taps neben den Kacheln sollen kein Foto ausloesen.
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Hintergrund wählen", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Vorschau nur angedeutet; im Foto stehen Sie vor dem Bild.", color = Color(0xCCFFFFFF), fontSize = 14.sp)
                    Row(
                        Modifier.padding(top = 8.dp).widthIn(max = 640.dp).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BackgroundChoice(selected = selected.isEmpty(), onClick = { onSelectBackground("") }) {
                            Text("Original", color = Sonn.Navy, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                        for (item in items) {
                            BackgroundChoice(selected = item.id == selected, onClick = { onSelectBackground(item.id) }) {
                                val thumb by produceState<android.graphics.Bitmap?>(null, item.id, backgroundsVersion) {
                                    value = withContext(Dispatchers.IO) { library.thumbnail(item.id) }
                                }
                                thumb?.let {
                                    Image(it.asImageBitmap(), contentDescription = item.label, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }
            }
        }

        countdown?.let { c ->
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = c.toString(), color = Sonn.Sun, fontSize = 160.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Bitte lächeln und kurz stillhalten", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0x99000000)).padding(horizontal = 20.dp, vertical = 10.dp),
                )
            }
        }

        // Nach dem Ausloesen: klare Rueckmeldung, solange das Foto verarbeitet wird (Freistellung und Banner dauern einige Sekunden).
        if (shot || processingText != null) {
            Box(
                Modifier.fillMaxSize().background(Color(0xE61E2D3D))
                    // Taps waehrend der Verarbeitung ignorieren.
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    CircularProgressIndicator(color = Sonn.Sun, strokeWidth = 6.dp, modifier = Modifier.size(88.dp))
                    Text("Foto aufgenommen!", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 28.dp))
                    Text(
                        processingText ?: "Einen Moment bitte …", color = Sonn.Sun, fontSize = 24.sp,
                        textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp),
                    )
                    Text(
                        "Sie können sich jetzt wieder bewegen.", color = Color(0xCCFFFFFF), fontSize = 20.sp,
                        textAlign = TextAlign.Center, modifier = Modifier.padding(top = 20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BackgroundChoice(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.size(width = 112.dp, height = 76.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White)
            .border(if (selected) 4.dp else 1.dp, if (selected) Sonn.Sun else Color(0x66FFFFFF), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}
