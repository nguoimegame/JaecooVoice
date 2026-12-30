package com.example.jaecoovoice.engine

/** How text becomes model tokens. */
enum class TtsFrontend {
    /** Piper: JaecooVoice phonemizes with espeak-ng (EspeakPhonemizer) and passes codepoints. */
    ESPEAK,

    /** sherpa-onnx turns the text into tokens itself (lexicon, or characters for MMS). */
    TEXT
}

/**
 * One downloadable TTS model: a `.tar.bz2` archive containing ONNX model files,
 * tokens, and optional espeak-ng-data or lexicon files.
 */
data class TtsModel(
    val id: String,
    val language: String,
    val label: String,
    val url: String,
    val sizeBytes: Long,
    val archiveRoot: String,
    val modelFile: String,
    val tokensFile: String = "tokens.txt",
    val dataDir: String? = "espeak-ng-data",
    val lexiconFile: String? = null,
    val ruleFsts: String? = null,
    val sampleRate: Int = 22050,
    val sha256: String = "",
    val frontend: TtsFrontend = TtsFrontend.ESPEAK,
    /** espeak-ng voice for [TtsFrontend.ESPEAK]; "" for [TtsFrontend.TEXT]. */
    val espeakVoice: String = "",
    /** The model has no digits among its tokens and would skip them: [NumberWords] writes them out first. */
    val spellNumbers: Boolean = false
)

/**
 * Catalog of offline TTS models for every language [ModelCatalog] recognizes.
 * Models are sourced from official sherpa-onnx releases.
 */
object TtsCatalog {

    private const val ARCHIVE_BASE = "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/"

    val VI_VAIS1000 = TtsModel(
        id = "vits-piper-vi_VN-vais1000-medium",
        language = "vi",
        label = "Piper tiếng Việt (vais1000)",
        url = ARCHIVE_BASE + "vits-piper-vi_VN-vais1000-medium.tar.bz2",
        sizeBytes = 67_154_040L,
        archiveRoot = "vits-piper-vi_VN-vais1000-medium",
        modelFile = "vi_VN-vais1000-medium.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 22050,
        espeakVoice = "vi"
    )

    val EN_LESSAC = TtsModel(
        id = "vits-piper-en_US-lessac-medium",
        language = "en",
        label = "Piper English (lessac)",
        url = ARCHIVE_BASE + "vits-piper-en_US-lessac-medium.tar.bz2",
        sizeBytes = 67_230_653L,
        archiveRoot = "vits-piper-en_US-lessac-medium",
        modelFile = "en_US-lessac-medium.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 22050,
        espeakVoice = "en-us"
    )

    val RU_DMITRI = TtsModel(
        id = "vits-piper-ru_RU-dmitri-medium",
        language = "ru",
        label = "Piper русский (dmitri)",
        url = ARCHIVE_BASE + "vits-piper-ru_RU-dmitri-medium.tar.bz2",
        sizeBytes = 67_188_551L,
        archiveRoot = "vits-piper-ru_RU-dmitri-medium",
        modelFile = "ru_RU-dmitri-medium.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 22050,
        espeakVoice = "ru"
    )

    val ES_SHARVARD = TtsModel(
        id = "vits-piper-es_ES-sharvard-medium",
        language = "es",
        label = "Piper español (sharvard)",
        url = ARCHIVE_BASE + "vits-piper-es_ES-sharvard-medium.tar.bz2",
        sizeBytes = 80_318_184L,
        archiveRoot = "vits-piper-es_ES-sharvard-medium",
        modelFile = "es_ES-sharvard-medium.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 22050,
        espeakVoice = "es"
    )

    val FR_SIWIS = TtsModel(
        id = "vits-piper-fr_FR-siwis-medium",
        language = "fr",
        label = "Piper français (siwis)",
        url = ARCHIVE_BASE + "vits-piper-fr_FR-siwis-medium.tar.bz2",
        sizeBytes = 67_207_459L,
        archiveRoot = "vits-piper-fr_FR-siwis-medium",
        modelFile = "fr_FR-siwis-medium.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 22050,
        espeakVoice = "fr-fr"
    )

