package language.learning.data

/** CEFR proficiency level the learner picked. */
enum class Level(val label: String) {
    A1("A1 - Beginner"),
    A2("A2 - Elementary"),
    B1("B1 - Intermediate"),
    B2("B2 - Upper intermediate"),
    C1("C1 - Advanced"),
    C2("C2 - Proficient");

    companion object {
        fun of(name: String?) = entries.firstOrNull { it.name == name } ?: A1
    }
}

/** Speech register / style of the sentences the learner wants to practise. */
enum class Register(val label: String) {
    STANDARD("Standard language"),
    COLLOQUIAL("Colloquial / everyday speech"),
    YOUTH("Youth slang"),
    STREET("Street slang"),
    FORMAL("Formal / elevated language");

    companion object {
        fun of(name: String?) = entries.firstOrNull { it.name == name } ?: STANDARD
    }
}
