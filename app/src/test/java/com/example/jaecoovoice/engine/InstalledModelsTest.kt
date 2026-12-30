package com.example.jaecoovoice.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class InstalledModelsTest {

    @get:Rule
    val temp = TemporaryFolder()

    private fun install(model: VoiceModel) {
        val dir = ModelStore.dir(temp.root, model).apply { mkdirs() }
        model.files.forEach { File(dir, it).writeText("x") }
    }

    @Test
    fun nothingInstalledMeansTheCatalogModelIsWanted() {
        assertEquals(ModelCatalog.VI, InstalledModels.forLanguage(temp.root, "vi"))
        assertNull(InstalledModels.upgradeFor(temp.root, "vi"))
        assertEquals(emptySet<String>(), InstalledModels.languages(temp.root))
    }

    @Test
    fun anOldModelIsUsedUntilTheNewOneIsThere() {
        install(LegacyModels.VI_30M)
        assertEquals(LegacyModels.VI_30M, InstalledModels.forLanguage(temp.root, "vi"))
        assertEquals(ModelCatalog.VI, InstalledModels.upgradeFor(temp.root, "vi"))
        assertEquals(setOf("vi"), InstalledModels.languages(temp.root))

        install(ModelCatalog.VI)
        assertEquals(ModelCatalog.VI, InstalledModels.forLanguage(temp.root, "vi"))
        assertNull(InstalledModels.upgradeFor(temp.root, "vi"))
    }

    @Test
    fun theOldModelGoesOnceReplacedAndOthersStay() {
        install(LegacyModels.VI_30M)
        install(LegacyModels.EN_SMALL)
        install(ModelCatalog.VI)
        assertEquals(ModelStore.InstallResult.Success, LegacyModels.replaceWith(temp.root, ModelCatalog.VI) {})
        assertFalse(ModelStore.isInstalled(temp.root, LegacyModels.VI_30M))
        assertTrue(ModelStore.isInstalled(temp.root, LegacyModels.EN_SMALL))
    }

    @Test
    fun aNewModelThatDoesNotLoadGivesWayToTheOldOne() {
        install(LegacyModels.VI_30M)
        install(ModelCatalog.VI)
        val result = LegacyModels.replaceWith(temp.root, ModelCatalog.VI) { error("bad model") }
        assertTrue(result is ModelStore.InstallResult.Failed)
        assertEquals(LegacyModels.VI_30M, InstalledModels.forLanguage(temp.root, "vi"))
    }

    @Test
    fun deletingALanguageRemovesBothModels() {
        install(LegacyModels.VI_30M)
        install(ModelCatalog.VI)
        InstalledModels.delete(temp.root, "vi")
        assertEquals(emptySet<String>(), InstalledModels.languages(temp.root))
    }

    private val downloads = mutableListOf<VoiceModel>()

    private fun upgrade(pending: VoiceModel?, unmetered: Boolean) = ModelUpgrade({ pending }, { unmetered }, { model, _ -> downloads += model })

    @Test
    fun anUpgradeDownloadsOncePerProcess() {
        val upgrade = upgrade(ModelCatalog.VI, unmetered = true)
        upgrade.check("vi")
        upgrade.check("vi")
        assertEquals(listOf(ModelCatalog.VI), downloads)
    }

    @Test
    fun noUpgradeOnAMeteredNetworkOrWithoutAnOldModel() {
        upgrade(ModelCatalog.VI, unmetered = false).check("vi")
        upgrade(null, unmetered = true).check("vi")
        assertEquals(emptyList<VoiceModel>(), downloads)
    }
}
