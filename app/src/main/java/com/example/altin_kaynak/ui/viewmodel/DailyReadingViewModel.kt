package com.example.altin_kaynak.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.altin_kaynak.data.api.NetworkModule
import com.example.altin_kaynak.data.english.DailyReading
import com.example.altin_kaynak.data.english.DailyReadingRepository
import com.example.altin_kaynak.data.english.WordMeaning
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

// Metinde veya altyazıda dokunulan kelime (altyazıda paragraph satır numarasıdır); meaning ve error boşsa anlam yükleniyordur
data class SelectedWord(
    val word: String,
    val sentence: String,
    val paragraph: Int,
    val start: Int,
    val meaning: WordMeaning? = null,
    val error: String? = null
)

// answers: verilen cevaplar (şık numarası); current: ekrandaki soru
data class QuizState(val current: Int = 0, val answers: List<Int> = emptyList())

class DailyReadingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DailyReadingRepository(application, NetworkModule.chatGptService)

    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    private val _reading = MutableStateFlow<DailyReading?>(null)
    val reading: StateFlow<DailyReading?> = _reading

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _selected = MutableStateFlow<SelectedWord?>(null)
    val selected: StateFlow<SelectedWord?> = _selected

    private val _quiz = MutableStateFlow<QuizState?>(null) // null: sınav kapalı
    val quiz: StateFlow<QuizState?> = _quiz

    private var lookupJob: Job? = null

    val hasApiKey: Boolean get() = NetworkModule.chatGptService.hasApiKey

    init {
        load()
    }

    fun refreshIfNewDay() {
        if (_date.value != LocalDate.now() || (_reading.value == null && !_isLoading.value)) load()
    }

    fun load() {
        if (_isLoading.value || !hasApiKey) return
        val today = LocalDate.now()
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val reading = repository.getReadingFor(today)
                clearSelection()
                _quiz.value = null
                _reading.value = reading
                _date.value = today
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.message ?: "Metin alınamadı."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectWord(word: String, sentence: String, paragraph: Int, start: Int) {
        lookupJob?.cancel()
        val selection = SelectedWord(word, sentence, paragraph, start)
        _selected.value = selection
        lookupJob = viewModelScope.launch {
            _selected.value = try {
                selection.copy(meaning = repository.getMeaning(word, sentence))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                selection.copy(error = e.message ?: "Kelimenin anlamı alınamadı.")
            }
        }
    }

    fun retryWord() {
        _selected.value?.let { selectWord(it.word, it.sentence, it.paragraph, it.start) }
    }

    fun clearSelection() {
        lookupJob?.cancel()
        _selected.value = null
    }

    fun startQuiz() {
        clearSelection()
        _quiz.value = QuizState()
    }

    fun answer(option: Int) {
        val state = _quiz.value ?: return
        if (state.answers.size == state.current) _quiz.value = state.copy(answers = state.answers + option)
    }

    fun nextQuestion() {
        val state = _quiz.value ?: return
        if (state.answers.size > state.current) _quiz.value = state.copy(current = state.current + 1)
    }

    fun closeQuiz() {
        _quiz.value = null
    }
}
