package com.nationaldaytracker.app.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nationaldaytracker.app.BuildConfig
import com.nationaldaytracker.app.NationalDayApplication
import com.nationaldaytracker.app.data.GitHubUpdateChecker
import com.nationaldaytracker.app.data.NationalDayRepository
import com.nationaldaytracker.app.data.UpdateCheckResult
import com.nationaldaytracker.app.data.model.AppSettings
import com.nationaldaytracker.app.data.model.DayCategory
import com.nationaldaytracker.app.data.model.NationalDay
import com.nationaldaytracker.app.data.model.NationalMonth
import com.nationaldaytracker.app.data.model.ObservanceType
import com.nationaldaytracker.app.data.model.ReminderSettings
import com.nationaldaytracker.app.data.model.ResolvedNationalDay
import com.nationaldaytracker.app.data.model.ThemeMode
import com.nationaldaytracker.app.domain.DateResolver
import com.nationaldaytracker.app.notifications.NotificationHelper
import com.nationaldaytracker.app.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class ExploreFilterMode(val label: String) {
    ALL("All"),
    UPCOMING("Next 30 Days"),
    FAVORITES("Saved")
}

enum class ExploreScope(val label: String) {
    DAYS("National Days"),
    MONTHS("National Months")
}

data class DetailSelection(
    val day: NationalDay,
    val resolvedDate: LocalDate
)

data class MainUiState(
    val isLoading: Boolean = true,
    val today: LocalDate = LocalDate.now(),
    val totalDaysCount: Int = 0,
    val totalMonthsCount: Int = 0,
    val todayDays: List<NationalDay> = emptyList(),
    val currentMonthObservances: List<NationalMonth> = emptyList(),
    val upcomingDays: List<ResolvedNationalDay> = emptyList(),
    val displayedMonth: YearMonth = YearMonth.now(),
    val displayedMonthObservances: List<NationalMonth> = emptyList(),
    val selectedCalendarDate: LocalDate = LocalDate.now(),
    val monthDayMap: Map<LocalDate, List<NationalDay>> = emptyMap(),
    val selectedDateDays: List<NationalDay> = emptyList(),
    val searchQuery: String = "",
    val exploreScope: ExploreScope = ExploreScope.DAYS,
    val selectedCategory: DayCategory? = null,
    val selectedObservanceType: ObservanceType? = null,
    val exploreFilterMode: ExploreFilterMode = ExploreFilterMode.ALL,
    val exploreResults: List<ResolvedNationalDay> = emptyList(),
    val exploreMonthResults: List<NationalMonth> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val favoriteDays: List<ResolvedNationalDay> = emptyList(),
    val reminderSettings: ReminderSettings = ReminderSettings(),
    val appSettings: AppSettings = AppSettings(),
    val updateCheckResult: UpdateCheckResult = UpdateCheckResult.Idle,
    val activeDetail: DetailSelection? = null,
    val showAddCustomDialog: Boolean = false
) {
    val activeExploreFilterCount: Int
        get() {
            var count = 0
            if (exploreScope != ExploreScope.DAYS) count++
            if (selectedObservanceType != null) count++
            if (exploreFilterMode != ExploreFilterMode.ALL) count++
            if (selectedCategory != null) count++
            return count
        }
}

private data class LocalUiControls(
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val searchQuery: String = "",
    val exploreScope: ExploreScope = ExploreScope.DAYS,
    val selectedCategory: DayCategory? = null,
    val selectedObservanceType: ObservanceType? = null,
    val exploreFilterMode: ExploreFilterMode = ExploreFilterMode.ALL,
    val activeDetail: DetailSelection? = null,
    val showAddCustomDialog: Boolean = false
)

private data class CatalogBundle(
    val allDays: List<NationalDay>,
    val allMonths: List<NationalMonth>,
    val favorites: Set<String>
)

