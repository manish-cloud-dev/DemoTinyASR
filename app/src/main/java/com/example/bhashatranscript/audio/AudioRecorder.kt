package com.example.bhashatranscript.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.util.concurrent.atomic.AtomicBoolean

class AudioRecorder(
    private val onAudioChunk: (FloatArray) -> Unit,
    private val onError: (String) -> Unit
) {
    private val running = AtomicBoolean(false)
    @Volatile private var recorder: AudioRecord? = null
    @Volatile private var worker: Thread? = null

    val isRecording: Boolean
        get() = running.get()

    @SuppressLint("MissingPermission")
    fun start(): Boolean {
        if (!running.compareAndSet(false, true)) return true

        val minBuffer = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuffer <= 0) {
            running.set(false)
            onError("This device cannot provide the required microphone format.")
            return false
        }

        val audioRecord = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuffer, CHUNK_SAMPLES * 2 * 2)
            )
        } catch (e: SecurityException) {
            running.set(false)
            onError("Microphone permission was denied.")
            return false
        } catch (e: Exception) {
            running.set(false)
            onError("Could not initialize microphone: ${e.message ?: "unknown error"}")
            return false
        }

        if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
            audioRecord.release()
            running.set(false)
            onError("Microphone initialization failed.")
            return false
        }

        recorder = audioRecord
        worker = Thread({
            try {
                audioRecord.startRecording()
                val pcm = ShortArray(CHUNK_SAMPLES)

                while (running.get()) {
                    val count = audioRecord.read(
                        pcm,
                        0,
                        pcm.size,
                        AudioRecord.READ_BLOCKING
                    )
                    if (count > 0 && running.get()) {
                        val floats = FloatArray(count) { index ->
                            pcm[index] / 32768.0f
                        }
                        onAudioChunk(floats)
                    } else if (count < 0) {
                        onError("Microphone read failed ($count).")
                        break
                    }
                }
            } catch (e: Exception) {
                if (running.get()) {
                    onError("Audio capture failed: ${e.message ?: "unknown error"}")
                }
            } finally {
                running.set(false)
                try {
                    if (audioRecord.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        audioRecord.stop()
                    }
                } catch (_: Exception) {
                    // A concurrent stop may already have stopped capture.
                }
                audioRecord.release()
                if (recorder === audioRecord) recorder = null
            }
        }, "Bhasha-AudioCapture").also { it.start() }

        return true
    }

    fun stop() {
        running.set(false)
        try {
            recorder?.let {
                if (it.recordingState == AudioRecord.RECORDSTATE_RECORDING) it.stop()
            }
        } catch (_: Exception) {
            // Release occurs in the worker's finally block.
        }
        worker?.interrupt()
        worker = null
    }

    private companion object {
        const val SAMPLE_RATE = 16_000
        const val CHUNK_SAMPLES = 1_600 // 100 ms at 16 kHz
    }
}
