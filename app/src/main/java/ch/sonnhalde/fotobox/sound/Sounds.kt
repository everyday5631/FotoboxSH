package ch.sonnhalde.fotobox.sound

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.util.Log

/**
 * Toene fuer Gaeste (Traktandum 8): Tick im Countdown, Ausloesen, fertiges Foto, Fehler.
 *
 * Gespielt wird zuerst eine Tondatei aus `res/raw/` (Namen `snd_tick`, `snd_shutter`, `snd_done`, `snd_error`), falls vorhanden;
 * sonst als Rueckfall ein von Android erzeugter Ton (ToneGenerator). Tondateien mit freier Lizenz (z. B. CC0) einfach unter
 * diesen Namen ablegen, im Code ist nichts zu aendern; Quelle und Lizenz in `docs/` vermerken.
 */
object Sounds {
    private const val TAG = "Sounds"

    enum class Kind(val rawName: String, val tone: Int, val millis: Int) {
        Tick("snd_tick", ToneGenerator.TONE_PROP_BEEP, 80),
        Shutter("snd_shutter", ToneGenerator.TONE_PROP_ACK, 200),
        Done("snd_done", ToneGenerator.TONE_PROP_PROMPT, 250),
        Error("snd_error", ToneGenerator.TONE_PROP_NACK, 300),
    }

    fun play(context: Context, kind: Kind) {
        val app = context.applicationContext
        runCatching {
            val res = app.resources.getIdentifier(kind.rawName, "raw", app.packageName)
            if (res != 0) {
                MediaPlayer.create(app, res)?.apply {
                    setOnCompletionListener { it.release() }
                    start()
                } ?: fallback(kind)
            } else fallback(kind)
        }.onFailure { Log.w(TAG, "Ton ${kind.name} nicht abspielbar", it) }
    }

    private fun fallback(kind: Kind) {
        val gen = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        gen.startTone(kind.tone, kind.millis)
        // Freigeben, sobald der Ton verklungen ist.
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ gen.release() }, kind.millis + 200L)
    }
}
