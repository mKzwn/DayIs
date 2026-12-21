package com.nationaldaytracker.app

import com.nationaldaytracker.app.data.NationalDayJsonParser
import com.nationaldaytracker.app.domain.DateResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class NationalDayDatasetTest {

    private fun readAssetJson(): String {
        val candidates = listOf(
            File("src/main/assets/national_days.json"),
            File("app/src/main/assets/national_days.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate national_days.json from ${File(".").absolutePath}")
        return file.readText()
    }

    @Test
    fun datasetCoversEverySingleDayOfLeapYearWithNoDuplicateIds() {
        val days = NationalDayJsonParser.parseNationalDays(readAssetJson())
        assertTrue("Expected at least 400 entries, got ${days.size}", days.size >= 400)

        val uniqueIds = days.map { it.id }.toSet()
        assertEquals("Duplicate IDs detected in national_days.json", days.size, uniqueIds.size)

        // Check every single day of leap year 2024 (all 366 days) has >= 1 observance
        var cursor = LocalDate.of(2024, 1, 1)
        val end = LocalDate.of(2024, 12, 31)
        val uncovered = mutableListOf<LocalDate>()
        while (!cursor.isAfter(end)) {
            if (DateResolver.daysForDate(days, cursor).isEmpty()) {
                uncovered.add(cursor)
            }
            cursor = cursor.plusDays(1)
        }
        assertTrue("Uncovered calendar dates found: $uncovered", uncovered.isEmpty())

        // Verify all fields populated including history, origins, and multiple celebration ideas
        days.forEach { day ->
            assertTrue("Blank name for ${day.id}", day.name.isNotBlank())
            assertTrue("Blank description for ${day.id}", day.description.isNotBlank())
            assertTrue("Blank history for ${day.id}", day.history.isNotBlank())
            assertTrue("Blank foundedYear for ${day.id}", day.foundedYear.isNotBlank())
            assertTrue("Blank founderOrSponsor for ${day.id}", day.founderOrSponsor.isNotBlank())
            assertTrue("Blank celebration idea for ${day.id}", day.celebrationIdea.isNotBlank())
            assertTrue("Expected >= 3 celebration ideas for ${day.id}", day.allCelebrationIdeas().size >= 3)
            assertTrue("Blank emoji for ${day.id}", day.emoji.isNotBlank())
        }

        // Verify Public Holidays, Religious Celebrations, and Sponsored Days are all richly represented
        val byType = days.groupBy { it.observanceType }
        assertTrue("Expected >= 10 Public Holidays", (byType[com.nationaldaytracker.app.data.model.ObservanceType.PUBLIC_HOLIDAY]?.size ?: 0) >= 10)
        assertTrue("Expected >= 20 Religious Celebrations", (byType[com.nationaldaytracker.app.data.model.ObservanceType.RELIGIOUS_OBSERVANCE]?.size ?: 0) >= 20)
        assertTrue("Expected >= 20 Sponsored Days", (byType[com.nationaldaytracker.app.data.model.ObservanceType.SPONSORED_DAY]?.size ?: 0) >= 20)

        // Verify movable lunar/religious dates resolve accurately across years
        assertTrue(DateResolver.daysForDate(days, LocalDate.of(2026, 11, 8)).any { it.name.contains("Diwali") })
        assertTrue(DateResolver.daysForDate(days, LocalDate.of(2027, 10, 29)).any { it.name.contains("Diwali") })
        assertTrue(DateResolver.daysForDate(days, LocalDate.of(2026, 4, 5)).any { it.name.contains("Easter") })
        assertTrue(DateResolver.daysForDate(days, LocalDate.of(2027, 3, 28)).any { it.name.contains("Easter") })
        assertTrue(DateResolver.daysForDate(days, LocalDate.of(2026, 3, 20)).any { it.name.contains("Eid al-Fitr") })
        assertTrue(DateResolver.daysForDate(days, LocalDate.of(2026, 12, 5)).any { it.name.contains("Hanukkah") })

        // Verify Dec 21 includes National Day Calendar observances (Humbug Day, Yule, Coquito, Maine, etc.)
        val dec21 = DateResolver.daysForDate(days, LocalDate.of(2026, 12, 21))
        assertTrue("Expected at least 10 observances on Dec 21, found ${dec21.size}", dec21.size >= 10)
        val dec21Names = dec21.map { it.name }
        assertTrue(dec21Names.contains("Humbug Day"))
        assertTrue(dec21Names.contains("National Coquito Day"))
        assertTrue(dec21Names.contains("Yule"))
    }

    @Test
    fun nationalMonthsDatasetCoversAllTwelveMonths() {
        val candidates = listOf(
            File("src/main/assets/national_months.json"),
            File("app/src/main/assets/national_months.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate national_months.json")
        val months = NationalDayJsonParser.parseNationalMonths(file.readText())
        assertTrue("Expected >= 48 National Months, got ${months.size}", months.size >= 48)
        val coveredMonths = months.map { it.month }.toSet()
        assertEquals((1..12).toSet(), coveredMonths)
        months.forEach { m ->
            assertTrue("Blank name for ${m.id}", m.name.isNotBlank())
            assertTrue("Blank history for ${m.id}", m.history.isNotBlank())
            assertTrue("Expected >= 3 celebration ideas for ${m.id}", m.celebrationIdeas.size >= 3)
        }
    }

    @Test
    fun jsonRoundTripPreservesCustomDays() {
        val builtIn = NationalDayJsonParser.parseNationalDays(readAssetJson()).take(5)
        val serialized = NationalDayJsonParser.serializeNationalDays(builtIn)
        val reparsed = NationalDayJsonParser.parseNationalDays(serialized)
        assertEquals(builtIn, reparsed)
    }
}
