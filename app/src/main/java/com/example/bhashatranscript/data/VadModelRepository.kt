package com.example.bhashatranscript.data

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream

class VadModelRepository(
    private val resolver: ContentResolver,
    private val modelsDir: File
) {
    fun importVadModel(
        uri: Uri,
        onProgress: (bytesCopied: Long) -> Unit = {}
    ): File {
        val name = resolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        } ?: uri.lastPathSegment?.substringAfterLast('/')

        require(name?.endsWith(".onnx", ignoreCase = true) == true) {
            "Choose the TinyASR VAD model in .onnx format."
        }

        if (!modelsDir.exists() && !modelsDir.mkdirs()) {
            throw IllegalStateException("Could not create the private model directory.")
        }

        val safeName = name.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val destination = File(modelsDir, safeName)
        val temp = File(modelsDir, "$safeName.importing")

        try {
            val input = resolver.openInputStream(uri)
                ?: throw IllegalStateException("Could not open the selected document.")
            input.use { source ->
                FileOutputStream(temp).use { output ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    var total = 0L
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        total += count
                        onProgress(total)
                    }
                    output.fd.sync()
                    require(total > 0L) { "The selected VAD model is empty." }
                }
            }

            if (destination.exists() && !destination.delete()) {
                throw IllegalStateException("Could not replace the existing VAD model.")
            }
            if (!temp.renameTo(destination)) {
                throw IllegalStateException("Could not finalize the copied VAD model.")
            }
            return destination
        } catch (e: Exception) {
            temp.delete()
            throw IllegalArgumentException(
                "VAD model import failed: ${e.message ?: "invalid or incomplete file"}",
                e
            )
        }
    }
}
