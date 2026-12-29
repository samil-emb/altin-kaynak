package com.example.altin_kaynak.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.altin_kaynak.data.english.DailyWord
import com.example.altin_kaynak.data.english.FavoriteWordsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Günlük bölümündeki sekmeler bu ViewModel'i ortak kullanır
class FavoriteWordsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FavoriteWordsRepository(application)

    private val _favorites = MutableStateFlow(repository.load()) // en son eklenen en üstte
    val favorites: StateFlow<List<DailyWord>> = _favorites

    fun toggle(word: DailyWord) {
        val current = _favorites.value
        val updated = if (current.containsWord(word.word)) {
            current.filterNot { it.word.equals(word.word, ignoreCase = true) }
        } else {
            listOf(word) + current
        }
        _favorites.value = updated
        repository.save(updated)
    }
}

fun List<DailyWord>.containsWord(word: String): Boolean = any { it.word.equals(word, ignoreCase = true) }
