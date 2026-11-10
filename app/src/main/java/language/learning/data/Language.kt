package language.learning.data

import java.util.Locale

data class Language(val code: String, val name: String)

object Languages {
    private val legacy = mapOf("iw" to "he", "in" to "id", "ji" to "yi")

    /** Every ISO-639 language known to the device, sorted by English name. */
    val all: List<Language> by lazy {
        Locale.getISOLanguages()
            .map { legacy[it] ?: it }
            .distinct()
            .map { Language(it, Locale.Builder().setLanguage(it).build().getDisplayLanguage(Locale.ENGLISH)) }
            .filter { it.name.isNotBlank() && !it.name.equals(it.code, ignoreCase = true) }
            .distinctBy { it.name }
            .sortedBy { it.name }
    }

    fun nameOf(code: String) = all.firstOrNull { it.code == code }?.name ?: code
}
