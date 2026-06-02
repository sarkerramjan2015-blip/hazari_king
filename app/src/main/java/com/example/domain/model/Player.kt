package com.example.domain.model

enum class BotDifficulty(val displayName: String) {
    NONE("Human"),
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    val isBot: Boolean get() = this != NONE
}

data class Player(
    val id: String,
    val displayName: String,
    val isBot: Boolean = false,
    val botDifficulty: BotDifficulty = BotDifficulty.NONE,
    val seatIndex: Int,
    val avatarIndex: Int = 0
) {
    var hand: List<Card> = emptyList()
    var arrangedHand: PlayerHand? = null
    var totalScore: Int = 0
    var roundScores: MutableList<Int> = mutableListOf()
    var hasLocked: Boolean = false
    var isConnected: Boolean = true

    val isHuman: Boolean get() = !isBot

    fun addRoundScore(score: Int) {
        roundScores.add(score)
        totalScore += score
    }

    fun resetForNewRound() {
        hand = emptyList()
        arrangedHand = null
        hasLocked = false
    }

    fun resetMatch() {
        resetForNewRound()
        totalScore = 0
        roundScores.clear()
    }
}
