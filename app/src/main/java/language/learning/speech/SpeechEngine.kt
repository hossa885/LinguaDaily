package language.learning.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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

    /** Android has no official gender API, so look for "female"/"male" in voice names, else shift pitch. */
    private fun applyVoice(locale: Locale) {
        val voices = try {
            tts.voices.orEmpty().filter { it.locale.language == locale.language }
        } catch (e: Exception) {
            emptyList()
        }
        fun isFemale(v: android.speech.tts.Voice): Boolean? {
            val n = v.name.lowercase() + " " + v.features.joinToString(" ").lowercase()
            return when {
                n.contains("female") -> true
                n.contains("male") -> false
                // Google TTS names look like "en-us-x-iom-local"; these variant codes are known male voices.
                MALE_VARIANTS.any { n.contains("-x-$it-") } -> false
                else -> null
            }
        }
        // Female: any voice not known to be male (most default voices are female). Male: only known male voices.
        val match = voices.firstOrNull { if (female) isFemale(it) != false else isFemale(it) == false }
        if (match != null) {
            tts.voice = match
            tts.setPitch(1.0f)
        } else {
            // Unknown gender: keep the language's own default voice (setLanguage() in run() just reset it).
            // Never use tts.defaultVoice here - that is the device-language voice and mispronounces other languages.
            tts.setPitch(if (female) 1.0f else 0.6f)
        }
        tts.setSpeechRate(0.85f) // slow & gentle
    }

    private companion object {
        val MALE_VARIANTS = setOf("iol", "iom", "tpd", "frb", "gbd", "gbb", "dea", "deb", "ese", "esd", "itb", "itd")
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
