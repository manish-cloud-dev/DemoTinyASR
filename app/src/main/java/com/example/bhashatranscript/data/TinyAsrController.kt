package com.example.bhashatranscript.data

import android.os.Handler
import android.os.Looper
import com.example.bhashatranscript.audio.AudioRecorder
import com.example.bhashatranscript.model.SpeechLanguage
import java.io.File
import java.util.concurrent.Executors

class TinyAsrController(
    private val listener: Listener
) : AutoCloseable {
    interface Listener {
        fun onStatus(message: String)
        fun onPartial(text: String)
        fun onFinal(text: String)
        fun onError(message: String)
    }

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    private val engine = TinyAsrEngine()
    @Volatile private var recorder: AudioRecorder? = null
    @Volatile private var closed = false
    private var loadedLanguages: List<String> = emptyList()

    fun loadModels(asrFile: File, vadFile: File) {
        worker.execute {
            if (closed) return@execute
            notifyStatus("Loading speech model…")
            try {
                loadedLanguages = engine.load(
                    asrFile.absolutePath,
                    vadFile.absolutePath
                )
                notifyStatus("Model ready: ${loadedLanguages.joinToString()}")
            } catch (e: Exception) {
                notifyError(e.message ?: "Could not load the selected models.")
            }
        }
    }

    fun startListening(language: SpeechLanguage) {
        worker.execute {
            if (closed) return@execute
            try {
                if (language == SpeechLanguage.AUTO) {
                    throw IllegalStateException(
                        "Automatic language detection is not connected yet. Select Hindi or English."
                    )
                }

                val code = language.code
                if (loadedLanguages.none { it.equals(code, ignoreCase = true) }) {
                    throw IllegalStateException(
                        "The loaded model does not report support for ${language.displayName}."
                    )
                }

                engine.startSession(code)
                val audio = AudioRecorder(
                    onAudioChunk = { samples ->
                        if (!closed) worker.execute { recognize(samples) }
                    },
                    onError = { message ->
                        notifyError(message)
                        stopListening()
                    }
                )

                if (!audio.start()) {
                    engine.closeSession()
                    return@execute
                }
                recorder = audio
                notifyStatus("Listening in ${language.displayName}…")
            } catch (e: Exception) {
                notifyError(e.message ?: "Could not start recognition.")
            }
        }
    }

    fun stopListening() {
        recorder?.stop()
        recorder = null

        if (!closed) {
            worker.execute {
                try {
                    val events = TinyAsrEventParser.parse(engine.finishSession())
                    if (events.committedText.isNotBlank()) {
                        notifyFinal(events.committedText)
                    }
                    if (events.partialText.isNotBlank()) {
                        notifyFinal(events.partialText)
                    }
                    notifyStatus(
                        if (events.committedText.isBlank() && events.partialText.isBlank()) {
                            "No speech was recognized."
                        } else {
                            "Recognition stopped."
                        }
                    )
                } catch (e: Exception) {
                    notifyError(e.message ?: "Could not finish recognition.")
                }
            }
        }
    }

    private fun recognize(samples: FloatArray) {
        try {
            val events = TinyAsrEventParser.parse(engine.pushAudio(samples))
            if (events.committedText.isNotBlank()) notifyFinal(events.committedText)
            if (events.partialText.isNotBlank()) notifyPartial(events.partialText)
        } catch (e: Exception) {
            notifyError(e.message ?: "Recognition failed.")
            stopListening()
        }
    }

    private fun notifyStatus(message: String) = main.post { listener.onStatus(message) }
    private fun notifyPartial(text: String) = main.post { listener.onPartial(text) }
    private fun notifyFinal(text: String) = main.post { listener.onFinal(text) }
    private fun notifyError(message: String) = main.post { listener.onError(message) }

    override fun close() {
        if (closed) return
        closed = true
        recorder?.stop()
        recorder = null
        worker.execute { engine.close() }
        worker.shutdown()
    }
}
