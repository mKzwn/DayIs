package com.nationaldaytracker.app.data

import android.content.Context
import com.nationaldaytracker.app.data.model.AppSettings
import com.nationaldaytracker.app.data.model.DayCategory
import com.nationaldaytracker.app.data.model.NationalDay
import com.nationaldaytracker.app.data.model.NationalMonth
import com.nationaldaytracker.app.data.model.ReminderSettings
import com.nationaldaytracker.app.data.model.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.util.UUID

class NationalDayRepository(
    private val context: Context,
    private val store: UserTrackingStore
) {
    private val builtInDays = MutableStateFlow<List<NationalDay>>(emptyList())
    private val builtInMonths = MutableStateFlow<List<NationalMonth>>(emptyList())
    private var loaded = false

    val allDaysFlow: Flow<List<NationalDay>> = combine(builtInDays, store.customDaysFlow) { builtIn, custom ->
        builtIn + custom
    }

    val allMonthsFlow: Flow<List<NationalMonth>> = builtInMonths.asStateFlow()

    val favoriteIdsFlow: Flow<Set<String>> = store.favoriteIdsFlow
    val customDaysFlow: Flow<List<NationalDay>> = store.customDaysFlow
    val reminderSettingsFlow: Flow<ReminderSettings> = store.reminderSettingsFlow
    val appSettingsFlow: Flow<AppSettings> = store.appSettingsFlow

    suspend fun ensureLoaded() {
        if (loaded && builtInDays.value.isNotEmpty()) return
        val (parsedDays, parsedMonths) = withContext(Dispatchers.IO) {
            loadBuiltInCatalogSync(context) to loadBuiltInMonthsSync(context)
        }
        builtInDays.value = parsedDays
        builtInMonths.value = parsedMonths
        loaded = true
    }

    fun loadBuiltInCatalogSync(ctx: Context = context): List<NationalDay> {
        return runCatching {
            ctx.assets.open("national_days.json").bufferedReader().use { reader ->
                NationalDayJsonParser.parseNationalDays(reader.readText(), markCustom = false)
            }
        }.getOrDefault(emptyList())
    }

    fun loadBuiltInMonthsSync(ctx: Context = context): List<NationalMonth> {
        return runCatching {
            ctx.assets.open("national_months.json").bufferedReader().use { reader ->
                NationalDayJsonParser.parseNationalMonths(reader.readText())
            }
        }.getOrDefault(emptyList())
    }

    suspend fun toggleFavorite(dayId: String) = store.toggleFavorite(dayId)

    suspend fun createCustomDay(
        name: String,
        month: Int,
        dayOfMonth: Int,
        category: DayCategory,
        emoji: String,
        description: String,
        celebrationIdea: String
    ) {
        val ideaText = celebrationIdea.trim().ifBlank { "Celebrate in your own favorite way!" }
        val custom = NationalDay(
            id = "custom_${UUID.randomUUID()}",
            name = name.trim(),
            month = month,
            dayOfMonth = dayOfMonth,
            floatingRule = null,
            category = category,
            emoji = emoji.ifBlank { "⭐" },
            description = description.trim().ifBlank { "A personal custom celebration added to your calendar." },
            celebrationIdea = ideaText,
            celebrationIdeas = listOf(ideaText),
            isCustom = true
        )
        store.addCustomDay(custom)
    }

    suspend fun deleteCustomDay(dayId: String) = store.deleteCustomDay(dayId)

    suspend fun updateReminderSettings(settings: ReminderSettings) = store.updateReminderSettings(settings)

    suspend fun updateThemeMode(mode: ThemeMode) = store.updateThemeMode(mode)

    suspend fun updateDynamicColor(enabled: Boolean) = store.updateDynamicColor(enabled)

    suspend fun updateGitHubRepo(repo: String) = store.updateGitHubRepo(repo)
}
