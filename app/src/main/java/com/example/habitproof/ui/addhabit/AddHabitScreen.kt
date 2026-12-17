package com.example.habitproof.ui.addhabit

import android.app.TimePickerDialog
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitproof.ui.theme.PrimaryPink
import com.example.habitproof.ui.theme.TextGray
import com.example.habitproof.viewmodel.HabitViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun AddHabitScreen(
    viewModel: HabitViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var habitName by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🧘") }
    var selectedCategory by remember { mutableStateOf("Fitness") }
    var selectedSchedule by remember { mutableStateOf("Daily") }
    var reminderTime by remember { mutableStateOf("09:00 AM") }

    val repeatCustomDays = remember { mutableStateListOf<String>() }
    val reminderDays = remember { mutableStateListOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }

    val categoriesTop = listOf("Health", "Fitness", "Work")
    val categoriesBottom = listOf("Home", "Study", "Fun")
    val emojis = listOf("🧘", "💧", "🏃", "📚", "🌱", "🍎", "💤", "💻", "🎨", "🏋️")
    val schedules = listOf("Daily", "Weekly", "Custom days")
    val allDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    val textColor = MaterialTheme.colorScheme.onSurface
    val surfaceColor = MaterialTheme.colorScheme.surface

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textColor)
                }
                Text(
                    text = "New Habit",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }

        // Habit Name & Emoji Picker
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Habit Name", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(PrimaryPink.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = selectedEmoji, fontSize = 24.sp)
                    }
                    OutlinedTextField(
                        value = habitName,
                        onValueChange = { habitName = it },
                        placeholder = { Text("eg: Meditate, Read, Gym...", color = TextGray) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPink,
                            unfocusedBorderColor = PrimaryPink.copy(alpha = 0.3f),
                            focusedTextColor = textColor,
                            unfocusedTextColor = textColor
                        ),
                        singleLine = true
                    )
                }

                // Emoji picker row
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    emojis.take(8).forEach { emoji ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (selectedEmoji == emoji) PrimaryPink.copy(alpha = 0.2f) else Color.Transparent)
                                .clickable { selectedEmoji = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 18.sp)
                        }
                    }
                }
            }
        }

        // Repeat Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Repeat", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    schedules.forEach { sch ->
                        val isSelected = selectedSchedule == sch
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedSchedule = sch },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) PrimaryPink else surfaceColor
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sch,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else textColor
                                )
                            }
                        }
                    }
                }

                // Dropdown days list for "Custom days"
                if (selectedSchedule == "Custom days") {
                    Spacer(modifier = Modifier.height(6.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = surfaceColor),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "Select active days:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                allDays.forEach { day ->
                                    val isDaySelected = repeatCustomDays.contains(day)
                                    Card(
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isDaySelected) PrimaryPink else surfaceColor
                                        ),
                                        modifier = Modifier
                                            .size(width = 38.dp, height = 40.dp)
                                            .clickable {
                                                if (isDaySelected) {
                                                    repeatCustomDays.remove(day)
                                                } else {
                                                    repeatCustomDays.add(day)
                                                }
                                            }
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = day,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDaySelected) Color.White else textColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Reminder Days & Time Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Reminder Days", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)

                // Reminder Days
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    allDays.forEach { day ->
                        val isDaySelected = reminderDays.contains(day)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDaySelected) PrimaryPink else surfaceColor
                            ),
                            modifier = Modifier
                                .size(width = 40.dp, height = 44.dp)
                                .clickable {
                                    if (isDaySelected) {
                                        reminderDays.remove(day)
                                    } else {
                                        reminderDays.add(day)
                                    }
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = day,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDaySelected) Color.White else textColor
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "Reminder time", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)

                // "Choose time" button
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val calendar = Calendar.getInstance()
                            val hour = calendar.get(Calendar.HOUR_OF_DAY)
                            val minute = calendar.get(Calendar.MINUTE)
                            TimePickerDialog(
                                context,
                                { _, selectedHour, selectedMinute ->
                                    val amPm = if (selectedHour < 12) "AM" else "PM"
                                    val formattedHour = when {
                                        selectedHour == 0 -> 12
                                        selectedHour > 12 -> selectedHour - 12
                                        else -> selectedHour
                                    }
                                    val formattedMinute = String.format(Locale.ROOT, "%02d", selectedMinute)
                                    reminderTime = "$formattedHour:$formattedMinute $amPm"
                                },
                                hour,
                                minute,
                                false
                            ).show()
                        },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = surfaceColor),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(imageVector = Icons.Default.AccessTime, contentDescription = "Time", tint = PrimaryPink)
                            Text(text = "Choose time", color = textColor, fontWeight = FontWeight.Medium)
                        }
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = PrimaryPink.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = reminderTime,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = textColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Habit Category
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Habit Category", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textColor)
                
                // Top row (3 categories)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoriesTop.forEach { cat ->
                        CategoryCard(
                            category = cat,
                            isSelected = selectedCategory == cat,
                            textColor = textColor,
                            surfaceColor = surfaceColor,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedCategory = cat }
                        )
                    }
                }

                // Bottom row (3 categories: Home, Study, Fun)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoriesBottom.forEach { cat ->
                        CategoryCard(
                            category = cat,
                            isSelected = selectedCategory == cat,
                            textColor = textColor,
                            surfaceColor = surfaceColor,
                            modifier = Modifier.weight(1f),
                            onClick = { selectedCategory = cat }
                        )
                    }
                }
            }
        }

        // Create Habit Button
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    if (habitName.isNotBlank()) {
                        viewModel.addHabit(
                            name = habitName,
                            emoji = selectedEmoji,
                            category = selectedCategory,
                            schedule = if (selectedSchedule == "Custom days" && repeatCustomDays.isNotEmpty()) repeatCustomDays.joinToString(", ") else selectedSchedule,
                            reminderDays = reminderDays.toList(),
                            reminderTime = reminderTime
                        )
                        onBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink)
            ) {
                Text(
                    text = "Create Habit",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun CategoryCard(
    category: String,
    isSelected: Boolean,
    textColor: Color,
    surfaceColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) surfaceColor else surfaceColor.copy(alpha = 0.7f)
        ),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, PrimaryPink) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = when(category) {
                    "Health" -> "❤️"
                    "Fitness" -> "🏃"
                    "Work" -> "💼"
                    "Home" -> "🌱"
                    "Study" -> "📚"
                    else -> "🎉"
                },
                fontSize = 20.sp
            )
            Text(
                text = category,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) PrimaryPink else textColor
            )
        }
    }
}
