package com.example.altin_kaynak.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.altin_kaynak.data.english.DailyReading
import com.example.altin_kaynak.data.english.DailyWord
import com.example.altin_kaynak.data.english.QuizQuestion
import com.example.altin_kaynak.data.english.WordExample
import com.example.altin_kaynak.data.english.WordMeaning
import com.example.altin_kaynak.ui.viewmodel.DailyReadingViewModel
import com.example.altin_kaynak.ui.viewmodel.FavoriteWordsViewModel
import com.example.altin_kaynak.ui.viewmodel.QuizState
import com.example.altin_kaynak.ui.viewmodel.SelectedWord
import com.example.altin_kaynak.ui.viewmodel.containsWord
import java.text.BreakIterator
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ReadingScreen(
    viewModel: DailyReadingViewModel = viewModel(),
    favoritesViewModel: FavoriteWordsViewModel = viewModel()
) {
    val favorites by favoritesViewModel.favorites.collectAsState()
    val reading by viewModel.reading.collectAsState()
    val date by viewModel.date.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val selected by viewModel.selected.collectAsState()
    val quiz by viewModel.quiz.collectAsState()

    LifecycleResumeEffect(Unit) {
        viewModel.refreshIfNewDay()
        onPauseOrDispose { }
    }

    val current = reading
    val quizState = quiz
    when {
        !viewModel.hasApiKey -> EnglishCenterMessage("ChatGPT API anahtarı eklenmemiş.\nlocal.properties dosyasına OPENAI_API_KEY ekleyin.")
        current != null && quizState != null -> {
            BackHandler(onBack = viewModel::closeQuiz)
            QuizContent(
                questions = current.questions,
                state = quizState,
                onAnswer = viewModel::answer,
                onNext = viewModel::nextQuestion,
                onRestart = viewModel::startQuiz,
                onClose = viewModel::closeQuiz
            )
        }
        current != null -> ReadingContent(current, date, selected, viewModel::selectWord, viewModel::startQuiz)
        error != null && !isLoading -> EnglishCenterMessage(error!!, "Tekrar Dene") { viewModel.load() }
        else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("Bugünün metni hazırlanıyor…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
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

// ---------- Metin ----------

@Composable
private fun ReadingContent(
    reading: DailyReading,
    date: LocalDate,
    selected: SelectedWord?,
    onWordClick: (word: String, sentence: String, paragraph: Int, start: Int) -> Unit,
    onQuizClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(reading.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr", "TR"))),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Anlamını görmek için kelimeye dokun",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        reading.paragraphs.forEachIndexed { index, paragraph ->
            TappableParagraph(
                text = paragraph,
                highlight = selected?.takeIf { it.paragraph == index }?.let { it.start until it.start + it.word.length },
                onWordClick = { word, start -> onWordClick(word, sentenceAt(paragraph, start), index, start) }
            )
        }
        Button(
            onClick = onQuizClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Sınav", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun TappableParagraph(
    text: String,
    highlight: IntRange?,
    style: TextStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp, lineHeight = 30.sp),
    onWordClick: (String, Int) -> Unit
) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val currentOnWordClick by rememberUpdatedState(onWordClick)
    val highlightStyle = SpanStyle(
        background = MaterialTheme.colorScheme.primaryContainer,
        color = MaterialTheme.colorScheme.onPrimaryContainer
    )
    Text(
        text = buildAnnotatedString {
            append(text)
            if (highlight != null) addStyle(highlightStyle, highlight.first, highlight.last + 1)
        },
        style = style,
        onTextLayout = { layout = it },
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(text) {
                detectTapGestures { position ->
                    val result = layout ?: return@detectTapGestures
                    // Satırın yanındaki boşluğa dokunma sayılmasın
                    val line = result.getLineForVerticalPosition(position.y)
                    if (position.x !in result.getLineLeft(line)..result.getLineRight(line)) return@detectTapGestures
                    val offset = result.getOffsetForPosition(position)
                    WORD_REGEX.findAll(text)
                        .firstOrNull { offset in it.range.first..it.range.last + 1 }
                        ?.let { currentOnWordClick(it.value, it.range.first) }
                }
            }
    )
}

// don't, well-known gibi kelimeler tek parça sayılır
private val WORD_REGEX = Regex("\\p{L}+(?:['’-]\\p{L}+)*")

internal fun sentenceAt(paragraph: String, offset: Int): String {
    val iterator = BreakIterator.getSentenceInstance(Locale.ENGLISH).apply { setText(paragraph) }
    val end = iterator.following(offset)
    return paragraph.substring(iterator.previous(), end).trim()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WordSheet(
    selected: SelectedWord,
    isFavorite: Boolean,
    onFavoriteClick: (DailyWord) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        // Yarım açık durum yok: geri tuşu pencereyi tek seferde kapatır
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
        ) {
            val meaning = selected.meaning
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    selected.word,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                // Anlam gelmeden eklenemez, yoksa favoriye boş kelime kaydedilir
                if (meaning != null) {
                    FavoriteButton(isFavorite) { onFavoriteClick(meaning.toDailyWord(selected)) }
                }
            }
            when {
                meaning != null -> {
                    Text(
                        listOf(meaning.phonetic, meaning.partOfSpeech).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(meaning.turkish, style = MaterialTheme.typography.titleLarge)
                    if (meaning.explanation.isNotBlank()) {
                        SectionLabel("Açıklama")
                        Text(meaning.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                    SectionLabel("Cümle")
                    Text(selected.sentence, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                    Text(
                        meaning.sentenceTurkish,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                selected.error != null -> {
                    Spacer(Modifier.height(8.dp))
                    Text(selected.error, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onRetry) { Text("Tekrar Dene") }
                }
                else -> {
                    Spacer(Modifier.height(16.dp))
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

// Okuma ve altyazıdan eklenen favoride örnek olarak kelimenin geçtiği cümle saklanır
private fun WordMeaning.toDailyWord(selected: SelectedWord) = DailyWord(
    word = selected.word.lowercase(Locale.ENGLISH),
    phonetic = phonetic,
    partOfSpeech = partOfSpeech,
    turkish = turkish,
    explanation = explanation,
    usage = "",
    examples = listOf(WordExample(selected.sentence, sentenceTurkish)),
    synonyms = emptyList()
)

// ---------- Sınav ----------

@Composable
private fun QuizContent(
    questions: List<QuizQuestion>,
    state: QuizState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit,
    onClose: () -> Unit
) {
    val finished = state.current >= questions.size
    // Her soruda sayfa en üstten başlasın
    val scrollState = key(state.current) { rememberScrollState() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (finished) {
            QuizResult(questions, state.answers)
            Button(onClick = onRestart, modifier = Modifier.fillMaxWidth()) { Text("Tekrar Çöz") }
        } else {
            QuestionContent(questions, state, onAnswer, onNext)
        }
        OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Metne Dön") }
    }
}

@Composable
private fun QuestionContent(
    questions: List<QuizQuestion>,
    state: QuizState,
    onAnswer: (Int) -> Unit,
    onNext: () -> Unit
) {
    val question = questions[state.current]
    val answer = state.answers.getOrNull(state.current)

    Text(
        "Soru ${state.current + 1} / ${questions.size}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(question.question, style = MaterialTheme.typography.titleLarge)
    question.options.forEachIndexed { index, option ->
        val isCorrect = answer != null && index == question.correctIndex
        val isWrong = answer == index && !isCorrect
        val colors = MaterialTheme.colorScheme
        Card(
            onClick = { onAnswer(index) },
            enabled = answer == null,
            colors = when {
                isCorrect -> CardDefaults.cardColors(
                    disabledContainerColor = colors.primaryContainer,
                    disabledContentColor = colors.onPrimaryContainer
                )
                isWrong -> CardDefaults.cardColors(
                    disabledContainerColor = colors.errorContainer,
                    disabledContentColor = colors.onErrorContainer
                )
                else -> CardDefaults.cardColors()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            val mark = if (isCorrect) "  ✓" else if (isWrong) "  ✗" else ""
            Text("${'A' + index}) $option$mark", modifier = Modifier.padding(16.dp))
        }
    }
    if (answer != null) {
        Text(
            if (answer == question.correctIndex) "Doğru!" else "Yanlış",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (answer == question.correctIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
        Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.current == questions.lastIndex) "Sonucu Gör" else "Sonraki Soru")
        }
    }
}

@Composable
private fun QuizResult(questions: List<QuizQuestion>, answers: List<Int>) {
    val correct = questions.indices.count { answers.getOrNull(it) == questions[it].correctIndex }
    Text("Sınav bitti", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(
        "$correct / ${questions.size} doğru",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.primary
    )
    questions.forEachIndexed { index, question ->
        val isCorrect = answers.getOrNull(index) == question.correctIndex
        Column {
            Text("${if (isCorrect) "✓" else "✗"} ${index + 1}. ${question.question}", style = MaterialTheme.typography.bodyMedium)
            if (!isCorrect) {
                Text(
                    "Doğru cevap: ${question.options[question.correctIndex]}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
