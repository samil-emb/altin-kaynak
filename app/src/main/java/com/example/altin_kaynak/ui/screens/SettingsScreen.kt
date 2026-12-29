package com.example.altin_kaynak.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.altin_kaynak.ui.theme.AppSettings
import com.example.altin_kaynak.ui.theme.DisplayMode
import com.example.altin_kaynak.ui.theme.ThemeMode

// Seçimler "Kaydet"e basılınca uygulanır; kaydetmeden çıkılırsa eski ayarlar kalır
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onSave: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var displayMode by rememberSaveable { mutableStateOf(settings.displayMode) }
    var themeMode by rememberSaveable { mutableStateOf(settings.themeMode) }
    val edited = AppSettings(displayMode, themeMode)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            OptionGroup("Görünüm", ThemeMode.entries, themeMode, { it.label }) { themeMode = it }
            OptionGroup("Ekran boyutu", DisplayMode.entries, displayMode, { it.label }) { displayMode = it }

            Button(
                onClick = {
                    onSave(edited)
                    Toast.makeText(context, "Ayarlar kaydedildi", Toast.LENGTH_SHORT).show()
                    onBack()
                },
                enabled = edited != settings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Kaydet", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun <T> OptionGroup(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(option) },
                    label = { Text(label(option)) }
                )
            }
        }
    }
}
