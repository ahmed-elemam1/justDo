package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.repository.updatedRecentSearches
import org.junit.Assert.assertEquals
import org.junit.Test

class RecentSearchesTest {

    @Test
    fun `newest goes first`() {
        assertEquals(listOf("milk", "plumber"), updatedRecentSearches(listOf("plumber"), "milk"))
    }

    @Test
    fun `repeating a search moves it to the front without duplicating`() {
        assertEquals(listOf("Plumber", "milk"), updatedRecentSearches(listOf("milk", "plumber"), " Plumber "))
    }

    @Test
    fun `list is capped at five`() {
        val result = updatedRecentSearches(listOf("a", "b", "c", "d", "e"), "f")
        assertEquals(listOf("f", "a", "b", "c", "d"), result)
    }

    @Test
    fun `blank is ignored`() {
        assertEquals(listOf("milk"), updatedRecentSearches(listOf("milk"), "  "))
    }
}