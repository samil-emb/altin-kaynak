package com.example.altin_kaynak.data.api

import com.example.altin_kaynak.BuildConfig
import com.example.altin_kaynak.data.english.SubtitleLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class ChatMessage(val role: String, val content: String) // role: "system", "user", "assistant"

class ChatGptService {
    // Ayrı istemci: loglama yok, çünkü loglar API anahtarını (Authorization başlığı) gösterir
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    // Ses yükleme ve çözümleme sohbetten uzun sürer
    private val transcribeClient = client.newBuilder()
        .writeTimeout(60, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .build()

    val hasApiKey: Boolean get() = BuildConfig.OPENAI_API_KEY.isNotBlank()

    /**
     * Sohbeti ChatGPT'ye gönderir ve cevabı döndürür.
     * tools verilirse ChatGPT bu araçları çağırabilir; her çağrı onToolCall ile çalıştırılır,
     * sonucu ChatGPT'ye geri verilir ve son cevap gelene kadar bu tekrar eder.
     */
    suspend fun send(
        messages: List<ChatMessage>,
        tools: JSONArray? = null,
        onToolCall: suspend (name: String, argumentsJson: String) -> String = { _, _ -> "" }
    ): String {
        val conversation = JSONArray().apply {
            messages.forEach { m -> put(JSONObject().put("role", m.role).put("content", m.content)) }
        }

        repeat(MAX_TOOL_ROUNDS) {
            val message = request(conversation, tools)
            val toolCalls = message.optJSONArray("tool_calls")
            if (toolCalls == null || toolCalls.length() == 0) {
                return message.optString("content").trim()
            }
            // ChatGPT bir veya daha fazla araç istedi: isteği sohbete ekle, her aracı çalıştır, sonuçları ekle
            conversation.put(
                JSONObject()
                    .put("role", "assistant")
                    .put("content", JSONObject.NULL)
                    .put("tool_calls", toolCalls)
            )
            for (i in 0 until toolCalls.length()) {
                val call = toolCalls.getJSONObject(i)
                val function = call.getJSONObject("function")
                val result = try {
                    onToolCall(function.getString("name"), function.optString("arguments", "{}"))
                } catch (e: Exception) {
                    "Hata: ${e.message}"
                }
                conversation.put(
                    JSONObject()
                        .put("role", "tool")
                        .put("tool_call_id", call.getString("id"))
                        .put("content", result)
                )
            }
        }
        throw Exception("ChatGPT çok fazla araç çağrısı yaptı, cevap alınamadı.")
    }

    /** Cevabı JSON olarak ister (mesajlardan birinde "JSON" kelimesi geçmeli). JSON metnini döndürür. */
    suspend fun completeJson(messages: List<ChatMessage>): String {
        val conversation = JSONArray().apply {
            messages.forEach { m -> put(JSONObject().put("role", m.role).put("content", m.content)) }
        }
        return request(conversation, tools = null, jsonMode = true).optString("content")
    }

    /** İngilizce ses kaydını zaman bilgili altyazı satırlarına çevirir. */
    suspend fun transcribe(audio: File): List<SubtitleLine> = withContext(Dispatchers.IO) {
        if (!hasApiKey) throw Exception("Altyazı için ChatGPT API anahtarı gerekli.\nlocal.properties dosyasına OPENAI_API_KEY ekleyin.")
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", "audio.mp3", audio.asRequestBody("audio/mpeg".toMediaType()))
            .addFormDataPart("model", "whisper-1") // satır zamanlarını veren model
            .addFormDataPart("language", "en")
            .addFormDataPart("response_format", "verbose_json")
            .addFormDataPart("timestamp_granularities[]", "segment")
            .build()
        val request = Request.Builder()
            .url("https://api.openai.com/v1/audio/transcriptions")
            .header("Authorization", "Bearer ${BuildConfig.OPENAI_API_KEY}")
            .post(body)
            .build()

        val segments = execute(transcribeClient, request).getJSONArray("segments")
        (0 until segments.length()).map {
            val segment = segments.getJSONObject(it)
            SubtitleLine((segment.getDouble("start") * 1000).toInt(), segment.getString("text").trim())
        }.filter { it.text.isNotBlank() }
    }

    private suspend fun request(
        conversation: JSONArray,
        tools: JSONArray?,
        jsonMode: Boolean = false
    ): JSONObject = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("model", BuildConfig.OPENAI_MODEL)
            put("messages", conversation)
            if (tools != null) put("tools", tools)
            if (jsonMode) put("response_format", JSONObject().put("type", "json_object"))
        }

        val request = Request.Builder()
            .url("https://api.openai.com/v1/chat/completions")
            .header("Authorization", "Bearer ${BuildConfig.OPENAI_API_KEY}")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()

        execute(client, request)
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
    }

    private fun execute(client: OkHttpClient, request: Request): JSONObject =
        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val apiError = runCatching {
                    JSONObject(text).getJSONObject("error").getString("message")
                }.getOrNull()
                throw Exception("ChatGPT hatası (${response.code}): ${apiError ?: text.take(200)}")
            }
            JSONObject(text)
        }

    private companion object {
        const val MAX_TOOL_ROUNDS = 5
    }
}
