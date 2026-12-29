package com.example.altin_kaynak.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.altin_kaynak.data.api.ChatGptService
import com.example.altin_kaynak.data.api.ChatMessage
import com.example.altin_kaynak.data.api.NetworkModule
import com.example.altin_kaynak.data.db.AppDatabase
import com.example.altin_kaynak.data.model.GoldPrice
import com.example.altin_kaynak.data.model.SAVINGS_TYPES
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.ZoneOffset
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val savingsDao = AppDatabase.getDatabase(application).savingsDao()
    private val chatService = NetworkModule.chatGptService
    private val altinkaynakService = NetworkModule.altinkaynakService

    // Ekranda gösterilen mesajlar (sistem mesajı hariç)
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    val hasApiKey: Boolean get() = chatService.hasApiKey

    fun send(text: String) {
        val question = text.trim()
        if (question.isEmpty() || _isLoading.value) return

        _error.value = null
        _messages.value = _messages.value + ChatMessage("user", question)
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val systemMessage = ChatMessage("system", buildSystemPrompt())
                val answer = chatService.send(
                    messages = listOf(systemMessage) + _messages.value,
                    tools = tools,
                    onToolCall = ::runTool
                )
                _messages.value = _messages.value + ChatMessage("assistant", answer)
            } catch (e: Exception) {
                _error.value = e.message ?: "Bilinmeyen hata"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clear() {
        _messages.value = emptyList()
        _error.value = null
    }

    // Her soruda güncel Altınkaynak fiyatlarını ve kullanıcının birikimlerini ChatGPT'ye bağlam olarak verir.
    // Favoriler gönderilmez.
    private suspend fun buildSystemPrompt(): String {
        val priceList: List<GoldPrice>? = try {
            altinkaynakService.getPrices()
        } catch (e: Exception) {
            null
        }
        val pricesText = priceList?.joinToString("\n") {
            "- ${it.name}: Alış ${tl(it.buy)}, Satış ${tl(it.sell)}"
        } ?: "(Güncel fiyatlar şu an alınamadı)"

        val now = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date())

        return """
            |Sen Türkçe konuşan bir altın ve döviz piyasası yorumcususun.
            |Kullanıcının sorularını kısa, anlaşılır ve samimi bir dille yanıtla.
            |Yorum yaparken aşağıdaki güncel Altınkaynak fiyatlarını ve kullanıcının birikimlerini kullan.
            |Kesin tahmin verme; gerektiğinde bunun yatırım tavsiyesi olmadığını belirt.
            |Kullanıcı geçmiş bir tarihteki fiyatları, birikimlerinin o tarihteki değerini ya da
            |iki tarih arasındaki değişimi sorarsa get_altinkaynak_prices_for_date aracını kullan
            |(gerekirse birden fazla tarih için çağır). Tahmin yürütme, aracın verdiği rakamları kullan.
            |
            |Tarih: $now
            |
            |Güncel Altınkaynak fiyatları:
            |$pricesText
            |
            |Kullanıcının birikimleri (değerler Altınkaynak alış fiyatıyla hesaplandı):
            |${buildSavingsText(priceList.orEmpty())}
        """.trimMargin()
    }

    private suspend fun buildSavingsText(prices: List<GoldPrice>): String {
        val savings = savingsDao.getAllSavings().first()
        if (savings.isEmpty()) return "(Kullanıcının kayıtlı birikimi yok)"

        fun valueOf(type: String, quantity: Double): Double {
            val symbol = SAVINGS_TYPES.find { it.label == type }?.altinkaynakSymbol ?: return 0.0
            val price = prices.find { it.symbol == symbol } ?: return 0.0
            return quantity * price.buy
        }

        var grandTotal = 0.0
        val lines = savings.groupBy { it.owner }.toSortedMap().map { (owner, items) ->
            var ownerTotal = 0.0
            val itemLines = items.joinToString("\n") { item ->
                val value = valueOf(item.type, item.quantity)
                ownerTotal += value
                val note = if (item.note.isNotBlank()) " (not: ${item.note})" else ""
                "  - ${"%.2f".format(item.quantity)} adet/gram ${item.type}: ${tl(value)}$note"
            }
            grandTotal += ownerTotal
            "- $owner (toplam ${tl(ownerTotal)}):\n$itemLines"
        }
        return lines.joinToString("\n") + "\nGenel toplam: ${tl(grandTotal)}"
    }

    // ChatGPT'nin çağırabileceği araçların tanımı
    private val tools = JSONArray().put(
        JSONObject()
            .put("type", "function")
            .put(
                "function", JSONObject()
                    .put("name", "get_altinkaynak_prices_for_date")
                    .put(
                        "description",
                        "Belirli bir tarihteki Altınkaynak altın fiyatlarını ve kullanıcının birikimlerinin o tarihteki TL değerini getirir."
                    )
                    .put(
                        "parameters", JSONObject()
                            .put("type", "object")
                            .put(
                                "properties", JSONObject().put(
                                    "date", JSONObject()
                                        .put("type", "string")
                                        .put("description", "Tarih, YYYY-AA-GG biçiminde (örn. 2026-06-01). Bugünden ileri olamaz.")
                                )
                            )
                            .put("required", JSONArray().put("date"))
                    )
            )
    )

    private suspend fun runTool(name: String, argumentsJson: String): String {
        if (name != "get_altinkaynak_prices_for_date") return "Bilinmeyen araç: $name"

        val date = try {
            LocalDate.parse(JSONObject(argumentsJson).getString("date"))
        } catch (e: Exception) {
            return "Geçersiz tarih. YYYY-AA-GG biçiminde ver."
        }
        if (date.isAfter(LocalDate.now())) return "Gelecek tarih için veri yok."

        val utcMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val prices = altinkaynakService.getGoldPricesForDate(utcMillis)
        if (prices.isEmpty()) return "$date için Altınkaynak verisi bulunamadı."

        // Birikim türlerini tanıdık adlarıyla göster (sitenin açıklamaları uzun ve karışık)
        val labels = SAVINGS_TYPES.associate { it.altinkaynakSymbol to it.label }
        val pricesText = prices.joinToString("\n") {
            "- ${labels[it.symbol] ?: it.name} (${it.symbol}): Alış ${tl(it.buy)}, Satış ${tl(it.sell)}"
        }
        return """
            |Tarih: $date
            |Altınkaynak fiyatları:
            |$pricesText
            |
            |Kullanıcının birikimlerinin bu tarihteki değeri (alış fiyatıyla):
            |${buildSavingsText(prices)}
        """.trimMargin()
    }

    private fun tl(value: Double) = "%.2f TL".format(value)
}
