package com.example.altin_kaynak.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.altin_kaynak.data.english.DailyWord
import com.example.altin_kaynak.data.english.GRAMMAR_TOPICS
import com.example.altin_kaynak.data.english.GrammarItem
import com.example.altin_kaynak.data.english.TENSES
import com.example.altin_kaynak.data.english.Tense
import com.example.altin_kaynak.ui.viewmodel.DailyWordsViewModel
import com.example.altin_kaynak.ui.viewmodel.FavoriteWordsViewModel
import com.example.altin_kaynak.ui.viewmodel.containsWord
import java.time.format.DateTimeFormatter
import java.util.Locale

// ---------- İngilizce menüsü ----------

@Composable
fun EnglishMenuScreen(onLessonsClick: () -> Unit, onDailyClick: () -> Unit, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        EnglishTopBar("İngilizce", onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            MenuButton("Dersler", onLessonsClick)
            MenuButton("Günlük", onDailyClick)
        }
    }
}

@Composable
private fun MenuButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        Text(text, style = MaterialTheme.typography.titleLarge)
    }
}

// ---------- Günlük: Kelimeler / Okuma / Listening / Favoriler ----------

private val DAILY_TABS = listOf("Kelimeler", "Okuma", "Listening", "Favoriler")

@Composable
fun DailyScreen(onBack: () -> Unit) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        EnglishTopBar("Günlük", onBack)
        TabRow(selectedTabIndex = selectedTab) {
            DAILY_TABS.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index }
                ) {
                    // Dört sekme dar ekrana sığsın diye yan boşluk yok
                    Text(
                        title,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        modifier = Modifier.padding(vertical = 14.dp)
                    )
                }
            }
        }
        when (selectedTab) {
            0 -> DailyWordsScreen()
            1 -> ReadingScreen()
            2 -> ListeningScreen()
            3 -> FavoriteWordsScreen()
        }
    }
}

// ---------- Günlük 5 kelime ----------

@Composable
fun DailyWordsScreen(
    viewModel: DailyWordsViewModel = viewModel(),
    favoritesViewModel: FavoriteWordsViewModel = viewModel()
) {
    val favorites by favoritesViewModel.favorites.collectAsState()
    val words by viewModel.words.collectAsState()
    val date by viewModel.date.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var expanded by remember { mutableStateOf(setOf(0)) } // ilk kelime açık başlasın

    // Uygulama arka plandan dönünce gün değiştiyse yenile
    LifecycleResumeEffect(Unit) {
        viewModel.refreshIfNewDay()
        onPauseOrDispose { }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)) {
            Text("Günün 5 Kelimesi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr", "TR"))),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        when {
            !viewModel.hasApiKey -> EnglishCenterMessage("ChatGPT API anahtarı eklenmemiş.\nlocal.properties dosyasına OPENAI_API_KEY ekleyin.")
            isLoading && words.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("Bugünün kelimeleri hazırlanıyor…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            error != null && words.isEmpty() -> EnglishCenterMessage(error!!, "Tekrar Dene") { viewModel.load() }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(words, key = { _, w -> w.word }) { index, word ->
                    WordCard(
                        number = index + 1,
                        word = word,
                        expanded = index in expanded,
                        isFavorite = favorites.containsWord(word.word),
                        onFavoriteClick = { favoritesViewModel.toggle(word) },
                        onToggle = { expanded = if (index in expanded) expanded - index else expanded + index }
                    )
                }
            }
        }
    }
}

// ---------- Favori kelimeler ----------

@Composable
fun FavoriteWordsScreen(viewModel: FavoriteWordsViewModel = viewModel()) {
    val favorites by viewModel.favorites.collectAsState()
    var expanded by remember { mutableStateOf(emptySet<String>()) }

    if (favorites.isEmpty()) {
        EnglishCenterMessage("Henüz favori kelimen yok.\nKelimeler, Okuma veya Listening sekmesinde kalbe dokunarak ekleyebilirsin.")
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(favorites, key = { _, w -> w.word.lowercase() }) { index, word ->
            WordCard(
                number = index + 1,
                word = word,
                expanded = word.word in expanded,
                isFavorite = true,
                onFavoriteClick = { viewModel.toggle(word) },
                onToggle = { expanded = if (word.word in expanded) expanded - word.word else expanded + word.word }
            )
        }
    }
}

