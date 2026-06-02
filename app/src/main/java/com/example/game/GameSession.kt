package com.example.game

import com.example.domain.ai.*
import com.example.domain.engine.DeckManager
import com.example.domain.engine.ScoringEngine
import com.example.domain.model.BotDifficulty
import com.example.domain.model.Card
import com.example.domain.model.Player
import kotlinx.coroutines.delay

data class GameConfig(
    val humanPlayerName: String = "Player",
    val botDifficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val useAdaptiveDifficulty: Boolean = true
)

class GameSession(val config: GameConfig) {

    val players: List<Player>
    val dda = DynamicDifficulty()
    var phase: GamePhase = GamePhase.INITIALIZING
        private set
    var roundNumber: Int = 0
        private set
    var roundResult: ScoringEngine.RoundResult? = null
        private set
    var matchResult: ScoringEngine.MatchResult? = null
        private set
    var currentSetRevealIndex: Int = -1
        private set
    var encouragementMessage: String? = null
        private set

    private val deckManager = DeckManager()

    init {
        val botNames = listOf("Rashed", "Tanvir", "Nadim")
        players = listOf(
            Player(id = "human", displayName = config.humanPlayerName, seatIndex = 0)
        ) + (1..3).map { i ->
            Player(
                id = "bot_$i",
                displayName = botNames[i - 1],
                isBot = true,
                botDifficulty = config.botDifficulty,
                seatIndex = i,
                avatarIndex = i
            )
        }
    }

    fun startNewRound() {
        roundNumber++
        phase = GamePhase.INITIALIZING

        players.forEach { it.resetForNewRound() }

        // Create and deal cards
        deckManager.createFreshDeck()

        // Apply DDA bias if adaptive difficulty is on
        val bias = if (config.useAdaptiveDifficulty) dda.getCardBias() else 0f
        val hands = if (kotlin.math.abs(bias) > 0.01f) {
            CardDistributor.distributeWithBias(
                cards = Card.ALL_CARDS.shuffled(),
                humanPlayerIndex = 0,
                bias = bias
            )
        } else {
            deckManager.dealToAllPlayers(4, 13)
        }

        players.forEachIndexed { i, player ->
            player.hand = hands[i]
        }

        phase = GamePhase.DEALING
    }

    suspend fun processDealing() {
        delay(1500) // Dealing animation time
        phase = GamePhase.SORTING
    }

    fun lockHumanHand(arrangement: com.example.domain.model.PlayerHand) {
        val human = players.first { it.isHuman }
        human.arrangedHand = arrangement
        human.hasLocked = true
    }

    suspend fun processBotArrangements() {
        for (player in players.filter { it.isBot }) {
            val effectiveDifficulty = if (config.useAdaptiveDifficulty) {
                dda.getEffectiveDifficulty(player.botDifficulty)
            } else {
                player.botDifficulty
            }

            val bot = createBot(effectiveDifficulty)
            val delay = bot.getThinkingDelay()
            delay(delay)

            val context = BotGameContext(
                roundNumber = roundNumber,
                playerScores = players.associate { it.id to it.totalScore },
                playerStreak = dda.currentStreak
            )
            player.arrangedHand = bot.chooseArrangement(player.hand, context)
            player.hasLocked = true
        }
    }

    fun lockAllAndShowdown() {
        phase = GamePhase.LOCKED
    }

    suspend fun processShowdown(onRevealSet: (Int) -> Unit) {
        phase = GamePhase.SHOWDOWN
        for (i in 0 until 4) {
            currentSetRevealIndex = i
            onRevealSet(i)
            delay(2000) // Time to view each set
        }
    }

    fun calculateScores() {
        phase = GamePhase.SCORING
        val result = ScoringEngine.calculateRoundScores(players)
        roundResult = result

        // Apply scores directly — no manipulation.
        // The DDA system adjusts bot difficulty, not score outcomes.
        players.forEach { player ->
            val score = result.playerScores[player.id] ?: 0
            player.addRoundScore(score)
        }

        // Record DDA result
        val humanWon = players.first { it.isHuman }.roundScores.last() ==
                players.maxOf { it.roundScores.last() }
        dda.recordResult(humanWon)
        encouragementMessage = dda.getEncouragementMessage()

        phase = GamePhase.ROUND_END
    }

    fun checkMatchOver(): Boolean {
        val result = ScoringEngine.checkMatchWinner(players)
        if (result != null) {
            matchResult = result
            phase = GamePhase.MATCH_OVER
            return true
        }
        return false
    }

    private fun createBot(difficulty: BotDifficulty): BotPlayer {
        return when (difficulty) {
            BotDifficulty.EASY -> EasyBot()
            BotDifficulty.MEDIUM -> MediumBot()
            BotDifficulty.HARD -> HardBot()
            else -> MediumBot()
        }
    }


}
