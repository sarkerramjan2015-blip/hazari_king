package com.example.domain.engine

import com.example.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class ScoringEngineTest {

    private fun makePlayer(id: String, name: String, cards: List<Card>): Player {
        val player = Player(id = id, displayName = name, seatIndex = 0)
        player.hand = cards
        val split = HandSplitter.findBestSplit(cards)
        player.arrangedHand = split
        return player
    }

    @Test
    fun `round score total equals 360`() {
        val deck = Card.ALL_CARDS.shuffled()
        val players = listOf(
            makePlayer("p1", "A", deck.subList(0, 13)),
            makePlayer("p2", "B", deck.subList(13, 26)),
            makePlayer("p3", "C", deck.subList(26, 39)),
            makePlayer("p4", "D", deck.subList(39, 52))
        )

        val result = ScoringEngine.calculateRoundScores(players)
        val total = result.playerScores.values.sum()

        assertEquals(
            "Round score total must be 360, but was $total",
            360, total
        )
    }

    @Test
    fun `round score total is 360 across multiple random deals`() {
        repeat(30) {
            val deck = Card.ALL_CARDS.shuffled()
            val players = listOf(
                makePlayer("p1", "A", deck.subList(0, 13)),
                makePlayer("p2", "B", deck.subList(13, 26)),
                makePlayer("p3", "C", deck.subList(26, 39)),
                makePlayer("p4", "D", deck.subList(39, 52))
            )

            val result = ScoringEngine.calculateRoundScores(players)
            val total = result.playerScores.values.sum()

            assertEquals("Iteration $it: total must be 360", 360, total)
        }
    }

    @Test
    fun `setWinners has exactly 4 entries`() {
        val deck = Card.ALL_CARDS.shuffled()
        val players = listOf(
            makePlayer("p1", "A", deck.subList(0, 13)),
            makePlayer("p2", "B", deck.subList(13, 26)),
            makePlayer("p3", "C", deck.subList(26, 39)),
            makePlayer("p4", "D", deck.subList(39, 52))
        )
        val result = ScoringEngine.calculateRoundScores(players)
        assertEquals(4, result.setWinners.size)
    }

    @Test
    fun `checkMatchWinner returns null when no one crossed 1000`() {
        val players = listOf(
            Player("p1", "A", seatIndex = 0).also { it.totalScore = 500 },
            Player("p2", "B", seatIndex = 1).also { it.totalScore = 300 }
        )
        assertNull(ScoringEngine.checkMatchWinner(players))
    }

    @Test
    fun `checkMatchWinner detects player crossing 1000`() {
        val players = listOf(
            Player("p1", "A", seatIndex = 0).also { it.totalScore = 1001 },
            Player("p2", "B", seatIndex = 1).also { it.totalScore = 800 }
        )
        val result = ScoringEngine.checkMatchWinner(players)
        assertNotNull(result)
        assertEquals("p1", result!!.winnerId)
        assertEquals("A", result.winnerName)
    }

    @Test
    fun `checkMatchWinner picks highest score when multiple cross 1000`() {
        val players = listOf(
            Player("p1", "A", seatIndex = 0).also { it.totalScore = 1050 },
            Player("p2", "B", seatIndex = 1).also { it.totalScore = 1100 }
        )
        val result = ScoringEngine.checkMatchWinner(players)
        assertNotNull(result)
        assertEquals("p2", result!!.winnerId)
    }

    @Test
    fun `MATCH_WIN_SCORE is 1000`() {
        assertEquals(1000, ScoringEngine.MATCH_WIN_SCORE)
    }

    @Test
    fun `no player gets negative score`() {
        val deck = Card.ALL_CARDS.shuffled()
        val players = listOf(
            makePlayer("p1", "A", deck.subList(0, 13)),
            makePlayer("p2", "B", deck.subList(13, 26)),
            makePlayer("p3", "C", deck.subList(26, 39)),
            makePlayer("p4", "D", deck.subList(39, 52))
        )
        val result = ScoringEngine.calculateRoundScores(players)
        result.playerScores.values.forEach { score ->
            assertTrue("Score should be non-negative: $score", score >= 0)
        }
    }
}
