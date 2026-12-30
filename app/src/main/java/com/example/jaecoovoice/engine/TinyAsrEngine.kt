package com.example.jaecoovoice.engine

import android.content.Context
import java.io.File
import java.io.IOException

/** JNI of libjaecoo_tinyasr.so (src/main/rust). Errors come back as [IllegalStateException]. */
internal object TinyAsrNative {
    init {
        System.loadLibrary("jaecoo_tinyasr")
    }

    /** Loads an unpacked `.tzf` model and `silero_vad.onnx`; returns a handle for the calls below. */
    external fun nativeLoad(asr: String, vad: String, threads: Int): Long

    external fun nativeTranscribe(handle: Long, samples: FloatArray, language: String, hotwords: Array<String>): String

    external fun nativeRelease(handle: Long)
}

/**
 * tinyasr (https://github.com/dkaraush/tinyasr) for one language of one [ModelCatalog] model. It decodes the
 * whole utterance at once, as [EngineCore] does; its text has punctuation, capitals and digits.
 */
class TinyAsrEngine(model: File, vad: File, private val language: String, numThreads: Int = THREADS) : SpeechEngine {

    private var handle = TinyAsrNative.nativeLoad(model.absolutePath, vad.absolutePath, numThreads)

    @Synchronized
    override fun transcribe(samples: FloatArray, hotwords: List<String>): String {
        check(handle != 0L) { "engine released" }
        return TinyAsrNative.nativeTranscribe(handle, samples, language, hotwords.toTypedArray()).trim()
    }

    @Synchronized
    override fun release() {
        val released = handle
        handle = 0L
        if (released != 0L) TinyAsrNative.nativeRelease(released)
    }

    private companion object {
        const val THREADS = 2
    }
}

/** Silero VAD, which every tinyasr model needs: packed in the APK, copied to where native code can open it. */
internal object SileroVad {
    private const val ASSET = "tinyasr/silero_vad.onnx"

    fun file(context: Context): File {
        val target = File(context.filesDir, ASSET)
        if (target.length() > 0L) return target
        try {
            target.parentFile?.mkdirs()
            val staging = File(target.parentFile, target.name + ".tmp")
            context.assets.open(ASSET).use { input -> staging.outputStream().use { input.copyTo(it) } }
            check(staging.renameTo(target)) { "cannot rename ${staging.name}" }
        } catch (e: IOException) {
            throw IllegalStateException("cannot copy $ASSET", e)
        }
        return target
    }
}