    val ZH_AISHELL3 = TtsModel(
        id = "vits-zh-aishell3",
        language = "zh",
        label = "VITS 中文 (aishell3)",
        url = ARCHIVE_BASE + "vits-zh-aishell3.tar.bz2",
        sizeBytes = 146_922_607L,
        archiveRoot = "vits-zh-aishell3",
        modelFile = "vits-aishell3.onnx",
        tokensFile = "tokens.txt",
        dataDir = null,
        lexiconFile = "lexicon.txt",
        ruleFsts = "date.fst,number.fst,phone.fst",
        sampleRate = 22050,
        frontend = TtsFrontend.TEXT
    )

    val AR_KAREEM = TtsModel(
        id = "vits-piper-ar_JO-kareem-low",
        language = "ar",
        label = "Piper العربية (kareem)",
        url = ARCHIVE_BASE + "vits-piper-ar_JO-kareem-low.tar.bz2",
        sizeBytes = 67_117_397L,
        archiveRoot = "vits-piper-ar_JO-kareem-low",
        modelFile = "ar_JO-kareem-low.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 16000,
        espeakVoice = "ar"
    )

    val PT_FABER = TtsModel(
        id = "vits-piper-pt_BR-faber-medium",
        language = "pt",
        label = "Piper português (faber)",
        url = ARCHIVE_BASE + "vits-piper-pt_BR-faber-medium.tar.bz2",
        sizeBytes = 67_183_065L,
        archiveRoot = "vits-piper-pt_BR-faber-medium",
        modelFile = "pt_BR-faber-medium.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 22050,
        espeakVoice = "pt-br"
    )

    val TH_MMS = TtsModel(
        id = "vits-mms-tha",
        language = "th",
        label = "VITS ภาษาไทย (mms)",
        url = ARCHIVE_BASE + "vits-mms-tha.tar.bz2",
        sizeBytes = 107_763_751L,
        archiveRoot = "vits-mms-tha",
        modelFile = "model.onnx",
        tokensFile = "tokens.txt",
        dataDir = null,
        sampleRate = 16000,
        frontend = TtsFrontend.TEXT
    )

    val ID_NEWS = TtsModel(
        id = "vits-piper-id_ID-news_tts-medium",
        language = "id",
        label = "Piper bahasa Indonesia",
        url = ARCHIVE_BASE + "vits-piper-id_ID-news_tts-medium.tar.bz2",
        sizeBytes = 67_243_848L,
        archiveRoot = "vits-piper-id_ID-news_tts-medium",
        modelFile = "id_ID-news_tts-medium.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 22050,
        espeakVoice = "id"
    )

    val KK_ISEKE = TtsModel(
        id = "vits-piper-kk_KZ-iseke-x_low",
        language = "kk",
        label = "Piper қазақша (iseke)",
        url = ARCHIVE_BASE + "vits-piper-kk_KZ-iseke-x_low.tar.bz2",
        sizeBytes = 26_517_675L,
        archiveRoot = "vits-piper-kk_KZ-iseke-x_low",
        modelFile = "kk_KZ-iseke-x_low.onnx",
        tokensFile = "tokens.txt",
        dataDir = "espeak-ng-data",
        sampleRate = 16000,
        espeakVoice = "kk"
    )

    val DE_THORSTEN = TtsModel(
        id = "vits-piper-de_DE-thorsten-medium",
        language = "de",
        label = "Piper Deutsch (thorsten)",
        url = ARCHIVE_BASE + "vits-piper-de_DE-thorsten-medium.tar.bz2",
        sizeBytes = 67_214_254L,
        archiveRoot = "vits-piper-de_DE-thorsten-medium",
        modelFile = "de_DE-thorsten-medium.onnx",
        sampleRate = 22050,
        sha256 = "50487d9c95fdf2191f31d2588569381063ba1591dcd4c7d4bdd30f12b2191714",
        espeakVoice = "de"
    )

