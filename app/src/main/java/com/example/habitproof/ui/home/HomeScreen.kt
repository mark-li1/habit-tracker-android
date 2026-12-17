package com.example.habitproof.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitproof.data.Habit
import com.example.habitproof.ui.theme.PrimaryPink
import com.example.habitproof.ui.theme.PrimaryPurple
import com.example.habitproof.ui.theme.TextGray
import com.example.habitproof.viewmodel.HabitViewModel
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HabitViewModel,
    onNavigateToAdd: () -> Unit
) {
    var showMoodDialog by remember { mutableStateOf(false) }
    var moodDialogDate by remember { mutableStateOf("") }
    var showCheckinEditDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    val textColor = MaterialTheme.colorScheme.onSurface
    val surfaceColor = MaterialTheme.colorScheme.surface

    // Current week days calculation
    val today = LocalDate.now()
    val todayDayName = today.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
    val startOfWeek = today.minusDays(((today.dayOfWeek.value - 1).toLong()))
    val weekDays = (0..6).map { startOfWeek.plusDays(it.toLong()) }

    // Filter habits due today based on repeat schedule or reminder days
    val dueHabits = viewModel.habits.filter { habit ->
        when {
            habit.schedule.equals("Daily", ignoreCase = true) -> true
            habit.schedule.contains(todayDayName, ignoreCase = true) -> true
            habit.reminderDays.contains(todayDayName) -> true
            else -> true // Fallback to include if general
        }
    }

    // Habit completion stats for daily goal banner (based on due habits today)
    val totalHabits = dueHabits.size
    val completedHabits = dueHabits.count { it.isCompleted }
    val percentage = if (totalHabits > 0) (completedHabits * 100) / totalHabits else 0

    val goalMessage = when {
        percentage == 0 -> "Let's start!!"
        percentage in 1..25 -> "Good start"
        percentage in 26..75 -> "GO GO GO"
        percentage in 76..99 -> "Almost there!!!"
        else -> "All done! Great job!!"
    }

    // Group habits by category
    val groupedHabits = viewModel.habits.groupBy { it.category }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            // Top greeting header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hello, Sofiya! 👋",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(PrimaryPink.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "👩‍🦰", fontSize = 22.sp)
                }
            }
        }

        // Calendar Week Row
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    weekDays.forEach { date ->
                        val dateStr = date.toString()
                        val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                        val dayNum = date.dayOfMonth.toString()
                        val isToday = date == today
                        val mood = viewModel.dateMoods[dateStr]

                        DayItem(
                            dayName = dayName,
                            dayNumber = dayNum,
                            mood = mood,
                            isSelected = isToday,
                            textColor = textColor,
                            onClick = {
                                moodDialogDate = dateStr
                                showMoodDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Daily Objective Progress Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryPurple.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "$percentage%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = goalMessage,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "$completedHabits of $totalHabits completed",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Daily Check-in header with Edit button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daily Check-in",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showCheckinEditDialog = true }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Check-in", tint = PrimaryPink, modifier = Modifier.size(16.dp))
                    Text(text = "Edit", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryPink)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Water Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "💧 Water", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${viewModel.waterGlasses}/${viewModel.maxWaterGlasses}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Text(text = "glasses", fontSize = 12.sp, color = TextGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { viewModel.decrementWater() },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPink.copy(alpha = 0.15f))
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Minus", tint = textColor, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { viewModel.incrementWater() },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPink.copy(alpha = 0.15f))
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Plus", tint = textColor, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Sleep Card
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "😴 Sleep", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = textColor)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${viewModel.sleepHours}/${viewModel.maxSleepHours}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textColor
                        )
                        Text(text = "hours", fontSize = 12.sp, color = TextGray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { viewModel.decrementSleep() },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPink.copy(alpha = 0.15f))
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Minus", tint = textColor, modifier = Modifier.size(16.dp))
                            }
                            IconButton(
                                onClick = { viewModel.incrementSleep() },
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPink.copy(alpha = 0.15f))
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Plus", tint = textColor, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Habits section header
        item {
            Text(
                text = "Habits by Category",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }

        // Display Habits Grouped by Category
        groupedHabits.forEach { (category, categoryHabits) ->
            item {
                val iconEmoji = when (category) {
                    "Health" -> "❤️"
                    "Fitness" -> "🏃"
                    "Work" -> "💼"
                    "Home" -> "🌱"
                    "Study" -> "📚"
                    else -> "🎉"
                }
                Text(
                    text = "$iconEmoji $category",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryPink,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            items(categoryHabits) { habit ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { editingHabit = habit },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPink.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = habit.emoji, fontSize = 20.sp)
                            }
                            Column {
                                Text(
                                    text = habit.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                Text(
                                    text = "${habit.schedule} • ${habit.reminderTime}",
                                    fontSize = 12.sp,
                                    color = TextGray
                                )
                            }
                        }

                        // Checkbox / Action button
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (habit.isCompleted) PrimaryPink else PrimaryPink.copy(alpha = 0.15f))
                                .clickable { viewModel.toggleHabitCompletion(habit.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (habit.isCompleted) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Completed",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Mood Picker Dialog
    if (showMoodDialog) {
        AlertDialog(
            onDismissRequest = { showMoodDialog = false },
            title = { Text(text = "How is your mood today?", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textColor) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val emojis = listOf("😄", "😊", "😐", "😕", "😢")
                    emojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 32.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    viewModel.setMoodForDate(moodDialogDate, emoji)
                                    showMoodDialog = false
                                }
                                .padding(8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMoodDialog = false }) {
                    Text("Cancel", color = PrimaryPink)
                }
            },
            containerColor = surfaceColor,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Daily Check-in Edit Dialog
    if (showCheckinEditDialog) {
        var waterTargetInput by remember { mutableStateOf(viewModel.maxWaterGlasses.toString()) }
        var sleepTargetInput by remember { mutableStateOf(viewModel.maxSleepHours.toString()) }

        AlertDialog(
            onDismissRequest = { showCheckinEditDialog = false },
            title = { Text(text = "Edit Daily Targets", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Target Water Glasses", fontSize = 14.sp, color = TextGray)
                    OutlinedTextField(
                        value = waterTargetInput,
                        onValueChange = { waterTargetInput = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                    Text(text = "Target Sleep Hours", fontSize = 14.sp, color = TextGray)
                    OutlinedTextField(
                        value = sleepTargetInput,
                        onValueChange = { sleepTargetInput = it },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        waterTargetInput.toIntOrNull()?.let { viewModel.updateWaterTarget(it) }
                        sleepTargetInput.toIntOrNull()?.let { viewModel.updateSleepTarget(it) }
                        showCheckinEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckinEditDialog = false }) {
                    Text("Cancel", color = TextGray)
                }
            },
            containerColor = surfaceColor,
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Full Edit Habit Dialog
    editingHabit?.let { habit ->
        EditHabitDialog(
            habit = habit,
            viewModel = viewModel,
            onDismiss = { editingHabit = null }
        )
    }
}

@Composable
fun DayItem(
    dayName: String,
    dayNumber: String,
    mood: String?,
    isSelected: Boolean,
    textColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) PrimaryPink.copy(alpha = 0.2f) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 8.dp)
    ) {
        Text(text = dayName, fontSize = 12.sp, color = TextGray)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = dayNumber,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) PrimaryPink else textColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = mood ?: "➕",
            fontSize = 14.sp
        )
    }
}
