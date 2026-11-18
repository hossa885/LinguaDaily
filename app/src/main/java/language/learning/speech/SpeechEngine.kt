package language.learning.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

data class Step(val text: String, val lang: String)

/**
 * Plays a list of (text, language) steps one after another using Android TextToSpeech,
 * switching language per step. Optionally loops until stop() is called.
 */
class SpeechEngine(
    context: Context,
    private val onMissingVoice: (String) -> Unit = {},
    private val onPlaying: (Boolean) -> Unit,
) {
    private val main = Handler(Looper.getMainLooper())
    private val warned = mutableSetOf<String>()
    private var spokenInPass = false
    @Volatile private var ready = false
    private var token = 0
    var female = true

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
    }

    private var steps: List<Step> = emptyList()
    private var loop = false

    init {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = advance(utteranceId)
            override fun onDone(utteranceId: String?) = advance(utteranceId)
        })
    }

    private fun advance(id: String?) {
        val parts = id?.split(":")?.map { it.toIntOrNull() ?: -1 } ?: return
        if (parts.size != 2) return
        val (t, i) = parts
        main.post {
            if (t != token) return@post
            main.postDelayed({ if (t == token) run(i + 1) }, if (i + 1 >= steps.size) 1400L else 350L)
        }
    }

    fun play(steps: List<Step>, loop: Boolean) {
        if (!ready) return
        stop()
        this.steps = steps
        this.loop = loop
        spokenInPass = false
        warned.clear()
        onPlaying(true)
        run(0)
    }

    private fun run(index: Int) {
        if (index >= steps.size) {
            // Only loop again if this pass actually spoke something; otherwise we would recurse forever.
            if (loop && spokenInPass) {
                spokenInPass = false
                run(0)
            } else {
                onPlaying(false)
            }
            return
        }
        val step = steps[index]
        val locale = Locale.Builder().setLanguage(step.lang).build()
        val avail = tts.setLanguage(locale)
        if (avail == TextToSpeech.LANG_MISSING_DATA || avail == TextToSpeech.LANG_NOT_SUPPORTED) {
            if (warned.add(step.lang)) onMissingVoice(step.lang)
            run(index + 1) // no voice installed for this language: skip it
            return
        }
        applyVoice(locale)
        if (tts.speak(step.text, TextToSpeech.QUEUE_FLUSH, null, "$token:$index") == TextToSpeech.ERROR) {
            run(index + 1) // no callback will arrive for this step: move on
            return
        }
        spokenInPass = true
    }

    /**
     * Android has no official gender API, so the gender is guessed from the voice name. Because that guess can be
     * wrong (the old code ended up with male voices for "female"), the pitch is always shifted as well, so the two
     * choices are guaranteed to sound different.
     */
    private fun applyVoice(locale: Locale) {
        val current = try { tts.voice } catch (e: Exception) { null } // voice setLanguage() just selected
        val voices = try {
            tts.voices.orEmpty().filter {
                it.locale.language == locale.language && "notInstalled" !in it.features
            }
        } catch (e: Exception) {
            emptyList()
        }
        // Same region as the voice the engine picked for this language first (keeps the accent), offline voices first.
        val candidates = voices.sortedWith(
            compareByDescending<Voice> { current != null && it.locale == current.locale }
                .thenBy { it.isNetworkConnectionRequired }
                .thenBy { it.name },
        )
        val wanted = if (female) Gender.FEMALE else Gender.MALE
        val match = candidates.firstOrNull { genderOf(it) == wanted }
            ?: candidates.firstOrNull { genderOf(it) == Gender.UNKNOWN }
            ?: if (female) null else candidates.firstOrNull { it.name != current?.name } // at least a different voice
        if (match != null) {
            try { tts.voice = match } catch (e: Exception) { /* keep the language default */ }
        }
        // A voice whose name states its gender needs no help; a guessed one gets a clear pitch shift.
        val confirmed = match != null && explicitGender(match) == wanted
        tts.setPitch(
            when {
                confirmed -> 1.0f
                female -> FEMALE_PITCH
                else -> MALE_PITCH
            },
        )
        tts.setSpeechRate(0.85f) // slow & gentle
    }

    private fun explicitGender(v: Voice) = VoiceGender.explicit(v.name, v.features)
    private fun genderOf(v: Voice) = VoiceGender.of(v.name, v.features)

    private companion object {
        const val FEMALE_PITCH = 1.15f
        const val MALE_PITCH = 0.8f
    }

    fun stop() {
        token++
        tts.stop()
        main.removeCallbacksAndMessages(null)
        onPlaying(false)
    }

    fun shutdown() {
        token++
        main.removeCallbacksAndMessages(null)
        tts.shutdown()
    }
}
