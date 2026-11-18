package language.learning.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PronunciationTest {
    @Test
    fun ignoresCaseAccentsAndPunctuation() {
        assertEquals(100, Pronunciation.similarity("Schön!", "schon"))
        assertEquals(100, Pronunciation.similarity("Hello, how are you?", "hello how are you"))
    }

    @Test
    fun ignoresArabicVowelMarks() {
        assertEquals(100, Pronunciation.similarity("مَرْحَبًا", "مرحبا"))
    }

    @Test
    fun exactMatchPasses() {
        val r = Pronunciation.evaluate("Danke", listOf("Danke"))
        assertTrue(r.correct); assertEquals(100, r.score)
    }

    @Test
    fun differentWordFails() {
        assertFalse(Pronunciation.evaluate("Haus", listOf("Maus")).correct)
        assertFalse(Pronunciation.evaluate("Wasser", listOf("Brot")).correct)
    }

    @Test
    fun usesBestAlternative() {
        val r = Pronunciation.evaluate("Wasser", listOf("Wasa", "Wasser"))
        assertTrue(r.correct); assertEquals("Wasser", r.heard)
    }

    @Test
    fun nothingHeardFails() {
        assertFalse(Pronunciation.evaluate("Wasser", emptyList()).correct)
        assertEquals(0, Pronunciation.similarity("Wasser", ""))
    }
}
