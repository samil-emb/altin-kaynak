package com.example.altin_kaynak.ui.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

// Ekran boyutu: Normal (varsayılan) veya küçük ekranlar için Kompakt
enum class DisplayMode(val label: String) {
    NORMAL("Normal"),
    COMPACT("Kompakt")
}

// Tema: telefonun ayarına uy, her zaman açık veya her zaman koyu
enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    DARK("Koyu")
}

data class AppSettings(
    val displayMode: DisplayMode = DisplayMode.NORMAL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

object AppSettingsStore {
    private const val PREFS = "display_settings"
    private const val DISPLAY_KEY = "display_mode"
    private const val THEME_KEY = "theme_mode"

    fun load(context: Context): AppSettings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val display = prefs.getString(DISPLAY_KEY, null)
        val theme = prefs.getString(THEME_KEY, null)
        return AppSettings(
            displayMode = DisplayMode.entries.firstOrNull { it.name == display } ?: DisplayMode.NORMAL,
            themeMode = ThemeMode.entries.firstOrNull { it.name == theme } ?: ThemeMode.SYSTEM
        )
    }

    fun save(context: Context, settings: AppSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(DISPLAY_KEY, settings.displayMode.name)
            .putString(THEME_KEY, settings.themeMode.name)
            .apply()
    }
}

/**
 * Kompakt modda her şeyi orantılı küçültür: boşluklar ve bileşenler (density) ile
 * yazılar (fontScale). Telefonun yazı boyutu çok büyükse uygulama içinde sınırlanır.
 * İçerik her iki modda da aynı yerde çağrılır; böylece mod değişince ekran durumu sıfırlanmaz.
 */
@Composable
fun DisplayModeScaler(mode: DisplayMode, content: @Composable () -> Unit) {
    val system = LocalDensity.current
    val density = when (mode) {
        DisplayMode.NORMAL -> system
        DisplayMode.COMPACT -> Density(
            density = system.density * 0.85f,
            fontScale = minOf(system.fontScale, 1.1f) * 0.9f
        )
    }
    CompositionLocalProvider(LocalDensity provides density, content = content)
}
