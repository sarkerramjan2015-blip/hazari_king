package com.example.domain.engine

import com.example.domain.model.Card
import com.example.domain.model.EvaluatedHand
import com.example.domain.model.HandType
import com.example.domain.model.Rank

object HandEvaluator {

    fun evaluate(cards: List<Card>): EvaluatedHand {
        require(cards.size in 3..4)
        val sorted = cards.sorted()
        return if (cards.size == 4) evaluateFourCard(sorted) else evaluateThreeCard(sorted)
    }

    private fun evaluateThreeCard(sorted: List<Card>): EvaluatedHand {
        // Troy (Three of a Kind)
        if (sorted[0].rank == sorted[1].rank && sorted[1].rank == sorted[2].rank) {
            return EvaluatedHand(sorted, HandType.TROY, sorted[0].numericValue, sorted[0].suit.rank, 0)
        }

        val isSameSuit = sorted.all { it.suit == sorted[0].suit }
        val isSeq = isSequentialThree(sorted)

        // Color Run
        if (isSameSuit && isSeq) {
            return EvaluatedHand(sorted, HandType.COLOR_RUN, sorted.maxOf { it.numericValue }, sorted[0].suit.rank, 0)
        }

        // Run
        if (isSeq) {
            return EvaluatedHand(sorted, HandType.RUN, sorted.maxOf { it.numericValue }, sorted.maxOf { it.suit.rank }, 0)
        }

        // Color
        if (isSameSuit) {
            return EvaluatedHand(sorted, HandType.COLOR, sorted[2].numericValue, sorted[1].numericValue, sorted[0].numericValue)
        }

        // Pair
        val pairRank = findPairRank(sorted)
        if (pairRank != null) {
            val kicker = sorted.first { it.rank != pairRank }
            return EvaluatedHand(sorted, HandType.PAIR, pairRank.value, kicker.numericValue, kicker.suit.rank)
        }

        // High Card
        return EvaluatedHand(sorted, HandType.HIGH_CARD, sorted[2].numericValue, sorted[1].numericValue, sorted[0].numericValue)
    }

    private fun evaluateFourCard(sorted: List<Card>): EvaluatedHand {
        // Four of a Kind
        if (sorted.all { it.rank == sorted[0].rank }) {
            return EvaluatedHand(sorted, HandType.TROY, sorted[0].numericValue + 100, sorted[0].suit.rank, 0)
        }

        val isSameSuit = sorted.all { it.suit == sorted[0].suit }
        val isSeq = isSequentialFour(sorted)

        // 4-card Color Run
        if (isSameSuit && isSeq) {
            return EvaluatedHand(sorted, HandType.COLOR_RUN, sorted.maxOf { it.numericValue } + 50, sorted[0].suit.rank, 0)
        }

        // 4-card Run
        if (isSeq) {
            return EvaluatedHand(sorted, HandType.RUN, sorted.maxOf { it.numericValue } + 50, sorted.maxOf { it.suit.rank }, 0)
        }

        // 4-card Color
        if (isSameSuit) {
            return EvaluatedHand(sorted, HandType.COLOR, sorted[3].numericValue + 25, sorted[2].numericValue, sorted[1].numericValue)
        }

        // Double Pair
        val ranks = sorted.groupBy { it.rank }
        if (ranks.size == 2 && ranks.values.all { it.size == 2 }) {
            val pairValues = ranks.keys.map { it.value }.sortedDescending()
            return EvaluatedHand(sorted, HandType.DOUBLE_PAIR, pairValues[0], pairValues[1], 0)
        }

        // Single Pair
        val pairEntry = ranks.entries.find { it.value.size >= 2 }
        if (pairEntry != null) {
            val kickers = sorted.filter { it.rank != pairEntry.key }.sortedByDescending { it.numericValue }
            return EvaluatedHand(sorted, HandType.PAIR, pairEntry.key.value, kickers[0].numericValue, kickers.getOrNull(1)?.numericValue ?: 0)
        }

        // High Card
        return EvaluatedHand(sorted, HandType.HIGH_CARD, sorted[3].numericValue, sorted[2].numericValue, sorted[1].numericValue)
    }

    private fun isSequentialThree(sorted: List<Card>): Boolean {
        return sorted[1].numericValue - sorted[0].numericValue == 1 &&
                sorted[2].numericValue - sorted[1].numericValue == 1
    }

    private fun isSequentialFour(sorted: List<Card>): Boolean {
        for (i in 0 until sorted.size - 1) {
            if (sorted[i + 1].numericValue - sorted[i].numericValue != 1) return false
        }
        return true
    }

    private fun findPairRank(sorted: List<Card>): Rank? {
        return sorted.groupBy { it.rank }.entries.firstOrNull { it.value.size >= 2 }?.key
    }
}
