package com.example.bhashatranscript.model

enum class SpeechLanguage(val code: String, val displayName: String) {
    AUTO("auto", "Automatic"),
    ENGLISH("en", "English"),
    HINDI("hi", "Hindi")
}

enum class RecognitionStatus {
    IDLE,
    LOADING_MODEL,
    READY,
    LISTENING,
    NO_SPEECH,
    TRANSCRIPT_LIMIT,
    ERROR
}

data class ModelInfo(
    val fileName: String,
    val language: SpeechLanguage,
    val absolutePath: String,
    val isLoaded: Boolean
)

data class UiMessage(
    val text: String,
    val isError: Boolean = false
)
