package com.example.opensource.util

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.opensource.ui.FitTrackApp
import com.example.opensource.ui.theme.FitTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FitTrackTheme(darkTheme = false) {
                FitTrackApp(startLoggedIn = false)
            }
        }
    }
}