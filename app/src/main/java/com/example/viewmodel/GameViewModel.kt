package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.BotDifficulty
import com.example.domain.engine.HandEvaluator
import com.example.domain.engine.HandSplitter
import com.example.domain.engine.ScoringEngine
import com.example.domain.model.Card
import com.example.domain.model.EvaluatedHand
import com.example.domain.model.Player
import com.example.domain.model.PlayerHand
import com.example.game.GameConfig
import com.example.game.GamePhase
import com.example.game.GameSession
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameState(
    val phase: GamePhase = GamePhase.INITIALIZING,
    val players: List<PlayerUiState> = emptyList(),
    val humanCards: List<Card> = emptyList(),
    val slots: List<List<Card>> = listOf(emptyList(), emptyList(), emptyList(), emptyList()),
    val selectedSlotIndex: Int = 0,
    val selectedCardIndex: Int? = null,
    val timerSeconds: Int = 20,
    val roundNumber: Int = 0,
    val roundResult: RoundResultUi? = null,
    val matchResult: MatchResultUi? = null,
    val currentSetReveal: Int = -1,
    val encouragementMessage: String? = null,
    val isAutoArranging: Boolean = false,
    val isHintActive: Boolean = false,
    val hintCardIndices: Set<Int> = emptySet(),
    val isLoading: Boolean = true,
    val xpMultiplier: Float = 1f,
    val engagementZone: String = ""
)

data class PlayerUiState(
    val id: String,
    val displayName: String,
    val isBot: Boolean,
    val seatPosition: SeatPosition,
    val cardCount: Int = 13,
    val totalScore: Int = 0,
    val lastRoundScore: Int = 0,
    val isThinking: Boolean = false,
    val isLocked: Boolean = false,
    val avatarIndex: Int = 0
)

enum class SeatPosition { BOTTOM, LEFT, TOP, RIGHT }

data class RoundResultUi(
    val setWinners: List<ScoringEngine.SetWinner>,
    val playerScores: Map<String, Int>,
    val totalPoints: Int
)

data class MatchResultUi(
    val winnerName: String,
    val winnerIsHuman: Boolean,
    val finalScores: Map<String, Int>,
    val totalRounds: Int
)

class GameViewModel : ViewModel() {

    private val _state = MutableStateFlow(GameState())
    val state: StateFlow<GameState> = _state.asStateFlow()

    private var session: GameSession? = null
    private var timerJob: Job? = null

    private var currentConfig: GameConfig? = null
    private var statsStorage: com.example.data.storage.PlayerStatsStorage? = null

    fun setStatsStorage(storage: com.example.data.storage.PlayerStatsStorage) {
        statsStorage = storage
    }

    fun startGame(config: GameConfig) {
        currentConfig = config
        session = GameSession(config)
        _state.update { it.copy(isLoading = true, roundNumber = 0) }
        startNewRound()
    }

