package language.learning.data

import java.time.LocalDate

/** What is remembered between days: today's pick and every word taught so far. */
data class DailyState(
    val date: String? = null,
    val level: String? = null,
    val word: String? = null,
    val used: Set<String> = emptySet(),
)

/** Chooses exactly one new word per day and remembers it, so words do not repeat. */
object DailyWord {
    /** Pure decision: returns today's word and the state to remember. Same day and level give the same word. */
    fun resolve(state: DailyState, level: Level, date: LocalDate): Pair<Entry, DailyState> {
        if (state.date == date.toString() && state.level == level.name) {
            Catalog.entries.firstOrNull { it.word == state.word }?.let { return it to state }
        }
        var used = state.used
        if (Catalog.entries.all { it.word in used }) used = emptySet() // everything seen: start a new round
        val entry = Catalog.pickNext(level, used)
        return entry to DailyState(date.toString(), level.name, entry.word, used + entry.word)
    }

    /** Today's word. The first call of a day picks a never-shown word; later calls return the same one. */
    @Synchronized
    fun forDate(store: Store, date: LocalDate): Entry {
        val before = DailyState(store.dailyDate, store.dailyLevel, store.dailyWord, store.usedWords)
        val (entry, after) = resolve(before, store.level, date)
        if (after != before) {
            store.usedWords = after.used
            store.dailyDate = after.date
            store.dailyLevel = after.level
            store.dailyWord = after.word
        }
        return entry
    }
}
