package language.learning.data

import org.json.JSONObject
import java.time.LocalDate

/** An English idiom with a plain-language explanation of what it means. */
data class Idiom(val text: String, val meaning: String)

/** An idiom the user has received, with its translation into the language that was selected that day. */
data class IdiomRecord(
    val date: String, // ISO yyyy-MM-dd
    val lang: String,
    val text: String, val meaning: String,
    val tText: String, val tMeaning: String,
) {
    val month get() = date.take(7) // yyyy-MM

    fun toJson() = JSONObject().apply {
        put("date", date); put("lang", lang); put("text", text); put("meaning", meaning)
        put("tText", tText); put("tMeaning", tMeaning)
    }

    companion object {
        fun fromJson(o: JSONObject) = IdiomRecord(
            o.getString("date"), o.getString("lang"), o.getString("text"), o.getString("meaning"),
            o.getString("tText"), o.getString("tMeaning"),
        )
    }
}

object Idioms {
    private val all = listOf(
        Idiom("Break the ice", "To make people feel more relaxed when they first meet."),
        Idiom("Piece of cake", "Something that is very easy to do."),
        Idiom("Once in a blue moon", "Something that happens very rarely."),
        Idiom("Hit the nail on the head", "To describe exactly what is causing a problem."),
        Idiom("Under the weather", "Feeling slightly ill."),
        Idiom("Spill the beans", "To reveal a secret by accident."),
        Idiom("Let the cat out of the bag", "To tell a secret without meaning to."),
        Idiom("Bite the bullet", "To do something difficult or unpleasant that cannot be avoided."),
        Idiom("Cost an arm and a leg", "To be very expensive."),
        Idiom("Break a leg", "Good luck!"),
        Idiom("The ball is in your court", "It is your turn to make a decision or take action."),
        Idiom("Better late than never", "It is better to do something late than not at all."),
        Idiom("Actions speak louder than words", "What you do matters more than what you say."),
        Idiom("Kill two birds with one stone", "To solve two problems with a single action."),
        Idiom("Beat around the bush", "To avoid talking about the main point."),
        Idiom("Call it a day", "To stop working on something for the day."),
        Idiom("Get out of hand", "To become difficult to control."),
        Idiom("Hit the sack", "To go to bed."),
        Idiom("In the same boat", "In the same difficult situation as others."),
        Idiom("Jump on the bandwagon", "To join something because it is popular."),
        Idiom("Miss the boat", "To miss an opportunity."),
        Idiom("On the ball", "Quick to understand and react to things."),
        Idiom("Pull someone's leg", "To joke with someone by telling them something untrue."),
        Idiom("See eye to eye", "To agree with someone completely."),
        Idiom("The best of both worlds", "To enjoy the advantages of two different things at once."),
        Idiom("Throw in the towel", "To give up."),
        Idiom("Time flies", "Time seems to pass very quickly."),
        Idiom("A blessing in disguise", "Something that seems bad at first but turns out to be good."),
        Idiom("Every cloud has a silver lining", "There is something good even in a bad situation."),
        Idiom("Speak of the devil", "Said when the person you were just talking about appears."),
        Idiom("A dime a dozen", "Very common and easy to find."),
        Idiom("Add insult to injury", "To make a bad situation even worse."),
        Idiom("Barking up the wrong tree", "Looking for something in the wrong place."),
        Idiom("Burn the midnight oil", "To work late into the night."),
        Idiom("Cut corners", "To do something in the cheapest or easiest way, often with a worse result."),
        Idiom("Cry over spilled milk", "To be upset about something that cannot be changed."),
        Idiom("Don't count your chickens before they hatch", "Don't rely on something good before it has actually happened."),
        Idiom("Get your act together", "To start behaving in a more organised and sensible way."),
        Idiom("Give someone the cold shoulder", "To deliberately ignore someone."),
        Idiom("Go the extra mile", "To make more effort than is expected."),
        Idiom("Hang in there", "Don't give up, keep going."),
        Idiom("It's raining cats and dogs", "It is raining very heavily."),
        Idiom("Keep an eye on", "To watch something or someone carefully."),
        Idiom("Last straw", "The final problem that makes you lose your patience."),
        Idiom("Let sleeping dogs lie", "Don't disturb a situation that is calm."),
        Idiom("Make a long story short", "To tell something using fewer words."),
        Idiom("No pain, no gain", "You must work hard to achieve something."),
        Idiom("On thin ice", "In a risky situation."),
        Idiom("Out of the blue", "Completely unexpectedly."),
        Idiom("Play it by ear", "To decide what to do as things happen."),
        Idiom("Put all your eggs in one basket", "To risk everything on a single plan."),
        Idiom("Rain on someone's parade", "To spoil someone's plans or happiness."),
        Idiom("Rule of thumb", "A practical guideline that is not exact."),
        Idiom("Sit on the fence", "To avoid choosing a side."),
        Idiom("Take it with a grain of salt", "Don't believe it completely."),
        Idiom("The elephant in the room", "An obvious problem that nobody wants to talk about."),
        Idiom("The tip of the iceberg", "A small visible part of a much larger problem."),
        Idiom("Through thick and thin", "In both good times and bad times."),
        Idiom("Turn over a new leaf", "To start behaving in a better way."),
        Idiom("When pigs fly", "Something that will never happen."),
        Idiom("You can't judge a book by its cover", "Don't decide about someone or something by appearance only."),
        Idiom("Your guess is as good as mine", "I have no idea either."),
    )

    /** Idioms per month block; consecutive months use different blocks so each month feels new. */
    private const val DAYS_PER_BLOCK = 31

    /** The idiom for a given day. Each month starts a fresh block of the list, and every day within it is different. */
    fun of(date: LocalDate = LocalDate.now()): Idiom {
        val month = date.year * 12 + date.monthValue
        return all[(month * DAYS_PER_BLOCK + date.dayOfMonth - 1) % all.size]
    }

    val size get() = all.size
}
