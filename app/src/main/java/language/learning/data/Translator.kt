package language.learning.data

import android.content.Context
import android.text.Html
import kotlinx.coroutines.Dispatchers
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

    suspend fun translate(english: String, target: String): String? {
        if (target == "en") return english
        Catalog.bundledTranslation(english, target)?.let { return it }
        val key = "$target|$english"
        cache.getString(key, null)?.let { return it }
        return withContext(Dispatchers.IO) {
            try {
                val q = URLEncoder.encode(english, "UTF-8")
                val conn = URL("https://api.mymemory.translated.net/get?q=$q&langpair=en|$target")
                    .openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val text = json.getJSONObject("responseData").getString("translatedText")
                val clean = Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString().trim()
                if (json.optInt("responseStatus") == 200 && clean.isNotBlank()) {
                    cache.edit().putString(key, clean).apply()
                    clean
                } else null
            } catch (e: Exception) {
                null
            }
        }
    }
}
