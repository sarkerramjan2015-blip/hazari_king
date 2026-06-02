package com.example.domain.engine

import com.example.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class HandEvaluatorTest {

    private fun card(suit: Suit, rank: Rank) = Card(suit, rank)

    // --- TROY ---
    @Test
    fun `Troy - three of a kind is detected`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.KING),
            card(Suit.HEART, Rank.KING),
            card(Suit.DIAMOND, Rank.KING)
        ))
        assertEquals(HandType.TROY, hand.type)
        assertEquals(13, hand.primaryValue)
    }

    @Test
    fun `Troy beats Color Run`() {
        val troy = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.TWO),
            card(Suit.HEART, Rank.TWO),
            card(Suit.DIAMOND, Rank.TWO)
        ))
        val colorRun = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.ACE),
            card(Suit.SPADE, Rank.KING),
            card(Suit.SPADE, Rank.QUEEN)
        ))
        assertTrue(troy.compareToHand(colorRun) > 0)
    }

    // --- COLOR RUN ---
    @Test
    fun `Color Run - consecutive same suit is detected`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.FOUR),
            card(Suit.SPADE, Rank.FIVE),
            card(Suit.SPADE, Rank.SIX)
        ))
        assertEquals(HandType.COLOR_RUN, hand.type)
    }

    @Test
    fun `Color Run with higher cards wins tie`() {
        val low = HandEvaluator.evaluate(listOf(
            card(Suit.HEART, Rank.TWO),
            card(Suit.HEART, Rank.THREE),
            card(Suit.HEART, Rank.FOUR)
        ))
        val high = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.QUEEN),
            card(Suit.SPADE, Rank.KING),
            card(Suit.SPADE, Rank.ACE)
        ))
        assertTrue(high.compareToHand(low) > 0)
    }

    @Test
    fun `Color Run tie-break by suit rank`() {
        val spade = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.FOUR),
            card(Suit.SPADE, Rank.FIVE),
            card(Suit.SPADE, Rank.SIX)
        ))
        val heart = HandEvaluator.evaluate(listOf(
            card(Suit.HEART, Rank.FOUR),
            card(Suit.HEART, Rank.FIVE),
            card(Suit.HEART, Rank.SIX)
        ))
        assertTrue(spade.compareToHand(heart) > 0)
    }

    // --- RUN ---
    @Test
    fun `Run - consecutive mixed suits is detected`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.FOUR),
            card(Suit.HEART, Rank.FIVE),
            card(Suit.DIAMOND, Rank.SIX)
        ))
        assertEquals(HandType.RUN, hand.type)
    }

    @Test
    fun `Run loses to Color Run`() {
        val run = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.ACE),
            card(Suit.HEART, Rank.KING),
            card(Suit.DIAMOND, Rank.QUEEN)
        ))
        val colorRun = HandEvaluator.evaluate(listOf(
            card(Suit.CLUB, Rank.TWO),
            card(Suit.CLUB, Rank.THREE),
            card(Suit.CLUB, Rank.FOUR)
        ))
        assertTrue(colorRun.compareToHand(run) > 0)
    }

    // --- COLOR (Flush) ---
    @Test
    fun `Color - same suit non-consecutive is detected`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.HEART, Rank.THREE),
            card(Suit.HEART, Rank.SEVEN),
            card(Suit.HEART, Rank.JACK)
        ))
        assertEquals(HandType.COLOR, hand.type)
    }

    @Test
    fun `Color loses to Run`() {
        val color = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.TWO),
            card(Suit.SPADE, Rank.SEVEN),
            card(Suit.SPADE, Rank.JACK)
        ))
        val run = HandEvaluator.evaluate(listOf(
            card(Suit.HEART, Rank.TWO),
            card(Suit.DIAMOND, Rank.THREE),
            card(Suit.CLUB, Rank.FOUR)
        ))
        assertTrue(run.compareToHand(color) > 0)
    }

    // --- PAIR ---
    @Test
    fun `Pair is detected`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.SEVEN),
            card(Suit.HEART, Rank.SEVEN),
            card(Suit.DIAMOND, Rank.THREE)
        ))
        assertEquals(HandType.PAIR, hand.type)
    }

    @Test
    fun `Pair loses to Color`() {
        val pair = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.ACE),
            card(Suit.HEART, Rank.ACE),
            card(Suit.DIAMOND, Rank.THREE)
        ))
        val color = HandEvaluator.evaluate(listOf(
            card(Suit.CLUB, Rank.TWO),
            card(Suit.CLUB, Rank.FOUR),
            card(Suit.CLUB, Rank.SIX)
        ))
        assertTrue(color.compareToHand(pair) > 0)
    }

    // --- HIGH CARD ---
    @Test
    fun `High Card - nothing special is detected`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.TWO),
            card(Suit.HEART, Rank.SEVEN),
            card(Suit.DIAMOND, Rank.JACK)
        ))
        assertEquals(HandType.HIGH_CARD, hand.type)
    }

    @Test
    fun `High Card loses to Pair`() {
        val highCard = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.TWO),
            card(Suit.HEART, Rank.SEVEN),
            card(Suit.DIAMOND, Rank.JACK)
        ))
        val pair = HandEvaluator.evaluate(listOf(
            card(Suit.CLUB, Rank.THREE),
            card(Suit.DIAMOND, Rank.THREE),
            card(Suit.SPADE, Rank.FIVE)
        ))
        assertTrue(pair.compareToHand(highCard) > 0)
    }

    // --- TIE-BREAKER ---
    @Test
    fun `Tie-breaker - same type, higher card wins`() {
        val low = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.TWO),
            card(Suit.HEART, Rank.THREE),
            card(Suit.DIAMOND, Rank.FOUR)
        ))
        val high = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.QUEEN),
            card(Suit.HEART, Rank.KING),
            card(Suit.DIAMOND, Rank.ACE)
        ))
        assertTrue(high.compareToHand(low) > 0)
    }

    @Test
    fun `Tie-breaker - same type same value, higher suit wins`() {
        val spade = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.TWO),
            card(Suit.HEART, Rank.THREE),
            card(Suit.DIAMOND, Rank.FOUR)
        ))
        val club = HandEvaluator.evaluate(listOf(
            card(Suit.CLUB, Rank.TWO),
            card(Suit.HEART, Rank.THREE),
            card(Suit.DIAMOND, Rank.FOUR)
        ))
        // Both are Run with max=4, but spade has higher max suit
        // Actually both have same primaryValue=4, secondaryValue depends on max suit
        // spade: maxSuit = max(SPADE=4, HEART=3, DIAMOND=2) = 4
        // club: maxSuit = max(CLUB=1, HEART=3, DIAMOND=2) = 3
        assertTrue(spade.compareToHand(club) > 0)
    }

    // --- 4-CARD HANDS ---
    @Test
    fun `Four of a Kind is detected as Troy with bonus`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.SEVEN),
            card(Suit.HEART, Rank.SEVEN),
            card(Suit.DIAMOND, Rank.SEVEN),
            card(Suit.CLUB, Rank.SEVEN)
        ))
        assertEquals(HandType.TROY, hand.type)
        // primaryValue should be 7 + 100 = 107
        assertEquals(107, hand.primaryValue)
    }

    @Test
    fun `Four of a Kind beats Three of a Kind`() {
        val fourKind = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.TWO),
            card(Suit.HEART, Rank.TWO),
            card(Suit.DIAMOND, Rank.TWO),
            card(Suit.CLUB, Rank.TWO)
        ))
        val threeKind = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.ACE),
            card(Suit.HEART, Rank.ACE),
            card(Suit.DIAMOND, Rank.ACE)
        ))
        assertTrue(fourKind.compareToHand(threeKind) > 0)
    }

    @Test
    fun `Double Pair is detected in 4-card hand`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.SEVEN),
            card(Suit.HEART, Rank.SEVEN),
            card(Suit.DIAMOND, Rank.KING),
            card(Suit.CLUB, Rank.KING)
        ))
        assertEquals(HandType.DOUBLE_PAIR, hand.type)
    }

    @Test
    fun `4-card hand requires exactly 3 or 4 cards`() {
        try {
            HandEvaluator.evaluate(listOf(card(Suit.SPADE, Rank.TWO)))
            fail("Should throw for 1 card")
        } catch (_: IllegalArgumentException) {}

        try {
            HandEvaluator.evaluate(listOf(
                card(Suit.SPADE, Rank.TWO),
                card(Suit.HEART, Rank.THREE),
                card(Suit.DIAMOND, Rank.FOUR),
                card(Suit.CLUB, Rank.FIVE),
                card(Suit.SPADE, Rank.SIX)
            ))
            fail("Should throw for 5 cards")
        } catch (_: IllegalArgumentException) {}
    }

    // --- DESCRIPTION ---
    @Test
    fun `Troy description includes rank`() {
        val hand = HandEvaluator.evaluate(listOf(
            card(Suit.SPADE, Rank.KING),
            card(Suit.HEART, Rank.KING),
            card(Suit.DIAMOND, Rank.KING)
        ))
        assertTrue(hand.description.contains("K"))
        assertTrue(hand.description.contains("Troy"))
    }

    @Test
    fun `Hand ranking priority order is correct`() {
        assertTrue(HandType.TROY.priority > HandType.COLOR_RUN.priority)
        assertTrue(HandType.COLOR_RUN.priority > HandType.RUN.priority)
        assertTrue(HandType.RUN.priority > HandType.COLOR.priority)
        assertTrue(HandType.COLOR.priority > HandType.DOUBLE_PAIR.priority)
        assertTrue(HandType.DOUBLE_PAIR.priority > HandType.PAIR.priority)
        assertTrue(HandType.PAIR.priority > HandType.HIGH_CARD.priority)
    }
}
