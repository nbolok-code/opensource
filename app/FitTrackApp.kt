package com.example.fittrack.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fittrack.FitTrackApplication
import com.example.fittrack.AppContainer
import com.example.fittrack.ui.navigation.Routes

// AUTH SCREENS
import com.example.fittrack.ui.auth.LandingScreen
import com.example.fittrack.ui.auth.LoginScreen
import com.example.fittrack.ui.auth.SignUpScreen

// ✅ MAIN SCREENS - From individual folders (FULL CONTENT)
import com.example.fittrack.ui.dashboard.DashboardScreen
import com.example.fittrack.ui.steps.StepsScreen
import com.example.fittrack.ui.calories.CaloriesScreen
import com.example.fittrack.ui.workouts.WorkoutsScreen
import com.example.fittrack.ui.workouts.AddWorkoutScreen
import com.example.fittrack.ui.profile.ProfileScreen
import com.example.fittrack.ui.water.WaterScreen
import com.example.fittrack.ui.progress.ProgressScreen
import com.example.fittrack.ui.bmi.BmiScreen
import com.example.fittrack.ui.goals.GoalsScreen
import com.example.fittrack.ui.reminders.RemindersScreen

// appViewModel function that uses your AppContainer
@Composable
inline fun <reified T : ViewModel> appViewModel(
    crossinline factory: (AppContainer) -> T
): T {
    val application = LocalContext.current.applicationContext as FitTrackApplication
    val container = application.container
    return viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <U : ViewModel> create(modelClass: Class<U>): U {
                return factory(container) as U
            }
        }
    )
}

private val authRoutes = setOf(Routes.LANDING, Routes.LOGIN, Routes.SIGNUP)

private data class NavItem(
    val route: String,
    val icon: ImageVector,
    val label: String
)

private val bottomNavItems = listOf(
    NavItem(Routes.DASHBOARD, Icons.Default.Dashboard, "Home"),
    NavItem(Routes.STEPS, Icons.Default.DirectionsWalk, "Steps"),
    NavItem(Routes.CALORIES, Icons.Default.LocalFireDepartment, "Calories"),
    NavItem(Routes.WORKOUTS, Icons.Default.FitnessCenter, "Workouts"),
    NavItem(Routes.PROFILE, Icons.Default.Person, "Profile")
)

private val bottomRoutes = bottomNavItems.map { it.route }.toSet()

private fun titleFor(route: String?): String = when (route) {
    Routes.WORKOUTS -> "Workouts"
    Routes.ADD_WORKOUT -> "Log Workout"
    Routes.PROGRESS -> "Progress"
    Routes.PROFILE -> "Profile"
    Routes.STEPS -> "Step Counter"
    Routes.CALORIES -> "Calorie Tracker"
    Routes.WATER -> "Water Intake"
    Routes.BMI -> "BMI Calculator"
    Routes.GOALS -> "Goals"
    Routes.REMINDERS -> "Reminders"
    Routes.DASHBOARD -> "Dashboard"
    else -> "FitTrack"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitTrackApp(startLoggedIn: Boolean) {
    val navController = rememberNavController()
    val viewModel: FitTrackViewModel = viewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

    val showBottomBar = currentRoute in bottomRoutes
    val showTopBar = currentRoute != null && currentRoute !in authRoutes
    val showBack = showTopBar && currentRoute !in bottomRoutes && currentRoute != Routes.DASHBOARD

    Scaffold(
        topBar = {
            if (showTopBar) {
                CenterAlignedTopAppBar(
                    title = { Text(titleFor(currentRoute)) },
                    navigationIcon = {
                        if (showBack) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.DASHBOARD) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = if (startLoggedIn) Routes.DASHBOARD else Routes.LANDING,
            modifier = Modifier.padding(padding)
        ) {
            // ===== AUTH ROUTES =====
            composable(Routes.LANDING) {
                LandingScreen(
                    onGetStarted = {
                        navController.navigate(Routes.SIGNUP)
                    },
                    onSignIn = {
                        navController.navigate(Routes.LOGIN)
                    }
                )
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoggedIn = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LANDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateSignUp = {
                        navController.navigate(Routes.SIGNUP)
                    }
                )
            }
            composable(Routes.SIGNUP) {
                SignUpScreen(
                    onSignedUp = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LANDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateLogin = {
                        navController.navigate(Routes.LOGIN)
                    }
                )
            }

            // ===== BOTTOM NAVIGATION SCREENS =====
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigate = { route ->
                        navController.navigate(route)
                    },
                    onLogout = {
                        viewModel.logout {
                            navController.navigate(Routes.LANDING) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onToggleDarkMode = { viewModel.toggleDarkMode() },
                    isDarkMode = isDarkMode
                )
            }
            composable(Routes.STEPS) {
                StepsScreen()
            }
            composable(Routes.CALORIES) {
                CaloriesScreen()
            }
            composable(Routes.WORKOUTS) {
                WorkoutsScreen(
                    onAddWorkout = { navController.navigate(Routes.ADD_WORKOUT) }
                )
            }
            composable(Routes.PROGRESS) {
                ProgressScreen()
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onLoggedOut = {
                        viewModel.logout {
                            navController.navigate(Routes.LANDING) {
                                popUpTo(Routes.DASHBOARD) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
            composable(Routes.WATER) {
                WaterScreen()
            }
            composable(Routes.BMI) {
                BmiScreen()
            }
            composable(Routes.GOALS) {
                GoalsScreen()
            }
            composable(Routes.REMINDERS) {
                RemindersScreen()
            }

            // ===== DETAIL SCREENS =====
            composable(Routes.ADD_WORKOUT) {
                AddWorkoutScreen(
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}
