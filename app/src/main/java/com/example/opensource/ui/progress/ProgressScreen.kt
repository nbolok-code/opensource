package com.example.opensource.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment          // ← ADD THIS IMPORT
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.opensource.ui.appViewModel
import com.example.opensource.ui.components.BarChart
import com.example.opensource.ui.components.SectionHeader
import com.example.opensource.ui.components.StatCard
import androidx.compose.foundation.layout.size  // ← This was missing
// FitTrack page colors
private object ProgressColors {
    val Primary = Color(0xFF166A5B)
    val Secondary = Color(0xFF2563A6)
    val Success = Color(0xFF2E7D5B)
    val Warning = Color(0xFFB7791F)
    val Danger = Color(0xFFC2413A)
    val Dark = Color(0xFF14211E)
    val Surface = Color(0xFFF7FAF8)
    val Gradient = listOf(Primary, Secondary)

    // Chart Colors
    val Workout = Primary
    val Calories = Warning
    val Steps = Secondary
}

@Composable
fun ProgressScreen() {
    val viewModel = appViewModel { ProgressViewModel(it.repository, it.sessionManager) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ProgressColors.Primary.copy(alpha = 0.05f),
                        ProgressColors.Secondary.copy(alpha = 0.05f)
                    )
                )
            )
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Progress",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProgressColors.Primary
                    )
                    Text(
                        text = "Track your weekly fitness stats",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                // Week indicator
                Card(
                    modifier = Modifier
                        .shadow(
                            elevation = 2.dp,
                            shape = RoundedCornerShape(12.dp),
                            clip = false
                        ),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ProgressColors.Primary.copy(alpha = 0.12f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = ProgressColors.Primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "This Week",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ProgressColors.Primary
                        )
                    }
                }
            }
        }

        // Stats Cards - Row 1
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatCard(
                    title = "Workouts",
                    value = state.totalWorkouts.toString(),
                    icon = Icons.Default.FitnessCenter,
                    tint = ProgressColors.Workout,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Calories",
                    value = "${state.totalCalories}",
                    icon = Icons.Default.LocalFireDepartment,
                    tint = ProgressColors.Calories,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Stats Cards - Row 2
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatCard(
                    title = "Distance",
                    value = "${String.format("%.1f", state.totalDistanceKm)} km",
                    icon = Icons.Default.Route,
                    tint = ProgressColors.Steps,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Minutes",
                    value = state.totalMinutes.toString(),
                    icon = Icons.Default.Timer,
                    tint = ProgressColors.Success,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Workouts Chart
        item {
            SectionHeader("Workouts (last 7 days)")
        }
        item {
            ChartCard {
                BarChart(
                    items = state.workoutBars,
                    barColor = ProgressColors.Workout
                )
            }
        }

        // Calories Chart
        item {
            SectionHeader("Calories Burned (last 7 days)")
        }
        item {
            ChartCard {
                BarChart(
                    items = state.caloriesBars,
                    barColor = ProgressColors.Calories
                )
            }
        }

        // Steps Chart
        item {
            SectionHeader("Steps (last 7 days)")
        }
        item {
            ChartCard {
                BarChart(
                    items = state.stepBars,
                    barColor = ProgressColors.Steps
                )
            }
        }

        // Bottom Spacer
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ChartCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(16.dp),
                clip = false
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            content()
        }
    }
}
