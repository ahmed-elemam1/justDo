package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.model.PartOfDay
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class PartOfDayTest {
    @Test
    fun `boundaries map to the right part of day`() {
        assertEquals(PartOfDay.EVENING, PartOfDay.from(LocalTime.of(4, 59)))
        assertEquals(PartOfDay.MORNING, PartOfDay.from(LocalTime.of(5, 0)))
        assertEquals(PartOfDay.MORNING, PartOfDay.from(LocalTime.of(11, 59)))
        assertEquals(PartOfDay.AFTERNOON, PartOfDay.from(LocalTime.of(12, 0)))
        assertEquals(PartOfDay.AFTERNOON, PartOfDay.from(LocalTime.of(16, 59)))
        assertEquals(PartOfDay.EVENING, PartOfDay.from(LocalTime.of(17, 0)))
    }
}