    fun startNewRound() {
        val s = session ?: return
        s.startNewRound()

        val human = s.players.first { it.isHuman }
        val positions = listOf(SeatPosition.BOTTOM, SeatPosition.LEFT, SeatPosition.TOP, SeatPosition.RIGHT)

        _state.update {
            it.copy(
                phase = GamePhase.DEALING,
                humanCards = human.hand.sorted(),
                slots = listOf(emptyList(), emptyList(), emptyList(), emptyList()),
                selectedSlotIndex = 0,
                selectedCardIndex = null,
                timerSeconds = 20,
                roundNumber = s.roundNumber,
                roundResult = null,
                currentSetReveal = -1,
                encouragementMessage = null,
                isAutoArranging = false,
                isHintActive = false,
                hintCardIndices = emptySet(),
                isLoading = false,
                engagementZone = s.dda.engagementZone.name,
                xpMultiplier = s.dda.getXpMultiplier(),
                players = s.players.mapIndexed { i, p ->
                    PlayerUiState(
                        id = p.id,
                        displayName = p.displayName,
                        isBot = p.isBot,
                        seatPosition = positions[i],
                        cardCount = p.hand.size,
                        totalScore = p.totalScore,
                        lastRoundScore = p.roundScores.lastOrNull() ?: 0,
                        isThinking = false,
                        avatarIndex = p.avatarIndex
                    )
                }
            )
        }

        viewModelScope.launch {
            s.processDealing()
            _state.update { it.copy(phase = GamePhase.SORTING) }
            startTimer()

            // Bots think in background
            val botJob = launch {
                s.processBotArrangements()
                _state.update { st ->
                    st.copy(
                        players = st.players.map { p ->
                            if (p.isBot) p.copy(isLocked = true, isThinking = false) else p
                        }
                    )
                }
            }

            // Update bot thinking states
            for (bot in s.players.filter { it.isBot }) {
                _state.update { st ->
                    st.copy(players = st.players.map {
                        if (it.id == bot.id) it.copy(isThinking = true) else it
                    })
                }
                delay((500..1500).random().toLong())
            }

            botJob.join()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (i in 20 downTo 0) {
                _state.update { it.copy(timerSeconds = i) }
                delay(1000)
            }
            // Time's up — auto-arrange and lock
            autoArrangeAndLock()
        }
    }

    fun selectCard(cardIndex: Int) {
        val currentState = _state.value
        if (currentState.phase != GamePhase.SORTING) return

        _state.update { it.copy(selectedCardIndex = if (it.selectedCardIndex == cardIndex) null else cardIndex) }
    }

    fun selectSlot(slotIndex: Int) {
        val currentState = _state.value
        if (currentState.phase != GamePhase.SORTING) return

        val cardIndex = currentState.selectedCardIndex
        if (cardIndex != null) {
            // Move card from hand to slot
            val card = currentState.humanCards.getOrNull(cardIndex) ?: return
            val currentSlots = currentState.slots.toMutableList()
            val targetSlot = currentSlots[slotIndex].toMutableList()

            // Check slot size limits (max 3 for slots 0-2, max 4 for slot 3)
            val maxSize = if (slotIndex == 3) 4 else 3
            if (targetSlot.size >= maxSize) return

            // Remove card from any other slot it might be in
            for (i in currentSlots.indices) {
                currentSlots[i] = currentSlots[i].filter { it != card }
            }

            targetSlot.add(card)
            currentSlots[slotIndex] = targetSlot.sorted()

            _state.update {
                it.copy(
                    slots = currentSlots,
                    selectedCardIndex = null,
                    selectedSlotIndex = slotIndex
                )
            }
        } else {
            _state.update { it.copy(selectedSlotIndex = slotIndex) }
        }
    }

    fun removeCardFromSlot(slotIndex: Int, card: Card) {
        val currentState = _state.value
        if (currentState.phase != GamePhase.SORTING) return

        val currentSlots = currentState.slots.toMutableList()
        currentSlots[slotIndex] = currentSlots[slotIndex].filter { it != card }

        _state.update { it.copy(slots = currentSlots) }
    }

    fun autoArrange() {
        val currentState = _state.value
        if (currentState.phase != GamePhase.SORTING) return

        _state.update { it.copy(isAutoArranging = true) }

        viewModelScope.launch {
            val best = HandSplitter.findBestSplit(currentState.humanCards)
            val newSlots = listOf(
                best.handSet[0].cards.sorted(),
                best.handSet[1].cards.sorted(),
                best.handSet[2].cards.sorted(),
                best.handSet[3].cards.sorted()
            )
            delay(800) // Animation time
            _state.update { it.copy(slots = newSlots, isAutoArranging = false) }
        }
    }

