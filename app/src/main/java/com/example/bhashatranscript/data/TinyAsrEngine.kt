package com.example.bhashatranscript.data

class TinyAsrEngine : AutoCloseable {
    private var modelHandle: Long = 0L
    private var sessionHandle: Long = 0L
    private var availableLanguages: List<String> = emptyList()

    val languages: List<String>
        @Synchronized get() = availableLanguages

    @Synchronized
    fun load(asrPath: String, vadPath: String): List<String> {
        closeSession()
        closeModel()

        val result = NativeApi.createModels(asrPath, vadPath)
        if (result.handle == 0L) {
            throw IllegalArgumentException(
                result.error.ifBlank { "TinyASR could not load these model files." }
            )
        }

        modelHandle = result.handle
        availableLanguages = NativeApi.modelLanguages(modelHandle)
            .split(',')
            .map(String::trim)
            .filter(String::isNotEmpty)

        if (availableLanguages.isEmpty()) {
            closeModel()
            throw IllegalArgumentException("The model reports no supported languages.")
        }
        return availableLanguages
    }

    @Synchronized
    fun startSession(languageCode: String) {
        check(modelHandle != 0L) { "Load a model before starting recognition." }
        require(availableLanguages.any { it.equals(languageCode, ignoreCase = true) }) {
            "Language '$languageCode' is not present in the loaded model."
        }

        closeSession()
        val result = NativeApi.createSession(modelHandle, languageCode)
        if (result.handle == 0L) {
            throw IllegalArgumentException(
                result.error.ifBlank { "TinyASR could not start recognition." }
            )
        }
        sessionHandle = result.handle
    }

    @Synchronized
    fun pushAudio(samples: FloatArray): String {
        check(sessionHandle != 0L) { "Recognition session is not running." }
        return NativeApi.pushAudio(sessionHandle, samples)
    }

    @Synchronized
    fun finishSession(): String {
        if (sessionHandle == 0L) return "[]"
        return try {
            NativeApi.finishSession(sessionHandle)
        } finally {
            NativeApi.freeSession(sessionHandle)
            sessionHandle = 0L
        }
    }

    @Synchronized
    fun closeSession() {
        if (sessionHandle != 0L) {
            NativeApi.freeSession(sessionHandle)
            sessionHandle = 0L
        }
    }

    @Synchronized
    private fun closeModel() {
        if (modelHandle != 0L) {
            NativeApi.freeModels(modelHandle)
            modelHandle = 0L
        }
        availableLanguages = emptyList()
    }

    @Synchronized
    override fun close() {
        closeSession()
        closeModel()
    }

    private data class NativeResult(val handle: Long, val error: String)

    private object NativeApi {
        init {
            System.loadLibrary("tinyasr_jni")
        }

        external fun createModels(asrPath: String, vadPath: String): NativeResult
        external fun modelLanguages(modelHandle: Long): String
        external fun createSession(modelHandle: Long, languageCode: String): NativeResult
        external fun pushAudio(sessionHandle: Long, samples: FloatArray): String
        external fun finishSession(sessionHandle: Long): String
        external fun freeSession(sessionHandle: Long)
        external fun freeModels(modelHandle: Long)
    }
}
