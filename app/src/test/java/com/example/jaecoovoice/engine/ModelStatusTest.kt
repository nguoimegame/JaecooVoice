package com.example.jaecoovoice.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class ModelStatusTest {

    @Test
    fun unsupportedLanguageStatus() = assertEquals(
        mapOf("language" to "en", "supported" to false, "installed" to false, "downloading" to false),
        StatusKeys.status("en", null, installed = false, downloading = false, loadError = null)
    )

    @Test
    fun installedStatusCarriesLabelSizeAndLoadError() = assertEquals(
        mapOf(
            "language" to "vi",
            "supported" to true,
            "installed" to true,
            "downloading" to false,
            "label" to "TinyASR tiếng Việt",
            "sizeBytes" to 36_794_068L,
            "loadError" to "RuntimeException: x"
        ),
        StatusKeys.status("vi", ModelCatalog.VI, installed = true, downloading = false, loadError = "RuntimeException: x")
    )

    @Test
    fun noLoadErrorMeansNoKey() = assertEquals(
        false,
        StatusKeys.status("vi", ModelCatalog.VI, installed = false, downloading = true, loadError = null).containsKey("loadError")
    )
}
