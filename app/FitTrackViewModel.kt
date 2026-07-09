package com.example.fittrack.ui

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class FitTrackViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.dao

    // Session State
    private val _loggedInUserId = MutableStateFlow<Long?>(null)
    val loggedInUserId: StateFlow<Long?> = _loggedInUserId.asStateFlow()

    // Dark Mode Setting
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Authentication Error
    val authError = mutableStateOf<String?>(null)

    // Today's Date String
    private val todayDateString = MutableStateFlow(getCurrentDateString())

    // Logged in User Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: StateFlow<UserEntity?> = _loggedInUserId.flatMapLatest { userId ->
        if (userId != null) dao.getUserByIdFlow(userId) else flowOf(null)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Today's Progress Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val todayProgress: StateFlow<DailyProgressEntity?> = combine(_loggedInUserId, todayDateString) { userId, date ->
        Pair(userId, date)
    }.flatMapLatest { (userId, date) ->
        if (userId != null) dao.getDailyProgressFlow(userId, date) else flowOf(null)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Workout Flow
    @OptIn(ExperimentalCoroutinesApi::class)
    val workouts: StateFlow<List<WorkoutEntity>> = _loggedInUserId.flatMapLatest { userId ->
        if (userId != null) dao.getWorkoutsForUser(userId) else flowOf(emptyList())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // All Progress History for graphs
    @OptIn(ExperimentalCoroutinesApi::class)
    val progressHistory: StateFlow<List<DailyProgressEntity>> = _loggedInUserId.flatMapLatest { userId ->
        if (userId != null) dao.getAllProgressForUser(userId) else flowOf(emptyList())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Login Function
    fun login(email: String, passwordText: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val user = dao.getUserByEmail(email)
            if (user != null && user.passwordHash == passwordText) {
                authError.value = null
                _loggedInUserId.value = user.userId
                initializeTodayProgress(user.userId, user.weightKg)
                onSuccess()
            } else {
                authError.value = "Invalid email or password"
            }
        }
    }

    // Register Function
    fun register(fullName: String, email: String, phone: String, passwordText: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val existing = dao.getUserByEmail(email)
            if (existing != null) {
                authError.value = "Email already registered"
                return@launch
            }
            val newUser = UserEntity(
                fullName = fullName,
                email = email,
                phoneNumber = phone,
                passwordHash = passwordText,
                dailyStepGoal = 10000,
                dailyWaterGoal = 8,
                dailyCalorieGoal = 2000,
                weightKg = 70f,
                heightCm = 170f,
                age = 25,
                gender = "Not specified"
            )
            val newId = dao.insertUser(newUser)
            _loggedInUserId.value = newId
            initializeTodayProgress(newId, newUser.weightKg)
            authError.value = null
            onSuccess()
        }
    }

    // Logout Function
    fun logout(onSuccess: () -> Unit) {
        _loggedInUserId.value = null
        onSuccess()
    }

    // Toggle Dark Mode
    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    // Initialize Today's Progress
    private suspend fun initializeTodayProgress(userId: Long, defaultWeight: Float) {
        val date = todayDateString.value
        val existing = dao.getDailyProgress(userId, date)
        if (existing == null) {
            dao.insertDailyProgress(
                DailyProgressEntity(
                    userId = userId,
                    dateString = date,
                    steps = 0,
                    waterGlasses = 0,
                    caloriesBurned = 0,
                    weightKg = defaultWeight
                )
            )
            seedInitialDemoData(userId)
        }
    }

    // Seed Demo Data
    private suspend fun seedInitialDemoData(userId: Long) {
        val currentWorkouts = dao.getWorkoutsForUser(userId).first()
        if (currentWorkouts.isEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val calendar = Calendar.getInstance()

            // Default Workouts
            val workouts = listOf(
                WorkoutEntity(
                    userId = userId,
                    title = "Morning Run",
                    type = "Running",
                    durationMin = 30,
                    caloriesBurned = 250,
                    avgHeartRate = 145,
                    dateMillis = System.currentTimeMillis()
                ),
                WorkoutEntity(
                    userId = userId,
                    title = "Chest Day",
                    type = "Gym",
                    durationMin = 45,
                    caloriesBurned = 320,
                    avgHeartRate = 120,
                    dateMillis = System.currentTimeMillis() - 86400000
                ),
                WorkoutEntity(
                    userId = userId,
                    title = "Evening Cycling",
                    type = "Cycling",
                    durationMin = 40,
                    caloriesBurned = 280,
                    avgHeartRate = 115,
                    dateMillis = System.currentTimeMillis() - 172800000
                ),
                WorkoutEntity(
                    userId = userId,
                    title = "Leg Day",
                    type = "Gym",
                    durationMin = 50,
                    caloriesBurned = 350,
                    avgHeartRate = 130,
                    dateMillis = System.currentTimeMillis() - 259200000
                )
            )

            workouts.forEach { dao.insertWorkout(it) }

            // Seed past 7 days of daily progress
            for (i in 6 downTo 1) {
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, -i)
                val pastDateStr = sdf.format(calendar.time)

                val steps = (5000..12000).random()
                val water = (4..9).random()
                val calories = (200..500).random()

                dao.insertDailyProgress(
                    DailyProgressEntity(
                        userId = userId,
                        dateString = pastDateStr,
                        steps = steps,
                        waterGlasses = water,
                        caloriesBurned = calories,
                        weightKg = 70f + (i * 0.1f)
                    )
                )
            }
        }
    }

    // Update Profile
    fun updateProfile(
        name: String,
        age: Int,
        gender: String,
        height: Float,
        weight: Float,
        stepsGoal: Int,
        waterGoal: Int,
        caloriesGoal: Int
    ) {
        val currentUserId = _loggedInUserId.value ?: return
        viewModelScope.launch {
            val user = dao.getUserById(currentUserId)
            if (user != null) {
                val updated = user.copy(
                    fullName = name,
                    age = age,
                    gender = gender,
                    heightCm = height,
                    weightKg = weight,
                    dailyStepGoal = stepsGoal,
                    dailyWaterGoal = waterGoal,
                    dailyCalorieGoal = caloriesGoal
                )
                dao.updateUser(updated)

                // Update weight in today's progress
                val today = todayProgress.value
                if (today != null) {
                    dao.insertDailyProgress(today.copy(weightKg = weight))
                }
            }
        }
    }

    // Add Workout
    fun addWorkout(
        title: String,
        type: String,
        duration: Int,
        calories: Int,
        heartRate: Int,
        onSuccess: () -> Unit = {}
    ) {
        val userId = _loggedInUserId.value ?: return
        viewModelScope.launch {
            val workout = WorkoutEntity(
                userId = userId,
                title = title,
                type = type,
                durationMin = duration,
                caloriesBurned = calories,
                avgHeartRate = heartRate,
                dateMillis = System.currentTimeMillis()
            )
            dao.insertWorkout(workout)

            // Update today's total calorie progress
            val today = todayProgress.value
            if (today != null) {
                val updatedProgress = today.copy(
                    caloriesBurned = today.caloriesBurned + calories
                )
                dao.insertDailyProgress(updatedProgress)
            }
            onSuccess()
        }
    }

    // DELETE WORKOUT - Added this missing function
    fun deleteWorkout(workout: WorkoutEntity) {
        viewModelScope.launch {
            dao.deleteWorkout(workout)
        }
    }

    // Add Steps
    fun addStep(amount: Int) {
        val userId = _loggedInUserId.value ?: return
        viewModelScope.launch {
            val today = todayProgress.value
            if (today != null) {
                dao.insertDailyProgress(today.copy(steps = today.steps + amount))
            }
        }
    }

    // Add Water Glass
    fun addWaterGlass() {
        val userId = _loggedInUserId.value ?: return
        viewModelScope.launch {
            val today = todayProgress.value
            if (today != null) {
                dao.insertDailyProgress(today.copy(waterGlasses = today.waterGlasses + 1))
            }
        }
    }

    // Get Current Date String
    private fun getCurrentDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    // Get User by ID (for direct access)
    suspend fun getUserById(userId: Long): UserEntity? {
        return dao.getUserById(userId)
    }

    // Get Workouts for User (for direct access)
    suspend fun getWorkoutsForUser(userId: Long): List<WorkoutEntity> {
        return dao.getWorkoutsForUser(userId).first()
    }

    // Get Daily Progress (for direct access)
    suspend fun getDailyProgress(userId: Long, date: String): DailyProgressEntity? {
        return dao.getDailyProgress(userId, date)
    }

    // Update Today's Progress (for manual updates)
    fun updateTodayProgress(
        steps: Int? = null,
        waterGlasses: Int? = null,
        caloriesBurned: Int? = null
    ) {
        val userId = _loggedInUserId.value ?: return
        viewModelScope.launch {
            val today = todayProgress.value
            if (today != null) {
                val updated = today.copy(
                    steps = steps ?: today.steps,
                    waterGlasses = waterGlasses ?: today.waterGlasses,
                    caloriesBurned = caloriesBurned ?: today.caloriesBurned
                )
                dao.insertDailyProgress(updated)
            }
        }
    }

    // Get Weekly Stats
    suspend fun getWeeklyStats(userId: Long): List<DailyProgressEntity> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val weeklyData = mutableListOf<DailyProgressEntity>()

        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = sdf.format(calendar.time)
            val progress = dao.getDailyProgress(userId, dateStr)
            if (progress != null) {
                weeklyData.add(progress)
            } else {
                // Add empty progress for days with no data
                weeklyData.add(
                    DailyProgressEntity(
                        userId = userId,
                        dateString = dateStr,
                        steps = 0,
                        waterGlasses = 0,
                        caloriesBurned = 0,
                        weightKg = 0f
                    )
                )
            }
        }
        return weeklyData
    }

    // Get Monthly Stats
    suspend fun getMonthlyStats(userId: Long): List<DailyProgressEntity> {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        val monthlyData = mutableListOf<DailyProgressEntity>()

        for (i in 29 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -i)
            val dateStr = sdf.format(calendar.time)
            val progress = dao.getDailyProgress(userId, dateStr)
            if (progress != null) {
                monthlyData.add(progress)
            }
        }
        return monthlyData
    }
}