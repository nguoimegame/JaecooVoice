package com.example.jaecoovoice.engine

import java.io.File

/** Which model hears a language on this device: the catalog's, or the old one it has not replaced yet. */
object InstalledModels {

    /** The installed model to listen with ([LegacyModels] only while the catalog's is missing), else the one to download. */
    fun forLanguage(filesDir: File, language: String): VoiceModel? {
        val current = ModelCatalog.forLanguage(language)
        if (current != null && ModelStore.isInstalled(filesDir, current)) return current
        return LegacyModels.forLanguage(language)?.takeIf { ModelStore.isInstalled(filesDir, it) } ?: current
    }

    /** Every language some installed model hears. */
    fun languages(filesDir: File): Set<String> = (ModelCatalog.all + LegacyModels.all)
        .filter { ModelStore.isInstalled(filesDir, it) }
        .flatMap { it.languages }
        .toSet()

    /** The model to download when [language] still runs on an old one, else null. */
    fun upgradeFor(filesDir: File, language: String): VoiceModel? {
        val inUse = forLanguage(filesDir, language)?.takeIf { it in LegacyModels.all } ?: return null
        return ModelCatalog.forLanguage(language)?.takeIf { it != inUse }
    }

    fun delete(filesDir: File, language: String) {
        listOfNotNull(ModelCatalog.forLanguage(language), LegacyModels.forLanguage(language)).forEach { ModelStore.delete(filesDir, it) }
    }
}
