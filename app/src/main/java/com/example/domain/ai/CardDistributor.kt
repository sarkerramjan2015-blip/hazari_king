package com.example.domain.ai

import com.example.domain.model.Card
import com.example.domain.model.Rank

/**
 * Subtle card distribution bias for DDA.
 * Doesn't rig the game — just tilts probabilities slightly.
 */
object CardDistributor {

    /**
     * Distribute cards with a subtle bias for the human player.
     * bias: -0.1 to +0.1 (positive = player gets better cards)
     */
    fun distributeWithBias(
        cards: List<Card>,
        humanPlayerIndex: Int,
        playerCount: Int = 4,
        bias: Float = 0f
    ): List<List<Card>> {
        require(cards.size == 52)

        if (kotlin.math.abs(bias) < 0.01f) {
            // No bias — simple deal
            return (0 until playerCount).map { i ->
                cards.filterIndexed { idx, _ -> idx % playerCount == i }
            }
        }

        val shuffled = cards.toMutableList()
        val biasedShuffle = biasedShuffle(shuffled, humanPlayerIndex, playerCount, bias)

        return (0 until playerCount).map { i ->
            biasedShuffle.filterIndexed { idx, _ -> idx % playerCount == i }
        }
    }

    private fun biasedShuffle(
        cards: MutableList<Card>,
        humanIndex: Int,
        playerCount: Int,
        bias: Float
    ): List<Card> {
        // Score each card's "strength"
        val scored = cards.map { card ->
            val baseScore = card.numericValue.toFloat()
            card to baseScore
        }.toMutableList()

        // Sort by strength, then bias the distribution
        scored.sortByDescending { it.second }

        val result = MutableList<Card?>(52) { null }
        val humanSlots = (0 until 52).filter { it % playerCount == humanIndex }.toMutableList()
        val otherSlots = (0 until 52).filter { it % playerCount != humanIndex }.toMutableList()

        for ((card, _) in scored) {
            val roll = kotlin.random.Random.nextFloat()
            val biasedChance = 0.25f + bias // base 25% (1/4 players) + bias

            if (humanSlots.isNotEmpty() && roll < biasedChance) {
                val slot = humanSlots.removeAt(kotlin.random.Random.nextInt(humanSlots.size))
                result[slot] = card
            } else if (otherSlots.isNotEmpty()) {
                val slot = otherSlots.removeAt(kotlin.random.Random.nextInt(otherSlots.size))
                result[slot] = card
            } else if (humanSlots.isNotEmpty()) {
                val slot = humanSlots.removeAt(0)
                result[slot] = card
            }
        }

        return result.filterNotNull()
    }
}
