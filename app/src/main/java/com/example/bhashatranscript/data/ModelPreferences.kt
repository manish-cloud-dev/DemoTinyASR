package com.example.bhashatranscript.data

import android.content.Context
import java.io.File

class ModelPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("model_files", Context.MODE_PRIVATE)

    fun saveAsrModel(file: File) {
        prefs.edit().putString(KEY_ASR, file.name).apply()
    }

    fun saveVadModel(file: File) {
        prefs.edit().putString(KEY_VAD, file.name).apply()
    }

    fun asrModel(modelsDir: File): File? = storedFile(modelsDir, KEY_ASR)

    fun vadModel(modelsDir: File): File? = storedFile(modelsDir, KEY_VAD)

    fun clearAsrModel() {
        prefs.edit().remove(KEY_ASR).apply()
    }

    fun clearVadModel() {
        prefs.edit().remove(KEY_VAD).apply()
    }

    private fun storedFile(modelsDir: File, key: String): File? {
        val name = prefs.getString(key, null) ?: return null
        val file = File(modelsDir, File(name).name)
        return file.takeIf { it.isFile && it.length() > 0L }
    }

    private companion object {
        const val KEY_ASR = "asr_model"
        const val KEY_VAD = "vad_model"
    }
}
