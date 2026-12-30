package com.example.jaecoovoice.engine

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Installs every catalog model whose download is at `/data/local/tmp/<file>.tzf.gz` and transcribes
 * `/data/local/tmp/t_<language>.wav` (16 kHz mono 16-bit) with it, to prove the sha256, the unpacking and the engine.
 * Skipped when none is there. With the instrumentation arg `download` = `true` it also replaces an old
 * Vietnamese model over the network, as an update does.
 */
@RunWith(AndroidJUnit4::class)
class CatalogModelsTest {

    private fun readWav(file: File): FloatArray {
        val bytes = file.readBytes()
        val pcm = ByteBuffer.wrap(bytes, WAV_HEADER, bytes.size - WAV_HEADER).order(ByteOrder.LITTLE_ENDIAN)
        return FloatArray((bytes.size - WAV_HEADER) / 2) { pcm.short / PCM_MAX }
    }

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun installsAndTranscribes() {
        val ready = ModelCatalog.all.filter { archive(it).exists() }
        assumeTrue(ready.isNotEmpty())
        for (model in ready) {
            ModelStore.delete(context.filesDir, model)
            val install = ModelStore.install(context.filesDir, model, onProgress = {}, open = { archive(model).inputStream() })
            assertEquals(model.id, ModelStore.InstallResult.Success, install)
            model.languages.filter { wav(it).exists() }.forEach { transcribe(model, it) }
            ModelStore.delete(context.filesDir, model)
        }
    }

    private fun transcribe(model: VoiceModel, language: String) {
        val loadStarted = System.nanoTime()
        val engine = TinyAsrEngine(File(ModelStore.dir(context.filesDir, model), ModelCatalog.TZF), SileroVad.file(context), language)
        val loadMs = (System.nanoTime() - loadStarted) / NS_PER_MS
        val started = System.nanoTime()
        val text = engine.transcribe(readWav(wav(language)))
        val ms = (System.nanoTime() - started) / NS_PER_MS
        engine.release()
        android.util.Log.i("CatalogModels", "RESULT ${model.id} [$language] load=${loadMs}ms decode=${ms}ms text='$text'")
        assertTrue("empty transcript for $language", text.isNotBlank())
    }

    @Test
    fun theDownloadReplacesTheOldModel() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("download") == "true")
        InstalledModels.delete(context.filesDir, "vi")
        val old = ModelStore.dir(context.filesDir, LegacyModels.VI_30M).apply { mkdirs() }
        LegacyModels.VI_30M.files.forEach { File(old, it).writeText("x") }
        assertEquals(LegacyModels.VI_30M, InstalledModels.forLanguage(context.filesDir, "vi"))

        val finished = CountDownLatch(1)
        var error: String? = null
        ModelDownloads.get(context).start(
            checkNotNull(InstalledModels.upgradeFor(context.filesDir, "vi")),
            object : ModelListener {
                override fun onProgress(percent: Int) = Unit
                override fun onDone() = finished.countDown()
                override fun onError(message: String) {
                    error = message
                    finished.countDown()
                }
            }
        )
        assertTrue("timed out", finished.await(3, TimeUnit.MINUTES))
        assertNull(error)
        assertEquals(ModelCatalog.VI, InstalledModels.forLanguage(context.filesDir, "vi"))
        assertFalse(old.exists())
        TinyAsrEngine(File(ModelStore.dir(context.filesDir, ModelCatalog.VI), ModelCatalog.TZF), SileroVad.file(context), "vi").release()
    }

    private fun archive(model: VoiceModel) = File("/data/local/tmp/${model.url.substringAfterLast('/')}")

    private fun wav(language: String) = File("/data/local/tmp/t_$language.wav")

    private companion object {
        const val WAV_HEADER = 44
        const val PCM_MAX = 32768f
        const val NS_PER_MS = 1_000_000
    }
}
