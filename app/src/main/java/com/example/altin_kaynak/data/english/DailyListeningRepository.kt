package com.example.altin_kaynak.data.english

import android.content.Context
import android.media.MediaMetadataRetriever
import android.util.Log
import android.util.Xml
import com.example.altin_kaynak.data.api.ChatGptService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.InputStream
import java.time.LocalDate

// Kısa bölümler yayınlayan podcast'ler; her gün sıradaki kaynak kullanılır
enum class ListeningSource(val label: String, val feedUrl: String) {
    BBC_ENGLISH("BBC · The English We Speak", "https://podcasts.files.bbci.co.uk/p02pc9zn.rss"),
    NPR_NEWS("NPR · News Now", "https://feeds.npr.org/500005/podcast.xml"),
    BBC_STORIES("BBC · Learning English Stories", "https://podcasts.files.bbci.co.uk/p02pc9s1.rss"),
    STARDATE("StarDate · Uzay ve gökyüzü", "https://stardate.org/feed/podcast"),
    MERRIAM("Merriam-Webster · Word of the Day", "https://rss.art19.com/merriam-websters-word-of-the-day")
}

data class DailyListening(val title: String, val source: String, val audio: File)

data class SubtitleLine(val startMs: Int, val text: String)

/**
 * Günün en fazla 5 dakikalık ses kaydını podcast'lerden seçip telefona indirir.
 * Altyazı kaynaklarda olmadığı için ses kaydından çıkarılır ve o da kaydedilir.
 */
class DailyListeningRepository(
    context: Context,
    private val client: OkHttpClient,
    private val chatService: ChatGptService
) {
    private data class Episode(val id: String, val title: String, val audioUrl: String)

    private val prefs = context.getSharedPreferences("english_daily_listening", Context.MODE_PRIVATE)
    private val audioDir = File(context.filesDir, "listening")

    suspend fun getListeningFor(date: LocalDate): DailyListening = withContext(Dispatchers.IO) {
        savedListening(date)?.let { return@withContext it }

        // Günün kaynağı çalışmazsa sıradakiler denenir
        val sources = ListeningSource.entries
        val first = Math.floorMod(date.toEpochDay(), sources.size)
        for (i in sources.indices) {
            val source = sources[(first + i) % sources.size]
            try {
                downloadFrom(source, date)?.let { return@withContext it }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("DailyListening", "${source.label} alınamadı", e)
            }
        }
        throw Exception("Bugünün kaydı alınamadı. İnternet bağlantını kontrol et.")
    }

    suspend fun getSubtitles(date: LocalDate, audio: File): List<SubtitleLine> {
        val key = "subtitles_$date"
        prefs.getString(key, null)?.let { saved -> return parseSubtitles(saved) }

        val lines = chatService.transcribe(audio)
        if (lines.isEmpty()) throw Exception("Altyazı çıkarılamadı.")
        val json = JSONArray(lines.map { JSONObject().put("start", it.startMs).put("text", it.text) })
        prefs.edit().putString(key, json.toString()).apply()
        return lines
    }

    private fun savedListening(date: LocalDate): DailyListening? {
        val saved = prefs.getString("listening_$date", null) ?: return null
        val audio = audioFile(date)
        if (!audio.exists()) return null
        val o = JSONObject(saved)
        return DailyListening(o.getString("title"), o.getString("source"), audio)
    }

    private fun downloadFrom(source: ListeningSource, date: LocalDate): DailyListening? {
        val seen = seenEpisodes()
        val candidates = fetchEpisodes(source).filter { it.id !in seen }.take(MAX_ATTEMPTS)
        val temp = File(audioDir.apply { mkdirs() }, "download.tmp")
        try {
            for (episode in candidates) {
                download(episode.audioUrl, temp)
                // Akıştaki süre her zaman doğru değil, asıl dosyayı ölç
                if (durationMs(temp) !in 1..MAX_DURATION_MS) continue

                val audio = audioFile(date)
                audioDir.listFiles()?.filter { it != temp }?.forEach { it.delete() }
                if (!temp.renameTo(audio)) throw Exception("Ses dosyası kaydedilemedi.")
                // Eski günün kaydını sil, sadece dinlenen bölümleri hatırla
                prefs.edit()
                    .clear()
                    .putString(
                        "listening_$date",
                        JSONObject().put("title", episode.title).put("source", source.label).toString()
                    )
                    .putString(SEEN_KEY, JSONArray((seen + episode.id).takeLast(300)).toString())
                    .apply()
                return DailyListening(episode.title, source.label, audio)
            }
            return null
        } finally {
            temp.delete()
        }
    }

    private fun fetchEpisodes(source: ListeningSource): List<Episode> =
        client.newCall(Request.Builder().url(source.feedUrl).build()).execute().use { response ->
            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            parseFeed(response.body!!.byteStream())
        }

    // Bazı akışlar çok büyük (30 MB): yeterince uygun bölüm bulununca okumayı bırakır
    private fun parseFeed(input: InputStream): List<Episode> {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            setInput(input, null)
        }
        val episodes = mutableListOf<Episode>()
        var inItem = false
        var id = ""
        var title = ""
        var url = ""
        var seconds = 0
        while (episodes.size < MAX_EPISODES && parser.next() != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "item" -> {
                        inItem = true
                        id = ""; title = ""; url = ""; seconds = 0
                    }
                    "title" -> if (inItem) title = parser.nextText().trim()
                    "guid" -> if (inItem) id = parser.nextText().trim()
                    "itunes:duration" -> if (inItem) seconds = parseSeconds(parser.nextText())
                    "enclosure" -> if (inItem) url = parser.getAttributeValue(null, "url").orEmpty()
                }
                XmlPullParser.END_TAG -> if (parser.name == "item") {
                    inItem = false
                    if (title.isNotBlank() && url.isNotBlank() && seconds in 1..MAX_DURATION_MS / 1000) {
                        episodes += Episode(id.ifBlank { url }, title, secureUrl(url))
                    }
                }
            }
        }
        return episodes
    }

    // "280", "2:19" ve "00:01:59" biçimlerini saniyeye çevirir
    private fun parseSeconds(value: String): Int =
        value.trim().split(":").fold(0) { total, part -> total * 60 + (part.toIntOrNull() ?: return 0) }

    // BBC http adresi veriyor; Android'in izin verdiği tek http adresi en sondaki ses sunucusu
    private fun secureUrl(url: String): String =
        url.replaceFirst("http://", "https://").replace("/proto/http/", "/proto/https/")

    private fun download(url: String, target: File) {
        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) throw Exception("HTTP ${response.code}")
            target.outputStream().use { output -> response.body!!.byteStream().copyTo(output) }
        }
    }

    private fun durationMs(file: File): Int {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.path)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toIntOrNull() ?: 0
        } finally {
            retriever.release()
        }
    }

    private fun parseSubtitles(json: String): List<SubtitleLine> {
        val array = JSONArray(json)
        return (0 until array.length()).map {
            val o = array.getJSONObject(it)
            SubtitleLine(o.getInt("start"), o.getString("text"))
        }
    }

    private fun seenEpisodes(): List<String> {
        val array = JSONArray(prefs.getString(SEEN_KEY, "[]"))
        return (0 until array.length()).map { array.getString(it) }
    }

    private fun audioFile(date: LocalDate) = File(audioDir, "$date.mp3")

    private companion object {
        const val SEEN_KEY = "seen_episodes"
        const val MAX_DURATION_MS = 5 * 60 * 1000
        const val MAX_EPISODES = 100
        const val MAX_ATTEMPTS = 3
    }
}
