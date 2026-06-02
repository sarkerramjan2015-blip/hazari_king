package com.example.domain.engine

import com.example.domain.model.Card
import com.example.domain.model.HandType
import com.example.domain.model.PlayerHand

object HandSplitter {

    fun findBestSplit(cards: List<Card>): PlayerHand {
        require(cards.size == 13)
        val best = findBestSplitSampled(cards, maxSamples = 8000)
        return best ?: findQuickSplit(cards)
    }

    fun findQuickSplit(cards: List<Card>): PlayerHand {
        val sorted = cards.sortedByDescending { it.numericValue }
        val hands = listOf(
            sorted.subList(0, 3),
            sorted.subList(3, 6),
            sorted.subList(6, 9),
            sorted.subList(9, 13)
        ).map { HandEvaluator.evaluate(it) }
        return PlayerHand(hands)
    }

    fun findMediumSplit(cards: List<Card>): PlayerHand {
        val best = findBestSplitSampled(cards, maxSamples = 2000)
        return best ?: findQuickSplit(cards)
    }

    private fun findBestSplitSampled(cards: List<Card>, maxSamples: Int): PlayerHand? {
        val indices = cards.indices.toList()
        var bestHand: PlayerHand? = null
        var bestScore = Double.MIN_VALUE
        var samples = 0

        val c3Combos = combinations(indices, 3)

        for (h1Idx in c3Combos) {
            if (samples >= maxSamples) break
            val rem1 = indices.filter { it !in h1Idx }

            for (h2Idx in combinations(rem1, 3)) {
                if (samples >= maxSamples) break
                val rem2 = rem1.filter { it !in h2Idx }

                for (h3Idx in combinations(rem2, 3)) {
                    if (samples >= maxSamples) break
                    val h4Idx = rem2.filter { it !in h3Idx }
                    if (h4Idx.size != 4) continue

                    samples++
                    val h1 = h1Idx.map { cards[it] }
                    val h2 = h2Idx.map { cards[it] }
                    val h3 = h3Idx.map { cards[it] }
                    val h4 = h4Idx.map { cards[it] }

                    val evaluated = listOf(h1, h2, h3, h4).map { HandEvaluator.evaluate(it) }
                    val hand = PlayerHand(evaluated)
                    val score = scoreStrength(hand)

                    if (score > bestScore) {
                        bestScore = score
                        bestHand = hand
                    }
                }
            }
        }

        return bestHand
    }

    private fun scoreStrength(hand: PlayerHand): Double {
        var s = 0.0
        for (h in hand.handSet) {
            s += when (h.type) {
                HandType.TROY -> 60.0 + h.primaryValue
                HandType.COLOR_RUN -> 50.0 + h.primaryValue
                HandType.RUN -> 40.0 + h.primaryValue
                HandType.COLOR -> 30.0 + h.primaryValue * 0.5
                HandType.DOUBLE_PAIR -> 20.0 + h.primaryValue * 0.5
                HandType.PAIR -> 10.0 + h.primaryValue * 0.3
                HandType.HIGH_CARD -> h.primaryValue * 0.1
            }
        }
        return s
    }

    private fun <T> combinations(list: List<T>, size: Int): List<List<T>> {
        if (size == 0) return listOf(emptyList())
        if (list.size < size) return emptyList()
        val result = mutableListOf<List<T>>()
        combine(list, size, 0, mutableListOf(), result)
        return result
    }

    private fun <T> combine(list: List<T>, size: Int, start: Int, current: MutableList<T>, result: MutableList<List<T>>) {
        if (current.size == size) {
            result.add(current.toList())
            return
        }
        for (i in start until list.size) {
            current.add(list[i])
            combine(list, size, i + 1, current, result)
            current.removeAt(current.size - 1)
        }
    }
}
