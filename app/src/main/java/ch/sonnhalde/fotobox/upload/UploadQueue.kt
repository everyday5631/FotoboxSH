package ch.sonnhalde.fotobox.upload

import android.content.Context
import java.io.File

/**
 * Warteschlange fuer Fotos, deren Upload fehlgeschlagen ist (z. B. kein Internet). Wird automatisch gesendet, sobald das
 * Internet wieder da ist (Traktandum 7), oder von Hand im Setup. Liegt auf dem internen Speicher der App.
 *
 * Dateiname `foto-<ID des Verlaufs>.jpg`: So laesst sich nach dem Senden der Eintrag im Verlauf nachfuehren.
 */
class UploadQueue(context: Context) {
    private val dir = File(context.filesDir, "upload-queue").apply { mkdirs() }

    /** [historyId] ist die ID des Fotos im Verlauf (nur Ziffern); ohne sie gilt ein Zeitstempel. */
    fun add(jpeg: ByteArray, historyId: String? = null) {
        val id = historyId?.takeIf { it.isNotEmpty() && it.all(Char::isDigit) } ?: System.currentTimeMillis().toString()
        val tmp = File(dir, "foto-$id.tmp")
        tmp.writeBytes(jpeg)
        if (!tmp.renameTo(File(dir, "foto-$id.jpg"))) { File(dir, "foto-$id.jpg").writeBytes(jpeg); tmp.delete() }
    }

    fun files(): List<File> = dir.listFiles { f -> f.name.endsWith(".jpg") }?.sortedBy { it.name }.orEmpty()
    fun count(): Int = files().size
    fun sizeBytes(): Long = files().sumOf { it.length() }

    /** Zeitpunkt des aeltesten wartenden Fotos (0 = Warteschlange leer). */
    fun oldestAt(): Long = files().minOfOrNull { it.lastModified() } ?: 0L

    /** ID des Fotos im Verlauf, zu dem die Datei gehoert (null, wenn der Name keine ID traegt). */
    fun historyIdOf(file: File): String? = Regex("foto-(\\d+)\\.jpg").matchEntire(file.name)?.groupValues?.get(1)

    /** Entfernt das wartende Foto zu dieser Verlauf-ID (z. B. nach erfolgreichem erneutem Hochladen von Hand). */
    fun remove(historyId: String) { File(dir, "foto-$historyId.jpg").delete() }

    /** Loeschregel (Traktandum 19): Fotos, die aelter als [maxDays] Tage sind, werden entfernt (0 = nie). Gibt die Zahl der entfernten Fotos zurueck. */
    fun prune(maxDays: Int): Int {
        if (maxDays <= 0) return 0
        val limit = System.currentTimeMillis() - maxDays * 86_400_000L
        return files().filter { it.lastModified() < limit }.count { it.delete() }
    }

    fun clear() = files().forEach { it.delete() }
}
