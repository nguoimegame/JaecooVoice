package com.example.jaecoovoice.engine

/** Which engine a model needs: [TinyAsrEngine] for [TINYASR], a [SherpaSpeechEngine] config for the others ([LegacyModels]). */
enum class ModelFamily { TINYASR, TRANSDUCER, NEMO_TRANSDUCER, SENSE_VOICE, OMNILINGUAL_CTC }

/** What the download is: a tar whose top folder holds the files, or one gzipped file. */
enum class Packing { TAR_BZ2, GZIP }

/**
 * One recognition model: a `.tar.bz2` whose top folder [archiveRoot] holds [files], or with
 * [Packing.GZIP] the single file of [files], gzipped.
 * [language] is the BCP-47 language part (`vi`, `en`…) the model recognizes.
 */
data class VoiceModel(
    val id: String,
    val language: String,
    val label: String,
    val url: String,
    val sha256: String,
    val sizeBytes: Long,
    val archiveRoot: String,
    val files: Set<String>,
    val packing: Packing = Packing.TAR_BZ2,
    /** Archive file name → name under [files], for archives that name the files differently. */
    val archiveNames: Map<String, String> = emptyMap(),
    val family: ModelFamily = ModelFamily.TRANSDUCER,
    /** Other languages this one model also recognizes; it is downloaded and stored once. */
    val otherLanguages: Set<String> = emptySet(),
    /**
     * Asset name of this model's BPE vocabulary (`piece<TAB>score` per line, exported from the model's
     * `bpe.model`). Only a model that has one can bias its decoding with hotwords; see [HotwordVocab].
     */
    val hotwordVocabAsset: String? = null
) {
    val languages: Set<String> get() = setOf(language) + otherLanguages
}

/**
 * The models this build downloads: tinyasr's int4 Zipformers (Apache-2.0), one file each. Adding a language
 * means adding an entry and shipping a new JaecooVoice; the contract with JaecooApp does not change.
 */
object ModelCatalog {

    /** The one file of a tinyasr model, unpacked. */
    const val TZF = "model.tzf"

    /** Pinned to a commit, so the files behind the checksums never change. */
    private const val TINYASR_BASE =
        "https://huggingface.co/TelegramMessenger/TinyASR/resolve/0b8ad96c026b90e3d47e20fa2b3d7b0c87a68239/models/"

    /** Vietnamese. */
    val VI = tinyAsr(
        file = "vi",
        language = "vi",
        label = "TinyASR tiếng Việt",
        sha256 = "57435cb0ccc03aabd571b15fe550dcb5474f7abc75d4e7f541aaa7d5cf6d25fe",
        sizeBytes = 36_794_068L
    )

    /** English and Russian (also Ukrainian, which the app does not offer). */
    val EN_RU = tinyAsr(
        file = "en-ru-uk",
        language = "en",
        label = "TinyASR English, русский",
        sha256 = "5215d4e6c90b9c119f1267862d83833ba5b6ea9c28c5df4ebefe4265e26f2f53",
        sizeBytes = 33_400_935L,
        otherLanguages = setOf("ru")
    )

    /** Spanish, Portuguese and Italian (also English). */
    val ES_PT = tinyAsr(
        file = "en-es-it-pt",
        language = "es",
        label = "TinyASR español, português, italiano",
        sha256 = "7f2dcfcf16abd076769291aff538afa48ae08697c1ec69b90c7b9896f28b2e20",
        sizeBytes = 32_201_841L,
        otherLanguages = setOf("pt", "it")
    )

    /** French and German. */
    val FR = tinyAsr(
        file = "fr-de",
        language = "fr",
        label = "TinyASR français, Deutsch",
        sha256 = "bad824503ae2250abab9004e36e863746e540209e01200a2294314e185a6b226",
        sizeBytes = 32_274_593L,
        otherLanguages = setOf("de")
    )

    /** Mandarin. */
    val ZH = tinyAsr(
        file = "zh",
        language = "zh",
        label = "TinyASR 中文",
        sha256 = "533cd1ccf30fc6f4e0308dfa81f80f0323bacc51a927c1850a24e7a8e176bb59",
        sizeBytes = 37_248_428L
    )

    /** Arabic. */
    val AR = tinyAsr(
        file = "ar",
        language = "ar",
        label = "TinyASR العربية",
        sha256 = "ab77dcb6a17fd2b4b0d0ecf1534f6b1147ab28dbabcd6e5a4c4340bdd5eeb4e3",
        sizeBytes = 31_288_180L
    )

    /** Indonesian (also Malay). */
    val ID = tinyAsr(
        file = "id-ms",
        language = "id",
        label = "TinyASR Indonesia",
        sha256 = "5f4dc3a9a59b4ffbac3dfcef3cbd487c1859cb3967f38c1400e7a85230ae7eac",
        sizeBytes = 31_307_736L
    )

