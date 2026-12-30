package com.example.jaecoovoice.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberWordsTest {

    private fun spell(text: String) = NumberWords.spell(text) { "<$it>" }

    @Test
    fun everyNumberIsSpelled() = assertEquals("Sofia: <12> do <25>, <0>.", spell("Sofia: 12 do 25, 0."))

    @Test
    fun minusBelongsToTheNumberOnlyAtTheStartOfAWord() {
        assertEquals("<-5> stopinja", spell("-5 stopinja"))
        assertEquals("<20>-<25>", spell("20-25"))
        assertEquals("J-<7>", spell("J-7"))
    }

    @Test
    fun longNumbersAreReadDigitByDigit() = assertEquals("<0> <3> <5> <9> <1> <2> <3> <4> <5> <6>", spell("0359123456"))

    @Test
    fun softHyphensAreDropped() = assertEquals("dvadeset", NumberWords.spell("20") { "dva\u00ADdeset" })

    @Test
    fun percentIsAWord() {
        assertEquals("30 процента вероятност", NumberWords.spellPercent("30% вероятност", "bg"))
        assertEquals("30 posto, 40 posto", NumberWords.spellPercent("30 %, 40%", "hr"))
        for (voice in TtsCatalog.all.filter { it.spellNumbers }) {
            assertTrue(voice.id, NumberWords.spellPercent("5%", voice.language).last().isLetter())
        }
    }

    @Test
    fun textWithoutNumbersIsUntouched() = assertEquals("Готово", spell("Готово"))
}
