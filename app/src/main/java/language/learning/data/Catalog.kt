package language.learning.data

/** One lesson: English word + sentence, with bundled German and Arabic translations. */
data class Entry(
    val word: String, val sentence: String,
    val deWord: String, val deSentence: String,
    val arWord: String, val arSentence: String,
)

object Catalog {
    val entries = listOf(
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
    )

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
    }
}
