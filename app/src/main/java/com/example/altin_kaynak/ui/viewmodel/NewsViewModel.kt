package com.example.altin_kaynak.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.altin_kaynak.data.api.NetworkModule
import com.example.altin_kaynak.data.news.NewsCategory
import com.example.altin_kaynak.data.news.NewsItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NewsViewModel : ViewModel() {
    private val newsService = NetworkModule.newsService

    private val _allNews = MutableStateFlow<List<NewsItem>>(emptyList())

    // null = bütün haberler
    private val _selectedCategory = MutableStateFlow<NewsCategory?>(null)
    val selectedCategory: StateFlow<NewsCategory?> = _selectedCategory

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // Filtre yerelde uygulanır: haberler bir kez çekilir, kategori değişince yeniden indirilmez
    val news: StateFlow<List<NewsItem>> = combine(_allNews, _selectedCategory) { list, category ->
        if (category == null) list else list.filter { it.category == category }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refresh()
    }

    fun selectCategory(category: NewsCategory?) {
        _selectedCategory.value = category
    }

    fun refresh() {
        if (_isLoading.value) return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _allNews.value = newsService.getAllNews()
            } catch (e: Exception) {
                _error.value = e.message ?: "Haberler alınamadı."
            } finally {
                _isLoading.value = false
            }
        }
    }
}
