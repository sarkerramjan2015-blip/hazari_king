package com.example.domain.engine

import com.example.domain.model.Card
import com.example.domain.model.Rank
import com.example.domain.model.Suit
import org.junit.Assert.*
import org.junit.Test

class DeckManagerTest {

    @Test
    fun `createFreshDeck produces 52 unique cards`() {
        val dm = DeckManager()
        dm.createFreshDeck()
        val all = dm.dealCards(52)
        assertEquals(52, all.size)
        assertEquals(52, all.toSet().size)
    }

    @Test
    fun `ALL_CARDS companion has exactly 52 cards`() {
        assertEquals(52, Card.ALL_CARDS.size)
        assertEquals(52, Card.ALL_CARDS.toSet().size)
    }

    @Test
    fun `ALL_CARDS covers all suit-rank combinations`() {
        for (suit in Suit.entries) {
            for (rank in Rank.entries) {
                assertTrue(
                    "Missing card: ${rank.symbol}${suit.symbol}",
                    Card.ALL_CARDS.any { it.suit == suit && it.rank == rank }
                )
            }
        }
    }

    @Test
    fun `dealToAllPlayers gives 13 cards each with no duplicates`() {
        val dm = DeckManager()
        dm.createFreshDeck()
        val hands = dm.dealToAllPlayers(4, 13)
        assertEquals(4, hands.size)
        hands.forEach { hand ->
            assertEquals(13, hand.size)
        }
        val allCards = hands.flatten()
        assertEquals(52, allCards.size)
        assertEquals(52, allCards.toSet().size)
    }

    @Test
    fun `dealCards returns correct count`() {
        val dm = DeckManager()
        dm.createFreshDeck()
        val first5 = dm.dealCards(5)
        assertEquals(5, first5.size)
        val next10 = dm.dealCards(10)
        assertEquals(10, next10.size)
        // No overlap
        assertEquals(0, first5.intersect(next10.toSet()).size)
    }

    @Test
    fun `shuffleWithSeed is deterministic`() {
        val dm1 = DeckManager()
        dm1.shuffleWithSeed(42L)
        val hand1 = dm1.dealCards(52)

        val dm2 = DeckManager()
        dm2.shuffleWithSeed(42L)
        val hand2 = dm2.dealCards(52)

        assertEquals(hand1, hand2)
    }

    @Test
    fun `total deck points equals 360`() {
        val total = Card.ALL_CARDS.sumOf { it.points }
        assertEquals("Total deck points must be 360", 360, total)
    }

    @Test
    fun `card point values are correct`() {
        // A,K,Q,J,10 = 10pts each
        assertEquals(10, Card(Suit.SPADE, Rank.ACE).points)
        assertEquals(10, Card(Suit.HEART, Rank.KING).points)
        assertEquals(10, Card(Suit.DIAMOND, Rank.QUEEN).points)
        assertEquals(10, Card(Suit.CLUB, Rank.JACK).points)
        assertEquals(10, Card(Suit.SPADE, Rank.TEN).points)
        // 9-2 = 5pts each
        assertEquals(5, Card(Suit.HEART, Rank.NINE).points)
        assertEquals(5, Card(Suit.DIAMOND, Rank.EIGHT).points)
        assertEquals(5, Card(Suit.CLUB, Rank.SEVEN).points)
        assertEquals(5, Card(Suit.SPADE, Rank.SIX).points)
        assertEquals(5, Card(Suit.HEART, Rank.FIVE).points)
        assertEquals(5, Card(Suit.DIAMOND, Rank.FOUR).points)
        assertEquals(5, Card(Suit.CLUB, Rank.THREE).points)
        assertEquals(5, Card(Suit.SPADE, Rank.TWO).points)
    }
}
