package com.ferhatsanli.comapp

import org.junit.Assert.assertEquals
import org.junit.Test

class CardOrderTest {
    private enum class Card { A, B, C }

    @Test
    fun savedOrdersSurviveARoundTrip() {
        val orders = mapOf("POWER" to listOf("SHUTDOWN", "SLEEP"), "categories" to listOf("NETWORK", "COMMANDS"))
        assertEquals(orders, CardOrder.decode(CardOrder.encode(orders)))
    }

    @Test
    fun nothingSavedMeansTheDefaultOrder() {
        assertEquals(Card.entries, CardOrder.apply(null, Card.entries) { it.name })
    }

    @Test
    fun theSavedOrderIsUsed() {
        assertEquals(listOf(Card.C, Card.A, Card.B), CardOrder.apply(listOf("C", "A", "B"), Card.entries) { it.name })
    }

    // An app update can add or remove cards; a saved order must neither lose new cards
    // nor bring back ones that no longer exist.
    @Test
    fun newCardsAreAppendedAndRemovedOnesAreDropped() {
        assertEquals(
            listOf(Card.C, Card.A, Card.B),
            CardOrder.apply(listOf("C", "GONE", "A"), Card.entries) { it.name },
        )
    }

    @Test
    fun duplicatesInAHandEditedOrBrokenFileDoNotDuplicateCards() {
        assertEquals(listOf(Card.B, Card.A, Card.C), CardOrder.apply(listOf("B", "B", "A"), Card.entries) { it.name })
    }

    @Test
    fun garbageLinesAreIgnored() {
        assertEquals(
            mapOf("POWER" to listOf("SLEEP")),
            CardOrder.decode("not a line\n=NOKEY\nPOWER=SLEEP,\n\n"),
        )
    }

    @Test
    fun movingAmongShownCardsKeepsHiddenOnesInPlace() {
        val full = listOf("A", "info", "B", "dev", "C")
        val shown = listOf("A", "B", "C")
        assertEquals(listOf("info", "B", "A", "dev", "C"), CardOrder.moveShown(full, shown, 0, 1))
        assertEquals(listOf("C", "A", "info", "B", "dev"), CardOrder.moveShown(full, shown, 2, 0))
        // With nothing hidden it is a plain move.
        assertEquals(listOf("B", "C", "A"), CardOrder.moveShown(listOf("A", "B", "C"), listOf("A", "B", "C"), 0, 2))
        assertEquals(full, CardOrder.moveShown(full, shown, 1, 1))
        assertEquals(full, CardOrder.moveShown(full, shown, 0, 9))
    }
}
