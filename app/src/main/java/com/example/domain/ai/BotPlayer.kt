package com.example.domain.ai

import com.example.domain.model.Card
import com.example.domain.model.PlayerHand

interface BotPlayer {
    suspend fun chooseArrangement(cards: List<Card>, gameContext: BotGameContext): PlayerHand
    suspend fun getThinkingDelay(): Long
}

data class BotGameContext(
    val roundNumber: Int,
    val playerScores: Map<String, Int>,
    val matchWinScore: Int = 1000,
    val playerStreak: Int = 0 // positive = win streak, negative = loss streak
)