    val IT_PAOLA = TtsModel(
        id = "vits-piper-it_IT-paola-medium",
        language = "it",
        label = "Piper italiano (paola)",
        url = ARCHIVE_BASE + "vits-piper-it_IT-paola-medium.tar.bz2",
        sizeBytes = 67_221_173L,
        archiveRoot = "vits-piper-it_IT-paola-medium",
        modelFile = "it_IT-paola-medium.onnx",
        sampleRate = 22050,
        sha256 = "7541f75778afa164e44e34baaef63befad7698595df26a95ca944b63ef1a16b4",
        espeakVoice = "it"
    )

    val NL_RONNIE = TtsModel(
        id = "vits-piper-nl_NL-ronnie-medium",
        language = "nl",
        label = "Piper Nederlands (ronnie)",
        url = ARCHIVE_BASE + "vits-piper-nl_NL-ronnie-medium.tar.bz2",
        sizeBytes = 67_194_164L,
        archiveRoot = "vits-piper-nl_NL-ronnie-medium",
        modelFile = "nl_NL-ronnie-medium.onnx",
        sampleRate = 22050,
        sha256 = "d2cc688abf46054eba1d47b3b1406c742ccf66732cd47998a3ee727c1b96c09f",
        espeakVoice = "nl"
    )

    val SV_NST = TtsModel(
        id = "vits-piper-sv_SE-nst-medium",
        language = "sv",
        label = "Piper svenska (nst)",
        url = ARCHIVE_BASE + "vits-piper-sv_SE-nst-medium.tar.bz2",
        sizeBytes = 67_144_884L,
        archiveRoot = "vits-piper-sv_SE-nst-medium",
        modelFile = "sv_SE-nst-medium.onnx",
        sampleRate = 22050,
        sha256 = "5aed0f5ab75135fc3ba6a4f3567e171d72df753305b08a01ca42f79411587f67",
        espeakVoice = "sv"
    )

    val DA_TALESYNTESE = TtsModel(
        id = "vits-piper-da_DK-talesyntese-medium",
        language = "da",
        label = "Piper dansk (talesyntese)",
        url = ARCHIVE_BASE + "vits-piper-da_DK-talesyntese-medium.tar.bz2",
        sizeBytes = 67_185_257L,
        archiveRoot = "vits-piper-da_DK-talesyntese-medium",
        modelFile = "da_DK-talesyntese-medium.onnx",
        sampleRate = 22050,
        sha256 = "f2e2cbcdb2b21e76f93635b35105d07b37997ace434d7289d04b689a97c19bd0",
        espeakVoice = "da"
    )

    val FI_HARRI = TtsModel(
        id = "vits-piper-fi_FI-harri-medium",
        language = "fi",
        label = "Piper suomi (harri)",
        url = ARCHIVE_BASE + "vits-piper-fi_FI-harri-medium.tar.bz2",
        sizeBytes = 67_205_198L,
        archiveRoot = "vits-piper-fi_FI-harri-medium",
        modelFile = "fi_FI-harri-medium.onnx",
        sampleRate = 22050,
        sha256 = "a7fd608e73983c366a5e0bcd13382e6529a6749f67efc406b5a7f9021e3a8b1d",
        espeakVoice = "fi"
    )

    val ET_CV = TtsModel(
        id = "vits-coqui-et-cv",
        language = "et",
        label = "VITS eesti (Common Voice)",
        url = ARCHIVE_BASE + "vits-coqui-et-cv.tar.bz2",
        sizeBytes = 67_065_273L,
        archiveRoot = "vits-coqui-et-cv",
        modelFile = "model.onnx",
        dataDir = null,
        sampleRate = 22050,
        sha256 = "85fdbcfc518c5a0fc8543206f9c241e211212556351942d0aa6728f721b184ce",
        frontend = TtsFrontend.TEXT,
        spellNumbers = true
    )

