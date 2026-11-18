package language.learning.data

import java.text.Normalizer

/** Outcome of comparing what the learner said with what they should have said. */
data class PronunciationResult(val score: Int, val correct: Boolean, val heard: String)

/**
 * Scores a spoken attempt. The speech recognizer returns what it understood; the closer that is to the expected
 * text, the better the pronunciation was.
 */
object Pronunciation {
    const val PASS_SCORE = 80

    /** Lower case, no accents/vowel marks/punctuation, unified Arabic letter forms, single spaces. */
    fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD)
        return decomposed
            .filterNot { Character.getType(it) == Character.NON_SPACING_MARK.toInt() } // accents and Arabic harakat
            .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي').replace('ة', 'ه')
            .map { if (it.isLetterOrDigit()) it else ' ' }
            .joinToString("")
            .trim()
            .replace(Regex("\\s+"), " ")
    }

    /** 0..100: how similar the two texts are after normalizing (100 = identical). */
    fun similarity(expected: String, heard: String): Int {
        val a = normalize(expected)
        val b = normalize(heard)
        if (a.isEmpty() || b.isEmpty()) return 0
        val longest = maxOf(a.length, b.length)
        return ((1.0 - editDistance(a, b).toDouble() / longest) * 100).toInt()
    }

    /** Uses the best of the recognizer's alternatives. */
    fun evaluate(expected: String, alternatives: List<String>): PronunciationResult {
        if (alternatives.isEmpty()) return PronunciationResult(0, false, "")
        val best = alternatives.maxByOrNull { similarity(expected, it) }!!
        val score = similarity(expected, best)
        return PronunciationResult(score, score >= PASS_SCORE, best)
    }

    private fun editDistance(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1)
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(cur[j - 1] + 1, prev[j] + 1, prev[j - 1] + cost)
            }
            prev = cur
        }
        return prev[b.length]
    }
}
