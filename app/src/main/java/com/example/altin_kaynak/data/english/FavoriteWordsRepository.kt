package com.example.altin_kaynak.data.english

import android.content.Context
import org.json.JSONArray

/** Favori kelimeler: Kelimeler, Okuma ve Listening sekmelerinden eklenir, telefonda kalıcı olarak saklanır. */
class FavoriteWordsRepository(context: Context) {

    private val prefs = context.getSharedPreferences("english_favorites", Context.MODE_PRIVATE)

    fun load(): List<DailyWord> = try {
        val array = JSONArray(prefs.getString(KEY, "[]"))
        (0 until array.length()).map { dailyWordFromJson(array.getJSONObject(it)) }
    } catch (e: Exception) {
        emptyList()
    }

    fun save(words: List<DailyWord>) {
        prefs.edit().putString(KEY, JSONArray(words.map { it.toJson() }).toString()).apply()
    }

    private companion object {
        const val KEY = "words"
    }
}
