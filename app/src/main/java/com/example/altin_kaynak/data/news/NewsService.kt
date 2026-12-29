package com.example.altin_kaynak.data.news

import android.util.Log
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.text.SimpleDateFormat
import java.util.Locale

// Haber kategorileri ve TRT Haber RSS adresleri
enum class NewsCategory(val label: String, val feedUrl: String) {
    GUNDEM("Gündem", "https://www.trthaber.com/gundem_articles.rss"),
    TURKIYE("Türkiye", "https://www.trthaber.com/turkiye_articles.rss"),
    DUNYA("Dünya", "https://www.trthaber.com/dunya_articles.rss"),
    EKONOMI("Ekonomi", "https://www.trthaber.com/ekonomi_articles.rss"),
    SPOR("Spor", "https://www.trthaber.com/spor_articles.rss"),
    TEKNOLOJI("Bilim-Teknoloji", "https://www.trthaber.com/bilim_teknoloji_articles.rss"),
    SAGLIK("Sağlık", "https://www.trthaber.com/saglik_articles.rss"),
    KULTUR("Kültür-Sanat", "https://www.trthaber.com/kultur_sanat_articles.rss"),
    EGITIM("Eğitim", "https://www.trthaber.com/egitim_articles.rss"),
    YASAM("Yaşam", "https://www.trthaber.com/yasam_articles.rss")
}

data class NewsItem(
    val title: String,
    val summary: String,
    val link: String,
    val imageUrl: String?,
    val publishedAt: Long,
    val category: NewsCategory
)

class NewsService(private val client: OkHttpClient) {

    // Bütün kategorileri aynı anda çeker; birleştirip yeniden eskiye sıralar
    suspend fun getAllNews(): List<NewsItem> = withContext(Dispatchers.IO) {
        val results = NewsCategory.entries
            .map { category -> async { fetchCategory(category) } }
            .awaitAll()
        if (results.all { it == null }) throw Exception("Haberler alınamadı. İnternet bağlantını kontrol et.")
        results.filterNotNull()
            .flatten()
            .distinctBy { it.link } // aynı haber birden fazla kategoride olabilir
            .sortedByDescending { it.publishedAt }
    }

    // Hata olursa null döner (diğer kategoriler yine gösterilsin diye)
    private fun fetchCategory(category: NewsCategory): List<NewsItem>? = try {
        val request = Request.Builder().url(category.feedUrl).get().build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            response.body?.byteStream()?.use { parseRss(it, category) }
        }
    } catch (e: Exception) {
        Log.e("NewsService", "${category.label} alınamadı", e)
        null
    }

    private fun parseRss(input: java.io.InputStream, category: NewsCategory): List<NewsItem> {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(input, null)
        }
        val items = mutableListOf<NewsItem>()
        var title = ""
        var description = ""
        var link = ""
        var image: String? = null
        var pubDate = ""
        var inItem = false

        while (parser.next() != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "item" -> {
                        inItem = true
                        title = ""; description = ""; link = ""; image = null; pubDate = ""
                    }
                    "title" -> if (inItem) title = parser.nextText()
                    "description" -> if (inItem) description = parser.nextText()
                    "link" -> if (inItem) link = parser.nextText()
                    "pubDate" -> if (inItem) pubDate = parser.nextText()
                    "enclosure", "media:content" -> if (inItem && image == null) {
                        image = parser.getAttributeValue(null, "url")
                    }
                }
                XmlPullParser.END_TAG -> if (parser.name == "item" && inItem) {
                    inItem = false
                    if (title.isNotBlank() && link.isNotBlank()) {
                        items += NewsItem(
                            title = title.trim(),
                            summary = stripHtml(description),
                            link = link.trim(),
                            imageUrl = image,
                            publishedAt = parseDate(pubDate),
                            category = category
                        )
                    }
                }
            }
        }
        return items
    }

    // Açıklamadaki <img> gibi HTML etiketlerini temizler
    private fun stripHtml(html: String): String =
        html.replace(Regex("<[^>]*>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .trim()

    private fun parseDate(value: String): Long = try {
        SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH).parse(value.trim())?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}
