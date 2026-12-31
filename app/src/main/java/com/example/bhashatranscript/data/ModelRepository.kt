package com.example.bhashatranscript.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.zip.GZIPInputStream

class ModelRepository(
    private val resolver: ContentResolver,
    private val modelsDir: File
) {
    init {
        if (!modelsDir.exists() && !modelsDir.mkdirs()) {
            throw IllegalStateException("Could not create the private model directory.")
        }
    }

    /**
     * Copies a .tzf or .tzf.gz TinyASR model into persistent app-private storage.
     * Progress reports bytes read from the selected document (compressed bytes for .gz).
     * The TinyASR loader performs the actual model validation after this import.
     */
    fun importAsrModel(
        uri: Uri,
        onProgress: (bytesCopied: Long) -> Unit = {}
    ): File {
        val sourceName = displayName(uri)
            ?: throw IllegalArgumentException("The selected document has no file name.")

        val isGzip = sourceName.endsWith(".tzf.gz", ignoreCase = true)
        require(
            isGzip || sourceName.endsWith(".tzf", ignoreCase = true)
        ) { "Choose a TinyASR .tzf model or a .tzf.gz archive." }

        val baseName = if (isGzip) sourceName.dropLast(3) else sourceName
        val safeName = baseName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val destination = File(modelsDir, safeName)
        val temp = File(modelsDir, "$safeName.importing")

        try {
            val input = resolver.openInputStream(uri)
                ?: throw IllegalStateException("Could not open the selected document.")

            input.use { raw ->
                val decoded = if (isGzip) GZIPInputStream(raw) else raw
                decoded.use { modelInput ->
                    FileOutputStream(temp).use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var total = 0L
                        while (true) {
                            val count = modelInput.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            total += count
                            onProgress(total)
                        }
                        output.fd.sync()
                        require(total > 0L) { "The selected model file is empty." }
                    }
                }
            }

            if (destination.exists() && !destination.delete()) {
                throw IllegalStateException("Could not replace the existing model file.")
            }
            if (!temp.renameTo(destination)) {
                throw IllegalStateException("Could not finalize the copied model file.")
            }
            return destination
        } catch (e: Exception) {
            temp.delete()
            throw IllegalArgumentException(
                "Model import failed: ${e.message ?: "invalid or incomplete file"}",
                e
            )
        }
    }

    fun removeModel(fileName: String): Boolean {
        val candidate = File(modelsDir, File(fileName).name)
        return !candidate.exists() || candidate.delete()
    }

    private fun displayName(uri: Uri): String? {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) return cursor.getString(0)
            }
        return uri.lastPathSegment?.substringAfterLast('/')
    }
}
