package language.learning.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DailyWordTest {
    private val day1 = LocalDate.of(2026, 1, 1)

    @Test
    fun sameDayAndLevelGiveTheSameWord() {
        val (first, state) = DailyWord.resolve(DailyState(), Level.A1, day1)
        val (again, after) = DailyWord.resolve(state, Level.A1, day1)
        assertEquals(first, again)
        assertEquals(state, after)
    }

    @Test
    fun everyNewDayGivesAWordThatWasNeverShown() {
        var state = DailyState()
        val seen = mutableSetOf<String>()
        repeat(60) { d ->
            val (entry, next) = DailyWord.resolve(state, Level.A1, day1.plusDays(d.toLong()))
            assertTrue("${entry.word} repeated on day $d", seen.add(entry.word))
            state = next
        }
    }

    @Test
    fun changingLevelPicksANewWordTheSameDay() {
        val (a1, state) = DailyWord.resolve(DailyState(), Level.A1, day1)
        val (b2, _) = DailyWord.resolve(state, Level.B2, day1)
        assertNotEquals(a1.word, b2.word)
    }

    @Test
    fun startsANewRoundOnlyWhenEveryWordWasUsed() {
        val all = Catalog.entries.map { it.word }.toSet()
        val (entry, state) = DailyWord.resolve(DailyState(used = all), Level.A1, day1)
        assertEquals(setOf(entry.word), state.used)
    }
}
