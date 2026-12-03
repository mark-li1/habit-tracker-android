package com.example.habitproof.data

data class Habit(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val emoji: String,
    val category: String, // "Health", "Fitness", "Work"
    val schedule: String, // "Daily", "Weekly", etc.
    val reminderDays: List<String> = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"),
    val reminderTime: String, // "9:00 AM"
    val isCompleted: Boolean = false
)
