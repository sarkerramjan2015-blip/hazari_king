package com.example.domain.ai

import com.example.domain.engine.HandSplitter
import com.example.domain.model.Card
import com.example.domain.model.PlayerHand
import kotlin.random.Random

class MediumBot : BotPlayer {

    override suspend fun chooseArrangement(cards: List<Card>, gameContext: BotGameContext): PlayerHand {
        return HandSplitter.findMediumSplit(cards)
    }

    override suspend fun getThinkingDelay(): Long {
        return Random.nextLong(800, 2500)
    }
}
