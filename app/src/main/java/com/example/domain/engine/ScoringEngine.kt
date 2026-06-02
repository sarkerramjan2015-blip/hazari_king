package com.example.domain.engine

import com.example.domain.model.Player

object ScoringEngine {

    const val MATCH_WIN_SCORE = 1000

    data class RoundResult(
        val playerScores: Map<String, Int>,
        val setWinners: List<SetWinner>
    )

    data class SetWinner(
        val setIndex: Int,
        val winnerId: String,
        val winnerName: String,
        val pointsWon: Int,
        val winnerDescription: String
    )

    data class MatchResult(
        val winnerId: String,
        val winnerName: String,
        val finalScores: Map<String, Int>,
        val totalRounds: Int
    )

    fun calculateRoundScores(players: List<Player>): RoundResult {
        val scores = mutableMapOf<String, Int>()
        val setWinners = mutableListOf<SetWinner>()
        players.forEach { scores[it.id] = 0 }

        for (setIndex in 0 until 4) {
            val hands = players.map { player ->
                val hand = player.arrangedHand?.handSet?.get(setIndex)
                    ?: throw IllegalStateException("Player ${player.id} has no arranged hand")
                player to hand
            }

            // Total card points in this set
            val setTotalPoints = hands.sumOf { it.second.points }

            val ranked = hands.sortedByDescending { (_, hand) ->
                hand.type.priority * 10000 + hand.primaryValue * 100 + hand.secondaryValue
            }

            val winner = ranked.first()

            // Winner gets ALL card points in this set (including their own).
            // This guarantees the round total = sum of all card points = 360.
            scores[winner.first.id] = (scores[winner.first.id] ?: 0) + setTotalPoints

            setWinners.add(
                SetWinner(setIndex, winner.first.id, winner.first.displayName, setTotalPoints, winner.second.description)
            )
        }

        return RoundResult(scores, setWinners)
    }

    fun checkMatchWinner(players: List<Player>): MatchResult? {
        val crossed = players.filter { it.totalScore >= MATCH_WIN_SCORE }
        if (crossed.isEmpty()) return null

        val winner = crossed.maxByOrNull { it.totalScore }!!
        return MatchResult(
            winnerId = winner.id,
            winnerName = winner.displayName,
            finalScores = players.associate { it.id to it.totalScore },
            totalRounds = players.first().roundScores.size
        )
    }
}
