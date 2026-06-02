package com.example.domain.ai

import com.example.domain.model.Card
import com.example.domain.model.Rank
import com.example.domain.model.Suit
import org.junit.Assert.*
import org.junit.Test

class CardDistributorTest {

    @Test
    fun `distributeWithBias with zero bias gives 13 cards each`() {
        val cards = Card.ALL_CARDS.shuffled()
        val hands = CardDistributor.distributeWithBias(cards, humanPlayerIndex = 0, bias = 0f)
        assertEquals(4, hands.size)
        hands.forEach { assertEquals(13, it.size) }
    }

    @Test
    fun `distributeWithBias with zero bias has no duplicates`() {
        val cards = Card.ALL_CARDS.shuffled()
        val hands = CardDistributor.distributeWithBias(cards, humanPlayerIndex = 0, bias = 0f)
        val all = hands.flatten()
        assertEquals(52, all.size)
        assertEquals(52, all.toSet().size)
    }

    @Test
    fun `distributeWithBias with positive bias gives human 13 cards`() {
        val cards = Card.ALL_CARDS.shuffled()
        val hands = CardDistributor.distributeWithBias(cards, humanPlayerIndex = 0, bias = 0.08f)
        assertEquals(13, hands[0].size)
    }

    @Test
    fun `distributeWithBias with negative bias gives human 13 cards`() {
        val cards = Card.ALL_CARDS.shuffled()
        val hands = CardDistributor.distributeWithBias(cards, humanPlayerIndex = 0, bias = -0.06f)
        assertEquals(13, hands[0].size)
    }

    @Test
    fun `distributeWithBias total is always 52 unique cards`() {
        repeat(10) {
            val cards = Card.ALL_CARDS.shuffled()
            val bias = listOf(0f, 0.08f, -0.06f, 0.1f, -0.1f).random()
            val hands = CardDistributor.distributeWithBias(cards, humanPlayerIndex = 0, bias = bias)
            val all = hands.flatten()
            assertEquals("bias=$bias: total must be 52", 52, all.size)
            assertEquals("bias=$bias: must be unique", 52, all.toSet().size)
            hands.forEachIndexed { i, hand ->
                assertEquals("hand $i must have 13 cards", 13, hand.size)
            }
        }
    }
}
