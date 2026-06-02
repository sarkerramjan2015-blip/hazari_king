package com.example.domain.engine

import com.example.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class HandSplitterTest {

    private fun card(suit: Suit, rank: Rank) = Card(suit, rank)

    @Test
    fun `findBestSplit returns exactly 4 hands`() {
        val cards = Card.ALL_CARDS.shuffled().take(13)
        val result = HandSplitter.findBestSplit(cards)
        assertEquals(4, result.handSet.size)
    }

    @Test
    fun `findBestSplit returns 3-3-3-4 card distribution`() {
        val cards = Card.ALL_CARDS.shuffled().take(13)
        val result = HandSplitter.findBestSplit(cards)
        assertEquals(3, result.handSet[0].cardCount)
        assertEquals(3, result.handSet[1].cardCount)
        assertEquals(3, result.handSet[2].cardCount)
        assertEquals(4, result.handSet[3].cardCount)
    }

    @Test
    fun `findBestSplit never drops or duplicates cards`() {
        val cards = Card.ALL_CARDS.shuffled().take(13).sorted()
        val result = HandSplitter.findBestSplit(cards)
        val resultCards = result.handSet.flatMap { it.cards }.sorted()
        assertEquals(13, resultCards.size)
        assertEquals(cards, resultCards)
    }

    @Test
    fun `findQuickSplit returns valid 3-3-3-4`() {
        val cards = Card.ALL_CARDS.shuffled().take(13)
        val result = HandSplitter.findQuickSplit(cards)
        assertEquals(4, result.handSet.size)
        assertEquals(3, result.handSet[0].cardCount)
        assertEquals(3, result.handSet[1].cardCount)
        assertEquals(3, result.handSet[2].cardCount)
        assertEquals(4, result.handSet[3].cardCount)
        assertEquals(13, result.handSet.flatMap { it.cards }.size)
    }

    @Test
    fun `findMediumSplit returns valid 3-3-3-4`() {
        val cards = Card.ALL_CARDS.shuffled().take(13)
        val result = HandSplitter.findMediumSplit(cards)
        assertEquals(4, result.handSet.size)
        assertEquals(3, result.handSet[0].cardCount)
        assertEquals(3, result.handSet[1].cardCount)
        assertEquals(3, result.handSet[2].cardCount)
        assertEquals(4, result.handSet[3].cardCount)
        assertEquals(13, result.handSet.flatMap { it.cards }.size)
    }

    @Test
    fun `findBestSplit with known troy hand finds it`() {
        // Give 3 kings + other cards — best split should group the kings
        val cards = listOf(
            card(Suit.SPADE, Rank.KING),
            card(Suit.HEART, Rank.KING),
            card(Suit.DIAMOND, Rank.KING),
            card(Suit.CLUB, Rank.TWO),
            card(Suit.SPADE, Rank.THREE),
            card(Suit.HEART, Rank.FOUR),
            card(Suit.DIAMOND, Rank.FIVE),
            card(Suit.CLUB, Rank.SIX),
            card(Suit.SPADE, Rank.SEVEN),
            card(Suit.HEART, Rank.EIGHT),
            card(Suit.DIAMOND, Rank.NINE),
            card(Suit.CLUB, Rank.TEN),
            card(Suit.SPADE, Rank.JACK)
        )
        val result = HandSplitter.findBestSplit(cards)
        val hasTroy = result.handSet.any { it.type == HandType.TROY }
        assertTrue("Best split should find the Troy", hasTroy)
    }

    @Test
    fun `findBestSplit with 13 random cards never throws`() {
        repeat(20) {
            val cards = Card.ALL_CARDS.shuffled().take(13)
            val result = HandSplitter.findBestSplit(cards)
            assertEquals(13, result.handSet.flatMap { it.cards }.size)
        }
    }

    @Test
    fun `total points in split equals sum of input card points`() {
        val cards = Card.ALL_CARDS.shuffled().take(13)
        val expectedPoints = cards.sumOf { it.points }
        val result = HandSplitter.findBestSplit(cards)
        val actualPoints = result.handSet.sumOf { it.points }
        assertEquals(expectedPoints, actualPoints)
    }
}
