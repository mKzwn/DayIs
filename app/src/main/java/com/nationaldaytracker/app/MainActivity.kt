package com.nationaldaytracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nationaldaytracker.app.data.model.ThemeMode
import com.nationaldaytracker.app.ui.components.AddCustomDayDialog
import com.nationaldaytracker.app.ui.components.NationalDayDetailSheet
import com.nationaldaytracker.app.ui.screens.CalendarScreen
import com.nationaldaytracker.app.ui.screens.ExploreScreen
import com.nationaldaytracker.app.ui.screens.SettingsScreen
import com.nationaldaytracker.app.ui.screens.TodayScreen
import com.nationaldaytracker.app.ui.state.MainViewModel
import com.nationaldaytracker.app.ui.theme.NationalDayTrackerTheme

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("Today", Icons.Filled.Today, Icons.Outlined.Today),
    CALENDAR("Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    EXPLORE("Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (uiState.appSettings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(useDarkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    },
                    navigationBarStyle = if (useDarkTheme) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    }
                )
            }

            NationalDayTrackerTheme(
                darkTheme = useDarkTheme,
                dynamicColor = uiState.appSettings.dynamicColor
            ) {
                DayIsApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DayIsApp(
    viewModel: MainViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentTab == AppTab.TODAY || currentTab == AppTab.EXPLORE) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.setAddCustomDialogVisible(true) },
                    shape = MaterialTheme.shapes.large,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = "Custom Day",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LoadingIndicator()
            }
        } else {
            val screenModifier = Modifier.padding(innerPadding)
            Crossfade(
                targetState = currentTab,
                label = "tab_transition"
            ) { tab ->
                when (tab) {
                    AppTab.TODAY -> TodayScreen(
                        uiState = uiState,
                        onOpenDetail = viewModel::openDetail,
                        onOpenMonthDetail = { m -> viewModel.openMonthDetail(m, uiState.today.year) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        modifier = screenModifier
                    )

                    AppTab.CALENDAR -> CalendarScreen(
                        uiState = uiState,
                        onShiftMonth = viewModel::shiftMonth,
                        onJumpToToday = viewModel::jumpCalendarToToday,
                        onSelectDate = viewModel::selectCalendarDate,
                        onOpenDetail = viewModel::openDetail,
                        onOpenMonthDetail = { m -> viewModel.openMonthDetail(m, uiState.displayedMonth.year) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onAddCustomForSelectedDate = { viewModel.setAddCustomDialogVisible(true) },
                        modifier = screenModifier
                    )

                    AppTab.EXPLORE -> ExploreScreen(
                        uiState = uiState,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSelectExploreScope = viewModel::setExploreScope,
                        onSelectCategory = viewModel::selectCategory,
                        onSelectObservanceType = viewModel::selectObservanceType,
                        onSelectFilterMode = viewModel::setExploreFilterMode,
                        onClearFilters = viewModel::clearExploreFilters,
                        onOpenDetail = viewModel::openDetail,
                        onOpenMonthDetail = { m -> viewModel.openMonthDetail(m, uiState.today.year) },
                        onToggleFavorite = viewModel::toggleFavorite,
                        modifier = screenModifier
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        onUpdateThemeMode = viewModel::updateThemeMode,
                        onUpdateDynamicColor = viewModel::updateDynamicColor,
                        onUpdateReminder = viewModel::updateReminder,
                        onSendTestNotification = viewModel::sendPreviewNotificationNow,
                        onCheckForUpdates = { repo -> viewModel.checkForGitHubUpdates(repo) },
                        modifier = screenModifier
                    )
                }
            }
        }
    }

    // Detail ModalBottomSheet (supports both National Days and National Months)
    uiState.activeDetail?.let { selection ->
        NationalDayDetailSheet(
            day = selection.day,
            resolvedDate = selection.resolvedDate,
            isFavorite = uiState.favoriteIds.contains(selection.day.id),
            onDismiss = viewModel::dismissDetail,
            onToggleFavorite = { viewModel.toggleFavorite(selection.day.id) },
            onDeleteCustomDay = if (selection.day.isCustom) {
                { viewModel.deleteCustomDay(selection.day.id) }
            } else null
        )
    }

    // Add Custom Day Dialog
    if (uiState.showAddCustomDialog) {
        val initialDate = if (currentTab == AppTab.CALENDAR) uiState.selectedCalendarDate else uiState.today
        AddCustomDayDialog(
            initialDate = initialDate,
            onDismiss = { viewModel.setAddCustomDialogVisible(false) },
            onCreate = viewModel::addCustomDay
        )
    }
}
