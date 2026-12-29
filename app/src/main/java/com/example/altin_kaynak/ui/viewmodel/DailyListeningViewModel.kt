package com.example.altin_kaynak.ui.viewmodel

import android.app.Application
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.altin_kaynak.data.api.NetworkModule
import com.example.altin_kaynak.data.english.DailyListening
import com.example.altin_kaynak.data.english.DailyListeningRepository
import com.example.altin_kaynak.data.english.DailyReadingRepository
import com.example.altin_kaynak.data.english.SubtitleLine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate

data class PlayerState(val isPlaying: Boolean = false, val positionMs: Int = 0, val durationMs: Int = 0)

// lines ve error boşsa altyazı hazırlanıyordur
data class SubtitleState(val lines: List<SubtitleLine> = emptyList(), val error: String? = null)

class DailyListeningViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DailyListeningRepository(
        application, NetworkModule.mediaClient, NetworkModule.chatGptService
    )

    // Kelime anlamları Okuma sekmesiyle ortak
    private val meaningRepository = DailyReadingRepository(application, NetworkModule.chatGptService)

    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date

    private val _listening = MutableStateFlow<DailyListening?>(null)
    val listening: StateFlow<DailyListening?> = _listening

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _player = MutableStateFlow(PlayerState())
    val player: StateFlow<PlayerState> = _player

    private val _subtitles = MutableStateFlow(SubtitleState())
    val subtitles: StateFlow<SubtitleState> = _subtitles

    // Sekme değişince altyazı tercihi kaybolmasın diye burada tutuluyor
    private val _showSubtitles = MutableStateFlow(false)
    val showSubtitles: StateFlow<Boolean> = _showSubtitles

    private val _selected = MutableStateFlow<SelectedWord?>(null)
    val selected: StateFlow<SelectedWord?> = _selected

    private var lookupJob: Job? = null
    private var resumeAfterWord = false // kelime penceresi kapanınca ses devam etsin mi

    private var mediaPlayer: MediaPlayer? = null
    private var positionJob: Job? = null
    private var subtitleJob: Job? = null

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()
    private val audioManager = application.getSystemService(AudioManager::class.java)

    // Telefon çalınca veya başka uygulama ses açınca durur
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(audioAttributes)
        .setWillPauseWhenDucked(true)
        .setOnAudioFocusChangeListener { change -> if (change < 0) pause() }
        .build()

    init {
        load()
    }

    fun refreshIfNewDay() {
        if (_date.value != LocalDate.now() || (_listening.value == null && !_isLoading.value)) load()
    }

    fun load() {
        if (_isLoading.value) return
        val today = LocalDate.now()
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                val listening = repository.getListeningFor(today)
                resumeAfterWord = false
                clearSelection()
                preparePlayer(listening.audio)
                _listening.value = listening
                _date.value = today
                loadSubtitles()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.message ?: "Kayıt alınamadı."
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Altyazı arka planda hazırlanır, ses bunu beklemeden dinlenebilir
    fun loadSubtitles() {
        val audio = _listening.value?.audio ?: return
        val date = _date.value
        subtitleJob?.cancel()
        _subtitles.value = SubtitleState()
        subtitleJob = viewModelScope.launch {
            _subtitles.value = try {
                SubtitleState(lines = repository.getSubtitles(date, audio))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SubtitleState(error = e.message ?: "Altyazı alınamadı.")
            }
        }
    }

    private suspend fun preparePlayer(audio: File) {
        releasePlayer()
        val player = MediaPlayer()
        mediaPlayer = player
        player.setAudioAttributes(audioAttributes)
        withContext(Dispatchers.IO) {
            player.setDataSource(audio.path)
            player.prepare()
        }
        player.setOnCompletionListener {
            stopPositionUpdates()
            audioManager.abandonAudioFocusRequest(focusRequest)
            it.seekTo(0)
            _player.value = PlayerState(durationMs = it.duration)
        }
        _player.value = PlayerState(durationMs = player.duration)
    }

    fun toggleSubtitles() {
        _showSubtitles.value = !_showSubtitles.value
    }

    // Kelimeye bakarken ses durur, yoksa altyazı ilerleyip kaçar
    fun selectWord(word: String, sentence: String, line: Int, start: Int) {
        if (_player.value.isPlaying) {
            resumeAfterWord = true
            pause()
        }
        lookupJob?.cancel()
        val selection = SelectedWord(word, sentence, line, start)
        _selected.value = selection
        lookupJob = viewModelScope.launch {
            _selected.value = try {
                selection.copy(meaning = meaningRepository.getMeaning(word, sentence))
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
        if (resumeAfterWord) {
            resumeAfterWord = false
            play()
        }
    }

    fun togglePlay() {
        if (_player.value.isPlaying) pause() else play()
    }

    private fun play() {
        val player = mediaPlayer ?: return
        if (audioManager.requestAudioFocus(focusRequest) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        player.start()
        _player.value = _player.value.copy(isPlaying = true)
        positionJob?.cancel()
        positionJob = viewModelScope.launch {
            while (true) {
                _player.value = _player.value.copy(positionMs = player.currentPosition)
                delay(200)
            }
        }
    }

    fun pause() {
        if (!_player.value.isPlaying) return
        stopPositionUpdates()
        mediaPlayer?.pause()
        audioManager.abandonAudioFocusRequest(focusRequest)
        _player.value = _player.value.copy(isPlaying = false)
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        val target = positionMs.coerceIn(0, _player.value.durationMs)
        player.seekTo(target.toLong(), MediaPlayer.SEEK_CLOSEST)
        _player.value = _player.value.copy(positionMs = target)
    }

    fun seekBy(deltaMs: Int) = seekTo(_player.value.positionMs + deltaMs)

    private fun stopPositionUpdates() {
        positionJob?.cancel()
        positionJob = null
    }

    private fun releasePlayer() {
        stopPositionUpdates()
        audioManager.abandonAudioFocusRequest(focusRequest)
        mediaPlayer?.release()
        mediaPlayer = null
        _player.value = PlayerState()
    }

    override fun onCleared() {
        releasePlayer()
    }
}
