package com.example.habitproof.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.habitproof.data.Habit
import java.time.LocalDate

class HabitViewModel : ViewModel() {
    private val _habits = mutableStateListOf(
        Habit(name = "Walking", emoji = "🚶", category = "Fitness", schedule = "Daily", reminderDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), reminderTime = "08:00 AM", isCompleted = false),
        Habit(name = "Meditate", emoji = "🧘", category = "Health", schedule = "Daily", reminderDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"), reminderTime = "09:00 AM", isCompleted = false),
        Habit(name = "Water plants", emoji = "🌱", category = "Home", schedule = "Weekly", reminderDays = listOf("Mon", "Thu"), reminderTime = "10:00 AM", isCompleted = false)
    )
    val habits: List<Habit> get() = _habits

    // Dark Theme State
    var darkThemeEnabled by mutableStateOf(false)
        private set

    fun setDarkTheme(enabled: Boolean) {
        darkThemeEnabled = enabled
    }

    // Daily check-in
    var waterGlasses by mutableIntStateOf(0)
        private set
    var maxWaterGlasses by mutableIntStateOf(8)
        private set

    var sleepHours by mutableIntStateOf(0)
        private set
    var maxSleepHours by mutableIntStateOf(8)
        private set

    // Moods per date
    private val _dateMoods = mutableStateMapOf<String, String>()
    val dateMoods: Map<String, String> get() = _dateMoods

    var selectedDateStr by mutableStateOf(LocalDate.now().toString())
        private set

    fun selectDate(dateStr: String) {
        selectedDateStr = dateStr
    }

    fun setMoodForDate(dateStr: String, moodEmoji: String) {
        _dateMoods[dateStr] = moodEmoji
    }

    fun updateWaterTarget(target: Int) {
        if (target > 0) maxWaterGlasses = target
    }

    fun updateSleepTarget(target: Int) {
        if (target > 0) maxSleepHours = target
    }

    fun addHabit(
        name: String,
        emoji: String,
        category: String,
        schedule: String,
        reminderDays: List<String>,
        reminderTime: String
    ) {
        if (name.isNotBlank()) {
            _habits.add(
                Habit(
                    name = name,
                    emoji = emoji.ifBlank { "✨" },
                    category = category,
                    schedule = schedule,
                    reminderDays = reminderDays,
                    reminderTime = reminderTime
                )
            )
        }
    }

    fun updateHabit(updatedHabit: Habit) {
        val index = _habits.indexOfFirst { it.id == updatedHabit.id }
        if (index != -1) {
            _habits[index] = updatedHabit
        }
    }

    fun deleteHabit(habitId: String) {
        _habits.removeAll { it.id == habitId }
    }

    fun toggleHabitCompletion(id: String) {
        val index = _habits.indexOfFirst { it.id == id }
        if (index != -1) {
            val habit = _habits[index]
            _habits[index] = habit.copy(isCompleted = !habit.isCompleted)
        }
    }

    fun incrementWater() {
        if (waterGlasses < maxWaterGlasses) waterGlasses++
    }

    fun decrementWater() {
        if (waterGlasses > 0) waterGlasses--
    }

    fun incrementSleep() {
        if (sleepHours < maxSleepHours + 8) sleepHours++
    }

    fun decrementSleep() {
        if (sleepHours > 0) sleepHours--
    }
}
