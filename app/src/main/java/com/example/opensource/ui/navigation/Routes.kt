package com.example.opensource.ui.navigation

sealed class Routes(val route: String) {
    data object Landing : Routes("landing")
    data object Login : Routes("login")
    data object SignUp : Routes("signup")
    data object Dashboard : Routes("dashboard")
    data object Steps : Routes("steps")
    data object Calories : Routes("calories")
    data object Workouts : Routes("workouts")
    data object AddWorkout : Routes("add_workout")
    data object Profile : Routes("profile")
    data object Water : Routes("water")
    data object Progress : Routes("progress")
    data object BMI : Routes("bmi")
    data object Goals : Routes("goals")
    data object Reminders : Routes("reminders")
    data object Settings : Routes("settings")
}
