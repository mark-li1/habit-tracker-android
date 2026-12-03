package com.example.habitproof.ui.friends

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
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.habitproof.ui.theme.PrimaryPink
import com.example.habitproof.ui.theme.TextGray
import kotlin.random.Random

data class Friend(
    val name: String,
    val completionPercentage: Int,
    var sentCheer: String? = null
)

@Composable
fun FriendsScreen() {
    val friendsList = remember {
        mutableStateListOf(
            Friend("Olena", 90),
            Friend("Mikita", 76),
            Friend("Mark", 67)
        )
    }

    var newFriendUsername by remember { mutableStateOf("") }
    var cheerTargetFriend by remember { mutableStateOf<Friend?>(null) }
    var showCheerDialog by remember { mutableStateOf(false) }

    val textColor = MaterialTheme.colorScheme.onSurface
    val surfaceColor = MaterialTheme.colorScheme.surface

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Friends Progress 🏆",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            Text(
                text = "See how your friends are doing today",
                fontSize = 14.sp,
                color = TextGray
            )
        }

        // Friends List
        items(friendsList) { friend ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                elevation = CardDefaults.cardElevation(1.dp)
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
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(PrimaryPink.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "👤", fontSize = 20.sp)
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = friend.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = textColor
                                )
                                if (friend.sentCheer != null) {
                                    Text(text = "Sent: ${friend.sentCheer}", fontSize = 14.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Tasks completed: ${friend.completionPercentage}%",
                                fontSize = 13.sp,
                                color = TextGray
                            )
                        }
                    }

                    // Cheer up button
                    Button(
                        onClick = {
                            cheerTargetFriend = friend
                            showCheerDialog = true
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink.copy(alpha = 0.15f)),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text(
                            text = "Cheer up",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryPink
                        )
                    }
                }
            }
        }

        // Add Friend Section
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Add Friend",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                    OutlinedTextField(
                        value = newFriendUsername,
                        onValueChange = { newFriendUsername = it },
                        placeholder = { Text("Enter friend's username...", color = TextGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryPink,
                            unfocusedBorderColor = PrimaryPink.copy(alpha = 0.3f)
                        ),
                        singleLine = true
                    )
                    Button(
                        onClick = {
                            if (newFriendUsername.isNotBlank()) {
                                friendsList.add(Friend(newFriendUsername.trim(), Random.nextInt(50, 99)))
                                newFriendUsername = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink)
                    ) {
                        Icon(imageVector = Icons.Default.PersonAdd, contentDescription = "Add", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = "Add Friend",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // Cheer up Emoji Picker Dialog
    if (showCheerDialog && cheerTargetFriend != null) {
        AlertDialog(
            onDismissRequest = { showCheerDialog = false },
            title = { Text(text = "Cheer up ${cheerTargetFriend?.name}!", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = textColor) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    val cheerEmojis = listOf("🔥", "👏", "💪", "⭐", "🎉", "❤️")
                    cheerEmojis.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 32.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    cheerTargetFriend?.sentCheer = emoji
                                    showCheerDialog = false
                                }
                                .padding(8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCheerDialog = false }) {
                    Text("Cancel", color = PrimaryPink)
                }
            },
            containerColor = surfaceColor,
            shape = RoundedCornerShape(24.dp)
        )
    }
}
