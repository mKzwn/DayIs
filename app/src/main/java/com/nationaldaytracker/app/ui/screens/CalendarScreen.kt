package com.nationaldaytracker.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nationaldaytracker.app.data.model.NationalDay
import com.nationaldaytracker.app.data.model.NationalMonth
import com.nationaldaytracker.app.ui.components.MonthCalendarGrid
import com.nationaldaytracker.app.ui.components.NationalDayCard
import com.nationaldaytracker.app.ui.components.NationalMonthListCard
import com.nationaldaytracker.app.ui.state.MainUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CalendarScreen(
    uiState: MainUiState,
    onShiftMonth: (Long) -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onOpenDetail: (NationalDay, LocalDate) -> Unit,
    onOpenMonthDetail: (NationalMonth) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddCustomForSelectedDate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monthFormatter = remember { DateTimeFormatter.ofPattern("MMMM yyyy") }
    val selectedDateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy") }
    val isCurrentMonth = uiState.displayedMonth == YearMonth.from(uiState.today)
    val monthLabel = uiState.displayedMonth.month.getDisplayName(TextStyle.FULL, Locale.getDefault())

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "calendar_card") {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FilledTonalIconButton(onClick = { onShiftMonth(-1) }) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = "Previous month")
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = uiState.displayedMonth.format(monthFormatter),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (!isCurrentMonth || uiState.selectedCalendarDate != uiState.today) {
                                TextButton(
                                    onClick = onJumpToToday,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                ) {
                                    Text("Jump to Today", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }

                        FilledTonalIconButton(onClick = { onShiftMonth(1) }) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Next month")
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    MonthCalendarGrid(
                        yearMonth = uiState.displayedMonth,
                        selectedDate = uiState.selectedCalendarDate,
                        today = uiState.today,
                        monthDayMap = uiState.monthDayMap,
                        favoriteIds = uiState.favoriteIds,
                        onSelectDate = onSelectDate
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendDot(color = MaterialTheme.colorScheme.tertiary, label = "Saved")
                        LegendDot(color = MaterialTheme.colorScheme.secondary, label = "Public / Religious")
                        LegendDot(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                            label = "Multiple Days"
                        )
                    }
                }
            }
        }

        item(key = "selected_day_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.selectedCalendarDate.format(selectedDateFormatter),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${uiState.selectedDateDays.size} observance${if (uiState.selectedDateDays.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = onAddCustomForSelectedDate,
                    shapes = ButtonDefaults.shapes(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        items(
            uiState.selectedDateDays,
            key = { "cal_${uiState.selectedCalendarDate}_${it.id}" }
        ) { day ->
            NationalDayCard(
                day = day,
                isFavorite = uiState.favoriteIds.contains(day.id),
                onCardClick = { onOpenDetail(day, uiState.selectedCalendarDate) },
                onToggleFavorite = { onToggleFavorite(day.id) }
            )
        }

        // Displayed Month's National Months listed cleanly at the bottom of Calendar
        if (uiState.displayedMonthObservances.isNotEmpty()) {
            item(key = "calendar_national_months_header") {
                Spacer(modifier = Modifier.height(6.dp))
                Column {
                    Text(
                        text = "$monthLabel National Months",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Month-long observances throughout $monthLabel",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(
                uiState.displayedMonthObservances,
                key = { "cal_month_${it.id}" }
            ) { monthItem ->
                NationalMonthListCard(
                    item = monthItem,
                    onClick = { onOpenMonthDetail(monthItem) }
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
