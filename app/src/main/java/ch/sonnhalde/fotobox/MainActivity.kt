package ch.sonnhalde.fotobox

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import ch.sonnhalde.fotobox.kiosk.Kiosk
import ch.sonnhalde.fotobox.ui.Actions
import ch.sonnhalde.fotobox.ui.MainScreen
import ch.sonnhalde.fotobox.ui.SonnhaldeTheme

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleShare(intent)
        setContent {
            SonnhaldeTheme {
                val state by vm.state.collectAsState()
                MainScreen(
                    state = state,
                    actions = Actions(
                        onConfigChange = vm::updateConfig,
                        onConfigQuiet = vm::updateConfigQuiet,
                        onCheckConnection = vm::checkConnection,
                        onQrInput = vm::setQrInput,
                        onGenerate = vm::generateQr,
                        onDownload = vm::downloadQr,
                        onSplashDone = vm::finishSplash,
                        onStartCapture = vm::startCapture,
                        onPickBackground = vm::setStartBackground,
                        onClearBackground = vm::clearStartBackground,
                        onPickLogo = vm::setBannerLogo,
                        onClearLogo = vm::clearBannerLogo,
                        onAddBackground = vm::addBackground,
                        onDeleteBackground = vm::deleteBackground,
                        onSelectBackground = vm::selectBackground,
                        onPhotoCaptured = vm::onPhotoCaptured,
                        onCameraError = vm::showError,
                        onRetryUpload = vm::uploadPhoto,
                        onHome = vm::backToHome,
                        onDismissMessage = vm::dismissMessage,
                        onDismissResult = vm::dismissResult,
                        onPrint = vm::printPhoto,
                        onCopies = vm::setCopies,
                        onTestPrinter = vm::testPrinter,
                        onStartRetail = ::startRetail,
                        onExitRetail = ::exitRetail,
                        onCheckPin = vm::checkPin,
                        onExitApp = { finishAffinity() },
                        onOpenWifi = { startActivity(Intent(android.provider.Settings.ACTION_WIFI_SETTINGS)) },
                        onTestPrint = vm::testPrint,
                        onTestPrintSpeed = vm::testPrintSpeed,
                        onPrintEndurance = vm::testPrintEndurance,
                        onCancelPrintEndurance = vm::cancelPrintEndurance,
                        onPausePrinter = vm::pausePrinter,
                        onResumePrinter = vm::resumePrinter,
                        onDismissResume = vm::dismissResume,
                        onTestUpload = vm::testUpload,
                        onRetryQueue = vm::retryQueue,
                        onClearQueue = vm::clearQueue,
                        onExportQueue = vm::exportQueue,
                        onRefreshQueue = vm::refreshQueue,
                        onSetPin = vm::setPin,
                        onRefreshHistory = vm::refreshHistory,
                        onReprint = vm::printEntry,
                        onReupload = vm::reuploadEntry,
                        onExportEntry = vm::exportEntry,
                        onExportZip = vm::exportHistoryZip,
                        onDeleteEntry = vm::deleteEntry,
                        onClearHistory = vm::clearHistory,
                    ),
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        Kiosk.apply(this)
    }

    /** Im Kiosk-Modus ist die Zurueck-Taste gesperrt. */
    @Deprecated("Zurueck-Taste im Kiosk sperren")
    override fun onBackPressed() {
        if (!Kiosk.isEnabled(this)) super.onBackPressed()
    }

    private fun startRetail() {
        Kiosk.setEnabled(this, true)
        Kiosk.apply(this)
        vm.startRetail()
        // Ohne Device Owner ignoriert Android startLockTask(), wenn «Bildschirm fixieren» ausgeschaltet ist.
        window.decorView.postDelayed({
            if (Kiosk.isEnabled(this) && !Kiosk.isLocked(this)) {
                vm.showError("Kiosk-Sperre nicht aktiv: in den Android-Einstellungen «Bildschirm fixieren» einschalten (oder App als Device Owner einrichten).")
            }
        }, 2000)
    }

    /** PIN pruefen; bei Erfolg Kiosk loesen und zur Uebersicht (Setup-Modus). */
    private fun exitRetail(pin: String): Boolean {
        if (!vm.checkPin(pin)) return false
        Kiosk.exit(this)
        vm.exitRetail()
        return true
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShare(intent)
    }

    private fun handleShare(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let(vm::receiveSharedText)
        }
    }
}
