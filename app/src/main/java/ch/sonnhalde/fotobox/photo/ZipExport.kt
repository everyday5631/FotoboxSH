package ch.sonnhalde.fotobox.photo

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Schreibt Dateien als eine ZIP-Datei nach «Downloads/Fotobox» (sichtbar im Dateimanager und per USB; keine
 * zusaetzliche Berechtigung noetig). Die Dateien werden einzeln in den ZIP-Strom kopiert, nie alle gleichzeitig
 * in den Arbeitsspeicher geladen (JPEG sind schon komprimiert, deshalb nur abgelegt statt gepackt).
 */
object ZipExport {
    /** @param entries Name im ZIP zu Quelldatei; fehlende Dateien werden uebersprungen. Gibt Dateiname und Zahl der Dateien zurueck. */
    fun toDownloads(context: Context, baseName: String, entries: List<Pair<String, File>>): Pair<String, Int> {
        val present = entries.filter { it.second.exists() }
        require(present.isNotEmpty()) { "Keine Dateien zum Exportieren." }
        val resolver = context.applicationContext.contentResolver
        val fileName = "$baseName.zip"
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/zip")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Fotobox")
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: error("Datei konnte nicht angelegt werden")
        try {
            val out = resolver.openOutputStream(uri) ?: error("Datei konnte nicht geschrieben werden")
            ZipOutputStream(out.buffered()).use { zip ->
                zip.setLevel(0)
                for ((name, file) in present) {
                    zip.putNextEntry(ZipEntry(name).apply { time = file.lastModified() })
                    file.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        return fileName to present.size
    }
}