private data class SettingsBundle(
    val reminders: ReminderSettings,
    val appSettings: AppSettings,
    val updateCheckResult: UpdateCheckResult
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: NationalDayRepository =
        (application as NationalDayApplication).repository

    private val controls = MutableStateFlow(LocalUiControls())
    private val updateStatus = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)

    init {
        viewModelScope.launch {
            repository.ensureLoaded()
        }
    }

    private val catalogFlow = combine(
        repository.allDaysFlow,
        repository.allMonthsFlow,
        repository.favoriteIdsFlow
    ) { allDays, allMonths, favorites ->
        CatalogBundle(allDays, allMonths, favorites)
    }

    private val settingsFlow = combine(
        repository.reminderSettingsFlow,
        repository.appSettingsFlow,
        updateStatus
    ) { reminders, appSettings, updateCheckResult ->
        SettingsBundle(reminders, appSettings, updateCheckResult)
    }

    val uiState: StateFlow<MainUiState> = combine(
        catalogFlow,
        settingsFlow,
        controls
    ) { catalog, settings, ctrl ->
        val allDays = catalog.allDays
        val allMonths = catalog.allMonths
        val favorites = catalog.favorites

        val today = LocalDate.now()
        val todayDays = DateResolver.daysForDate(allDays, today)
        val currentMonthObservances = allMonths.filter { it.month == today.monthValue }
        val displayedMonthObservances = allMonths.filter { it.month == ctrl.displayedMonth.monthValue }
        val upcomingDays = DateResolver.upcomingDays(allDays, today, daysAhead = 7)
        val monthMap = DateResolver.daysForMonth(allDays, ctrl.displayedMonth)
        val selectedDateDays = DateResolver.daysForDate(allDays, ctrl.selectedDate)

        val allResolvedUpcoming = allDays.mapNotNull { day ->
            val next = DateResolver.nextOccurrence(day, today) ?: return@mapNotNull null
            ResolvedNationalDay(day, next)
        }.sortedWith(compareBy<ResolvedNationalDay> { it.date }.thenBy { it.day.name })

        val q = ctrl.searchQuery.trim().lowercase()
        val filteredExplore = allResolvedUpcoming.filter { item ->
            val matchesCategory = ctrl.selectedCategory == null || item.day.category == ctrl.selectedCategory
            val matchesType = ctrl.selectedObservanceType == null || item.day.observanceType == ctrl.selectedObservanceType
            val matchesMode = when (ctrl.exploreFilterMode) {
                ExploreFilterMode.ALL -> true
                ExploreFilterMode.UPCOMING -> !item.date.isAfter(today.plusDays(30))
                ExploreFilterMode.FAVORITES -> favorites.contains(item.day.id)
            }
            val matchesQuery = q.isEmpty() ||
                item.day.name.lowercase().contains(q) ||
                item.day.description.lowercase().contains(q) ||
                item.day.history.lowercase().contains(q) ||
                item.day.founderOrSponsor.lowercase().contains(q) ||
                item.day.observanceType.displayName.lowercase().contains(q) ||
                item.day.celebrationIdea.lowercase().contains(q) ||
                item.day.dateRuleLabel().lowercase().contains(q) ||
                item.day.category.displayName.lowercase().contains(q)
            matchesCategory && matchesType && matchesMode && matchesQuery
        }

        val filteredMonths = allMonths.filter { m ->
            val matchesCategory = ctrl.selectedCategory == null || m.category == ctrl.selectedCategory
            val matchesType = ctrl.selectedObservanceType == null || m.observanceType == ctrl.selectedObservanceType
            val matchesMode = when (ctrl.exploreFilterMode) {
                ExploreFilterMode.ALL -> true
                ExploreFilterMode.UPCOMING -> m.month == today.monthValue || m.month == today.plusMonths(1).monthValue
                ExploreFilterMode.FAVORITES -> favorites.contains(m.id)
            }
            val matchesQuery = q.isEmpty() ||
                m.name.lowercase().contains(q) ||
                m.description.lowercase().contains(q) ||
                m.history.lowercase().contains(q) ||
                m.founderOrSponsor.lowercase().contains(q) ||
                m.monthDisplayName().lowercase().contains(q) ||
                m.observanceType.displayName.lowercase().contains(q) ||
                m.category.displayName.lowercase().contains(q)
            matchesCategory && matchesType && matchesMode && matchesQuery
        }.sortedWith(
            compareBy<NationalMonth> { (it.month - today.monthValue + 12) % 12 }
                .thenBy { it.name }
        )

        val favoriteDays = allResolvedUpcoming.filter { favorites.contains(it.day.id) }

        MainUiState(
            isLoading = allDays.isEmpty(),
            today = today,
            totalDaysCount = allDays.size,
            totalMonthsCount = allMonths.size,
            todayDays = todayDays,
            currentMonthObservances = currentMonthObservances,
            upcomingDays = upcomingDays,
            displayedMonth = ctrl.displayedMonth,
            displayedMonthObservances = displayedMonthObservances,
            selectedCalendarDate = ctrl.selectedDate,
            monthDayMap = monthMap,
            selectedDateDays = selectedDateDays,
            searchQuery = ctrl.searchQuery,
            exploreScope = ctrl.exploreScope,
            selectedCategory = ctrl.selectedCategory,
            selectedObservanceType = ctrl.selectedObservanceType,
            exploreFilterMode = ctrl.exploreFilterMode,
            exploreResults = filteredExplore,
            exploreMonthResults = filteredMonths,
            favoriteIds = favorites,
            favoriteDays = favoriteDays,
            reminderSettings = settings.reminders,
            appSettings = settings.appSettings,
            updateCheckResult = settings.updateCheckResult,
            activeDetail = ctrl.activeDetail,
            showAddCustomDialog = ctrl.showAddCustomDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun selectCalendarDate(date: LocalDate) {
        controls.value = controls.value.copy(
            selectedDate = date,
            displayedMonth = YearMonth.from(date)
        )
    }

    fun shiftMonth(deltaMonths: Long) {
        val nextMonth = controls.value.displayedMonth.plusMonths(deltaMonths)
        val clampedDay = controls.value.selectedDate.dayOfMonth.coerceAtMost(nextMonth.lengthOfMonth())
        controls.value = controls.value.copy(
            displayedMonth = nextMonth,
            selectedDate = nextMonth.atDay(clampedDay)
        )
    }

    fun jumpCalendarToToday() {
        val today = LocalDate.now()
        controls.value = controls.value.copy(
            displayedMonth = YearMonth.from(today),
            selectedDate = today
        )
    }

    fun updateSearchQuery(query: String) {
        controls.value = controls.value.copy(searchQuery = query)
    }

    fun setExploreScope(scope: ExploreScope) {
        controls.value = controls.value.copy(exploreScope = scope)
    }

    fun selectCategory(category: DayCategory?) {
        controls.value = controls.value.copy(
            selectedCategory = if (controls.value.selectedCategory == category) null else category
        )
    }

    fun selectObservanceType(type: ObservanceType?) {
        controls.value = controls.value.copy(
            selectedObservanceType = if (controls.value.selectedObservanceType == type) null else type
        )
    }

    fun setExploreFilterMode(mode: ExploreFilterMode) {
        controls.value = controls.value.copy(exploreFilterMode = mode)
    }

    fun clearExploreFilters() {
        controls.value = controls.value.copy(
            exploreScope = ExploreScope.DAYS,
            selectedCategory = null,
            selectedObservanceType = null,
            exploreFilterMode = ExploreFilterMode.ALL
        )
    }

    fun openDetail(day: NationalDay, resolvedDate: LocalDate) {
        controls.value = controls.value.copy(activeDetail = DetailSelection(day, resolvedDate))
    }

    fun openMonthDetail(monthObservance: NationalMonth, year: Int = LocalDate.now().year) {
        val date = LocalDate.of(year, monthObservance.month, 1)
        controls.value = controls.value.copy(
            activeDetail = DetailSelection(monthObservance.toDetailNationalDay(), date)
        )
    }

    fun dismissDetail() {
        controls.value = controls.value.copy(activeDetail = null)
    }

    fun setAddCustomDialogVisible(visible: Boolean) {
        controls.value = controls.value.copy(showAddCustomDialog = visible)
    }

    fun toggleFavorite(dayId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(dayId)
        }
    }

    fun addCustomDay(
        name: String,
        month: Int,
        dayOfMonth: Int,
        category: DayCategory,
        emoji: String,
        description: String,
        celebrationIdea: String
    ) {
        viewModelScope.launch {
            repository.createCustomDay(
                name = name,
                month = month,
                dayOfMonth = dayOfMonth,
                category = category,
                emoji = emoji,
                description = description,
                celebrationIdea = celebrationIdea
            )
            controls.value = controls.value.copy(showAddCustomDialog = false)
        }
    }

    fun deleteCustomDay(dayId: String) {
        viewModelScope.launch {
            repository.deleteCustomDay(dayId)
            if (controls.value.activeDetail?.day?.id == dayId) {
                controls.value = controls.value.copy(activeDetail = null)
            }
        }
    }

    fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
        val newSettings = ReminderSettings(enabled = enabled, hour = hour, minute = minute)
        viewModelScope.launch {
            repository.updateReminderSettings(newSettings)
            ReminderScheduler.syncSchedule(getApplication(), newSettings)
        }
    }

    fun sendPreviewNotificationNow() {
        val todayDays = uiState.value.todayDays
        if (todayDays.isNotEmpty()) {
            NotificationHelper.showTodayNotification(getApplication(), todayDays)
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.updateThemeMode(mode)
        }
    }

    fun updateDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateDynamicColor(enabled)
        }
    }

    fun updateGitHubRepo(repo: String) {
        viewModelScope.launch {
            repository.updateGitHubRepo(repo)
        }
    }

    fun checkForGitHubUpdates(repoOverride: String? = null) {
        val targetRepo = (repoOverride ?: uiState.value.appSettings.githubRepo).trim()
        viewModelScope.launch {
            if (repoOverride != null) {
                repository.updateGitHubRepo(targetRepo)
            }
            updateStatus.value = UpdateCheckResult.Checking
            updateStatus.value = GitHubUpdateChecker.checkLatestRelease(
                repoInput = targetRepo,
                currentVersion = BuildConfig.VERSION_NAME
            )
        }
    }
}