@Composable
internal fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WordCard(
    number: Int,
    word: DailyWord,
    expanded: Boolean,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$number. ${word.word}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    // Kelimenin yanında değil altında: uzun kelimede yer kalmayınca harf harf alta iniyordu
                    if (word.phonetic.isNotBlank()) {
                        Text(
                            text = word.phonetic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = listOf(word.partOfSpeech, word.turkish).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                FavoriteButton(isFavorite, onFavoriteClick)
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Kapat" else "Aç"
                )
            }

            if (expanded) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
                if (word.explanation.isNotBlank()) {
                    SectionLabel("Açıklama")
                    Text(word.explanation, style = MaterialTheme.typography.bodyMedium)
                }
                if (word.usage.isNotBlank()) {
                    SectionLabel("Kullanım")
                    Text(word.usage, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                }
                if (word.examples.isNotEmpty()) {
                    SectionLabel("Örnekler")
                    word.examples.forEach { ExampleRow(it.en, it.tr) }
                }
                if (word.synonyms.isNotEmpty()) {
                    SectionLabel("Eş anlamlılar")
                    Text(word.synonyms.joinToString(", "), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

// ---------- Dersler: Tense'ler / Edat, bağlaç vb. ----------

private val LESSON_TABS = listOf("Tense'ler", "Edat, Bağlaç vb.")

@Composable
fun LessonsScreen(onTenseClick: (Int) -> Unit, onGrammarClick: (Int) -> Unit, onBack: () -> Unit) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        EnglishTopBar("Dersler", onBack)
        TabRow(selectedTabIndex = selectedTab) {
            LESSON_TABS.forEachIndexed { index, title ->
                Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title, maxLines = 1) })
            }
        }
        when (selectedTab) {
            0 -> TenseList(onTenseClick)
            1 -> GrammarList(onGrammarClick)
        }
    }
}

@Composable
private fun TenseList(onTenseClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TENSES.withIndex().groupBy { it.value.group }.forEach { (group, items) ->
            item(key = "group_$group") {
                Text(
                    text = when (group) {
                        "Present" -> "Şimdiki zamanlar (Present)"
                        "Past" -> "Geçmiş zamanlar (Past)"
                        else -> "Gelecek zamanlar (Future)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items.forEach { (index, tense) ->
                item(key = tense.name) { LessonCard(tense.name, tense.turkishName) { onTenseClick(index) } }
            }
        }
    }
}

@Composable
private fun GrammarList(onGrammarClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(GRAMMAR_TOPICS, key = { _, t -> t.name }) { index, topic ->
            LessonCard(topic.turkishName, topic.name) { onGrammarClick(index) }
        }
    }
}

@Composable
private fun LessonCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

// ---------- Edat, bağlaç vb. ayrıntısı ----------

@Composable
fun GrammarDetailScreen(index: Int, onBack: () -> Unit) {
    val topic = GRAMMAR_TOPICS.getOrNull(index) ?: return

    Column(modifier = Modifier.fillMaxSize()) {
        EnglishTopBar(topic.turkishName, onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(topic.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(topic.description, style = MaterialTheme.typography.bodyMedium)
            }
            item { TipCard(topic.tip) }
            topic.sections.forEach { section ->
                item { SectionLabel(section.title) }
                items(section.items) { GrammarItemCard(it) }
            }
        }
    }
}

@Composable
private fun GrammarItemCard(item: GrammarItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                item.term,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(item.turkish, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            ExampleRow(item.en, item.tr)
        }
    }
}

// ---------- Tense ayrıntısı ----------

@Composable
fun TenseDetailScreen(index: Int, onBack: () -> Unit) {
    val tense: Tense = TENSES.getOrNull(index) ?: return

    Column(modifier = Modifier.fillMaxSize()) {
        EnglishTopBar(tense.name, onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                tense.turkishName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            SectionLabel("Ne zaman kullanılır?")
            tense.usage.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }

            SectionLabel("Yapı")
            FormulaRow("Olumlu", tense.positive)
            FormulaRow("Olumsuz", tense.negative)
            FormulaRow("Soru", tense.question)

            SectionLabel("İpucu kelimeler")
            Text(tense.signalWords.joinToString(", "), style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)

            SectionLabel("Örnekler")
            tense.examples.forEach { ExampleRow(it.en, it.tr) }

            tense.tip?.let {
                Spacer(Modifier.height(12.dp))
                TipCard(it)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ---------- Ortak parçalar ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnglishTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
            }
        },
        windowInsets = WindowInsets(0)
    )
}

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)
    )
}

@Composable
private fun TipCard(text: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(12.dp)) {
            Text("💡 Dikkat", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun FormulaRow(label: String, formula: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(72.dp)
        )
        Text(formula, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ExampleRow(en: String, tr: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text("• $en", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Text(
            "  $tr",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
internal fun EnglishCenterMessage(text: String, actionLabel: String? = null, onAction: () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (actionLabel != null) {
            Spacer(Modifier.height(12.dp))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}