    val HU_ANNA = TtsModel(
        id = "vits-piper-hu_HU-anna-medium",
        language = "hu",
        label = "Piper magyar (anna)",
        url = ARCHIVE_BASE + "vits-piper-hu_HU-anna-medium.tar.bz2",
        sizeBytes = 67_167_701L,
        archiveRoot = "vits-piper-hu_HU-anna-medium",
        modelFile = "hu_HU-anna-medium.onnx",
        sampleRate = 22050,
        sha256 = "c67b13e57b71eca19098fe499afc35ebce8f63a0b524017c786af2025821216a",
        espeakVoice = "hu"
    )

    val PL_GOSIA = TtsModel(
        id = "vits-piper-pl_PL-gosia-medium",
        language = "pl",
        label = "Piper polski (gosia)",
        url = ARCHIVE_BASE + "vits-piper-pl_PL-gosia-medium.tar.bz2",
        sizeBytes = 67_211_182L,
        archiveRoot = "vits-piper-pl_PL-gosia-medium",
        modelFile = "pl_PL-gosia-medium.onnx",
        sampleRate = 22050,
        sha256 = "75bd34dcbdc4dd98d763954756b4b34b4208100497c836381542e4d73dcefa9c",
        espeakVoice = "pl"
    )

    val CS_JIRKA = TtsModel(
        id = "vits-piper-cs_CZ-jirka-medium",
        language = "cs",
        label = "Piper čeština (jirka)",
        url = ARCHIVE_BASE + "vits-piper-cs_CZ-jirka-medium.tar.bz2",
        sizeBytes = 67_212_775L,
        archiveRoot = "vits-piper-cs_CZ-jirka-medium",
        modelFile = "cs_CZ-jirka-medium.onnx",
        sampleRate = 22050,
        sha256 = "321aafd83dd89b3d5b2c36c5898e0710d4f472f3c191cb7f73901a89b7f8539f",
        espeakVoice = "cs"
    )

    val SK_LILI = TtsModel(
        id = "vits-piper-sk_SK-lili-medium",
        language = "sk",
        label = "Piper slovenčina (lili)",
        url = ARCHIVE_BASE + "vits-piper-sk_SK-lili-medium.tar.bz2",
        sizeBytes = 67_183_092L,
        archiveRoot = "vits-piper-sk_SK-lili-medium",
        modelFile = "sk_SK-lili-medium.onnx",
        sampleRate = 22050,
        sha256 = "a00dfbca5d34733862a59d9e309f4e94a92fccc9337c2b124de9a241b604fc0d",
        espeakVoice = "sk"
    )

    val EL_RAPUNZELINA = TtsModel(
        id = "vits-piper-el_GR-rapunzelina-low",
        language = "el",
        label = "Piper ελληνικά (rapunzelina)",
        url = ARCHIVE_BASE + "vits-piper-el_GR-rapunzelina-low.tar.bz2",
        sizeBytes = 67_105_521L,
        archiveRoot = "vits-piper-el_GR-rapunzelina-low",
        modelFile = "el_GR-rapunzelina-low.onnx",
        sampleRate = 16000,
        sha256 = "bb868070a9ba0d7220b3d7c9291a998c2f60accdb73525bd63b8751b86dd4839",
        espeakVoice = "el"
    )

    val LV_AIVARS = TtsModel(
        id = "vits-piper-lv_LV-aivars-medium",
        language = "lv",
        label = "Piper latviešu (aivars)",
        url = ARCHIVE_BASE + "vits-piper-lv_LV-aivars-medium.tar.bz2",
        sizeBytes = 67_196_173L,
        archiveRoot = "vits-piper-lv_LV-aivars-medium",
        modelFile = "lv_LV-aivars-medium.onnx",
        sampleRate = 22050,
        sha256 = "a0df58c9924761e201ef75d82473b90bde32c5372267e9b4c628fdd267cf2508",
        espeakVoice = "lv"
    )

