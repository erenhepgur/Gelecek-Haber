package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiNewsService
import com.example.data.model.NewsItem
import com.example.data.repository.NewsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

// Sealed UI State for AI operations
sealed interface AiState {
    object Initial : AiState
    object Loading : AiState
    data class Success(val result: String) : AiState
    data class Error(val message: String) : AiState
}

// Data Classes for Live features
data class FinanceRate(val name: String, val code: String, val value: String, val change: Double, val isUp: Boolean)
data class EarthquakeEvent(val id: String, val location: String, val magnitude: Double, val depth: Double, val time: String, val provider: String)
data class WeatherForecast(val hourOrDay: String, val temp: String, val icon: String, val condition: String)

class NewsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NewsRepository(application)

    // Category list as requested
    val categories = listOf(
        "Tümü", "Son Dakika", "Türkiye", "Dünya", "Ekonomi", "Teknoloji", 
        "Savunma", "Siyaset", "Sağlık", "Bilim", "Spor", "Magazin", 
        "Otomobil", "Kripto", "Yapay Zeka", "Uzay"
    )

    // Theme state
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Notification settings
    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    // Language setting ("TR" / "EN")
    private val _appLanguage = MutableStateFlow("TR")
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    // Active Category Filter
    private val _selectedCategory = MutableStateFlow("Tümü")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Search Query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Base news flow from Repository
    private val _allNews = repository.getNewsFlow()

    // Filtered News for UI
    val newsList: StateFlow<List<NewsItem>> = combine(
        _allNews,
        _selectedCategory,
        _searchQuery
    ) { news, category, query ->
        var result = news
        
        // Filter by category
        if (category != "Tümü") {
            if (category == "Son Dakika") {
                result = result.filter { it.isBreaking }
            } else {
                result = result.filter { it.category.equals(category, ignoreCase = true) }
            }
        }
        
        // Filter by search query
        if (query.isNotEmpty()) {
            result = result.filter { 
                it.title.contains(query, ignoreCase = true) || 
                it.summary.contains(query, ignoreCase = true) || 
                it.content.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
            }
        }
        
        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Breaking news items for the ticker
    val breakingNews: StateFlow<List<NewsItem>> = _allNews.map { list ->
        list.filter { it.isBreaking }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Bookmarks/Saved for offline reading
    val savedNews: StateFlow<List<NewsItem>> = repository.getSavedFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Favorites
    val favoriteNews: StateFlow<List<NewsItem>> = repository.getFavoritesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reading History
    val readingHistory: StateFlow<List<NewsItem>> = repository.getHistoryFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Live Data States ---
    
    // Finance / Stock rates (Fluctuates dynamically!)
    private val _financeRates = MutableStateFlow(createInitialFinanceRates())
    val financeRates: StateFlow<List<FinanceRate>> = _financeRates.asStateFlow()

    // Earthquake Feed
    private val _earthquakes = MutableStateFlow(createInitialEarthquakes())
    val earthquakes: StateFlow<List<EarthquakeEvent>> = _earthquakes.asStateFlow()

    // Current city weather state
    private val _selectedCity = MutableStateFlow("İstanbul")
    val selectedCity: StateFlow<String> = _selectedCity.asStateFlow()

    private val _weatherTemp = MutableStateFlow("29°C")
    val weatherTemp: StateFlow<String> = _weatherTemp.asStateFlow()

    private val _weatherCondition = MutableStateFlow("Güneşli")
    val weatherCondition: StateFlow<String> = _weatherCondition.asStateFlow()

    private val _hourlyWeather = MutableStateFlow(createInitialHourlyWeather())
    val hourlyWeather: StateFlow<List<WeatherForecast>> = _hourlyWeather.asStateFlow()

    private val _weeklyWeather = MutableStateFlow(createInitialWeeklyWeather())
    val weeklyWeather: StateFlow<List<WeatherForecast>> = _weeklyWeather.asStateFlow()

    // --- AI Feature States ---
    private val _aiSummary = MutableStateFlow<AiState>(AiState.Initial)
    val aiSummary: StateFlow<AiState> = _aiSummary.asStateFlow()

    private val _aiBias = MutableStateFlow<AiState>(AiState.Initial)
    val aiBias: StateFlow<AiState> = _aiBias.asStateFlow()

    private val _aiFactCheck = MutableStateFlow<AiState>(AiState.Initial)
    val aiFactCheck: StateFlow<AiState> = _aiFactCheck.asStateFlow()

    private val _aiTranslation = MutableStateFlow<AiState>(AiState.Initial)
    val aiTranslation: StateFlow<AiState> = _aiTranslation.asStateFlow()

    init {
        // Start background simulator for currency fluctuations
        viewModelScope.launch {
            while (true) {
                delay(5000) // Fluctuates every 5 seconds
                _financeRates.update { currentList ->
                    currentList.map { rate ->
                        val changePercent = Random.nextDouble(-0.01, 0.01)
                        val newValue = rate.value.replace(",", "").replace(".", "").toDoubleOrNull() ?: 0.0
                        // Re-scale based on type
                        val parsedVal = rate.value.replace(".", "").replace(",", ".").replace(" ₺", "").replace("$", "").trim()
                        val doubleVal = parsedVal.toDoubleOrNull() ?: 0.0
                        val rawNew = doubleVal * (1 + changePercent)
                        val formattedVal = if (rate.code.contains("BTC") || rate.code.contains("ETH")) {
                            "$${String.format("%,.0f", rawNew)}"
                        } else {
                            "${String.format("%.2f", rawNew)} ₺"
                        }
                        rate.copy(
                            value = formattedVal,
                            change = rate.change + (changePercent * 100),
                            isUp = changePercent >= 0
                        )
                    }
                }
            }
        }
    }

    // Toggle Favorite Action
    fun toggleFavorite(newsItem: NewsItem) {
        viewModelScope.launch {
            repository.toggleFavorite(newsItem)
        }
    }

    // Toggle Saved Offline Action
    fun toggleSaved(newsItem: NewsItem) {
        viewModelScope.launch {
            repository.toggleSaved(newsItem)
        }
    }

    // Mark as read and increment local count
    fun markAsRead(newsItem: NewsItem) {
        viewModelScope.launch {
            repository.markAsRead(newsItem)
        }
    }

    // Select category
    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    // Search query update
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Toggle settings
    fun toggleTheme() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun toggleNotifications() {
        _notificationsEnabled.value = !_notificationsEnabled.value
    }

    fun setLanguage(lang: String) {
        _appLanguage.value = lang
    }

    // Change Weather City
    fun changeWeatherCity(city: String) {
        _selectedCity.value = city
        when (city) {
            "Ankara" -> {
                _weatherTemp.value = "26°C"
                _weatherCondition.value = "Parçalı Bulutlu"
            }
            "İzmir" -> {
                _weatherTemp.value = "33°C"
                _weatherCondition.value = "Açık, Sıcak"
            }
            "Antalya" -> {
                _weatherTemp.value = "36°C"
                _weatherCondition.value = "Güneşli"
            }
            else -> {
                _weatherTemp.value = "29°C"
                _weatherCondition.value = "Güneşli"
            }
        }
    }

    // --- Launch Gemini AI Operations ---
    fun runAiSummary(newsItem: NewsItem) {
        viewModelScope.launch {
            _aiSummary.value = AiState.Loading
            val res = GeminiNewsService.getSummary(newsItem.title, newsItem.content)
            _aiSummary.value = AiState.Success(res)
        }
    }

    fun runAiBiasAnalysis(newsItem: NewsItem) {
        viewModelScope.launch {
            _aiBias.value = AiState.Loading
            val res = GeminiNewsService.getBiasAnalysis(newsItem.title, newsItem.content)
            _aiBias.value = AiState.Success(res)
        }
    }

    fun runAiFactCheck(newsItem: NewsItem) {
        viewModelScope.launch {
            _aiFactCheck.value = AiState.Loading
            val res = GeminiNewsService.getFactCheck(newsItem.title, newsItem.content)
            _aiFactCheck.value = AiState.Success(res)
        }
    }

    fun runAiTranslation(newsItem: NewsItem) {
        viewModelScope.launch {
            _aiTranslation.value = AiState.Loading
            val res = GeminiNewsService.getTranslation(newsItem.title, newsItem.content)
            _aiTranslation.value = AiState.Success(res)
        }
    }

    fun clearAiStates() {
        _aiSummary.value = AiState.Initial
        _aiBias.value = AiState.Initial
        _aiFactCheck.value = AiState.Initial
        _aiTranslation.value = AiState.Initial
    }

    // --- Helper initial creators ---
    private fun createInitialFinanceRates(): List<FinanceRate> {
        return listOf(
            FinanceRate("Dolar", "USD/TRY", "32.84 ₺", 0.12, true),
            FinanceRate("Euro", "EUR/TRY", "35.72 ₺", -0.05, false),
            FinanceRate("Sterlin", "GBP/TRY", "42.15 ₺", 0.25, true),
            FinanceRate("Gram Altın", "GA", "2,450 ₺", 0.45, true),
            FinanceRate("Bitcoin", "BTC", "$180,250", 8.40, true),
            FinanceRate("Ethereum", "ETH", "$8,520", 4.15, true),
            FinanceRate("Borsa İstanbul", "BIST100", "10,240 ₺", -0.15, false)
        )
    }

    private fun createInitialEarthquakes(): List<EarthquakeEvent> {
        return listOf(
            EarthquakeEvent("eq-1", "Marmara Denizi (Yalova Açıkları)", 3.2, 7.4, "5 dakika önce", "KANDİLLİ"),
            EarthquakeEvent("eq-2", "Kahramanmaraş (Pazarcık)", 4.1, 10.2, "18 dakika önce", "AFAD"),
            EarthquakeEvent("eq-3", "Muğla (Bodrum Açıkları)", 2.8, 5.0, "1 saat önce", "KANDİLLİ"),
            EarthquakeEvent("eq-4", "İzmir (Seferihisar Körfezi)", 3.5, 8.1, "2 saat önce", "AFAD"),
            EarthquakeEvent("eq-5", "Çanakkale (Biga)", 2.1, 12.0, "3 saat önce", "AFAD")
        )
    }

    private fun createInitialHourlyWeather(): List<WeatherForecast> {
        return listOf(
            WeatherForecast("14:00", "29°", "☀", "Güneşli"),
            WeatherForecast("15:00", "30°", "☀", "Güneşli"),
            WeatherForecast("16:00", "29°", "☀", "Güneşli"),
            WeatherForecast("17:00", "28°", "🌤", "Az Bulutlu"),
            WeatherForecast("18:00", "26°", "🌤", "Az Bulutlu"),
            WeatherForecast("19:00", "24°", "⛅", "Parçalı Bulutlu")
        )
    }

    private fun createInitialWeeklyWeather(): List<WeatherForecast> {
        return listOf(
            WeatherForecast("Pazartesi", "31° / 22°", "☀", "Güneşli"),
            WeatherForecast("Salı", "32° / 23°", "☀", "Güneşli"),
            WeatherForecast("Çarşamba", "29° / 20°", "🌤", "Az Bulutlu"),
            WeatherForecast("Perşembe", "26° / 18°", "🌧", "Gök Gürültülü Sağanak"),
            WeatherForecast("Cuma", "28° / 19°", "☀", "Güneşli"),
            WeatherForecast("Cumartesi", "30° / 21°", "☀", "Güneşli"),
            WeatherForecast("Pazar", "31° / 22°", "☀", "Güneşli")
        )
    }
}
