package com.nationaldaytracker.app.domain

import com.nationaldaytracker.app.data.model.NationalDay
import com.nationaldaytracker.app.data.model.ResolvedNationalDay
import java.time.LocalDate
import java.time.Year
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

object DateResolver {

    /**
     * Resolves a [NationalDay] to its exact [LocalDate] for the given [year],
     * supporting:
     * 1) Explicit multi-year dates (for lunar, lunisolar, and Easter-based religious observances),
     * 2) Nth-weekday floating rules (e.g., 1st Friday of June, Last Monday of May),
     * 3) Fixed calendar dates (including Feb 29 in leap years).
     */
    fun resolveForYear(day: NationalDay, year: Int): LocalDate? {
        if (day.specificDates.isNotEmpty()) {
            val match = day.specificDates
                .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
                .firstOrNull { it.year == year }
            if (match != null) return match
            // If requested year is outside the explicit lookup table, return null rather than guessing
            return null
        }

        val rule = day.floatingRule
        if (rule != null) {
            val firstOfMonth = LocalDate.of(year, day.month, 1)
            return if (rule.weekOfMonth == -1) {
                firstOfMonth.with(TemporalAdjusters.lastInMonth(rule.dayOfWeek))
            } else {
                firstOfMonth.with(TemporalAdjusters.dayOfWeekInMonth(rule.weekOfMonth, rule.dayOfWeek))
            }
        }

        val dom = day.dayOfMonth ?: return null
        if (day.month == 2 && dom == 29 && !Year.isLeap(year.toLong())) {
            return null
        }
        val maxDays = YearMonth.of(year, day.month).lengthOfMonth()
        if (dom > maxDays) return null
        return LocalDate.of(year, day.month, dom)
    }

    /**
     * Returns all National Days occurring on the exact [date].
     */
    fun daysForDate(allDays: List<NationalDay>, date: LocalDate): List<NationalDay> {
        return allDays.filter { day ->
            if (day.specificDates.isNotEmpty()) {
                day.specificDates.any { it == date.toString() }
            } else {
                day.month == date.monthValue && resolveForYear(day, date.year) == date
            }
        }
    }

    /**
     * Builds a map from each [LocalDate] in [yearMonth] to the list of National Days on that date.
     */
    fun daysForMonth(allDays: List<NationalDay>, yearMonth: YearMonth): Map<LocalDate, List<NationalDay>> {
        val result = LinkedHashMap<LocalDate, MutableList<NationalDay>>()
        for (day in allDays) {
            if (day.specificDates.isNotEmpty()) {
                day.specificDates
                    .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
                    .filter { YearMonth.from(it) == yearMonth }
                    .forEach { resolved ->
                        result.getOrPut(resolved) { mutableListOf() }.add(day)
                    }
            } else if (day.month == yearMonth.monthValue) {
                val resolved = resolveForYear(day, yearMonth.year) ?: continue
                result.getOrPut(resolved) { mutableListOf() }.add(day)
            }
        }
        return result
    }

    /**
     * Resolves the next occurrence of [day] on or after [fromDate].
     */
    fun nextOccurrence(day: NationalDay, fromDate: LocalDate): LocalDate? {
        if (day.specificDates.isNotEmpty()) {
            return day.specificDates
                .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
                .sorted()
                .firstOrNull { !it.isBefore(fromDate) }
        }
        for (offset in 0..4) {
            val candidate = resolveForYear(day, fromDate.year + offset)
            if (candidate != null && !candidate.isBefore(fromDate)) {
                return candidate
            }
        }
        return null
    }

    /**
     * Returns upcoming National Days starting from [fromDate] + 1 day up to [daysAhead] days ahead.
     */
    fun upcomingDays(
        allDays: List<NationalDay>,
        fromDate: LocalDate,
        daysAhead: Int = 7
    ): List<ResolvedNationalDay> {
        val upcoming = mutableListOf<ResolvedNationalDay>()
        for (offset in 1..daysAhead) {
            val date = fromDate.plusDays(offset.toLong())
            val matches = daysForDate(allDays, date)
            matches.forEach { upcoming.add(ResolvedNationalDay(it, date)) }
        }
        return upcoming
    }
}
