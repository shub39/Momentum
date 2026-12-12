/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package shub39.momentum.presentation.project

import org.junit.Assert.assertEquals
import org.junit.Test
import shub39.momentum.core.data_classes.Day
import shub39.momentum.presentation.project.ui.sections.dayInfoDateRange

class DayInfoDateRangeTest {
    private val today = 20_000L

    private fun day(date: Long) =
        Day(projectId = 1, image = "image", comment = null, date = date, isFavorite = false)

    @Test
    fun `range spans from earliest day to today`() {
        val range = dayInfoDateRange(listOf(day(today), day(today - 3)), today - 1, today)

        assertEquals(today - 3, range.first)
        assertEquals(4, range.count())
        assertEquals(today, range.last)
    }

    @Test
    fun `earliest day after selected date is clamped to selected date`() {
        val range = dayInfoDateRange(listOf(day(today)), today - 5, today)

        assertEquals(today - 5, range.first)
    }

    @Test
    fun `empty days page from selected date to today`() {
        val range = dayInfoDateRange(emptyList(), today - 2, today)

        assertEquals(today - 2, range.first)
        assertEquals(today, range.last)
    }

    @Test
    fun `selected date in the future keeps it reachable`() {
        val range = dayInfoDateRange(listOf(day(today - 10)), today + 4, today)

        assertEquals(today - 10, range.first)
        assertEquals(today + 4, range.last)
    }
}
