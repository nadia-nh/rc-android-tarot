package com.flowworks.arcanaflux.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flowworks.arcanaflux.AppScreen
import com.flowworks.arcanaflux.data.local.DailyCardEntity
import com.flowworks.arcanaflux.domain.model.DrawnCard
import com.flowworks.arcanaflux.data.local.DrawnCardEntity
import com.flowworks.arcanaflux.data.local.ReadingEntity
import com.flowworks.arcanaflux.data.local.TarotDeck
import com.flowworks.arcanaflux.data.local.ReadingWithCards
import com.flowworks.arcanaflux.data.repository.TarotRepository
import com.flowworks.arcanaflux.data.local.toEntity
import com.flowworks.arcanaflux.domain.model.TarotCard
import com.flowworks.arcanaflux.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.collections.map
import kotlin.random.Random

class TarotViewModel(private val repository: TarotRepository) : ViewModel() {
    private val _tarotDeck = MutableStateFlow<List<TarotCard>>(emptyList())
    private val _currentSpread = MutableStateFlow<List<DrawnCard>>(emptyList())
    private val _dailySpread = MutableStateFlow<List<DrawnCard>>(emptyList())
    private val _currentScreen = MutableStateFlow(AppScreen.Menu)
    private val _selectedScreen = MutableStateFlow(AppScreen.Menu)
    private val _isNetworkEnabled = MutableStateFlow(false)
    private val _isSpreadSaved = MutableStateFlow(false)
    private val _pendingDeletion = MutableStateFlow<ReadingEntity?>(null)
    private val _selectedCard = MutableStateFlow<DrawnCard?>(null)

    val currentSpread: StateFlow<List<DrawnCard>> = _currentSpread
    val dailySpread: StateFlow<List<DrawnCard>> = _dailySpread
    val currentScreen: StateFlow<AppScreen> = _currentScreen
    val selectedScreen: StateFlow<AppScreen> = _selectedScreen
    val isSpreadSaved: StateFlow<Boolean> = _isSpreadSaved
    val pendingDeletion: StateFlow<ReadingEntity?> = _pendingDeletion
    val selectedCard: StateFlow<DrawnCard?> = _selectedCard

    val isSpreadRevealed: StateFlow<Boolean> = _currentSpread
        .map { cards -> cards.all { it.isRevealed } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val previousReadings: StateFlow<List<ReadingWithCards>> = repository.allReadings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            _tarotDeck.value = repository
                .getFullDeck(useNetwork = _isNetworkEnabled.value)

            drawDailyCards(1)
        }
    }

    private fun draw(count: Int): List<DrawnCard> {
        return _tarotDeck.value
            .shuffled()
            .take(count)
            .map { card ->
                DrawnCard(
                    card = card,
                    isReversed = Random.nextBoolean(),
                    isRevealed = false
                )
            }
    }

    fun drawCards(count: Int) {
        _currentSpread.value = draw(count)
        _currentScreen.value = AppScreen.Result
        _selectedScreen.value = _currentScreen.value
        _isSpreadSaved.value = false
    }


    suspend fun getDailySpreadFromDb(date: String) {
        val existingDaily = repository.getDailyReadingByDate(date)

        if (existingDaily != null) {
            val drawnCardEntity = DrawnCardEntity(
                cardId = existingDaily.cardId,
                readingOwnerId = existingDaily.readingOwnerId,
                name = existingDaily.name,
                isReversed = existingDaily.isReversed
            )
            _dailySpread.value = listOf(
                resolveCard(drawnCardEntity)
                    .copy(isRevealed = true)
            )
        }
    }

    suspend fun saveDailySpreadToDb(
        cards: List<DrawnCard>,
        date: String
    ) {
        _dailySpread.value = cards

        cards.firstOrNull()?.let { card ->
            val entity = DailyCardEntity(
                timestamp = System.currentTimeMillis(),
                date = date,
                cardId = 0,
                readingOwnerId = 0,
                name = card.card.name,
                isReversed = card.isReversed
            )
            repository.saveDailyReading(entity)
        }
    }
    fun drawDailyCards(count: Int = 1) {
        if (_dailySpread.value.isNotEmpty()) return

        val today = DateUtils.getTodayDate()
        viewModelScope.launch {
            getDailySpreadFromDb(today)

            if (_dailySpread.value.isEmpty()) {
                val cards = draw(count).map { it.copy(isRevealed = true) }
                saveDailySpreadToDb(cards, today)
            }
        }
    }

    fun resolveCard(entity: DrawnCardEntity): DrawnCard {
        val cardName = entity.name
        val card = _tarotDeck.value.find { it.name == cardName }
            ?: TarotDeck.getCardByName(cardName)
            ?: TarotCard(
                name = entity.name,
                uprightMeaning = "",
                reversedMeaning = ""
            )
        return DrawnCard(card = card, isReversed = entity.isReversed)
    }

    fun revealCard(cardIndex: Int) {
        val currentList = _currentSpread.value.toMutableList()

        if (cardIndex in currentList.indices) {
            currentList[cardIndex] = currentList[cardIndex].copy(isRevealed = true)
            _currentSpread.value = currentList
        }
    }

    fun backToMenu() {
        _currentSpread.value = emptyList()
        _currentScreen.value = AppScreen.Menu
        _selectedScreen.value = _currentScreen.value
    }

    fun openHistory() {
        _currentScreen.value = AppScreen.History
        _selectedScreen.value = _currentScreen.value
    }

    // Save current spread
    fun saveReading() {
        if (_isSpreadSaved.value) return

        val cardCount = _currentSpread.value.size
        val spreadType = if (cardCount == 3) "ThreeCardDraw" else "SingleCardDraw"
        val reading = ReadingEntity(spreadType = spreadType)
        val cards = _currentSpread.value.map {
            it.toEntity(reading.readingId)
        }

        viewModelScope.launch {
            repository.saveReading(reading, cards)
            _isSpreadSaved.value = true
        }
    }

    fun toggleNetworkStatus(enabled: Boolean) {
        _isNetworkEnabled.value = enabled

        if (enabled) {
            viewModelScope.launch {
                _tarotDeck.value = repository
                    .getFullDeck(useNetwork = true)
            }
        }
    }

    fun scheduleDeletion(reading: ReadingEntity) {
        _pendingDeletion.value = reading
    }

    fun cancelDeletion() {
        _pendingDeletion.value = null
    }

    fun confirmDeletion() {
        val reading = _pendingDeletion.value ?: return
        viewModelScope.launch {
            repository.deleteReading(reading)
            _pendingDeletion.value = null
        }
    }

    fun openCardDetail(card: DrawnCard) {
        _selectedCard.value = card
        _currentScreen.value = AppScreen.CardDetail
    }

    fun closeCardDetail() {
        _selectedCard.value = null
        _currentScreen.value = _selectedScreen.value
    }
}