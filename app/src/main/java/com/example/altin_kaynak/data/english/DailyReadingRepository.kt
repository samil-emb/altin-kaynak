package com.example.altin_kaynak.data.english

import android.content.Context
import com.example.altin_kaynak.data.api.ChatGptService
import com.example.altin_kaynak.data.api.ChatMessage
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.random.Random

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class DailyReading(
    val title: String,
    val paragraphs: List<String>,
    val questions: List<QuizQuestion>
)

data class WordMeaning(
    val phonetic: String,
    val partOfSpeech: String,
    val turkish: String,
    val explanation: String,
    val sentenceTurkish: String
)

/**
 * Günün okuma metnini ve 5 sınav sorusunu ChatGPT'ye ürettirir, telefona kaydeder.
 * Dokunulan kelimelerin anlamı da ilk seferde sorulur, sonra kayıttan okunur.
 */
class DailyReadingRepository(context: Context, private val chatService: ChatGptService) {

    private val prefs = context.getSharedPreferences("english_daily_reading", Context.MODE_PRIVATE)

    suspend fun getReadingFor(date: LocalDate): DailyReading {
        prefs.getString("reading_$date", null)?.let { saved -> parseReading(saved)?.let { return it } }

        val titles = seenTitles()
        val json = chatService.completeJson(readingPrompt(titles))
        val reading = parseReading(json) ?: throw Exception("Metin üretilemedi, tekrar dene.")

        // Eski günün metnini ve kelime anlamlarını sil, sadece başlıkları hatırla
        prefs.edit()
            .clear()
            .putString("reading_$date", json)
            .putString(TITLES_KEY, JSONArray((titles + reading.title).takeLast(60)).toString())
            .apply()
        return reading
    }

    /** Kelimenin, içinde geçtiği cümledeki Türkçe anlamını getirir. */
    suspend fun getMeaning(word: String, sentence: String): WordMeaning {
        val key = "meaning_${word.lowercase()}|$sentence"
        prefs.getString(key, null)?.let { saved -> parseMeaning(saved)?.let { return it } }

        val system = """
            Sen Türk öğrencilere İngilizce öğreten bir öğretmensin. Verilen kelimenin verilen cümledeki anlamını açıkla.
            Kelime bir deyimin veya deyimsel fiilin parçasıysa bunu açıklamada belirt.
            Cevabı sadece şu JSON biçiminde ver:
            {"phonetic": "IPA okunuşu",
             "partOfSpeech": "Türkçe kelime türü, ör. fiil",
             "turkish": "bu cümledeki Türkçe karşılığı",
             "explanation": "1-2 cümlelik basit Türkçe açıklama; çekimliyse kök halini de yaz",
             "sentenceTurkish": "cümlenin Türkçe çevirisi"}
        """.trimIndent()
        val json = chatService.completeJson(
            listOf(ChatMessage("system", system), ChatMessage("user", "Kelime: $word\nCümle: $sentence"))
        )
        val meaning = parseMeaning(json) ?: throw Exception("Kelimenin anlamı alınamadı, tekrar dene.")
        prefs.edit().putString(key, json).apply()
        return meaning
    }

    private fun readingPrompt(titles: List<String>): List<ChatMessage> {
        val system = """
            Sen Türk öğrencilere İngilizce öğreten bir öğretmensin.
            Her gün B1-B2 seviyesinde, ilgi çekici, 180-230 kelimelik özgün bir İngilizce okuma metni yazıyorsun.
            Konular çeşitli olsun: günlük hayat, bilim, tarih, seyahat, teknoloji, doğa, kısa hikâye gibi.
            Metinle ilgili, cevabı metinden bulunabilen tam 5 İngilizce çoktan seçmeli soru hazırla.
            Her sorunun tek bir doğru cevabı ve 3 açıkça yanlış cevabı olsun.
            Cevabı sadece şu JSON biçiminde ver:
            {"title": "İngilizce başlık",
             "paragraphs": ["1. paragraf", "2. paragraf", "3. paragraf"],
             "questions": [{
               "question": "İngilizce soru",
               "correct": "doğru cevap",
               "wrong": ["yanlış 1", "yanlış 2", "yanlış 3"],
               "explanation": "Cevabın neden doğru olduğuna dair kısa Türkçe açıklama"
             }]}
        """.trimIndent()
        val user = "Bugünün okuma metnini JSON olarak ver." +
            if (titles.isEmpty()) "" else " Şu metinleri daha önce verdin, farklı bir konu seç: ${titles.joinToString("; ")}"
        return listOf(ChatMessage("system", system), ChatMessage("user", user))
    }

    // Metin veya 5 geçerli soru eksikse null döner
    private fun parseReading(json: String): DailyReading? = try {
        val o = JSONObject(json)
        val questions = o.getJSONArray("questions").let { array ->
            (0 until array.length()).map { parseQuestion(array.getJSONObject(it)) }
        }.filter { it.question.isNotBlank() && it.options.size == 4 }.take(QUESTION_COUNT)
        val paragraphs = strings(o.getJSONArray("paragraphs"))
        if (paragraphs.isEmpty() || questions.size < QUESTION_COUNT) null
        else DailyReading(o.getString("title"), paragraphs, questions)
    } catch (e: Exception) {
        null
    }

    private fun parseQuestion(o: JSONObject): QuizQuestion {
        val question = o.getString("question")
        val correct = o.getString("correct").trim()
        // Sıra soruya göre karışır ama her açılışta aynı kalır
        val options = (listOf(correct) + strings(o.getJSONArray("wrong"))).distinct()
            .shuffled(Random(question.hashCode()))
        return QuizQuestion(question, options, options.indexOf(correct), o.optString("explanation"))
    }

    private fun parseMeaning(json: String): WordMeaning? = try {
        val o = JSONObject(json)
        WordMeaning(
            phonetic = o.optString("phonetic"),
            partOfSpeech = o.optString("partOfSpeech"),
            turkish = o.getString("turkish"),
            explanation = o.optString("explanation"),
            sentenceTurkish = o.optString("sentenceTurkish")
        ).takeIf { it.turkish.isNotBlank() }
    } catch (e: Exception) {
        null
    }

    private fun seenTitles(): List<String> = try {
        strings(JSONArray(prefs.getString(TITLES_KEY, "[]")))
    } catch (e: Exception) {
        emptyList()
    }

    private fun strings(array: JSONArray): List<String> =
        (0 until array.length()).map { array.getString(it).trim() }.filter { it.isNotBlank() }

    private companion object {
        const val TITLES_KEY = "seen_titles"
        const val QUESTION_COUNT = 5
    }
}
