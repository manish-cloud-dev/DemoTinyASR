package com.example.bhashatranscript.data

import android.content.Context
import com.example.bhashatranscript.model.SpeechLanguage

class LanguagePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("speech_preferences", Context.MODE_PRIVATE)

    fun load(): SpeechLanguage {
        val stored = prefs.getString(KEY_LANGUAGE, SpeechLanguage.AUTO.name)
        return runCatching { SpeechLanguage.valueOf(stored.orEmpty()) }
            .getOrDefault(SpeechLanguage.AUTO)
    }

    fun save(language: SpeechLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    }

    private companion object {
        const val KEY_LANGUAGE = "language"
    }
}
