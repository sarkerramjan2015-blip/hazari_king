package com.example.domain.engine

import com.example.domain.model.Card

class DeckManager {

    private val deck: MutableList<Card> = mutableListOf()
    private var currentIndex: Int = 0

    fun createFreshDeck() {
        deck.clear()
        deck.addAll(Card.ALL_CARDS.shuffled())
        currentIndex = 0
    }

    fun shuffleWithSeed(seed: Long) {
        deck.clear()
        deck.addAll(Card.ALL_CARDS)
        deck.shuffle(java.util.Random(seed))
        currentIndex = 0
    }

    fun dealCards(count: Int): List<Card> {
        require(currentIndex + count <= deck.size) {
            "Not enough cards: need $count but only ${deck.size - currentIndex} remaining"
        }
        val dealt = deck.subList(currentIndex, currentIndex + count).toList()
        currentIndex += count
        return dealt
    }

    fun dealToAllPlayers(playerCount: Int, cardsPerPlayer: Int): List<List<Card>> {
        return (0 until playerCount).map { dealCards(cardsPerPlayer) }
    }
}
