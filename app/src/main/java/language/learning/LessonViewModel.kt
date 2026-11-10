package language.learning

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import language.learning.data.Catalog
import language.learning.data.Languages
import language.learning.data.Lesson
import language.learning.data.Level
import language.learning.data.Register
import language.learning.data.Store
import language.learning.data.Translator
import language.learning.notify.Reminders

class LessonViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    val translator = Translator(app)

    /** null = user still has to pick a language. */
    var languageCode by mutableStateOf(store.language)
        private set
    var lesson by mutableStateOf<Lesson?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var level by mutableStateOf(store.level)
        private set
    var register by mutableStateOf(store.register)
        private set
    var female by mutableStateOf(store.female)
        private set
    val history = mutableStateListOf<Lesson>().apply { addAll(store.history().reversed()) }

    fun submitProfile(code: String, level: Level, register: Register) {
        store.level = level
        store.register = register
        this.level = level
        this.register = register
        submitLanguage(code)
    }

    private fun submitLanguage(code: String) {
        store.language = code
        languageCode = code
        Reminders.scheduleAll(getApplication())
        refresh()
    }

    fun changeLanguage() {
        languageCode = null
    }

    fun setVoice(female: Boolean) {
        this.female = female
        store.female = female
    }

    /** Load the lesson that is currently due (called on start and when a notification is tapped). */
    fun refresh() {
        val code = languageCode ?: return
        val id = store.counter
        if (lesson?.id == id && lesson?.lang == code &&
            lesson?.level == level.name && lesson?.register == register.name
        ) return
        showLesson(id, code)
    }

    fun open(l: Lesson) {
        lesson = l
        error = null
    }

    fun retry() {
        val code = languageCode ?: return
        showLesson(store.counter, code)
    }

    private fun showLesson(id: Int, code: String) {
        viewModelScope.launch {
            loading = true
            error = null
            val pool = Catalog.pool(level)
            val e = pool[id % pool.size]
            val (enWord, enSentence) = Catalog.textFor(e, register)
            val word = translator.translate(enWord, code)
            val sentence = translator.translate(enSentence, code)
            // Bundled German/Arabic are standard-register; for slang etc. translate the variant, fall back if offline.
            val styled = enWord != e.word
            val deWord = if (styled) translator.translate(enWord, "de") ?: e.deWord else e.deWord
            val deSentence = if (styled) translator.translate(enSentence, "de") ?: e.deSentence else e.deSentence
            val arWord = if (styled) translator.translate(enWord, "ar") ?: e.arWord else e.arWord
            val arSentence = if (styled) translator.translate(enSentence, "ar") ?: e.arSentence else e.arSentence
            if (word == null || sentence == null) {
                error = "Could not load the translation. Check your internet connection and try again."
            } else {
                val l = Lesson(
                    id, code, Languages.nameOf(code), word, sentence,
                    enWord, enSentence, deWord, deSentence, arWord, arSentence,
                    level.name, register.name,
                )
                lesson = l
                val updated = store.addToHistory(l)
                history.clear()
                history.addAll(updated.reversed())
            }
            loading = false
        }
    }
}
