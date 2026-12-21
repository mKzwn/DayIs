package com.nationaldaytracker.app

import com.nationaldaytracker.app.data.model.DayCategory
import com.nationaldaytracker.app.data.model.FloatingDateRule
import com.nationaldaytracker.app.data.model.NationalDay
import com.nationaldaytracker.app.domain.DateResolver
import com.nationaldaytracker.app.notifications.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class DateResolverTest {

    private val leapDay = NationalDay(
        id = "fixed_02_29_leap_day",
        name = "Leap Day",
        month = 2,
        dayOfMonth = 29,
        floatingRule = null,
        category = DayCategory.FUN_AND_QUIRKY,
        emoji = "🐸",
        description = "Bonus day.",
        celebrationIdea = "Celebrate!"
    )

    private val donutDay = NationalDay(
        id = "floating_06_national_donut_day",
        name = "National Donut Day",
        month = 6,
        dayOfMonth = null,
        floatingRule = FloatingDateRule(1, DayOfWeek.FRIDAY),
        category = DayCategory.FOOD_AND_DRINK,
        emoji = "🍩",
        description = "First Friday of June.",
        celebrationIdea = "Eat a donut."
    )

    private val memorialDay = NationalDay(
        id = "floating_05_memorial_day",
        name = "Memorial Day",
        month = 5,
        dayOfMonth = null,
        floatingRule = FloatingDateRule(-1, DayOfWeek.MONDAY),
        category = DayCategory.COMMUNITY_AND_HERITAGE,
        emoji = "🇺🇸",
        description = "Last Monday of May.",
        celebrationIdea = "Remember."
    )

    private val newYearsDay = NationalDay(
        id = "fixed_01_01_new_years_day",
        name = "New Year's Day",
        month = 1,
        dayOfMonth = 1,
        floatingRule = null,
        category = DayCategory.COMMUNITY_AND_HERITAGE,
        emoji = "🎉",
        description = "First day of the year.",
        celebrationIdea = "Celebrate!"
    )

    @Test
    fun resolvesFloatingHolidaysAccurately() {
        // 1st Friday of June 2026 is June 5, 2026
        assertEquals(LocalDate.of(2026, 6, 5), DateResolver.resolveForYear(donutDay, 2026))
        // 1st Friday of June 2027 is June 4, 2027
        assertEquals(LocalDate.of(2027, 6, 4), DateResolver.resolveForYear(donutDay, 2027))

        // Last Monday of May 2026 is May 25, 2026
        assertEquals(LocalDate.of(2026, 5, 25), DateResolver.resolveForYear(memorialDay, 2026))
        // Last Monday of May 2027 is May 31, 2027
        assertEquals(LocalDate.of(2027, 5, 31), DateResolver.resolveForYear(memorialDay, 2027))
    }

    @Test
    fun handlesLeapYearDatesCorrectly() {
        assertEquals(LocalDate.of(2024, 2, 29), DateResolver.resolveForYear(leapDay, 2024))
        assertNull(DateResolver.resolveForYear(leapDay, 2026))
        assertEquals(LocalDate.of(2028, 2, 29), DateResolver.nextOccurrence(leapDay, LocalDate.of(2026, 12, 21)))
    }

    @Test
    fun upcomingDaysWrapsAcrossYearBoundary() {
        val upcoming = DateResolver.upcomingDays(
            allDays = listOf(newYearsDay),
            fromDate = LocalDate.of(2026, 12, 28),
            daysAhead = 7
        )
        assertEquals(1, upcoming.size)
        assertEquals(LocalDate.of(2027, 1, 1), upcoming.first().date)
    }

    @Test
    fun daysForMonthMapsFloatingAndFixedDays() {
        val map = DateResolver.daysForMonth(listOf(donutDay), YearMonth.of(2026, 6))
        assertTrue(map.containsKey(LocalDate.of(2026, 6, 5)))
        assertEquals(1, map[LocalDate.of(2026, 6, 5)]?.size)
    }

    @Test
    fun computesReminderInitialDelayForSameDayAndNextDay() {
        val morning = LocalDateTime.of(2026, 12, 21, 7, 30)
        // Target 9:00 AM today -> 90 minutes away
        assertEquals(90L, ReminderScheduler.computeInitialDelayMinutes(9, 0, morning))

        val afternoon = LocalDateTime.of(2026, 12, 21, 14, 0)
        // Target 9:00 AM tomorrow -> 19 hours = 1140 minutes
        assertEquals(1140L, ReminderScheduler.computeInitialDelayMinutes(9, 0, afternoon))
    }
}
