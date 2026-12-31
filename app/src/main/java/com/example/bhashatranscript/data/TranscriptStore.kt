package com.example.bhashatranscript.data

import android.content.Context

class TranscriptStore(context: Context) {
    private val preferences = context.getSharedPreferences(
        "transcript_settings",
        Context.MODE_PRIVATE
    )

    fun loadTranscript(): String =
        preferences.getString(KEY_TRANSCRIPT, "").orEmpty()

    fun saveTranscript(text: String) {
        preferences.edit().putString(KEY_TRANSCRIPT, text).apply()
    }

    fun loadWordLimit(): Int =
        preferences.getInt(KEY_WORD_LIMIT, DEFAULT_WORD_LIMIT)
            .coerceAtLeast(1)

    fun saveWordLimit(limit: Int) {
        preferences.edit()
            .putInt(KEY_WORD_LIMIT, limit.coerceAtLeast(1))
            .apply()
    }

    private companion object {
        const val KEY_TRANSCRIPT = "transcript"
        const val KEY_WORD_LIMIT = "word_limit"
        const val DEFAULT_WORD_LIMIT = 2_000
    }
}
