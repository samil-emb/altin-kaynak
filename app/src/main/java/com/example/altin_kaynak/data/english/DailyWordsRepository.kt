package com.example.altin_kaynak.data.english

import android.content.Context
import com.example.altin_kaynak.data.api.ChatGptService
import com.example.altin_kaynak.data.api.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

data class WordExample(val en: String, val tr: String)

data class DailyWord(
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val turkish: String,
    val explanation: String,
    val usage: String,
    val examples: List<WordExample>,
    val synonyms: List<String>
)

fun dailyWordFromJson(o: JSONObject): DailyWord {
    val examples = o.optJSONArray("examples") ?: JSONArray()
    val synonyms = o.optJSONArray("synonyms") ?: JSONArray()
    return DailyWord(
        word = o.optString("word"),
        phonetic = o.optString("phonetic"),
        partOfSpeech = o.optString("partOfSpeech"),
        turkish = o.optString("turkish"),
        explanation = o.optString("explanation"),
        usage = o.optString("usage"),
        examples = (0 until examples.length()).map { j ->
            val e = examples.getJSONObject(j)
            WordExample(e.optString("en"), e.optString("tr"))
        },
        synonyms = (0 until synonyms.length()).map { j -> synonyms.optString(j) }
    )
}

fun DailyWord.toJson(): JSONObject = JSONObject()
    .put("word", word)
    .put("phonetic", phonetic)
    .put("partOfSpeech", partOfSpeech)
    .put("turkish", turkish)
    .put("explanation", explanation)
    .put("usage", usage)
    .put("examples", JSONArray(examples.map { JSONObject().put("en", it.en).put("tr", it.tr) }))
    .put("synonyms", JSONArray(synonyms))

/**
 * Günün 5 kelimesini ChatGPT'ye ürettirir ve telefona kaydeder.
 * Aynı gün tekrar açılınca kayıttan okur; yeni günde yeni kelimeler üretir.
 * Room yerine SharedPreferences kullanılıyor: veritabanı sürümü değişirse birikimler silinebilirdi.
 */
class DailyWordsRepository(context: Context, private val chatService: ChatGptService) {

    private val prefs = context.getSharedPreferences("english_daily_words", Context.MODE_PRIVATE)

    suspend fun getWordsFor(date: LocalDate): List<DailyWord> {
        prefs.getString(dayKey(date), null)?.let { saved ->
            return parseWords(saved)
        }

        val json = generate()
        val words = parseWords(json)
        if (words.isEmpty()) throw Exception("Kelimeler üretilemedi, tekrar dene.")

        withContext(Dispatchers.IO) {
            prefs.edit()
                .putString(dayKey(date), json)
                .putString(SEEN_KEY, JSONArray(seenWords() + words.map { it.word.lowercase() }).toString())
                .apply()
        }
        return words
    }

    private suspend fun generate(): String {
        // Daha önce gelen kelimeleri tekrar vermesin diye son 300 tanesini gönderiyoruz
        val seen = seenWords().takeLast(300)
        val system = """
            Sen Türk öğrencilere İngilizce öğreten bir öğretmensin.
            Her gün öğrenciye günlük hayatta işe yarayan 5 İngilizce kelime veriyorsun (B1-B2 seviyesi).
            Kelimeler farklı türlerden olsun (isim, fiil, sıfat, zarf, deyimsel fiil olabilir).
            Cevabı sadece aşağıdaki JSON biçiminde ver:
            {"words":[{
              "word": "kelime",
              "phonetic": "IPA okunuşu, ör. /ɪˈfɪʃənt/",
              "partOfSpeech": "Türkçe kelime türü, ör. sıfat",
              "turkish": "Türkçe anlam(lar)ı",
              "explanation": "Kelimenin ne anlama geldiği ve ne zaman kullanıldığına dair 1-2 cümlelik Türkçe açıklama",
              "usage": "Yaygın kullanım kalıbı, ör. be efficient at doing something",
              "examples": [{"en": "İngilizce örnek cümle", "tr": "Türkçe çevirisi"}],
              "synonyms": ["eş anlamlı1", "eş anlamlı2"]
            }]}
            Her kelime için 3 örnek cümle ver.
        """.trimIndent()
        val user = if (seen.isEmpty()) {
            "Bugünün 5 kelimesini JSON olarak ver."
        } else {
            "Bugünün 5 kelimesini JSON olarak ver. Şu kelimeleri daha önce verdin, bunları tekrar verme: ${seen.joinToString(", ")}"
        }
        return chatService.completeJson(listOf(ChatMessage("system", system), ChatMessage("user", user)))
    }

    private fun parseWords(json: String): List<DailyWord> = try {
        val array = JSONObject(json).getJSONArray("words")
        (0 until array.length()).map { dailyWordFromJson(array.getJSONObject(it)) }
            .filter { it.word.isNotBlank() }
    } catch (e: Exception) {
        emptyList()
    }

    private fun seenWords(): List<String> = try {
        val array = JSONArray(prefs.getString(SEEN_KEY, "[]"))
        (0 until array.length()).map { array.getString(it) }
    } catch (e: Exception) {
        emptyList()
    }

    private fun dayKey(date: LocalDate) = "words_$date"

    private companion object {
        const val SEEN_KEY = "seen_words"
    }
}
