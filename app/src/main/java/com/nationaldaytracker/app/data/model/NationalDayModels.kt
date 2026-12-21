package com.nationaldaytracker.app.data.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

enum class ObservanceType(
    val displayName: String,
    val shortLabel: String,
    val emoji: String,
    val explainer: String
) {
    PUBLIC_HOLIDAY(
        displayName = "Public Holiday",
        shortLabel = "Public Holiday",
        emoji = "🏛️",
        explainer = "An official federal, civic, or nationally recognized public holiday established by legislation or presidential proclamation."
    ),
    RELIGIOUS_OBSERVANCE(
        displayName = "Religious Celebration",
        shortLabel = "Religious",
        emoji = "🕯️",
        explainer = "A sacred festival, feast, or holy day rooted in a major world faith tradition. Many follow lunar or lunisolar calendars and shift dates each year."
    ),
    SPONSORED_DAY(
        displayName = "Sponsored / Registered Day",
        shortLabel = "Sponsored",
        emoji = "📣",
        explainer = "A brand-, trade-association-, nonprofit-, or founder-registered National Day—often created or paid to be listed on official National Day registries to raise awareness, celebrate a product, or build community."
    ),
    CULTURAL_AND_FUN(
        displayName = "Cultural & Fun Day",
        shortLabel = "Cultural & Fun",
        emoji = "🎉",
        explainer = "A grassroots, pop-culture, seasonal, or heritage observance celebrated informally around the world."
    );

    companion object {
        fun fromKey(key: String?): ObservanceType =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: CULTURAL_AND_FUN
    }
}

enum class DayCategory(
    val displayName: String,
    val emoji: String
) {
    FOOD_AND_DRINK("Food & Drink", "🍽️"),
    FUN_AND_QUIRKY("Fun & Quirky", "🎈"),
    NATURE_AND_ANIMALS("Nature & Animals", "🌿"),
    ARTS_AND_CULTURE("Arts & Culture", "🎨"),
    HEALTH_AND_WELLNESS("Health & Wellness", "💚"),
    COMMUNITY_AND_HERITAGE("Community & Heritage", "🤝"),
    FAITH_AND_TRADITION("Faith & Tradition", "🕯️"),
    CUSTOM("My Custom Days", "⭐");

    companion object {
        fun fromKey(key: String?): DayCategory =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: FUN_AND_QUIRKY
    }
}

/**
 * Represents a movable observance such as "1st Friday of June" (weekOfMonth = 1, FRIDAY)
 * or "Last Monday of May" (weekOfMonth = -1, MONDAY).
 */
data class FloatingDateRule(
    val weekOfMonth: Int,
    val dayOfWeek: DayOfWeek
) {
    fun describe(month: Int): String {
        val monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.getDefault())
        val dayName = dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
        val ordinal = when (weekOfMonth) {
            1 -> "1st"
            2 -> "2nd"
            3 -> "3rd"
            4 -> "4th"
            -1 -> "Last"
            else -> "${weekOfMonth}th"
        }
        return "$ordinal $dayName of $monthName"
    }
}

data class NationalDay(
    val id: String,
    val name: String,
    val month: Int,
    val dayOfMonth: Int?,
    val floatingRule: FloatingDateRule?,
    val specificDates: List<String> = emptyList(), // ISO yyyy-MM-dd for lunar/Easter movable observances
    val calendarNote: String = "",
    val observanceType: ObservanceType = ObservanceType.CULTURAL_AND_FUN,
    val category: DayCategory,
    val emoji: String,
    val description: String,
    val history: String = "",
    val foundedYear: String = "",
    val founderOrSponsor: String = "",
    val celebrationIdea: String,
    val celebrationIdeas: List<String> = emptyList(),
    val isCustom: Boolean = false
) {
    fun allCelebrationIdeas(): List<String> {
        val cleaned = celebrationIdeas.map { it.trim() }.filter { it.isNotEmpty() }
        return if (cleaned.isNotEmpty()) cleaned
        else listOfNotNull(celebrationIdea.trim().takeIf { it.isNotEmpty() })
    }

    fun dateRuleLabel(): String {
        if (calendarNote.isNotBlank()) return calendarNote
        val monthName = Month.of(month).getDisplayName(TextStyle.FULL, Locale.getDefault())
        return when {
            floatingRule != null -> floatingRule.describe(month)
            dayOfMonth != null -> "$monthName $dayOfMonth"
            else -> monthName
        }
    }
}

data class ResolvedNationalDay(
    val day: NationalDay,
    val date: LocalDate
)

data class ReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = 9,
    val minute: Int = 0
) {
    fun formattedTime(): String {
        val period = if (hour >= 12) "PM" else "AM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return "%d:%02d %s".format(Locale.getDefault(), displayHour, minute, period)
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: SYSTEM
    }
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val githubRepo: String = ""
)

data class NationalMonth(
    val id: String,
    val name: String,
    val month: Int,
    val observanceType: ObservanceType = ObservanceType.CULTURAL_AND_FUN,
    val category: DayCategory,
    val emoji: String,
    val description: String,
    val history: String = "",
    val foundedYear: String = "",
    val founderOrSponsor: String = "",
    val celebrationIdeas: List<String> = emptyList()
) {
    fun monthDisplayName(): String =
        Month.of(month).getDisplayName(TextStyle.FULL, Locale.getDefault())

    /**
     * Converts this monthly observance into a [NationalDay] representation so it can
     * reuse the rich detail sheet, bookmarking, and sharing seamlessly.
     */
    fun toDetailNationalDay(): NationalDay = NationalDay(
        id = id,
        name = name,
        month = month,
        dayOfMonth = 1,
        floatingRule = null,
        calendarNote = "Observed all month long throughout ${monthDisplayName()}",
        observanceType = observanceType,
        category = category,
        emoji = emoji,
        description = description,
        history = history,
        foundedYear = foundedYear,
        founderOrSponsor = founderOrSponsor,
        celebrationIdea = celebrationIdeas.firstOrNull().orEmpty(),
        celebrationIdeas = celebrationIdeas,
        isCustom = false
    )
}