    val LT_CV = TtsModel(
        id = "vits-coqui-lt-cv",
        language = "lt",
        label = "VITS lietuvių (Common Voice)",
        url = ARCHIVE_BASE + "vits-coqui-lt-cv.tar.bz2",
        sizeBytes = 67_056_512L,
        archiveRoot = "vits-coqui-lt-cv",
        modelFile = "model.onnx",
        dataDir = null,
        sampleRate = 22050,
        sha256 = "51d82dbcdf4bf24cb74c28b62c72ca1108a0663728516f72e915e42c079ba504",
        frontend = TtsFrontend.TEXT,
        spellNumbers = true
    )

    val RO_MIHAI = TtsModel(
        id = "vits-piper-ro_RO-mihai-medium",
        language = "ro",
        label = "Piper română (mihai)",
        url = ARCHIVE_BASE + "vits-piper-ro_RO-mihai-medium.tar.bz2",
        sizeBytes = 67_182_137L,
        archiveRoot = "vits-piper-ro_RO-mihai-medium",
        modelFile = "ro_RO-mihai-medium.onnx",
        sampleRate = 22050,
        sha256 = "cfbee3cdc25cf063339f69e189f4d93cc3be6610d267567537323ced3cf87f4d",
        espeakVoice = "ro"
    )

    val BG_CV = TtsModel(
        id = "vits-coqui-bg-cv",
        language = "bg",
        label = "VITS български (Common Voice)",
        url = ARCHIVE_BASE + "vits-coqui-bg-cv.tar.bz2",
        sizeBytes = 67_042_012L,
        archiveRoot = "vits-coqui-bg-cv",
        modelFile = "model.onnx",
        dataDir = null,
        sampleRate = 22050,
        sha256 = "fa690d739e2f1e331261a1372d12c726d1f9ac58874bf3cbc4dfd8c95d8c4606",
        frontend = TtsFrontend.TEXT,
        spellNumbers = true
    )

    val HR_CV = TtsModel(
        id = "vits-coqui-hr-cv",
        language = "hr",
        label = "VITS hrvatski (Common Voice)",
        url = ARCHIVE_BASE + "vits-coqui-hr-cv.tar.bz2",
        sizeBytes = 67_071_025L,
        archiveRoot = "vits-coqui-hr-cv",
        modelFile = "model.onnx",
        dataDir = null,
        sampleRate = 22050,
        sha256 = "c6674d678545297484637a0eef3059cd1e16b091d2fb98bbc09331888f41dcab",
        frontend = TtsFrontend.TEXT,
        spellNumbers = true
    )

    val SL_ARTUR = TtsModel(
        id = "vits-piper-sl_SI-artur-medium",
        language = "sl",
        label = "Piper slovenščina (artur)",
        url = ARCHIVE_BASE + "vits-piper-sl_SI-artur-medium.tar.bz2",
        sizeBytes = 67_025_668L,
        archiveRoot = "vits-piper-sl_SI-artur-medium",
        modelFile = "sl_SI-artur-medium.onnx",
        sampleRate = 22050,
        sha256 = "df805f31c4513864edebf7e287cf0b54d72788fc661ed73f88dc4e5aabc5efd5",
        espeakVoice = "sl"
    )

    val all: List<TtsModel> = listOf(
        VI_VAIS1000,
        EN_LESSAC,
        RU_DMITRI,
        ES_SHARVARD,
        FR_SIWIS,
        ZH_AISHELL3,
        AR_KAREEM,
        PT_FABER,
        TH_MMS,
        ID_NEWS,
        KK_ISEKE,
        DE_THORSTEN,
        IT_PAOLA,
        NL_RONNIE,
        SV_NST,
        DA_TALESYNTESE,
        FI_HARRI,
        ET_CV,
        HU_ANNA,
        PL_GOSIA,
        CS_JIRKA,
        SK_LILI,
        EL_RAPUNZELINA,
        LV_AIVARS,
        LT_CV,
        RO_MIHAI,
        BG_CV,
        HR_CV,
        SL_ARTUR
    )

    fun forLanguage(language: String): TtsModel? = all.firstOrNull { it.language == language }

    fun languages(): List<String> = all.map { it.language }
}
