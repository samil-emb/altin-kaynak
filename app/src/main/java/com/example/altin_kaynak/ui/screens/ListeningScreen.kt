package com.example.altin_kaynak.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.altin_kaynak.data.english.DailyListening
import com.example.altin_kaynak.ui.viewmodel.DailyListeningViewModel
import com.example.altin_kaynak.ui.viewmodel.FavoriteWordsViewModel
import com.example.altin_kaynak.ui.viewmodel.PlayerState
import com.example.altin_kaynak.ui.viewmodel.SelectedWord
import com.example.altin_kaynak.ui.viewmodel.SubtitleState
import com.example.altin_kaynak.ui.viewmodel.containsWord
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val SKIP_MS = 10_000

@Composable
fun ListeningScreen(
    viewModel: DailyListeningViewModel = viewModel(),
    favoritesViewModel: FavoriteWordsViewModel = viewModel()
) {
    val favorites by favoritesViewModel.favorites.collectAsState()
    val selected by viewModel.selected.collectAsState()
    val listening by viewModel.listening.collectAsState()
    val date by viewModel.date.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val player by viewModel.player.collectAsState()
    val subtitles by viewModel.subtitles.collectAsState()
    val showSubtitles by viewModel.showSubtitles.collectAsState()

    // Sekmeden veya uygulamadan çıkınca ses durur
    LifecycleStartEffect(Unit) {
        viewModel.refreshIfNewDay()
        onStopOrDispose { viewModel.pause() }
    }

    // Dinlerken ekran kapanırsa ses de dururdu
    val view = LocalView.current
    DisposableEffect(view, player.isPlaying) {
        view.keepScreenOn = player.isPlaying
        onDispose { view.keepScreenOn = false }
    }

    val current = listening
    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("Bugünün kaydı indiriliyor…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        error != null -> EnglishCenterMessage(error!!, "Tekrar Dene") { viewModel.load() }
        current != null -> ListeningContent(
            listening = current,
            date = date,
            player = player,
            subtitles = subtitles,
            showSubtitles = showSubtitles,
            onToggleSubtitles = viewModel::toggleSubtitles,
            onTogglePlay = viewModel::togglePlay,
            onSeek = viewModel::seekTo,
            onSkip = viewModel::seekBy,
            onRetrySubtitles = viewModel::loadSubtitles,
            selected = selected,
            onWordClick = viewModel::selectWord
        )
    }

    selected?.let {
        WordSheet(
            selected = it,
            isFavorite = favorites.containsWord(it.word),
            onFavoriteClick = favoritesViewModel::toggle,
            onRetry = viewModel::retryWord,
            onDismiss = viewModel::clearSelection
        )
    }
}

@Composable
private fun ListeningContent(
    listening: DailyListening,
    date: LocalDate,
    player: PlayerState,
    subtitles: SubtitleState,
    showSubtitles: Boolean,
    onToggleSubtitles: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkip: (Int) -> Unit,
    onRetrySubtitles: () -> Unit,
    selected: SelectedWord?,
    onWordClick: (word: String, sentence: String, line: Int, start: Int) -> Unit
) {
    // Sürüklerken çubuk parmağı izler, bırakınca ses o noktaya gider
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    val position = dragPosition?.toInt() ?: player.positionMs

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(listening.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                listening.source,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr", "TR"))),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column {
            Slider(
                value = position.toFloat(),
                onValueChange = { dragPosition = it },
                onValueChangeFinished = {
                    dragPosition?.let { onSeek(it.toInt()) }
                    dragPosition = null
                },
                valueRange = 0f..player.durationMs.coerceAtLeast(1).toFloat()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatTime(position), style = MaterialTheme.typography.bodySmall)
                Text(formatTime(player.durationMs), style = MaterialTheme.typography.bodySmall)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = { onSkip(-SKIP_MS) }) { Text("−10 sn", maxLines = 1) }
            Button(
                onClick = onTogglePlay,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text(if (player.isPlaying) "Durdur" else "Oynat", style = MaterialTheme.typography.titleMedium, maxLines = 1)
            }
            OutlinedButton(onClick = { onSkip(SKIP_MS) }) { Text("+10 sn", maxLines = 1) }
        }

        FilledTonalButton(onClick = onToggleSubtitles, modifier = Modifier.fillMaxWidth()) {
            Text(if (showSubtitles) "Altyazıyı Gizle" else "Altyazı")
        }
        if (showSubtitles) SubtitleCard(subtitles, position, selected, onWordClick, onRetrySubtitles)
    }
}

@Composable
private fun SubtitleCard(
    subtitles: SubtitleState,
    positionMs: Int,
    selected: SelectedWord?,
    onWordClick: (word: String, sentence: String, line: Int, start: Int) -> Unit,
    onRetry: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                subtitles.error != null -> {
                    Text(subtitles.error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    TextButton(onClick = onRetry) { Text("Tekrar Dene") }
                }
                subtitles.lines.isEmpty() -> {
                    Text("Altyazı hazırlanıyor…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
                else -> {
                    val lines = subtitles.lines
                    val index = lines.indexOfLast { it.startMs <= positionMs }
                    TappableParagraph(
                        text = lines.getOrNull(index)?.text ?: "…",
                        highlight = selected?.takeIf { it.paragraph == index }?.let { it.start until it.start + it.word.length },
                        style = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center),
                        onWordClick = { word, start ->
                            // Cümle birkaç altyazı satırına bölünmüş olabilir, tamamını bul
                            val offset = lines.take(index).sumOf { it.text.length + 1 } + start
                            onWordClick(word, sentenceAt(lines.joinToString(" ") { it.text }, offset), index, start)
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Anlamını görmek için kelimeye dokun",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun formatTime(ms: Int): String = "%d:%02d".format(Locale.ROOT, ms / 60_000, ms / 1000 % 60)
