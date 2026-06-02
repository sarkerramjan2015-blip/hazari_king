package com.example.domain.model

enum class HandType(val priority: Int, val displayName: String) {
    TROY(6, "Troy"),
    COLOR_RUN(5, "Color Run"),
    RUN(4, "Run"),
    COLOR(3, "Color"),
    DOUBLE_PAIR(2, "Double Pair"),
    PAIR(1, "Pair"),
    HIGH_CARD(0, "High Card");
}

data class EvaluatedHand(
    val cards: List<Card>,
    val type: HandType,
    val primaryValue: Int,
    val secondaryValue: Int,
    val kickerValue: Int,
    val points: Int = cards.sumOf { it.points }
) {
    val cardCount: Int get() = cards.size

    fun compareToHand(other: EvaluatedHand): Int {
        if (this.type.priority != other.type.priority) {
            return this.type.priority - other.type.priority
        }
        if (this.primaryValue != other.primaryValue) {
            return this.primaryValue - other.primaryValue
        }
        if (this.secondaryValue != other.secondaryValue) {
            return this.secondaryValue - other.secondaryValue
        }
        return this.kickerValue - other.kickerValue
    }

    val description: String
        get() = when (type) {
            HandType.TROY -> "${cards.first().rank.symbol} Troy"
            HandType.COLOR_RUN -> "${cards.first().rank.symbol}-${cards.last().rank.symbol} ${cards.first().suit.symbol}"
            HandType.RUN -> "${cards.first().rank.symbol}-${cards.last().rank.symbol} Run"
            HandType.COLOR -> "${cards.first().suit.symbol} ${cards.maxOf { it.numericValue }}-High"
            HandType.DOUBLE_PAIR -> "Double Pair"
            HandType.PAIR -> {
                val pairRank = cards.groupBy { it.rank }.entries.first { it.value.size >= 2 }.key
                "${pairRank.symbol} Pair"
            }
            HandType.HIGH_CARD -> "${cards.max().rank.symbol} High"
        }
}

data class PlayerHand(
    val handSet: List<EvaluatedHand>,
    val totalPoints: Int = handSet.sumOf { it.points }
) {
    init {
        require(handSet.size == 4)
    }

    fun scoreAgainst(other: PlayerHand): Int {
        var score = 0
        for (i in 0 until 4) {
            if (this.handSet[i].compareToHand(other.handSet[i]) > 0) {
                score += other.handSet[i].points
            }
        }
        return score
    }
}
