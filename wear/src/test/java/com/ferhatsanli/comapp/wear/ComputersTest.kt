package com.ferhatsanli.comapp.wear

import org.junit.Assert.assertEquals
import org.junit.Test

class ComputersTest {
    @Test
    fun namesAreSortedCaseInsensitively() {
        val list = Computers.fromEntries(mapOf("b" to "macbook", "a" to "Fedora", "c" to "Windows"))
        assertEquals(listOf("Fedora", "macbook", "Windows"), list.map { it.name })
    }

    @Test
    fun missingOrBlankNameFallsBackToTheId() {
        val list = Computers.fromEntries(mapOf("id-1" to null, "id-2" to "  "))
        assertEquals(listOf(Computer("id-1", "id-1"), Computer("id-2", "id-2")), list)
    }

    @Test
    fun namesAreTrimmed() {
        assertEquals("Mac", Computers.fromEntries(mapOf("x" to "  Mac ")).single().name)
    }

    @Test
    fun noDevicesGivesAnEmptyList() {
        assertEquals(emptyList<Computer>(), Computers.fromEntries(emptyMap()))
    }
}
