package language.learning.data

/** One lesson: English word + sentence, with bundled German and Arabic translations. */
data class Entry(
    val word: String, val sentence: String,
    val deWord: String, val deSentence: String,
    val arWord: String, val arSentence: String,
    val level: Level = Level.A1,
)

object Catalog {
    /** The first entries of `basic` are A1, the rest A2. */
    private const val A1_ENTRY_COUNT = 12

    private val basic = listOf(
        Entry("Hello", "Hello, how are you today?", "Hallo", "Hallo, wie geht es dir heute?", "مرحبا", "مرحبا، كيف حالك اليوم؟"),
        Entry("Thank you", "Thank you very much for your help.", "Danke", "Vielen Dank für deine Hilfe.", "شكرا", "شكرا جزيلا على مساعدتك."),
        Entry("Please", "Could you please help me?", "Bitte", "Könntest du mir bitte helfen?", "من فضلك", "هل يمكنك مساعدتي من فضلك؟"),
        Entry("Water", "I would like a glass of water.", "Wasser", "Ich möchte ein Glas Wasser.", "ماء", "أريد كوبا من الماء."),
        Entry("Friend", "She is my best friend.", "Freund", "Sie ist meine beste Freundin.", "صديق", "هي أفضل صديقة لي."),
        Entry("Family", "I love spending time with my family.", "Familie", "Ich verbringe gern Zeit mit meiner Familie.", "عائلة", "أحب قضاء الوقت مع عائلتي."),
        Entry("Home", "I am going home now.", "Zuhause", "Ich gehe jetzt nach Hause.", "بيت", "أنا ذاهب إلى البيت الآن."),
        Entry("Food", "The food here is delicious.", "Essen", "Das Essen hier ist köstlich.", "طعام", "الطعام هنا لذيذ."),
        Entry("Love", "Love makes the world beautiful.", "Liebe", "Liebe macht die Welt schön.", "حب", "الحب يجعل العالم جميلا."),
        Entry("Time", "What time is it?", "Zeit", "Wie spät ist es?", "وقت", "كم الساعة الآن؟"),
        Entry("Book", "I am reading an interesting book.", "Buch", "Ich lese ein interessantes Buch.", "كتاب", "أنا أقرأ كتابا مثيرا للاهتمام."),
        Entry("Morning", "Good morning, I hope you slept well.", "Morgen", "Guten Morgen, ich hoffe, du hast gut geschlafen.", "صباح", "صباح الخير، آمل أنك نمت جيدا."),
        Entry("Night", "Good night and sweet dreams.", "Nacht", "Gute Nacht und süße Träume.", "ليل", "تصبح على خير وأحلام سعيدة."),
        Entry("Beautiful", "The sunset is so beautiful tonight.", "Schön", "Der Sonnenuntergang ist heute Abend so schön.", "جميل", "غروب الشمس جميل جدا الليلة."),
        Entry("Happy", "I am very happy to see you.", "Glücklich", "Ich freue mich sehr, dich zu sehen.", "سعيد", "أنا سعيد جدا برؤيتك."),
        Entry("Work", "I start work at nine o'clock.", "Arbeit", "Ich beginne um neun Uhr mit der Arbeit.", "عمل", "أبدأ العمل في الساعة التاسعة."),
        Entry("City", "This city is full of life.", "Stadt", "Diese Stadt ist voller Leben.", "مدينة", "هذه المدينة مليئة بالحياة."),
        Entry("Street", "Is this street safe at night?", "Straße", "Ist diese Straße nachts sicher?", "شارع", "هل هذا الشارع آمن في الليل؟"),
        Entry("Money", "How much money do you need?", "Geld", "Wie viel Geld brauchst du?", "مال", "كم من المال تحتاج؟"),
        Entry("Help", "I need help with my luggage.", "Hilfe", "Ich brauche Hilfe mit meinem Gepäck.", "مساعدة", "أحتاج إلى مساعدة في حقائبي."),
        Entry("Sun", "The sun is shining today.", "Sonne", "Die Sonne scheint heute.", "شمس", "الشمس مشرقة اليوم."),
        Entry("Coffee", "I drink coffee every morning.", "Kaffee", "Ich trinke jeden Morgen Kaffee.", "قهوة", "أشرب القهوة كل صباح."),
        Entry("Travel", "I want to travel around the world.", "Reisen", "Ich möchte um die Welt reisen.", "سفر", "أريد أن أسافر حول العالم."),
        Entry("Dream", "Follow your dreams and never give up.", "Traum", "Folge deinen Träumen und gib nie auf.", "حلم", "اتبع أحلامك ولا تستسلم أبدا."),
    ).mapIndexed { i, e -> e.copy(level = if (i < A1_ENTRY_COUNT) Level.A1 else Level.A2) }

