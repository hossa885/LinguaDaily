package language.learning.data

import android.content.Context
import android.text.Html
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONArray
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

    /** Tries MyMemory first, then a second provider (MyMemory has a small daily quota per IP). */
    private fun fetch(english: String, target: String, key: String): String? {
        val result = attempt("MyMemory", target) { myMemory(english, target) }
            ?: attempt("Google", target) { google(english, target) }
        result?.let { store(key, it) }
        return result
    }

    private inline fun attempt(name: String, target: String, block: () -> String?): String? = try {
        block()?.trim()?.takeIf { it.isNotBlank() }
            .also { if (it == null) Log.w(TAG, "$name returned no translation for $target") }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(TAG, "$name translation to $target failed", e)
        null
    }

    private fun myMemory(english: String, target: String): String? {
        val q = URLEncoder.encode(english, "UTF-8")
        val pair = URLEncoder.encode("en|$target", "UTF-8")
        val body = get("https://api.mymemory.translated.net/get?q=$q&langpair=$pair")
        val json = JSONObject(body)
        if (json.optInt("responseStatus") != 200) return null // 429 = quota used up, 403 = bad language
        val text = json.getJSONObject("responseData").getString("translatedText")
        if (text.startsWith("MYMEMORY WARNING", ignoreCase = true)) return null
        return Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString()
    }

    private fun google(english: String, target: String): String? {
        val q = URLEncoder.encode(english, "UTF-8")
        val body = get("https://translate.googleapis.com/translate_a/single?client=gtx&sl=en&tl=$target&dt=t&q=$q")
        val parts = JSONArray(body).getJSONArray(0)
        return buildString {
            for (i in 0 until parts.length()) {
                val seg = parts.optJSONArray(i) ?: continue
                if (!seg.isNull(0)) append(seg.getString(0)) // null segments must not become the text "null"
            }
        }
    }

    private fun get(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        try {
            conn.connectTimeout = TIMEOUT_MS
            conn.readTimeout = TIMEOUT_MS
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) LinguaDaily")
            val code = conn.responseCode
            if (code !in 200..299) error("HTTP $code")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun store(key: String, value: String) {
        val edit = cache.edit()
        val keys = cache.all.keys
        // Bound the cache, but drop only half of it so a full cache does not lose everything at once.
        if (keys.size >= MAX_CACHE_ENTRIES) keys.take(keys.size / 2).forEach { edit.remove(it) }
        edit.putString(key, value).apply()
    }

    private companion object {
        const val TAG = "Translator"
        const val TIMEOUT_MS = 8000
        const val MAX_PARALLEL_REQUESTS = 2
        const val MAX_CACHE_ENTRIES = 1000
    }
}
