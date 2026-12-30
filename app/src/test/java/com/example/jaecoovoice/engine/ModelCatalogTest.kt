package com.example.jaecoovoice.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelCatalogTest {

    /** The languages of the models before tinyasr. */
    private val oldLanguages = setOf("vi", "en", "id", "th", "pt", "kk", "zh", "fr", "ar", "ru", "es")

    /** Every language JaecooApp can be set to, but Irish and Maltese: tinyasr has no model for them. */
    private val appLanguages = oldLanguages + setOf(
        "de", "it", "nl", "sv", "da", "fi", "et", "hu", "pl", "cs", "sk", "el", "lv", "lt", "ro", "bg", "hr", "sl"
    )

    @Test
    fun everyAppLanguageHasAModel() {
        assertEquals(appLanguages, ModelCatalog.languages().toSet())
        appLanguages.forEach { assertTrue("no model for $it", ModelCatalog.forLanguage(it) != null) }
    }

    @Test
    fun lookupIgnoresUnknownLanguages() {
        assertEquals(ModelCatalog.VI, ModelCatalog.forLanguage("vi"))
        assertNull(ModelCatalog.forLanguage("ga"))
    }

    @Test
    fun languagesOfOneFileShareOneDownload() {
        assertSame(ModelCatalog.forLanguage("en"), ModelCatalog.forLanguage("ru"))
        assertSame(ModelCatalog.forLanguage("es"), ModelCatalog.forLanguage("pt"))
        assertSame(ModelCatalog.FR, ModelCatalog.forLanguage("de"))
        assertSame(ModelCatalog.ES_PT, ModelCatalog.forLanguage("it"))
    }

    /** The id names the folder of an installed model: a new one would download it again. */
    @Test
    fun addingLanguagesKeepsTheStoredModels() {
        assertEquals("fr" to "tinyasr-fr-de-2026-12-29", ModelCatalog.FR.language to ModelCatalog.FR.id)
        assertEquals("es" to "tinyasr-en-es-it-pt-2026-12-29", ModelCatalog.ES_PT.language to ModelCatalog.ES_PT.id)
    }

    @Test
    fun modelIdsAreUnique() {
        val all = ModelCatalog.all + LegacyModels.all
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test
    fun everyModelIsOnePinnedTinyAsrFile() {
        for (model in ModelCatalog.all) {
            assertEquals(model.id, ModelFamily.TINYASR, model.family)
            assertEquals(model.id, Packing.GZIP, model.packing)
            assertEquals(model.id, setOf(ModelCatalog.TZF), model.files)
            assertTrue(model.id, Regex("[0-9a-f]{64}").matches(model.sha256))
            assertTrue(model.id, Regex("https://.*/resolve/[0-9a-f]{40}/models/.*\\.tzf\\.gz").matches(model.url))
        }
    }

    @Test
    fun everyOldModelListsFilesItsFamilyLoads() {
        val transducer = setOf(LegacyModels.ENCODER, LegacyModels.DECODER, LegacyModels.JOINER, LegacyModels.TOKENS)
        val single = setOf(LegacyModels.MODEL, LegacyModels.TOKENS)
        for (model in LegacyModels.all) {
            val expected = if (model.family == ModelFamily.TRANSDUCER || model.family == ModelFamily.NEMO_TRANSDUCER) transducer else single
            assertEquals(model.id, expected, model.files)
        }
    }

    @Test
    fun oldModelsKeepTheirStoredIdentity() {
        assertEquals(oldLanguages, LegacyModels.all.flatMap { it.languages }.toSet())
        assertEquals("zipformer-vi-30M-int8-2026-02-09", LegacyModels.VI_30M.id)
    }
}
