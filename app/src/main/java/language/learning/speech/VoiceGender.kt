package language.learning.speech

enum class Gender { FEMALE, MALE, UNKNOWN }

/** Guesses a TTS voice's gender from its name; Android has no official API for it. */
object VoiceGender {
    private val MALE_VARIANTS = setOf("iol", "iom", "tpd", "frb", "frd", "gbb", "gbd", "dea", "deb", "ese", "esd", "itb", "itd")
    private val FEMALE_VARIANTS = setOf("sfg", "iob", "iog", "tpc", "tpf", "gba", "gbc", "fis", "nfh", "fra", "frc", "esc", "ita", "itc")
    private val SAMSUNG_FEMALE = Regex("smtf\\d")
    private val SAMSUNG_MALE = Regex("smtm\\d")

    /** Gender spelled out in the name/features (or Samsung's SMTf/SMTm codes), else null. */
    fun explicit(name: String, features: Collection<String>): Gender? {
        val n = name.lowercase() + " " + features.joinToString(" ").lowercase()
        return when {
            n.contains("female") -> Gender.FEMALE
            n.contains("male") -> Gender.MALE
            SAMSUNG_FEMALE.containsMatchIn(n) -> Gender.FEMALE
            SAMSUNG_MALE.containsMatchIn(n) -> Gender.MALE
            else -> null
        }
    }

    fun of(name: String, features: Collection<String>): Gender {
        explicit(name, features)?.let { return it }
        // Google TTS names look like "en-us-x-iom-local"; the 3-letter variant code identifies the speaker.
        val n = name.lowercase()
        return when {
            MALE_VARIANTS.any { n.contains("-x-$it-") } -> Gender.MALE
            FEMALE_VARIANTS.any { n.contains("-x-$it-") } -> Gender.FEMALE
            else -> Gender.UNKNOWN
        }
    }
}
