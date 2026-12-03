package ch.sonnhalde.fotobox.print

import android.os.SystemClock
import android.util.Log
import java.util.Locale
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Stoppuhr fuer einen Druckauftrag (Traktandum 35): Jeder Schritt wird mit [mark] abgeschlossen und bekommt die Zeit seit
 * der letzten Marke. Zusatzwerte (Dateigroesse, WLAN-Signal, Antwortzeiten, Auftragsstatus des Druckers) kommen mit [note] dazu.
 * Alles geht ins Log (Tag «Fotobox», Praefix «Druckzeit») und, zusammengefasst, in den Foto-Verlauf.
 *
 * Die Schritte laufen nacheinander; parallele Teile (Druckersuche) melden sich als Notiz.
 */
class PrintTimings {
    private val start = SystemClock.elapsedRealtime()
    private var last = start
    private val steps = CopyOnWriteArrayList<Pair<String, Long>>()
    private val notes = CopyOnWriteArrayList<String>()

    /** Schliesst den Schritt ab, der seit der letzten Marke lief. */
    @Synchronized
    fun mark(name: String) {
        val now = SystemClock.elapsedRealtime()
        steps += name to (now - last)
        Log.i(TAG, "Druckzeit $name: ${now - last} ms")
        last = now
    }

    fun note(text: String) {
        notes += text
        Log.i(TAG, "Druckzeit Hinweis: $text")
    }

    fun totalMs(): Long = SystemClock.elapsedRealtime() - start

    /** Eine Zeile: «Gesamt 38.2 s: Warteschlange 0.0 | WLAN-Wechsel 9.1 | …». */
    fun line(): String =
        "Gesamt ${sec(totalMs())} s: " + steps.joinToString(" | ") { (n, ms) -> "$n ${sec(ms)}" }

    /** Zusammenfassung fuer den Verlauf und den Messtest: Zeile, dann die Zusatzwerte. */
    fun summary(): String = (listOf(line()) + notes).joinToString("\n")

    fun logSummary() = Log.i(TAG, "Druckzeit " + summary().replace("\n", " ; "))

    companion object {
        private const val TAG = "Fotobox"
        fun sec(ms: Long): String = String.format(Locale.US, "%.1f", ms / 1000.0)
    }
}
