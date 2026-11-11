package language.learning.data

import android.content.Context
import android.text.Html
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * English -> any language. English, German and Arabic are bundled (works offline).
 * Everything else is fetched from the free MyMemory API and cached on the device.
 */
class Translator(context: Context) {
    private val cache = context.applicationContext.getSharedPreferences("translations", Context.MODE_PRIVATE)

    /** Limits parallel requests so a long list of cards does not hammer the API. */
    private val gate = Semaphore(MAX_PARALLEL_REQUESTS)

    suspend fun translate(english: String, target: String): String? {
        if (target == "en") return english
        Catalog.bundledTranslation(english, target)?.let { return it }
        val key = "$target|$english"
        return withContext(Dispatchers.IO) {
            cache.getString(key, null)?.let { return@withContext it }
            gate.withPermit { fetch(english, target, key) }
        }
    }

    private fun fetch(english: String, target: String, key: String): String? {
        var conn: HttpURLConnection? = null
        return try {
            val q = URLEncoder.encode(english, "UTF-8")
            val pair = URLEncoder.encode("en|$target", "UTF-8")
            conn = URL("https://api.mymemory.translated.net/get?q=$q&langpair=$pair")
                .openConnection() as HttpURLConnection
            conn.connectTimeout = TIMEOUT_MS
            conn.readTimeout = TIMEOUT_MS
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val text = json.getJSONObject("responseData").getString("translatedText")
            val clean = Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString().trim()
            if (json.optInt("responseStatus") == 200 && clean.isNotBlank()) {
                store(key, clean)
                clean
            } else null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Translation to $target failed", e)
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun store(key: String, value: String) {
        val edit = cache.edit()
        if (cache.all.size >= MAX_CACHE_ENTRIES) edit.clear() // simple bound so the cache cannot grow forever
        edit.putString(key, value).apply()
    }

    private companion object {
        const val TAG = "Translator"
        const val TIMEOUT_MS = 8000
        const val MAX_PARALLEL_REQUESTS = 2
        const val MAX_CACHE_ENTRIES = 1000
    }
}
