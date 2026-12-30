package com.example.jaecoovoice.engine

import android.os.Debug
import android.os.Process
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale

/**
 * Runs sherpa-onnx and tinyasr on the same recordings and writes one line per file, engine and hotword
 * setting to `<dir>/results-<language>-<engine>-<threads>.tsv`. A measurement, not a pass/fail test of accuracy.
 * Run one method at a time: memory is only right in a fresh process. docs/tinyasr.md says how to
 * fill `<dir>` = `filesDir/compare`; skipped when it is missing. Arguments: `language` (default vi), `threads` (default 2).
 */
@RunWith(AndroidJUnit4::class)
class EngineComparisonTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val dir = File(context.filesDir, "compare")
    private val language = InstrumentationRegistry.getArguments().getString("language") ?: "vi"
    private val threads = InstrumentationRegistry.getArguments().getString("threads")?.toInt() ?: 2
    private val tzf = File(dir, "$language.tzf")
    private val wavDir = File(dir, "wav-$language")
    private val vad = File(dir, "silero_vad.onnx")

    @Before
    fun needsTheModels() = assumeTrue("no tinyasr model in $dir", tzf.exists() && vad.exists())

    /** Turns each line of `sentences.txt` into `wav-vi/s<n>.wav` with the app's own Vietnamese voice. */
    @Test
    fun a_speaksTheSentences() {
        val sentences = File(dir, "sentences.txt")
        assumeTrue(language == "vi" && sentences.exists() && TtsModelStore.isInstalled(context.filesDir, TtsCatalog.VI_VAIS1000))
        val core = TtsCore(context.filesDir)
        wavDir.mkdirs()
        sentences.readLines().filter { it.isNotBlank() }.forEachIndexed { i, sentence ->
            val chunks = ArrayList<FloatArray>()
            var rate = 0
            val result = core.synthesize("vi", sentence, isCancelled = { false }) { chunk, sampleRate ->
                chunks += chunk.copyOf()
                rate = sampleRate
            }
            assertEquals(sentence, TtsCore.SynthResult.Spoken, result)
            val samples = FloatArray(chunks.sumOf { it.size }).also { all ->
                chunks.fold(0) { at, chunk -> chunk.copyInto(all, at).let { at + chunk.size } }
            }
            File(wavDir, "s%03d.wav".format(i)).writeBytes(WavDump.wav(to16k(samples, rate), RATE))
        }
        core.release()
    }

    @Test
    fun b_measuresSherpa() {
        val model = checkNotNull(LegacyModels.forLanguage(language))
        assumeTrue(ModelStore.isInstalled(context.filesDir, model))
        measure("sherpa") {
            SherpaSpeechEngine(model, ModelStore.dir(context.filesDir, model), threads, HotwordVocab.file(context, model))
        }
    }

    @Test
    fun b_measuresTinyAsr() = measure("tinyasr") { TinyAsrEngine(tzf, vad, language, threads) }

    /**
     * Every wav without hotwords, then with them, into `results-<language>-<name>-<threads>.tsv`; load time and
     * memory go to the log. Memory is PSS over what the process used before the engine; the peak is
     * the highest resident size (VmHWM) over the resident size before.
     */
    private fun measure(name: String, create: () -> SpeechEngine) {
        val wavs = wavDir.listFiles { f -> f.extension == "wav" }.orEmpty().sortedBy { it.name }
        assumeTrue("no recordings in $wavDir", wavs.isNotEmpty())
        val hotwords = File(dir, "hotwords.txt").takeIf { it.exists() && language == "vi" }?.readLines().orEmpty().filter { it.isNotBlank() }
        val audio = wavs.associate { it.name to readWav(it) }
        val pssBefore = pssMb()
        val rssBefore = statusMb("VmRSS")
        val loadStarted = System.nanoTime()
        val engine = create()
        val loadMs = msSince(loadStarted)
        val pssLoaded = pssMb()
        val firstStarted = System.nanoTime()
        engine.transcribe(audio.values.first(), hotwords)
        val firstMs = msSince(firstStarted)
        val rows = listOf(emptyList(), hotwords).distinct().flatMap { words -> audio.map { (wav, samples) -> row(name, engine, wav, samples, words) } }
        val pssUsed = pssMb()
        val peak = statusMb("VmHWM") - rssBefore
        engine.release()
        File(dir, "results-$language-$name-$threads.tsv").writeText(rows.joinToString("\n", postfix = "\n"))
        Log.i(
            TAG,
            "SUMMARY $name $language threads=$threads load=$loadMs first=$firstMs base=$pssBefore loaded=${pssLoaded - pssBefore} " +
                "used=${pssUsed - pssBefore} peak=$peak released=${pssMb() - pssBefore}"
        )
    }

    /** engine, hotwords, wav, audio ms, decode ms, CPU ms of the whole process, text. */
    private fun row(name: String, engine: SpeechEngine, wav: String, samples: FloatArray, hotwords: List<String>): String {
        val cpu = Process.getElapsedCpuTime()
        val started = System.nanoTime()
        val text = engine.transcribe(samples, hotwords)
        val ms = (System.nanoTime() - started) / NS_PER_MS.toDouble()
        val cpuMs = Process.getElapsedCpuTime() - cpu
        return listOf(name, hotwords.size, wav, samples.size * 1000L / RATE, "%.1f".format(Locale.ROOT, ms), cpuMs, text).joinToString("\t")
    }

    @Test
    fun c_reportsErrorsAsExceptions() {
        assertThrows(IllegalStateException::class.java) { TinyAsrEngine(File(dir, "missing.tzf"), vad, language) }
        assertThrows(IllegalStateException::class.java) { TinyAsrEngine(vad, vad, language) }
        val engine = TinyAsrEngine(tzf, vad, "xx")
        assertThrows(IllegalStateException::class.java) { engine.transcribe(FloatArray(RATE)) }
        engine.release()
        engine.release()
        assertThrows(IllegalStateException::class.java) { engine.transcribe(FloatArray(RATE)) }
    }

    @Test
    fun d_hearsNothingInSilence() {
        val engine = TinyAsrEngine(tzf, vad, language)
        assertEquals("", engine.transcribe(FloatArray(RATE * 2)))
        assertEquals("", engine.transcribe(FloatArray(0)))
        engine.release()
    }

    private fun readWav(file: File): FloatArray {
        val bytes = file.readBytes()
        val pcm = ByteBuffer.wrap(bytes, WAV_HEADER, bytes.size - WAV_HEADER).order(ByteOrder.LITTLE_ENDIAN)
        return FloatArray((bytes.size - WAV_HEADER) / 2) { pcm.short / PCM_MAX }
    }

    /** The voice speaks at 22 kHz, the recognizers hear 16 kHz (linear interpolation). */
    private fun to16k(samples: FloatArray, rate: Int): FloatArray {
        val step = rate.toDouble() / RATE
        return FloatArray((samples.size / step).toInt()) { i ->
            val center = i * step
            val near = center.toInt()
            val mix = (center - near).toFloat()
            samples[near] * (1 - mix) + samples[minOf(near + 1, samples.size - 1)] * mix
        }
    }

    private fun statusMb(key: String): Int = File("/proc/self/status").readLines()
        .first { it.startsWith("$key:") }.filter { it.isDigit() }.toInt() / KB_PER_MB

    private fun pssMb() = Debug.getPss() / KB_PER_MB

    private fun msSince(started: Long) = (System.nanoTime() - started) / NS_PER_MS

    private companion object {
        const val TAG = "EngineComparison"
        const val RATE = AudioCapture.SAMPLE_RATE
        const val WAV_HEADER = 44
        const val PCM_MAX = 32768f
        const val KB_PER_MB = 1024
        const val NS_PER_MS = 1_000_000
    }
}
