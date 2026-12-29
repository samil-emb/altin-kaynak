package com.example.altin_kaynak.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.altin_kaynak.data.api.NetworkModule
import com.example.altin_kaynak.data.db.AppDatabase
import com.example.altin_kaynak.data.db.SavingsEntity
import com.example.altin_kaynak.data.model.GoldPrice
import com.example.altin_kaynak.data.model.SAVINGS_TYPES
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SavingsLine(
    val entity: SavingsEntity,
    val value: Double
)

data class OwnerGroup(
    val owner: String,
    val items: List<SavingsLine>,
    val totalValue: Double
)

// Geçmiş bir tarihin Altınkaynak fiyatlarıyla yapılan simülasyon
data class HistoricalSimulation(
    val dateMillis: Long,
    val prices: List<GoldPrice>
)

class SavingsViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).savingsDao()
    private val haremService = NetworkModule.haremApiService
    private val altinkaynakService = NetworkModule.altinkaynakService

    private val savings: StateFlow<List<SavingsEntity>> = dao.getAllSavings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val owners: StateFlow<List<String>> = dao.getOwners()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<String>> = dao.getNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSource = MutableStateFlow(PriceSource.ALTINKAYNAK)
    val selectedSource: StateFlow<PriceSource> = _selectedSource

    private val _prices = MutableStateFlow<List<GoldPrice>>(emptyList())

    private val _simulatedGramPrice = MutableStateFlow<Double?>(null)
    val simulatedGramPrice: StateFlow<Double?> = _simulatedGramPrice

    private val _historical = MutableStateFlow<HistoricalSimulation?>(null)
    val historical: StateFlow<HistoricalSimulation?> = _historical

    private val _historicalLoading = MutableStateFlow(false)
    val historicalLoading: StateFlow<Boolean> = _historicalLoading

    private val _historicalError = MutableStateFlow<String?>(null)
    val historicalError: StateFlow<String?> = _historicalError

    val currentGramPrice: StateFlow<Double> = combine(_prices, _selectedSource) { priceList, source ->
        gramPriceOf(priceList, source)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    private val effectivePrices: StateFlow<List<GoldPrice>> = combine(_prices, _simulatedGramPrice, _selectedSource, _historical) { priceList, simGram, source, hist ->
        if (hist != null) return@combine hist.prices
        if (simGram == null) return@combine priceList
        val realGram = gramPriceOf(priceList, source)
        if (realGram <= 0.0) return@combine priceList
        val ratio = simGram / realGram
        priceList.map { it.copy(buy = it.buy * ratio, sell = it.sell * ratio) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groups: StateFlow<List<OwnerGroup>> = combine(savings, effectivePrices, _selectedSource, _historical) { list, priceList, selected, hist ->
        // Geçmiş tarih verisi sadece Altınkaynak'tan geliyor, o yüzden Altınkaynak kodlarıyla eşleştir
        val source = if (hist != null) PriceSource.ALTINKAYNAK else selected
        list.groupBy { it.owner }
            .map { (owner, items) ->
                val lines = items
                    .sortedByDescending { it.createdAt }
                    .map { SavingsLine(it, valueOf(it, source, priceList)) }
                OwnerGroup(owner, lines, lines.sumOf { it.value })
            }
            .sortedBy { it.owner.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalValue: StateFlow<Double> = groups
        .map { list -> list.sumOf { it.totalValue } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        loadPrices(PriceSource.ALTINKAYNAK)
    }

    fun selectSource(source: PriceSource) {
        _selectedSource.value = source
        loadPrices(source)
    }

    fun addSaving(owner: String, type: String, quantity: Double, note: String = "") {
        viewModelScope.launch {
            dao.insert(SavingsEntity(owner = owner.trim(), type = type, quantity = quantity, note = note.trim()))
        }
    }

    fun deleteSaving(item: SavingsEntity) {
        viewModelScope.launch {
            dao.delete(item)
        }
    }

    fun applySimulation(gramPrice: Double) {
        _historical.value = null
        _simulatedGramPrice.value = gramPrice
    }

    fun applyHistoricalDate(utcMillis: Long) {
        viewModelScope.launch {
            _historicalLoading.value = true
            _historicalError.value = null
            try {
                val list = altinkaynakService.getGoldPricesForDate(utcMillis)
                if (list.isEmpty()) {
                    _historicalError.value = "Bu tarih için Altınkaynak verisi bulunamadı."
                } else {
                    _simulatedGramPrice.value = null
                    _historical.value = HistoricalSimulation(utcMillis, list)
                }
            } catch (e: Exception) {
                _historicalError.value = e.message ?: "Geçmiş fiyatlar alınamadı."
            } finally {
                _historicalLoading.value = false
            }
        }
    }

    fun historicalGramPrice(): Double =
        _historical.value?.let { gramPriceOf(it.prices, PriceSource.ALTINKAYNAK) } ?: 0.0

    fun resetSimulation() {
        _simulatedGramPrice.value = null
        _historical.value = null
        _historicalError.value = null
    }

    private fun loadPrices(source: PriceSource) {
        viewModelScope.launch {
            _prices.value = try {
                when (source) {
                    PriceSource.ALTINKAYNAK -> altinkaynakService.getPrices()
                    PriceSource.HAREM -> fetchHaremPrices()
                }
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    private suspend fun fetchHaremPrices(): List<GoldPrice> {
        val response = haremService.getAllPrices(NetworkModule.HAREM_API_KEY)
        val wantedSymbols = SAVINGS_TYPES.map { it.haremSymbol }.toSet()
        return response.data
            .filter { it.symbol in wantedSymbols }
            .map { item -> GoldPrice(symbol = item.symbol, name = item.symbol, buy = item.bid, sell = item.ask) }
    }

    private fun valueOf(item: SavingsEntity, source: PriceSource, prices: List<GoldPrice>): Double {
        val info = SAVINGS_TYPES.find { it.label == item.type } ?: return 0.0
        val symbol = if (source == PriceSource.ALTINKAYNAK) info.altinkaynakSymbol else info.haremSymbol
        val price = prices.find { it.symbol == symbol } ?: return 0.0
        return item.quantity * price.buy
    }

    private fun gramPriceOf(prices: List<GoldPrice>, source: PriceSource): Double {
        val info = SAVINGS_TYPES.first { it.label == "Gram Altın" }
        val symbol = if (source == PriceSource.ALTINKAYNAK) info.altinkaynakSymbol else info.haremSymbol
        return prices.find { it.symbol == symbol }?.buy ?: 0.0
    }
}
