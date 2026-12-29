package com.example.altin_kaynak.data.api

import com.example.altin_kaynak.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ChatMessage(val role: String, val content: String) // role: "system", "user", "assistant"

class ChatGptService {
    // Ayrı istemci: loglama yok, çünkü loglar API anahtarını (Authorization başlığı) gösterir
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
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

        client.newCall(request).execute().use { response ->
            val text = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val apiError = runCatching {
                    JSONObject(text).getJSONObject("error").getString("message")
                }.getOrNull()
                throw Exception("ChatGPT hatası (${response.code}): ${apiError ?: text.take(200)}")
            }
            JSONObject(text)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
        }
    }

    private companion object {
        const val MAX_TOOL_ROUNDS = 5
    }
}