    /** Thai (also Lao). */
    val TH = tinyAsr(
        file = "th-lo",
        language = "th",
        label = "TinyASR ไทย",
        sha256 = "0293cfe94a3a344c308365e348570427d6436f7bcc737da961d69eedc4c2b7d8",
        sizeBytes = 36_804_870L
    )

    /** Kazakh (also Kyrgyz). */
    val KK = tinyAsr(
        file = "kk-ky",
        language = "kk",
        label = "TinyASR қазақша",
        sha256 = "9af0bc3bb49824d7c5e02a9f81118b19d5d8984af75479a8ab18e8e0ccc7bd12",
        sizeBytes = 37_766_858L
    )

    /** Bulgarian, Croatian and Slovenian (also Serbian, Bosnian and Macedonian). */
    val BG_HR_SL = tinyAsr(
        file = "bg-sr-hr-bs-sl-mk",
        language = "bg",
        label = "TinyASR български, hrvatski, slovenščina",
        sha256 = "5a0818f88129b4ca15a6e5684901329a056661d9b8b8025d69ac8bb242d9d189",
        sizeBytes = 36_792_910L,
        otherLanguages = setOf("hr", "sl")
    )

    /** Greek. */
    val EL = tinyAsr(
        file = "el",
        language = "el",
        label = "TinyASR ελληνικά",
        sha256 = "d3f8672c1908d2bcc34c92ee33b32ea89deea0c0e94559b923d5b4a7f3cc2361",
        sizeBytes = 35_845_004L
    )

    /** Hungarian, Finnish and Estonian. */
    val HU_FI_ET = tinyAsr(
        file = "hu-fi-et",
        language = "hu",
        label = "TinyASR magyar, suomi, eesti",
        sha256 = "1a9748a89206e1dd0d34111d36e9c26e6ce81118da9258287601adcaaebca353",
        sizeBytes = 37_774_766L,
        otherLanguages = setOf("fi", "et")
    )

    /** Lithuanian and Latvian. */
    val LT_LV = tinyAsr(
        file = "lt-lv",
        language = "lt",
        label = "TinyASR lietuvių, latviešu",
        sha256 = "908d833e27a77289c20ff114b9567e45836d33eb7b79af037df649906b7d6991",
        sizeBytes = 36_807_639L,
        otherLanguages = setOf("lv")
    )

    /** Dutch, Swedish and Danish (also Norwegian, Icelandic and Afrikaans). */
    val NL_SV_DA = tinyAsr(
        file = "nl-sv-no-da-is-af",
        language = "nl",
        label = "TinyASR Nederlands, svenska, dansk",
        sha256 = "f3953e13b986071c11fc333ae6d9ca973fc0a67e9364fb5203e4ac7082e8d234",
        sizeBytes = 38_278_216L,
        otherLanguages = setOf("sv", "da")
    )

    /** Polish, Czech and Slovak. */
    val PL_CS_SK = tinyAsr(
        file = "pl-cs-sk",
        language = "pl",
        label = "TinyASR polski, čeština, slovenčina",
        sha256 = "66ecf9a7b787e9dc77e8b1eb56357e38f309101ea8c531825b34961f8da891fd",
        sizeBytes = 31_813_763L,
        otherLanguages = setOf("cs", "sk")
    )

    /** Romanian (also Albanian). */
    val RO = tinyAsr(
        file = "ro-sq",
        language = "ro",
        label = "TinyASR română",
        sha256 = "3ded1e7a2330cf38ebabbf1521d90f91ab6f3c32fbf01be009910fc190546d91",
        sizeBytes = 36_809_390L
    )

    val all: List<VoiceModel> = listOf(
        VI, EN_RU, ES_PT, FR, ZH, AR, ID, TH, KK, BG_HR_SL, EL, HU_FI_ET, LT_LV, NL_SV_DA, PL_CS_SK, RO
    )

    fun forLanguage(language: String): VoiceModel? = all.firstOrNull { language in it.languages }

    fun languages(): List<String> = all.flatMap { it.languages }.distinct()

    @Suppress("LongParameterList")
    private fun tinyAsr(
        file: String,
        language: String,
        label: String,
        sha256: String,
        sizeBytes: Long,
        otherLanguages: Set<String> = emptySet()
    ) = VoiceModel(
        id = "tinyasr-$file-2026-12-29",
        language = language,
        label = label,
        url = "$TINYASR_BASE$file.tzf.gz",
        sha256 = sha256,
        sizeBytes = sizeBytes,
        archiveRoot = "",
        files = setOf(TZF),
        packing = Packing.GZIP,
        family = ModelFamily.TINYASR,
        otherLanguages = otherLanguages
    )
}
