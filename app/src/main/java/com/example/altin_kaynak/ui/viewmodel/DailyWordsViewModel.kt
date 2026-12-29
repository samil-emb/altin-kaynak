package com.example.altin_kaynak.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.altin_kaynak.data.api.NetworkModule
import com.example.altin_kaynak.data.english.DailyWord
import com.example.altin_kaynak.data.english.DailyWordsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

class DailyWordsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DailyWordsRepository(application, NetworkModule.chatGptService)

    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    private val _words = MutableStateFlow<List<DailyWord>>(emptyList())
    val words: StateFlow<List<DailyWord>> = _words

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    val hasApiKey: Boolean get() = NetworkModule.chatGptService.hasApiKey

    init {
        load()
    }

    // Ekran her açıldığında çağrılır: gün değiştiyse yeni kelimeleri getirir
    fun refreshIfNewDay() {
        if (_date.value != LocalDate.now() || (_words.value.isEmpty() && !_isLoading.value)) load()
    }

    fun load() {
        if (_isLoading.value || !hasApiKey) return
        val today = LocalDate.now()
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _words.value = repository.getWordsFor(today)
                _date.value = today
            } catch (e: Exception) {
                _error.value = e.message ?: "Kelimeler alınamadı."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
