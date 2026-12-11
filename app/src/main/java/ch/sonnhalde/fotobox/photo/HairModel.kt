package ch.sonnhalde.fotobox.photo

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.exp

/**
 * Haar-Erkennung (Google MediaPipe «hair_segmenter», 512 x 512, ca. 0,8 MB, Datei in `assets/models/`), direkt mit TensorFlow Lite.
 *
 * Das Modell hat dieselbe Form wie im Python-Test geprueft: Eingang [1, 512, 512, 4] (RGB 0..1 und ein vierter Kanal fuer die
 * Maske des Vorbildes bei Videos, hier immer 0), Ausgang [1, 512, 512, 2] mit Logits (0 = Hintergrund, 1 = Haar).
 * Es ergaenzt die Personen-Erkennung dort, wo diese Haare abschneidet.
 */
internal class HairModel private constructor(private val interpreter: Interpreter, val kind: Kind) {

    /** Welches Modell: [HAIR] = hair_segmenter (512 px, 2 Klassen), [MULTICLASS] = selfie_multiclass_256x256 (256 px, 6 Klassen, Klasse 1 = Haar). */
    enum class Kind(val asset: String, val size: Int, val inChannels: Int, val classes: Int) {
        HAIR("models/hair_segmenter.tflite", 512, 4, 2),
        MULTICLASS("models/selfie_multiclass_256x256.tflite", 256, 3, 6),
        /** MODNet (Portrait-Matting, LiteRT-Umsetzung): Eingang [1,3,512,512] NCHW, RGB (x/255-0.5)/0.5; Ausgang [1,1,512,512] Alpha 0..1 (kein Haar-, sondern Personen-Alpha mit feinen Haaren). */
        MODNET("models/modnet.tflite", 512, 3, 1),
    }

    /** Kantenlaenge der Ausgabe von [predict]. */
    val size: Int get() = kind.size


    /** Wahrscheinlichkeit «Haar» 0..1 je Pixel (size x size, Zeile fuer Zeile); das Bild wird auf size x size gestaucht. */
    fun predict(bmp: Bitmap): FloatArray {
        val n = kind.size
        val scaled = if (bmp.width == n && bmp.height == n) bmp else Bitmap.createScaledBitmap(bmp, n, n, true)
        val px = IntArray(n * n)
        scaled.getPixels(px, 0, n, 0, 0, n, n)

        val input = ByteBuffer.allocateDirect(n * n * kind.inChannels * 4).order(ByteOrder.nativeOrder())
        val fin = input.asFloatBuffer()
        if (kind == Kind.MODNET) {
            // NCHW: erst alle R-, dann alle G-, dann alle B-Werte, normiert auf -1..1.
            for (shift in intArrayOf(16, 8, 0)) for (c in px) fin.put((((c shr shift) and 0xFF) / 255f - 0.5f) / 0.5f)
        } else {
            for (c in px) {
                fin.put(((c shr 16) and 0xFF) / 255f)
                fin.put(((c shr 8) and 0xFF) / 255f)
                fin.put((c and 0xFF) / 255f)
                if (kind.inChannels == 4) fin.put(0f)
            }
        }
        input.rewind()

        val k = kind.classes
        val output = ByteBuffer.allocateDirect(n * n * k * 4).order(ByteOrder.nativeOrder())
        interpreter.run(input, output)
        output.rewind()
        val fout = output.asFloatBuffer()
        if (kind == Kind.MODNET) return FloatArray(n * n) { fout.get(it).coerceIn(0f, 1f) }
        return FloatArray(n * n) { i ->
            // Softmax ueber alle Klassen (Logits); Haar = Klasse 1. Bei zwei Klassen gleich Sigmoid der Differenz.
            var max = Float.NEGATIVE_INFINITY
            for (c in 0 until k) max = maxOf(max, fout.get(k * i + c))
            var sum = 0f
            for (c in 0 until k) sum += exp(fout.get(k * i + c) - max)
            exp(fout.get(k * i + 1) - max) / sum
        }
    }

    fun close() = interpreter.close()

    companion object {
        fun load(context: Context, kind: Kind): HairModel {
            val bytes = context.assets.open(kind.asset).use { it.readBytes() }
            val model = ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder())
            model.put(bytes)
            model.rewind()
            val options = Interpreter.Options().apply { setNumThreads(4) }
            return HairModel(Interpreter(model, options), kind)
        }
    }
}
