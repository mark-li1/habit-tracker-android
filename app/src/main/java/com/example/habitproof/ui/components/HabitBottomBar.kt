package com.example.habitproof.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.InsertChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.habitproof.ui.theme.PrimaryPink
import com.example.habitproof.ui.theme.TextGray

@Composable
fun HabitBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Home",
                tint = if (currentRoute == "home") PrimaryPink else TextGray,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onNavigate("home") }
            )

            // Stats
            Icon(
                imageVector = Icons.Default.InsertChart,
                contentDescription = "Stats",
                tint = if (currentRoute == "stats") PrimaryPink else TextGray,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onNavigate("stats") }
            )

            // Plus Button
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(PrimaryPink)
                    .clickable { onNavigate("add_habit") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Habit",
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Friends / Trophy
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = "Friends",
                tint = if (currentRoute == "friends") PrimaryPink else TextGray,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onNavigate("friends") }
            )

            // Settings
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = if (currentRoute == "settings") PrimaryPink else TextGray,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onNavigate("settings") }
            )
        }
    }
}
