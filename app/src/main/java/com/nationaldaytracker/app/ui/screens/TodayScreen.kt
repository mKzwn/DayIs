package com.nationaldaytracker.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nationaldaytracker.app.data.model.NationalDay
import com.nationaldaytracker.app.data.model.NationalMonth
import com.nationaldaytracker.app.data.model.ResolvedNationalDay
import com.nationaldaytracker.app.ui.components.NationalMonthsCarousel
import com.nationaldaytracker.app.ui.components.TodayDayListItem
import com.nationaldaytracker.app.ui.state.MainUiState
import com.nationaldaytracker.app.ui.theme.accentColor
import com.nationaldaytracker.app.ui.theme.expressiveBadgeShape
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TodayScreen(
    uiState: MainUiState,
    onOpenDetail: (NationalDay, LocalDate) -> Unit,
    onOpenMonthDetail: (NationalMonth) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val headerFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d") }
    val shortDateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d") }
    val currentMonthName = uiState.today.month.getDisplayName(TextStyle.FULL, Locale.getDefault())

    val totalToday = uiState.todayDays.size
    val totalMonths = uiState.currentMonthObservances.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Material 3 Expressive Editorial Hero Banner for DayIs
        item(key = "hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
                    .padding(22.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "DAYIS • TODAY",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        FilledTonalIconButton(
                            onClick = {
                                val text = buildString {
                                    append("🎉 DayIs — ${uiState.today.format(headerFormatter)}:\n\n")
                                    uiState.todayDays.forEach { d ->
                                        append("${d.emoji} ${d.name}\n— ${d.allCelebrationIdeas().firstOrNull().orEmpty()}\n\n")
                                    }
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text.trim())
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Today's Days"))
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "Share today's National Days"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = uiState.today.format(headerFormatter),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val subtitle = when (totalToday) {
                        0 -> "No observances listed — add a custom one!"
                        1 -> "1 National Day today"
                        else -> "$totalToday National Days today"
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.92f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "🗓️ $totalMonths $currentMonthName Months",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        if (uiState.favoriteIds.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "🔖 ${uiState.favoriteIds.size} Saved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Header for Today's List
        item(key = "today_list_header") {
            Column {
                Text(
                    text = "Today's Observances",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Press any day for history, origin & ways to celebrate",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Material 3 Expressive Segmented List of Today's National Days
        item(key = "today_segmented_list") {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                uiState.todayDays.forEachIndexed { index, day ->
                    TodayDayListItem(
                        day = day,
                        index = index,
                        totalCount = uiState.todayDays.size,
                        isFavorite = uiState.favoriteIds.contains(day.id),
                        onClick = { onOpenDetail(day, uiState.today) },
                        onToggleFavorite = { onToggleFavorite(day.id) }
                    )
                }
            }
        }

        // Ongoing National Months for the Current Month
        if (uiState.currentMonthObservances.isNotEmpty()) {
            item(key = "current_national_months") {
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text(
                            text = "$currentMonthName's National Months",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Month-long observances happening all through $currentMonthName",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    NationalMonthsCarousel(
                        months = uiState.currentMonthObservances,
                        onMonthClick = onOpenMonthDetail
                    )
                }
            }
        }

        // Upcoming 7 Days preview section
        if (uiState.upcomingDays.isNotEmpty()) {
            item(key = "upcoming_header") {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Coming Up Next",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Press any upcoming day to preview history & ideas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(uiState.upcomingDays, key = { "up_${it.day.id}_${it.date}" }) { resolved ->
                UpcomingPreviewRow(
                    item = resolved,
                    today = uiState.today,
                    dateFormatter = shortDateFormatter,
                    isFavorite = uiState.favoriteIds.contains(resolved.day.id),
                    onClick = { onOpenDetail(resolved.day, resolved.date) }
                )
            }
        }
    }
}

@Composable
private fun UpcomingPreviewRow(
    item: ResolvedNationalDay,
    today: LocalDate,
    dateFormatter: DateTimeFormatter,
    isFavorite: Boolean,
    onClick: () -> Unit
) {
    val daysAway = ChronoUnit.DAYS.between(today, item.date).toInt()
    val relativeLabel = when (daysAway) {
        1 -> "Tomorrow"
        else -> "In $daysAway days"
    }
    val accent = item.day.category.accentColor()
    val badgeShape = item.day.category.expressiveBadgeShape()

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(badgeShape)
                    .background(accent.copy(alpha = 0.16f))
            ) {
                Text(text = item.day.emoji, fontSize = 21.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.day.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${item.date.format(dateFormatter)} • ${item.day.category.displayName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = relativeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (isFavorite) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Saved",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "View details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
