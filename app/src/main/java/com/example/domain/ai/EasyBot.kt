package com.example.domain.ai

import com.example.domain.engine.HandSplitter
import com.example.domain.model.Card
import com.example.domain.model.PlayerHand
import kotlinx.coroutines.delay
import kotlin.random.Random

class EasyBot : BotPlayer {

    override suspend fun chooseArrangement(cards: List<Card>, gameContext: BotGameContext): PlayerHand {
        return HandSplitter.findQuickSplit(cards)
    }

    override suspend fun getThinkingDelay(): Long {
        return Random.nextLong(1500, 4000)
    }
}
