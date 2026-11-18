package language.learning.data

import android.content.Context
import org.json.JSONArray

/** Tiny SharedPreferences wrapper: chosen language, voice, lesson counter and history. */
class Store(context: Context) {
    private val p = context.applicationContext.getSharedPreferences("lingua", Context.MODE_PRIVATE)

    var language: String?
        get() = p.getString("language", null)
        set(v) = p.edit().putString("language", v).apply()

    var level: Level
        get() = Level.of(p.getString("level", null))
        set(v) = p.edit().putString("level", v.name).apply()

    var register: Register
        get() = Register.of(p.getString("register", null))
        set(v) = p.edit().putString("register", v.name).apply()

    var female: Boolean
        get() = p.getBoolean("female", true)
        set(v) = p.edit().putBoolean("female", v).apply()

    /** Base words (English) already taught, so a word is never taught twice until the whole catalog is used up. */
    var usedWords: Set<String>
        get() = runCatching {
            val arr = JSONArray(p.getString("usedWords", "[]"))
            (0 until arr.length()).map { arr.getString(it) }.toSet()
        }.getOrDefault(emptySet())
        set(v) = p.edit().putString("usedWords", JSONArray(v.toList()).toString()).apply()

    /** The word picked for [dailyDate] at [dailyLevel], so every call on the same day returns the same word. */
    var dailyDate: String?
        get() = p.getString("dailyDate", null)
        set(v) = p.edit().putString("dailyDate", v).apply()

    var dailyLevel: String?
        get() = p.getString("dailyLevel", null)
        set(v) = p.edit().putString("dailyLevel", v).apply()

    var dailyWord: String?
        get() = p.getString("dailyWord", null)
        set(v) = p.edit().putString("dailyWord", v).apply()

    /** Corrupt or unreadable entries are dropped instead of crashing the app on start. */
    fun history(): List<Lesson> = runCatching {
        val arr = JSONArray(p.getString("history", "[]"))
        (0 until arr.length()).mapNotNull { i -> runCatching { Lesson.fromJson(arr.getJSONObject(i)) }.getOrNull() }
    }.getOrDefault(emptyList())

    fun addToHistory(lesson: Lesson): List<Lesson> {
        val list = (history().filterNot { it.key == lesson.key } + lesson).takeLast(MAX_HISTORY)
        val arr = JSONArray().also { a -> list.forEach { a.put(it.toJson()) } }
        p.edit().putString("history", arr.toString()).apply()
        return list
    }

    fun idiomHistory(): List<IdiomRecord> = runCatching {
        val arr = JSONArray(p.getString("idiomHistory", "[]"))
        (0 until arr.length()).mapNotNull { i -> runCatching { IdiomRecord.fromJson(arr.getJSONObject(i)) }.getOrNull() }
    }.getOrDefault(emptyList())

    /** One entry per day and language; a newer one replaces the older. */
    @Synchronized
    fun addIdiom(r: IdiomRecord): List<IdiomRecord> {
        val list = (idiomHistory().filterNot { it.date == r.date && it.lang == r.lang } + r)
            .sortedBy { it.date }.takeLast(MAX_IDIOMS)
        val arr = JSONArray().also { a -> list.forEach { a.put(it.toJson()) } }
        p.edit().putString("idiomHistory", arr.toString()).apply()
        return list
    }

    private companion object {
        const val MAX_IDIOMS = 400
        const val MAX_HISTORY = 200
    }
}
