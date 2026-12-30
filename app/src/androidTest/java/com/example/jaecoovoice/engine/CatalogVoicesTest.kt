package com.example.jaecoovoice.engine

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Installs the voice whose archive is at `/data/local/tmp/<id>.tar.bz2`, speaks every line of
 * `/data/local/tmp/say_<language>.txt` and transcribes it with the language's tinyasr model
 * (`/data/local/tmp/<file>.tzf.gz`). Compare the logged lines by eye. Skipped when none is there.
 */
@RunWith(AndroidJUnit4::class)
class CatalogVoicesTest {

    private val filesDir = InstrumentationRegistry.getInstrumentation().targetContext.filesDir

    @Test
    fun speaksWhatTheRecognizerHears() {
        val ready = TtsCatalog.all.filter { tmp("${it.id}.tar.bz2").exists() }
        assumeTrue(ready.isNotEmpty())
        ready.forEach(::check)
    }

    private fun check(voice: TtsModel) {
        val wasInstalled = TtsModelStore.isInstalled(filesDir, voice)
        val install = TtsModelStore.install(filesDir, voice, onProgress = {}, open = { tmp("${voice.id}.tar.bz2").inputStream() })
        assertEquals(voice.id, TtsModelStore.InstallResult.Success, install)
        val ears = checkNotNull(ModelCatalog.forLanguage(voice.language))
        val hadEars = ModelStore.isInstalled(filesDir, ears)
        if (!hadEars) ModelStore.install(filesDir, ears, onProgress = {}, open = { tmp(ears.url.substringAfterLast('/')).inputStream() })
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val asr = TinyAsrEngine(File(ModelStore.dir(filesDir, ears), ModelCatalog.TZF), SileroVad.file(context), voice.language)
        val core = TtsCore(filesDir)
        for (line in tmp("say_${voice.language}.txt").readLines().filter { it.isNotBlank() }) {
            val audio = ArrayList<Float>()
            var rate = 0
            val result = core.synthesize(voice.language, line) { chunk, sampleRate ->
                rate = sampleRate
                chunk.forEach { audio += it }
            }
            assertEquals(voice.id, TtsCore.SynthResult.Spoken, result)
            assertEquals(voice.id, voice.sampleRate, rate)
            val heard = asr.transcribe(resample(audio, rate))
            android.util.Log.i("CatalogVoices", "RESULT ${voice.id}\t$line\t$heard")
            assertTrue("nothing heard from ${voice.id}", heard.isNotBlank())
        }
        core.release()
        asr.release()
        if (!wasInstalled) TtsModelStore.delete(filesDir, voice)
        if (!hadEars) ModelStore.delete(filesDir, ears)
    }

    /** Linear interpolation to 16 kHz: good enough to recognize. */
    private fun resample(samples: List<Float>, rate: Int): FloatArray {
        val step = rate / ASR_RATE
        return FloatArray(((samples.size - 1) / step).toInt()) { i ->
            val at = i * step
            val left = at.toInt()
            samples[left] + (samples[left + 1] - samples[left]) * (at - left).toFloat()
        }
    }

    private fun tmp(name: String) = File("/data/local/tmp/$name")

    private companion object {
        const val ASR_RATE = 16000.0
    }
}
