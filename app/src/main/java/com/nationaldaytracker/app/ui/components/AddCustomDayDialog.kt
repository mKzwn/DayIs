package com.nationaldaytracker.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nationaldaytracker.app.data.model.DayCategory
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private val EMOJI_CHOICES = listOf("⭐", "🎉", "🎂", "🍕", "☕", "🐾", "🎨", "🌿", "🏆", "❤️", "🎮", "📚")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomDayDialog(
    initialDate: LocalDate = LocalDate.now(),
    onDismiss: () -> Unit,
    onCreate: (
        name: String,
        month: Int,
        dayOfMonth: Int,
        category: DayCategory,
        emoji: String,
        description: String,
        celebrationIdea: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var month by remember { mutableIntStateOf(initialDate.monthValue) }
    var dayOfMonth by remember { mutableIntStateOf(initialDate.dayOfMonth) }
    var selectedCategory by remember { mutableStateOf(DayCategory.CUSTOM) }
    var selectedEmoji by remember { mutableStateOf("⭐") }
    var description by remember { mutableStateOf("") }
    var celebrationIdea by remember { mutableStateOf("") }

    var monthMenuOpen by remember { mutableStateOf(false) }
    var dayMenuOpen by remember { mutableStateOf(false) }

    val maxDaysInMonth = YearMonth.of(2024, month).lengthOfMonth() // leap-year safe max (29 for Feb)
    if (dayOfMonth > maxDaysInMonth) {
        dayOfMonth = maxDaysInMonth
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add Custom National Day",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Day Name *") },
                    placeholder = { Text("e.g. Family Board Game Day") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Month & Day dropdown pickers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1.3f)) {
                        OutlinedButton(
                            onClick = { monthMenuOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(Month.of(month).getDisplayName(TextStyle.FULL, Locale.getDefault()))
                        }
                        DropdownMenu(
                            expanded = monthMenuOpen,
                            onDismissRequest = { monthMenuOpen = false }
                        ) {
                            (1..12).forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(Month.of(m).getDisplayName(TextStyle.FULL, Locale.getDefault())) },
                                    onClick = {
                                        month = m
                                        monthMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(0.9f)) {
                        OutlinedButton(
                            onClick = { dayMenuOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Day $dayOfMonth")
                        }
                        DropdownMenu(
                            expanded = dayMenuOpen,
                            onDismissRequest = { dayMenuOpen = false }
                        ) {
                            (1..maxDaysInMonth).forEach { d ->
                                DropdownMenuItem(
                                    text = { Text("$d") },
                                    onClick = {
                                        dayOfMonth = d
                                        dayMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Pick an Emoji",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EMOJI_CHOICES.forEach { emoji ->
                        val isSelected = selectedEmoji == emoji
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                                .clickable { selectedEmoji = emoji }
                        ) {
                            Text(text = emoji, fontSize = 19.sp)
                        }
                    }
                }

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DayCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat.displayName, fontSize = 12.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = celebrationIdea,
                    onValueChange = { celebrationIdea = it },
                    label = { Text("How to celebrate (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(
                            name,
                            month,
                            dayOfMonth,
                            selectedCategory,
                            selectedEmoji,
                            description,
                            celebrationIdea
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text("Add Day")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
