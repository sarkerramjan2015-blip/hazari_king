package com.example.domain.model

enum class Suit(val symbol: String, val rank: Int) {
    SPADE("♠", 4),
    HEART("♥", 3),
    DIAMOND("♦", 2),
    CLUB("♣", 1);
}

enum class Rank(val symbol: String, val value: Int, val cardPoints: Int) {
    ACE("A", 14, 10),
    KING("K", 13, 10),
    QUEEN("Q", 12, 10),
    JACK("J", 11, 10),
    TEN("10", 10, 10),
    NINE("9", 9, 5),
    EIGHT("8", 8, 5),
    SEVEN("7", 7, 5),
    SIX("6", 6, 5),
    FIVE("5", 5, 5),
    FOUR("4", 4, 5),
    THREE("3", 3, 5),
    TWO("2", 2, 5);
}

data class Card(
    val suit: Suit,
    val rank: Rank
) : Comparable<Card> {

    val points: Int get() = rank.cardPoints
    val numericValue: Int get() = rank.value

    override fun compareTo(other: Card): Int {
        return if (this.numericValue != other.numericValue) {
            this.numericValue - other.numericValue
        } else {
            this.suit.rank - other.suit.rank
        }
    }

    val displaySymbol: String get() = "${rank.symbol}${suit.symbol}"

    val isRed: Boolean get() = suit == Suit.HEART || suit == Suit.DIAMOND

    companion object {
        val ALL_CARDS: List<Card> by lazy {
            Suit.entries.flatMap { suit ->
                Rank.entries.map { rank -> Card(suit, rank) }
            }
        }
    }
}
