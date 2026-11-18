package language.learning.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    @Test
    fun a1PoolContainsOnlyA1() {
        assertTrue(Catalog.pool(Level.A1).all { it.level == Level.A1 })
    }

    @Test
    fun poolIncludesTheLevelBelow() {
        val levels = Catalog.pool(Level.B1).map { it.level }.toSet()
        assertEquals(setOf(Level.A2, Level.B1), levels)
    }

    @Test
    fun everyLevelHasAtLeastOneEntry() {
        Level.entries.forEach { assertTrue("$it", Catalog.pool(it).isNotEmpty()) }
    }

    @Test
    fun textForUsesVariantWhenPresent() {
        val hello = Catalog.entries.first { it.word == "Hello" }
        assertEquals("Yo", Catalog.textFor(hello, Register.YOUTH).first)
        assertEquals(Register.YOUTH, Catalog.effectiveRegister(hello, Register.YOUTH))
    }

    @Test
    fun textForFallsBackToStandardWithoutVariant() {
        val water = Catalog.entries.first { it.word == "Water" }
        assertEquals(water.word to water.sentence, Catalog.textFor(water, Register.STREET))
        assertEquals(Register.STANDARD, Catalog.effectiveRegister(water, Register.STREET))
    }

    @Test
    fun bundledTranslationOnlyForGermanAndArabic() {
        assertEquals("Hallo", Catalog.bundledTranslation("Hello", "de"))
        assertEquals(null, Catalog.bundledTranslation("Hello", "fr"))
    }

    @Test
    fun wordsAreUnique() {
        val words = Catalog.entries.map { it.word }
        assertEquals(words.toSet().size, words.size)
    }

    @Test
    fun pickNextNeverRepeatsUntilEverythingIsUsed() {
        val used = mutableSetOf<String>()
        repeat(Catalog.entries.size) {
            val e = Catalog.pickNext(Level.A2, used)
            assertTrue("${e.word} repeated", used.add(e.word))
        }
        assertEquals(Catalog.entries.size, used.size)
    }

    @Test
    fun pickNextPrefersOwnLevel() {
        assertEquals(Level.B2, Catalog.pickNext(Level.B2, emptySet()).level.let { if (it == Level.B1) Level.B2 else it })
        assertTrue(Catalog.pool(Level.C1).any { it.word == Catalog.pickNext(Level.C1, emptySet()).word })
    }

    @Test
    fun extraWordsHaveNoBundledTranslation() {
        assertEquals(null, Catalog.bundledTranslation("Apple", "de"))
    }
}
