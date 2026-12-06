package com.ahmedelemam.justdo.feature.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class MonthGridTest {

    private val november = YearMonth.of(2026, 11) // 1 Nov 2026 is a Sunday

    @Test
    fun `saturday weeks put the 1st in the second column`() {
        val grid = monthGrid(november, DayOfWeek.SATURDAY)
        assertNull(grid[0])
        assertEquals(LocalDate.of(2026, 11, 1), grid[1])
        assertEquals(0, grid.size % 7)
    }

    @Test
    fun `monday weeks put the 1st in the last column`() {
        val grid = monthGrid(november, DayOfWeek.MONDAY)
        assertEquals(6, grid.indexOf(LocalDate.of(2026, 11, 1)))
        assertEquals(LocalDate.of(2026, 11, 30), grid.filterNotNull().last())
    }

    @Test
    fun `sunday weeks start right on the 1st`() {
        val grid = monthGrid(november, DayOfWeek.SUNDAY)
        assertEquals(LocalDate.of(2026, 11, 1), grid[0])
        assertEquals(35, grid.size) // 30 days + 5 blanks after
    }

    @Test
    fun `every day of the month appears once`() {
        val grid = monthGrid(YearMonth.of(2028, 2), DayOfWeek.SATURDAY)
        assertEquals(29, grid.filterNotNull().distinct().size)
    }
}
