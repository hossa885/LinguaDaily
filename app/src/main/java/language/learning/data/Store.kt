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

    /** Index of the lesson currently "due". Advanced by every notification. */
    var counter: Int
        get() = p.getInt("counter", 0)
        set(v) = p.edit().putInt("counter", v).apply()

    fun history(): List<Lesson> {
        val arr = JSONArray(p.getString("history", "[]"))
        return (0 until arr.length()).map { Lesson.fromJson(arr.getJSONObject(it)) }
    }

    fun addToHistory(lesson: Lesson): List<Lesson> {
        val list = history().filterNot { it.key == lesson.key } + lesson
        val arr = JSONArray().also { a -> list.forEach { a.put(it.toJson()) } }
        p.edit().putString("history", arr.toString()).apply()
        return list
    }
}
