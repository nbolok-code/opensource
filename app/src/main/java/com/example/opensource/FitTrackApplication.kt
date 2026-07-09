package com.example.opensource

import android.app.Application
import com.example.opensource.data.local.FitTrackDatabase
import com.example.opensource.data.prefs.SessionManager
import com.example.opensource.data.repository.FitTrackRepository
import com.example.opensource.notifications.NotificationHelper
import com.example.opensource.sensor.StepCounter

class FitTrackApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper(this).createNotificationChannel()
    }
}

class AppContainer(application: Application) {
    val sessionManager: SessionManager = SessionManager(application)
    private val database: FitTrackDatabase = FitTrackDatabase.getInstance(application)
    val repository: FitTrackRepository = FitTrackRepository(database, sessionManager)
    val stepCounter: StepCounter = StepCounter(application)
}