    private val advanced = listOf(
        Entry("Opportunity", "I see a great opportunity in this project.", "Gelegenheit", "Ich sehe in diesem Projekt eine große Chance.", "فرصة", "أرى فرصة كبيرة في هذا المشروع.", Level.B1),
        Entry("Experience", "Travelling gave me a lot of experience.", "Erfahrung", "Das Reisen hat mir viel Erfahrung gegeben.", "خبرة", "أعطاني السفر خبرة كبيرة.", Level.B1),
        Entry("Responsibility", "Taking responsibility is part of growing up.", "Verantwortung", "Verantwortung zu übernehmen gehört zum Erwachsenwerden.", "مسؤولية", "تحمل المسؤولية جزء من النضج.", Level.B2),
        Entry("Environment", "We must protect the environment for future generations.", "Umwelt", "Wir müssen die Umwelt für künftige Generationen schützen.", "بيئة", "يجب أن نحمي البيئة للأجيال القادمة.", Level.B2),
        Entry("Reluctant", "He was reluctant to accept the offer.", "Zögerlich", "Er zögerte, das Angebot anzunehmen.", "متردد", "كان مترددا في قبول العرض.", Level.C1),
        Entry("Consequence", "Every decision has a consequence.", "Konsequenz", "Jede Entscheidung hat eine Konsequenz.", "عاقبة", "لكل قرار عاقبة.", Level.C1),
        Entry("Ephemeral", "Fame can be ephemeral and fleeting.", "Flüchtig", "Ruhm kann vergänglich und flüchtig sein.", "زائل", "الشهرة قد تكون زائلة وعابرة.", Level.C2),
        Entry("Resilience", "Her resilience in hardship inspired everyone.", "Widerstandsfähigkeit", "Ihre Widerstandsfähigkeit in schweren Zeiten inspirierte alle.", "صمود", "صمودها في الشدائد ألهم الجميع.", Level.C2),
    )

    val entries = basic + advanced + MoreWords.entries

    /**
     * Lessons for a level: the level itself plus the one below it (so B1 repeats some A2 material).
     * Falls back to everything if a level has no entries.
     */
    fun pool(level: Level): List<Entry> =
        entries.filter { it.level == level || it.level.ordinal == level.ordinal - 1 }.ifEmpty { entries }

    /**
     * The next word to teach: the first word of the level's own pool that was never shown, then unseen words
     * from the nearest other levels. Only when every word has been shown does it start over from the pool.
     */
    fun pickNext(level: Level, used: Set<String>): Entry {
        val own = pool(level)
        own.firstOrNull { it.word !in used }?.let { return it }
        entries.filter { it.word !in used }
            .minByOrNull { kotlin.math.abs(it.level.ordinal - level.ordinal) }?.let { return it }
        return own.first()
    }

    /** Register-specific English (word, sentence) for some entries; others fall back to standard. */
    private val variants: Map<String, Map<Register, Pair<String, String>>> = mapOf(
        "Hello" to mapOf(
            Register.COLLOQUIAL to ("Hey" to "Hey, how's it going?"),
            Register.YOUTH to ("Yo" to "Yo, what's up?"),
            Register.STREET to ("Wassup" to "Wassup, you good?"),
            Register.FORMAL to ("Good day" to "Good day, I trust you are well."),
        ),
        "Thank you" to mapOf(
            Register.COLLOQUIAL to ("Thanks" to "Thanks a lot for the help."),
            Register.YOUTH to ("Big thanks" to "Big thanks, you're the best!"),
            Register.STREET to ("Appreciate it" to "Appreciate it, bro, you got my back."),
            Register.FORMAL to ("Much obliged" to "I am most grateful for your assistance."),
        ),
        "Money" to mapOf(
            Register.COLLOQUIAL to ("Cash" to "How much cash do you need?"),
            Register.YOUTH to ("Dough" to "I'm broke, can you lend me some dough?"),
            Register.STREET to ("Bucks" to "Got any bucks on you?"),
            Register.FORMAL to ("Funds" to "How much funding do you require?"),
        ),
        "Friend" to mapOf(
            Register.COLLOQUIAL to ("Mate" to "She's my best mate."),
            Register.YOUTH to ("Bestie" to "She's literally my bestie."),
            Register.STREET to ("Homie" to "He's my homie from the block."),
            Register.FORMAL to ("Companion" to "She is my most trusted companion."),
        ),
        "Food" to mapOf(
            Register.COLLOQUIAL to ("Grub" to "The grub here is great."),
            Register.YOUTH to ("Snacks" to "The food here slaps."),
            Register.STREET to ("Eats" to "Best eats in the hood."),
            Register.FORMAL to ("Cuisine" to "The cuisine here is exquisite."),
        ),
        "Happy" to mapOf(
            Register.COLLOQUIAL to ("Chuffed" to "I'm really chuffed to see you."),
            Register.YOUTH to ("Hyped" to "I'm so hyped to see you!"),
            Register.STREET to ("Stoked" to "Stoked to see you, fam."),
            Register.FORMAL to ("Delighted" to "I am delighted to make your acquaintance."),
        ),
        "Help" to mapOf(
            Register.COLLOQUIAL to ("A hand" to "Can you give me a hand with my bags?"),
            Register.YOUTH to ("Backup" to "I need backup with my bags."),
            Register.STREET to ("A favor" to "Do me a solid with my bags."),
            Register.FORMAL to ("Assistance" to "I require assistance with my luggage."),
        ),
    )

    /** English (word, sentence) of an entry in the requested register. */
    fun textFor(e: Entry, register: Register): Pair<String, String> =
        variants[e.word]?.get(register) ?: (e.word to e.sentence)

    /** The register that is really applied to an entry: its own if a variant exists, else STANDARD. */
    fun effectiveRegister(e: Entry, register: Register): Register =
        if (variants[e.word]?.containsKey(register) == true) register else Register.STANDARD

    /** English text -> (German, Arabic), for both words and sentences. */
    private val bundled: Map<String, Pair<String, String>> = buildMap {
        this@Catalog.entries.forEach {
            put(it.word, it.deWord to it.arWord)
            put(it.sentence, it.deSentence to it.arSentence)
        }
    }

    fun bundledTranslation(english: String, lang: String): String? = when (lang) {
        "de" -> bundled[english]?.first
        "ar" -> bundled[english]?.second
        else -> null
    }?.takeIf { it.isNotBlank() } // extra words have no bundled German/Arabic: they are translated online
}
