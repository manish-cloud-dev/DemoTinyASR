package com.example.bhashatranscript

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.bhashatranscript.model.RecognitionStatus
import com.example.bhashatranscript.model.SpeechLanguage

class SpeechViewModel {
    var transcript by mutableStateOf("")
        private set

    var partialText by mutableStateOf("")
        private set

    var status by mutableStateOf(RecognitionStatus.IDLE)
        private set

    var statusMessage by mutableStateOf("Load a model to begin.")
        private set

    var selectedLanguage by mutableStateOf(SpeechLanguage.AUTO)
        private set

    var wordLimit by mutableStateOf(2_000)
        private set

    fun setLanguage(language: SpeechLanguage) {
        selectedLanguage = language
    }

    fun updateWordLimit(limit: Int) {
        wordLimit = limit.coerceAtLeast(1)
        if (wordCount(transcript) >= wordLimit) {
            status = RecognitionStatus.TRANSCRIPT_LIMIT
            statusMessage = "Transcript limit reached. Existing text is preserved."
        }
    }

    fun showPartial(text: String) {
        partialText = text
    }

    fun appendFinal(text: String) {
        partialText = ""
        val clean = text.trim()
        if (clean.isEmpty()) {
            status = RecognitionStatus.NO_SPEECH
            statusMessage = "No speech was recognized."
            return
        }

        val separator = if (transcript.isBlank()) "" else " "
        val candidate = transcript + separator + clean
        if (wordCount(candidate) > wordLimit) {
            status = RecognitionStatus.TRANSCRIPT_LIMIT
            statusMessage = "Transcript limit reached. Existing text is preserved."
            return
        }

        transcript = candidate
        status = RecognitionStatus.READY
        statusMessage = "Transcript updated."
    }

    fun clearTranscript() {
        transcript = ""
        partialText = ""
        status = RecognitionStatus.READY
        statusMessage = "Transcript cleared."
    }

    fun setStatus(newStatus: RecognitionStatus, message: String) {
        status = newStatus
        statusMessage = message
    }

    private fun wordCount(text: String): Int =
        text.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
}
