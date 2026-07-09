package com.example.opensource.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.opensource.ui.dashboard.DashboardScreen
import com.example.opensource.ui.steps.StepsScreen
import com.example.opensource.ui.calories.CaloriesScreen
import com.example.opensource.ui.workouts.WorkoutsScreen

@Composable
fun MainTabsWrapper(navController: NavController, viewModel: FitTrackViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val userOpt by viewModel.currentUser.collectAsState(initial = null)
    val progressOpt by viewModel.todayProgress.collectAsState(initial = null)
    val workouts by viewModel.workouts.collectAsState(initial = emptyList())
    val progressHistory by viewModel.progressHistory.collectAsState(initial = emptyList())

    val user = userOpt ?: return
    val progress = progressOpt ?: return

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Home", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.TrendingUp, contentDescription = "Activity") },
                    label = { Text("Activity", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.FitnessCenter, contentDescription = "Workout") },
                    label = { Text("Workout", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Restaurant, contentDescription = "Diet/BMI") },
                    label = { Text("Diet", fontSize = 10.sp) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 10.sp) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardTab(user, progress, viewModel)
                1 -> ActivityTab(user, progress, progressHistory, viewModel)
                2 -> WorkoutTab(user, workouts, viewModel)
                3 -> BmiTab(user, progress, viewModel)
                4 -> ProfileTab(user, navController, viewModel)
            }
        }
    }
}
