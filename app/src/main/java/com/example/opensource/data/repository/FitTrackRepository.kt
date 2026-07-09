package com.example.opensource.data.repository

import com.example.opensource.data.local.FitTrackDatabase
import com.example.opensource.data.local.entity.CalorieEntry
import com.example.opensource.data.local.entity.Goal
import com.example.opensource.data.local.entity.GoalType
import com.example.opensource.data.local.entity.Reminder
import com.example.opensource.data.local.entity.StepRecord
import com.example.opensource.data.local.entity.User
import com.example.opensource.data.local.entity.WaterLog
import com.example.opensource.data.local.entity.Workout
import com.example.opensource.data.prefs.SessionManager
import com.example.opensource.util.DateUtils
import com.example.opensource.util.Security
import kotlinx.coroutines.flow.Flow

sealed class AuthResult {
    data class Success(val userId: Long) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class FitTrackRepository(
    private val db: FitTrackDatabase,
    private val session: SessionManager
) {
    private val userDao = db.userDao()
    private val workoutDao = db.workoutDao()
    private val waterDao = db.waterDao()
    private val calorieDao = db.calorieDao()
    private val goalDao = db.goalDao()
    private val stepDao = db.stepDao()
    private val reminderDao = db.reminderDao()

    // ---- Auth ----
    suspend fun signUp(name: String, email: String, password: String): AuthResult {
        val trimmedEmail = email.trim().lowercase()
        if (name.isBlank()) return AuthResult.Error("Name is required")
        if (!trimmedEmail.contains("@")) return AuthResult.Error("Enter a valid email")
        if (password.length < 6) return AuthResult.Error("Password must be at least 6 characters")
        if (userDao.findByEmail(trimmedEmail) != null) {
            return AuthResult.Error("An account with this email already exists")
        }
        val id = userDao.insert(
            User(
                name = name.trim(),
                email = trimmedEmail,
                passwordHash = Security.hashPassword(password)
            )
        )
        session.setCurrentUserId(id)
        return AuthResult.Success(id)
    }

    suspend fun login(email: String, password: String): AuthResult {
        val trimmedEmail = email.trim().lowercase()
        val user = userDao.findByEmail(trimmedEmail)
            ?: return AuthResult.Error("No account found for this email")
        if (user.passwordHash != Security.hashPassword(password)) {
            return AuthResult.Error("Incorrect password")
        }
        session.setCurrentUserId(user.id)
        return AuthResult.Success(user.id)
    }

    suspend fun logout() = session.clearSession()

    // ---- Profile ----
    fun observeUser(userId: Long): Flow<User?> = userDao.observeById(userId)
    suspend fun getUser(userId: Long): User? = userDao.findById(userId)
    suspend fun updateUser(user: User) = userDao.update(user)

    // ---- Workouts ----
    fun observeWorkouts(userId: Long): Flow<List<Workout>> = workoutDao.observeForUser(userId)
    suspend fun addWorkout(workout: Workout): Long = workoutDao.insert(workout)
    suspend fun deleteWorkout(workout: Workout) = workoutDao.delete(workout)
    fun observeWorkoutsBetween(userId: Long, start: Long, end: Long) =
        workoutDao.observeBetween(userId, start, end)
    fun observeCaloriesBurnedToday(userId: Long): Flow<Int> =
        workoutDao.observeCaloriesBurned(userId, DateUtils.startOfToday(), DateUtils.endOfToday())
    fun observeWorkoutCountThisWeek(userId: Long): Flow<Int> =
        workoutDao.observeCount(userId, DateUtils.startOfWeek(), DateUtils.endOfToday())
    fun observeDistanceToday(userId: Long): Flow<Float> =
        workoutDao.observeDistance(userId, DateUtils.startOfToday(), DateUtils.endOfToday())

    // ---- Water ----
    suspend fun addWater(log: WaterLog): Long = waterDao.insert(log)
    suspend fun deleteWater(log: WaterLog) = waterDao.delete(log)
    fun observeWaterToday(userId: Long): Flow<List<WaterLog>> =
        waterDao.observeBetween(userId, DateUtils.startOfToday(), DateUtils.endOfToday())
    fun observeWaterTotalToday(userId: Long): Flow<Int> =
        waterDao.observeTotal(userId, DateUtils.startOfToday(), DateUtils.endOfToday())

    // ---- Calories ----
    suspend fun addCalorieEntry(entry: CalorieEntry): Long = calorieDao.insert(entry)
    suspend fun deleteCalorieEntry(entry: CalorieEntry) = calorieDao.delete(entry)
    fun observeCaloriesToday(userId: Long): Flow<List<CalorieEntry>> =
        calorieDao.observeBetween(userId, DateUtils.startOfToday(), DateUtils.endOfToday())
    fun observeCalorieIntakeToday(userId: Long): Flow<Int> =
        calorieDao.observeTotal(userId, DateUtils.startOfToday(), DateUtils.endOfToday())

    // ---- Goals ----
    fun observeGoals(userId: Long): Flow<List<Goal>> = goalDao.observeForUser(userId)
    suspend fun saveGoal(goal: Goal): Long {
        val existing = goalDao.findByType(goal.userId, goal.type)
        return if (existing != null) {
            goalDao.update(goal.copy(id = existing.id)); existing.id
        } else {
            goalDao.insert(goal)
        }
    }
    suspend fun deleteGoal(goal: Goal) = goalDao.delete(goal)
    suspend fun goalTarget(userId: Long, type: GoalType): Float? =
        goalDao.findByType(userId, type)?.target

    // ---- Steps ----
    fun observeStepsToday(userId: Long): Flow<StepRecord?> =
        stepDao.observeDay(userId, DateUtils.dayKey())
    fun observeRecentSteps(userId: Long, limit: Int = 7): Flow<List<StepRecord>> =
        stepDao.observeRecent(userId, limit)
    suspend fun getStepsForDay(userId: Long, day: String): StepRecord? = stepDao.getDay(userId, day)
    suspend fun setSteps(userId: Long, steps: Int) {
        stepDao.upsert(StepRecord(userId, DateUtils.dayKey(), steps))
    }
    suspend fun addSteps(userId: Long, delta: Int) {
        val current = stepDao.getDay(userId, DateUtils.dayKey())?.steps ?: 0
        stepDao.upsert(StepRecord(userId, DateUtils.dayKey(), (current + delta).coerceAtLeast(0)))
    }

    // ---- Reminders ----
    fun observeReminders(userId: Long): Flow<List<Reminder>> = reminderDao.observeForUser(userId)
    suspend fun addReminder(reminder: Reminder): Long = reminderDao.insert(reminder)
    suspend fun updateReminder(reminder: Reminder) = reminderDao.update(reminder)
    suspend fun deleteReminder(reminder: Reminder) = reminderDao.delete(reminder)
    suspend fun getEnabledReminders(): List<Reminder> = reminderDao.getAllEnabled()
}