    fun showHint() {
        val currentState = _state.value
        if (currentState.phase != GamePhase.SORTING) return

        viewModelScope.launch {
            val best = HandSplitter.findBestSplit(currentState.humanCards)
            // Highlight the cards in the strongest set
            val bestSet = best.handSet.maxByOrNull { it.type.priority }
            val hintIndices = bestSet?.cards?.map { card ->
                currentState.humanCards.indexOf(card)
            }?.filter { it >= 0 }?.toSet() ?: emptySet()

            _state.update { it.copy(isHintActive = true, hintCardIndices = hintIndices) }
            delay(3000)
            _state.update { it.copy(isHintActive = false, hintCardIndices = emptySet()) }
        }
    }

    fun lockHand() {
        val currentState = _state.value
        if (currentState.phase != GamePhase.SORTING) return

        // Check all slots are filled correctly
        val slotSizes = currentState.slots.map { it.size }
        if (slotSizes != listOf(3, 3, 3, 4)) return

        val allCards = currentState.slots.flatMap { it }.sorted()
        val handCards = currentState.humanCards.sorted()
        if (allCards != handCards) return

        val hands = currentState.slots.map { HandEvaluator.evaluate(it) }
        val playerHand = PlayerHand(hands)

        val s = session ?: return
        s.lockHumanHand(playerHand)
        timerJob?.cancel()

        _state.update {
            it.copy(
                phase = GamePhase.LOCKED,
                players = it.players.map { p ->
                    if (p.id == "human") p.copy(isLocked = true) else p
                }
            )
        }

        // Process showdown
        viewModelScope.launch {
            delay(1000)

            // Make sure all bots are done
            while (s.players.any { it.isBot && !it.hasLocked }) {
                delay(500)
            }

            s.processShowdown { setIndex ->
                _state.update { it.copy(currentSetReveal = setIndex, phase = GamePhase.SHOWDOWN) }
            }

            s.calculateScores()
            val result = s.roundResult!!

            _state.update {
                it.copy(
                    phase = GamePhase.SCORING,
                    roundResult = RoundResultUi(
                        setWinners = result.setWinners,
                        playerScores = result.playerScores,
                        totalPoints = result.playerScores.values.sum()
                    ),
                    players = it.players.map { p ->
                        val player = s.players.first { sp -> sp.id == p.id }
                        p.copy(
                            totalScore = player.totalScore,
                            lastRoundScore = player.roundScores.lastOrNull() ?: 0
                        )
                    },
                    encouragementMessage = s.encouragementMessage
                )
            }

            delay(2000)

            if (s.checkMatchOver()) {
                val mr = s.matchResult!!
                _state.update {
                    it.copy(
                        phase = GamePhase.MATCH_OVER,
                        matchResult = MatchResultUi(
                            winnerName = mr.winnerName,
                            winnerIsHuman = mr.winnerId == "human",
                            finalScores = mr.finalScores,
                            totalRounds = mr.totalRounds
                        )
                    )
                }

                // Save stats
                val humanScore = mr.finalScores["human"] ?: 0
                val won = mr.winnerId == "human"
                statsStorage?.updateStats(won, humanScore, humanScore)
            } else {
                _state.update { it.copy(phase = GamePhase.ROUND_END) }
            }
        }
    }

    private fun autoArrangeAndLock() {
        val currentState = _state.value
        val cardsInSlots = currentState.slots.flatMap { it }
        val unplaced = currentState.humanCards.filter { it !in cardsInSlots }

        // If slots aren't fully filled, auto-arrange everything
        if (unplaced.isNotEmpty() || currentState.slots.any { it.isEmpty() }) {
            val best = HandSplitter.findBestSplit(currentState.humanCards)
            val newSlots = listOf(
                best.handSet[0].cards.sorted(),
                best.handSet[1].cards.sorted(),
                best.handSet[2].cards.sorted(),
                best.handSet[3].cards.sorted()
            )
            _state.update { it.copy(slots = newSlots) }
        }

        // Auto-lock
        viewModelScope.launch {
            delay(500)
            lockHand()
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
