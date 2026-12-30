package com.example.jaecoovoice.engine

import android.icu.text.MessageFormat
import android.icu.util.ULocale

/** Writes numbers and the percent sign out in words, for TTS models that have no digits ([TtsModel.spellNumbers]). */
object NumberWords {

    private val DIGITS = Regex("""\d+""")

    /** Longer runs (phone numbers, ids) are read digit by digit. */
    private const val MAX_DIGITS = 9

    /** "percent" after a number, for the languages of the models that need this. */
    private val PERCENT = mapOf("bg" to "процента", "et" to "protsenti", "hr" to "posto", "lt" to "procentų")

    fun spell(text: String, language: String): String {
        val format = lazy(LazyThreadSafetyMode.NONE) { MessageFormat("{0,spellout}", ULocale(language)) }
        return spell(spellPercent(text, language)) { format.value.format(arrayOf<Any>(it)) }
    }

    internal fun spellPercent(text: String, language: String): String {
        val word = PERCENT[language] ?: return text
        return PERCENT_SIGN.replace(text, " $word")
    }

    /** [words] turns one number into words. A minus sign right before a number at the start of a word is passed on with it. */
    internal fun spell(text: String, words: (Long) -> String): String = SIGNED.replace(text) { match ->
        val digits = DIGITS.find(match.value)?.value.orEmpty()
        val spelled = if (digits.length > MAX_DIGITS) {
            digits.map { words(it.digitToInt().toLong()) }.joinToString(" ")
        } else {
            words(if (match.value.startsWith('-')) -digits.toLong() else digits.toLong())
        }
        // ICU marks where a long word may be split with soft hyphens.
        spelled.replace("\u00AD", "")
    }

    private val PERCENT_SIGN = Regex("""(?<=\d)[\s\u00A0]*%""")
    private val SIGNED = Regex("""(?<![\p{L}\p{N}])-?\d+|\d+""")
}
