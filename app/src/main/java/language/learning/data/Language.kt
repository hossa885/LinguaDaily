package language.learning.data

import java.util.Locale

data class Language(val code: String, val name: String)

object Languages {
    private val legacy = mapOf("iw" to "he", "in" to "id", "ji" to "yi")

    /** Hand-picked list of offered languages (ISO 639-1 codes), including Latin. */
    private val offered = setOf(
        "la", "af", "ar", "az", "be", "bg", "bs", "cs", "da", "de", "el", "en", "es", "et",
        "fa", "fi", "fr", "ga", "he", "hi", "hr", "hu", "hy", "id", "it", "ja", "kk", "km",
        "kn", "ko", "lt", "lv", "ne", "nl", "no", "pl", "pt", "ro", "ru", "sk", "sl", "sq",
        "sv", "sw", "tr", "uk", "ur", "zh",
    )

    /** Every offered ISO-639 language known to the device, sorted by English name. */
    val all: List<Language> by lazy {
        Locale.getISOLanguages()
            .map { legacy[it] ?: it }
            .distinct()
            .filter { it in offered }
            .map { Language(it, Locale.Builder().setLanguage(it).build().getDisplayLanguage(Locale.ENGLISH)) }
            .filter { it.name.isNotBlank() && !it.name.equals(it.code, ignoreCase = true) }
            .distinctBy { it.name }
            .sortedBy { it.name }
    }

    fun nameOf(code: String) = all.firstOrNull { it.code == code }?.name ?: code
}
