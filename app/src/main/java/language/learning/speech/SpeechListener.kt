package language.learning.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer

sealed interface ListenState {
    data object Idle : ListenState
    data object Listening : ListenState
    data class Heard(val alternatives: List<String>) : ListenState
    data class Failed(val message: String) : ListenState
}

/** Listens once to the learner using Android's SpeechRecognizer and reports what it understood. */
class SpeechListener(context: Context, private val onState: (ListenState) -> Unit) {
    private val appContext = context.applicationContext
    private var recognizer: SpeechRecognizer? = null

    fun start(lang: String) {
        cancel()
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onState(ListenState.Failed("Speech recognition is not available on this device."))
            return
        }
        val r = SpeechRecognizer.createSpeechRecognizer(appContext)
        recognizer = r
        r.setRecognitionListener(object : RecognitionListener {
            // Ignore callbacks of a recognizer that was cancelled or replaced.
            private fun current() = recognizer === r
            override fun onReadyForSpeech(params: Bundle?) { if (current()) onState(ListenState.Listening) }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onError(error: Int) {
                if (!current()) return
                release()
                onState(ListenState.Failed(describe(error)))
            }
            override fun onResults(results: Bundle?) {
                if (!current()) return
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.filter { it.isNotBlank() }.orEmpty()
                release()
                onState(if (list.isEmpty()) ListenState.Failed(describe(SpeechRecognizer.ERROR_NO_MATCH)) else ListenState.Heard(list))
            }
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, appContext.packageName)
        }
        onState(ListenState.Listening)
        r.startListening(intent)
    }

    /** Stops listening without reporting a result. */
    fun cancel() {
        release()
    }

    private fun release() {
        recognizer?.destroy()
        recognizer = null
    }

    private fun describe(error: Int) = when (error) {
        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
            "I could not hear you. Tap the microphone and speak clearly."
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is missing."
        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT, SpeechRecognizer.ERROR_SERVER ->
            "Speech recognition needs an internet connection for this language."
        12, 13 -> "Speech recognition does not support this language on your device." // LANGUAGE_NOT_SUPPORTED/UNAVAILABLE
        SpeechRecognizer.ERROR_AUDIO -> "There was a problem with the microphone."
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "The recognizer is busy. Try again in a moment."
        else -> "Speech recognition failed (code $error). Please try again."
    }
}
