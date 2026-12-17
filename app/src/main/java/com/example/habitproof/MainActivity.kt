package com.example.habitproof

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.habitproof.ui.addhabit.AddHabitScreen
import com.example.habitproof.ui.components.HabitBottomBar
import com.example.habitproof.ui.friends.FriendsScreen
import com.example.habitproof.ui.home.HomeScreen
import com.example.habitproof.ui.settings.SettingsScreen
import com.example.habitproof.ui.stats.StatsScreen
import com.example.habitproof.ui.theme.HabitProofTheme
import com.example.habitproof.viewmodel.HabitViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HabitViewModel = viewModel()
            HabitProofTheme(darkTheme = viewModel.darkThemeEnabled) {
                HabitProofApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HabitProofApp(viewModel: HabitViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Show bottom bar on main tabs
            if (currentRoute in listOf("home", "stats", "friends", "settings")) {
                HabitBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                composable("home") {
                    HomeScreen(
                        viewModel = viewModel,
                        onNavigateToAdd = { navController.navigate("add_habit") }
                    )
                }
                composable("stats") {
                    StatsScreen(viewModel = viewModel)
                }
                composable("friends") {
                    FriendsScreen(viewModel = viewModel)
                }
                composable("settings") {
                    SettingsScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
                composable("add_habit") {
                    AddHabitScreen(
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
