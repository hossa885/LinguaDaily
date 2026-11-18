package language.learning.data

import org.json.JSONObject

/** A fully translated lesson, ready to display, speak and store in the history. */
data class Lesson(
    val id: Int, val lang: String, val langName: String,
    val word: String, val sentence: String,
    val enWord: String, val enSentence: String,
    val deWord: String, val deSentence: String,
    val arWord: String, val arSentence: String,
    val level: String = Level.A1.name, val register: String = Register.STANDARD.name,
) {
    /** Identity in the history: the same entry at another level/register is a different lesson. */
    val key get() = "$lang-$enWord-$level-$register" // independent of id

    fun toJson() = JSONObject().apply {
        put("id", id); put("lang", lang); put("langName", langName)
        put("word", word); put("sentence", sentence)
        put("enWord", enWord); put("enSentence", enSentence)
        put("deWord", deWord); put("deSentence", deSentence)
        put("arWord", arWord); put("arSentence", arSentence)
        put("level", level); put("register", register)
    }

    companion object {
        fun fromJson(o: JSONObject) = Lesson(
            o.getInt("id"), o.getString("lang"), o.getString("langName"),
            o.getString("word"), o.getString("sentence"),
            o.getString("enWord"), o.getString("enSentence"),
            o.getString("deWord"), o.getString("deSentence"),
            o.getString("arWord"), o.getString("arSentence"),
            o.optString("level", Level.A1.name), o.optString("register", Register.STANDARD.name),
        )
    }
}
