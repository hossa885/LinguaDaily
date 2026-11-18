package language.learning

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import language.learning.data.Catalog
import language.learning.data.DailyWord
import language.learning.data.IdiomRecord
import language.learning.data.Languages
import language.learning.data.Lesson
import language.learning.data.Level
import language.learning.data.Register
import language.learning.data.Store
import language.learning.data.Translator
import language.learning.notify.Reminders
import java.time.LocalDate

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
    val history = mutableStateListOf<Lesson>()
    val idiomHistory = mutableStateListOf<IdiomRecord>()

    /** Identifies the lesson that is loaded or currently loading; prevents duplicate loads. */
    private var requestedKey: String? = null
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) { store.history() }
            if (history.isEmpty()) history.addAll(saved.reversed())
            val idioms = withContext(Dispatchers.IO) { store.idiomHistory() }
            if (idiomHistory.isEmpty()) idiomHistory.addAll(idioms.reversed())
        }
    }

    private val idiomLock = kotlinx.coroutines.sync.Mutex()

    /** Saves an idiom; calls are serialized (so results apply in order) and unchanged records are skipped. */
    fun recordIdiom(r: IdiomRecord) {
        if (idiomHistory.any { it == r }) return // already saved: no write, no list churn
        viewModelScope.launch {
            idiomLock.withLock {
                if (idiomHistory.any { it == r }) return@withLock
                val updated = withContext(Dispatchers.IO) { store.addIdiom(r) }
                idiomHistory.clear()
                idiomHistory.addAll(updated.reversed())
            }
        }
    }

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

    /** Base words taught so far (used for the review list). */
    fun learnedWords(): Set<String> = store.usedWords

    fun setVoice(female: Boolean) {
        this.female = female
        store.female = female
    }

    /** Load the lesson that is currently due (called on start and when a notification is tapped). */
    fun refresh() {
        val code = languageCode ?: return
        if (requestedKey == requestKey(code)) return // already shown or already loading
        showLesson(code)
    }

    fun open(l: Lesson) {
        lesson = l
        error = null
    }

    fun retry() {
        val code = languageCode ?: return
        showLesson(code)
    }

    private fun requestKey(code: String) = "${LocalDate.now()}|$code|${level.name}|${register.name}"

    private fun showLesson(code: String) {
        val key = requestKey(code)
        requestedKey = key
        loadJob?.cancel()
        val register = register
        loadJob = viewModelScope.launch {
            loading = true
            error = null
            val e = DailyWord.forDate(store, LocalDate.now())
            val id = Catalog.entries.indexOf(e)
            val (enWord, enSentence) = Catalog.textFor(e, register)
            val word = translator.translate(enWord, code)
            val sentence = translator.translate(enSentence, code)
            if (word == null || sentence == null) {
                requestedKey = null // allow refresh()/retry() to try again
                lesson = null // otherwise the error would be hidden behind a stale lesson
                error = "Could not load the translation. Check your internet connection and try again."
            } else {
                // Bundled German/Arabic are standard-register; for slang etc. translate the variant, fall back if offline.
                val styled = enWord != e.word
                suspend fun side(lang: String, w: String, s: String): Pair<String, String> = when {
                    lang == code -> word to sentence // already translated above
                    !styled && w.isNotBlank() -> w to s // bundled translation
                    else -> (translator.translate(enWord, lang) ?: w.ifBlank { enWord }) to
                        (translator.translate(enSentence, lang) ?: s.ifBlank { enSentence })
                }
                val (deWord, deSentence) = side("de", e.deWord, e.deSentence)
                val (arWord, arSentence) = side("ar", e.arWord, e.arSentence)
                val l = Lesson(
                    id, code, Languages.nameOf(code), word, sentence,
                    enWord, enSentence, deWord, deSentence, arWord, arSentence,
                    level.name, Catalog.effectiveRegister(e, register).name,
                )
                lesson = l
                val updated = withContext(Dispatchers.IO) { store.addToHistory(l) }
                history.clear()
                history.addAll(updated.reversed())
            }
            loading = false
        }
    }
}
