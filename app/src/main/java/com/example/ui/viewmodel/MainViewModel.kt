package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.local.WatchlistItem
import com.example.data.local.WatchedEpisodeItem
import com.example.data.model.Series
import com.example.data.model.Episode
import com.example.data.repository.SeriesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow as SFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    HOME,
    DISCOVER,
    WATCHLIST,
    DETAIL,
    PLAYER,
    CHAT
}

data class ChatMessage(
    val sender: String, // "user" or "bot"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class MainViewModel(private val repository: SeriesRepository) : ViewModel() {

    // --- Screen Navigation State ---
    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen

    private val navHistory = mutableListOf<AppScreen>()

    fun navigateTo(screen: AppScreen) {
        if (_currentScreen.value != screen) {
            navHistory.add(_currentScreen.value)
            _currentScreen.value = screen
        }
    }

    fun navigateBack(): Boolean {
        if (navHistory.isNotEmpty()) {
            _currentScreen.value = navHistory.removeAt(navHistory.size - 1)
            return true
        }
        return false // Exits app if no back history
    }

    // --- Home Screen States ---
    private val _selectedGenre = MutableStateFlow("Hepsi")
    val selectedGenre: StateFlow<String> = _selectedGenre

    private val _suggestedRandomSeries = MutableStateFlow<Series?>(null)
    val suggestedRandomSeries: StateFlow<Series?> = _suggestedRandomSeries

    // --- Search & Discover States ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _discoverSelectedGenre = MutableStateFlow("Hepsi")
    val discoverSelectedGenre: StateFlow<String> = _discoverSelectedGenre

    // --- Detailed Series States ---
    private val _selectedSeries = MutableStateFlow<Series?>(null)
    val selectedSeries: StateFlow<Series?> = _selectedSeries

    private val _selectedSeasonNumber = MutableStateFlow(1)
    val selectedSeasonNumber: StateFlow<Int> = _selectedSeasonNumber

    // --- Player States ---
    private val _playingEpisode = MutableStateFlow<Episode?>(null)
    val playingEpisode: StateFlow<Episode?> = _playingEpisode

    private val _playingSeriesId = MutableStateFlow("")
    val playingSeriesId: StateFlow<String> = _playingSeriesId

    private val _playingSeasonNumber = MutableStateFlow(1)
    val playingSeasonNumber: StateFlow<Int> = _playingSeasonNumber

    // --- Database Flows ---
    val watchlist: StateFlow<List<WatchlistItem>> = repository.watchlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchedEpisodes: StateFlow<List<WatchedEpisodeItem>> = repository.allWatchedEpisodes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Chat Bot States ---
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("bot", "Selam sinemasever! Ben **DiziBot**, yabancı diziler dünyasındaki pusulan. Hangi türde veya modda dizi aradığını söyle, senin için en iyilerini fısıldayayım! 🍿")
        )
    )
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking

    // --- Predefined Data Accessors ---
    val allSeries: List<Series> = repository.allSeries

    // --- Initialization ---
    init {
        suggestRandomSeries()
    }

    fun getFilteredSeries(): List<Series> {
        val genre = _selectedGenre.value
        return if (genre == "Hepsi") {
            allSeries
        } else {
            allSeries.filter { it.genres.contains(genre) }
        }
    }

    fun getDiscoverFilteredSeries(): List<Series> {
        return repository.searchSeries(_searchQuery.value, _discoverSelectedGenre.value)
    }

    fun getAllGenres(): List<String> = repository.getAllGenres()

    // --- Operations ---
    fun selectGenre(genre: String) {
        _selectedGenre.value = genre
    }

    fun selectDiscoverGenre(genre: String) {
        _discoverSelectedGenre.value = genre
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectSeries(series: Series) {
        _selectedSeries.value = series
        _selectedSeasonNumber.value = 1
        navigateTo(AppScreen.DETAIL)
    }

    fun selectSeason(seasonNum: Int) {
        _selectedSeasonNumber.value = seasonNum
    }

    fun playEpisode(seriesId: String, seasonNum: Int, episode: Episode) {
        _playingSeriesId.value = seriesId
        _playingSeasonNumber.value = seasonNum
        _playingEpisode.value = episode
        navigateTo(AppScreen.PLAYER)
    }

    fun suggestRandomSeries() {
        if (allSeries.isNotEmpty()) {
            val randomIndex = Random.nextInt(allSeries.size)
            _suggestedRandomSeries.value = allSeries[randomIndex]
        }
    }

    fun toggleFavorite(series: Series) {
        viewModelScope.launch {
            val isCurrentFavorite = watchlist.value.any { it.seriesId == series.id }
            repository.toggleFavorite(series, !isCurrentFavorite)
        }
    }

    fun toggleEpisodeWatched(seriesId: String, seasonNum: Int, episodeNum: Int) {
        viewModelScope.launch {
            val isCurrentWatched = watchedEpisodes.value.any {
                it.seriesId == seriesId && it.seasonNumber == seasonNum && it.episodeNumber == episodeNum
            }
            repository.toggleEpisodeWatched(seriesId, seasonNum, episodeNum, !isCurrentWatched)
        }
    }

    fun markAllEpisodesAsWatched(series: Series, seasonNum: Int) {
        viewModelScope.launch {
            val season = series.seasons.find { it.seasonNumber == seasonNum }
            season?.episodes?.forEach { episode ->
                val isCurrentWatched = watchedEpisodes.value.any {
                    it.seriesId == series.id && it.seasonNumber == seasonNum && it.episodeNumber == episode.episodeNumber
                }
                if (!isCurrentWatched) {
                    repository.toggleEpisodeWatched(series.id, seasonNum, episode.episodeNumber, true)
                }
            }
        }
    }

    fun markAllEpisodesAsUnwatched(series: Series, seasonNum: Int) {
        viewModelScope.launch {
            val season = series.seasons.find { it.seasonNumber == seasonNum }
            season?.episodes?.forEach { episode ->
                val isCurrentWatched = watchedEpisodes.value.any {
                    it.seriesId == series.id && it.seasonNumber == seasonNum && it.episodeNumber == episode.episodeNumber
                }
                if (isCurrentWatched) {
                    repository.toggleEpisodeWatched(series.id, seasonNum, episode.episodeNumber, false)
                }
            }
        }
    }

    fun isSeriesFavorite(seriesId: String): Boolean {
        return watchlist.value.any { it.seriesId == seriesId }
    }

    fun isEpisodeWatched(seriesId: String, seasonNum: Int, episodeNum: Int): Boolean {
        return watchedEpisodes.value.any {
            it.seriesId == seriesId && it.seasonNumber == seasonNum && it.episodeNumber == episodeNum
        }
    }

    fun getSeriesProgress(series: Series): Float {
        val totalEpisodes = series.seasons.flatMap { it.episodes }.size
        if (totalEpisodes == 0) return 0f
        val watchedCount = watchedEpisodes.value.count { it.seriesId == series.id }
        return watchedCount.toFloat() / totalEpisodes.toFloat()
    }

    fun getSeriesWatchedCount(series: Series): Int {
        return watchedEpisodes.value.count { it.seriesId == series.id }
    }

    fun getSeriesTotalEpisodesCount(series: Series): Int {
        return series.seasons.flatMap { it.episodes }.size
    }

    // --- Chat Actions ---
    fun sendChatMessage(prompt: String) {
        if (prompt.isBlank()) return

        val userMessage = ChatMessage("user", prompt)
        _chatHistory.value = _chatHistory.value + userMessage
        _isAiThinking.value = true

        val flatHistory = _chatHistory.value.dropLast(1).map { it.sender to it.text }
        val favoritesList = watchlist.value.map { it.title }

        viewModelScope.launch {
            val botResponseText = GeminiClient.chatWithDiziExpert(
                prompt = prompt,
                history = flatHistory,
                userFavorites = favoritesList
            )
            _chatHistory.value = _chatHistory.value + ChatMessage("bot", botResponseText)
            _isAiThinking.value = false
        }
    }

    fun clearChat() {
        _chatHistory.value = listOf(
            ChatMessage("bot", "Sohbet sıfırlandı! Yeni sulara yelken açabiliriz. Karşıma yeni bir dizi sorusu at, kapıştıralım! 🥤")
        )
    }

    class Factory(private val repository: SeriesRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return MainViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
