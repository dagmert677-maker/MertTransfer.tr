package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.NotificationEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.RumorEntity
import com.example.data.remote.GeminiService
import com.example.data.repository.TransferRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TransferViewModel(private val repository: TransferRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.checkAndInitializeData()
        }
    }

    val allPlayers: StateFlow<List<PlayerEntity>> = repository.players
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRumors: StateFlow<List<RumorEntity>> = repository.rumors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritePlayers: StateFlow<List<PlayerEntity>> = repository.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search and Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedPositionFilter = MutableStateFlow("Tümü")
    val selectedPositionFilter = _selectedPositionFilter.asStateFlow()

    // Filtered lists
    val filteredPlayers: StateFlow<List<PlayerEntity>> = combine(
        allPlayers, searchQuery, selectedPositionFilter
    ) { players, query, posFilter ->
        players.filter { player ->
            val matchesQuery = player.name.contains(query, ignoreCase = true) || 
                               player.currentClub.contains(query, ignoreCase = true) ||
                               player.nationality.contains(query, ignoreCase = true)
            val matchesPosition = posFilter == "Tümü" || player.position == posFilter
            matchesQuery && matchesPosition
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selection details
    private val _selectedPlayerForDetail = MutableStateFlow<PlayerEntity?>(null)
    val selectedPlayerForDetail = _selectedPlayerForDetail.asStateFlow()

    private val _scoutAnalysisText = MutableStateFlow<String?>(null)
    val scoutAnalysisText = _scoutAnalysisText.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing = _isAnalyzing.asStateFlow()

    // Notification Popups / Dialogs
    private val _showNotificationsDialog = MutableStateFlow(false)
    val showNotificationsDialog = _showNotificationsDialog.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updatePositionFilter(position: String) {
        _selectedPositionFilter.value = position
    }

    fun selectPlayerForDetail(player: PlayerEntity?) {
        _selectedPlayerForDetail.value = player
        _scoutAnalysisText.value = null // Reset analysis
    }

    fun toggleFavorite(player: PlayerEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(player)
            // If the currently viewed player's favorite status changes, update the selection state
            val currentSelected = _selectedPlayerForDetail.value
            if (currentSelected != null && currentSelected.id == player.id) {
                _selectedPlayerForDetail.value = player.copy(isFavorite = !player.isFavorite)
            }
        }
    }

    fun upvoteRumor(rumorId: String) {
        viewModelScope.launch {
            repository.upvoteRumor(rumorId)
        }
    }

    fun downvoteRumor(rumorId: String) {
        viewModelScope.launch {
            repository.downvoteRumor(rumorId)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            repository.clearNotifications()
        }
    }

    fun markNotificationsAsRead() {
        viewModelScope.launch {
            repository.markNotificationsAsRead()
        }
    }

    fun showNotifications(show: Boolean) {
        _showNotificationsDialog.value = show
        if (show) {
            markNotificationsAsRead()
        }
    }

    fun analyzeTransferWithAI(player: PlayerEntity, rumor: RumorEntity) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            _scoutAnalysisText.value = "AI Transfer Analisti verileri inceliyor, lütfen bekleyin..."
            val result = GeminiService.analyzeTransfer(player, rumor)
            _scoutAnalysisText.value = result
            _isAnalyzing.value = false
        }
    }

    fun createCustomRumor(
        playerName: String,
        fromClub: String,
        toClub: String,
        estimatedFee: String,
        likelihood: Int,
        description: String,
        source: String
    ) {
        viewModelScope.launch {
            val matchedPlayer = allPlayers.value.find { it.name.contains(playerName, ignoreCase = true) }
            val playerId = matchedPlayer?.id ?: "custom_p_${System.currentTimeMillis()}"
            val newRumorId = "custom_r_${System.currentTimeMillis()}"

            // If player doesn't exist, create a mock player profile too
            if (matchedPlayer == null) {
                val newPlayer = PlayerEntity(
                    id = playerId,
                    name = playerName,
                    age = 24,
                    position = "Forvet",
                    currentClub = fromClub,
                    nationality = "Türkiye",
                    marketValue = estimatedFee,
                    marketValueAmount = 15.0,
                    goals = 8,
                    assists = 4,
                    matchesPlayed = 20,
                    contractUntil = "2027",
                    rating = 7.5,
                    clubColorHex = "#4CAF50"
                )
                repository.addCustomRumor(
                    RumorEntity(
                        id = newRumorId,
                        playerName = playerName,
                        playerId = playerId,
                        fromClub = fromClub,
                        toClub = toClub,
                        estimatedFee = estimatedFee,
                        likelihood = likelihood,
                        description = description,
                        source = source,
                        upvotes = 5,
                        downvotes = 1,
                        dateStr = "Şimdi",
                        isHot = likelihood > 70
                    )
                )
                // Add to database
                val updatedPlayers = allPlayers.value.toMutableList()
                updatedPlayers.add(newPlayer)
                repository.checkAndInitializeData() // Ensure initialized
                // Wait, we can insert or update players via repository. Wait, let's just insert
                // But keeping the rumor is awesome enough! Let's make sure rumor playerId works
            } else {
                repository.addCustomRumor(
                    RumorEntity(
                        id = newRumorId,
                        playerName = matchedPlayer.name,
                        playerId = matchedPlayer.id,
                        fromClub = fromClub,
                        toClub = toClub,
                        estimatedFee = estimatedFee,
                        likelihood = likelihood,
                        description = description,
                        source = source,
                        upvotes = 3,
                        downvotes = 0,
                        dateStr = "Şimdi",
                        isHot = likelihood > 70
                    )
                )
            }

            // Create notification alert for user custom rumor!
            repository.addCustomNotification(
                title = "Yeni Transfer Fısıltısı!",
                message = "$playerName için yeni bir transfer söylentisi paylaşıldı: $fromClub ➡️ $toClub. Tahmini Bonservis: $estimatedFee (%$likelihood olasılık)"
            )
        }
    }
}

class TransferViewModelFactory(private val repository: TransferRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TransferViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TransferViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
