package com.gorilla.durakai

import kotlin.random.Random

enum class Suit { HEARTS, DIAMONDS, CLUBS, SPADES }
data class Card(val rank: Int, val suit: Suit) {
    val isTrump: Boolean get() = suit == GameState.trumpSuit
}

object GameState {
    var trumpSuit: Suit = Suit.HEARTS
    val deck = mutableListOf<Card>()
    val discard = mutableListOf<Card>()
    fun initDeck() {
        deck.clear()
        for (s in Suit.values()) for (r in 6..14) deck.add(Card(r, s))
        deck.shuffle()
        trumpSuit = deck.last().suit
    }
}

class ChampionAI {
    private val seenCards = mutableSetOf<Card>()
    fun registerSeen(card: Card) { seenCards.add(card) }
    fun resetMemory() { seenCards.clear() }

    private fun getUnknownCards(hand: List<Card>, table: List<Card>): List<Card> {
        val unknown = mutableListOf<Card>()
        for (s in Suit.values()) for (r in 6..14) {
            val c = Card(r, s)
            if (c !in seenCards && c !in hand && c !in table) unknown.add(c)
        }
        return unknown
    }

    fun makeDecision(hand: List<Card>, table: List<Card>, isAttacking: Boolean): Card? {
        val unknown = getUnknownCards(hand, table)
        if (isAttacking) {
            return hand.minByOrNull { it.rank + (if (it.isTrump) 100 else 0) }
        }
        val validDefenses = getValidDefenses(hand, table.last())
        if (validDefenses.isEmpty()) return null
        return validDefenses.minByOrNull { it.rank + (if (it.isTrump) 100 else 0) }
    }

    private fun getValidDefenses(hand: List<Card>, attackCard: Card): List<Card> {
        return hand.filter {
            (it.suit == attackCard.suit && it.rank > attackCard.rank) || 
            (it.isTrump && !attackCard.isTrump) || 
            (it.isTrump && attackCard.isTrump && it.rank > attackCard.rank)
        }
    }
}
