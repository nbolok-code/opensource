package com.example.opensource.ui.workouts

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.opensource.data.local.entity.Workout
import com.example.opensource.data.local.entity.WorkoutType
import com.example.opensource.ui.appViewModel
import com.example.opensource.util.DateUtils

// FitTrack page colors
private object WorkoutListColors {
    val Primary = Color(0xFF166A5B)
    val Secondary = Color(0xFF2563A6)
    val Success = Color(0xFF2E7D5B)
    val Warning = Color(0xFFB7791F)
    val Danger = Color(0xFFC2413A)
    val Dark = Color(0xFF14211E)
    val Surface = Color(0xFFF7FAF8)
    val Gradient = listOf(Primary, Secondary)
    val Calories = Color(0xFFB7791F)
}

@Composable
fun WorkoutsScreen(onAddWorkout: () -> Unit) {
    val viewModel = appViewModel { WorkoutsViewModel(it.repository, it.sessionManager) }
    val workouts by viewModel.workouts.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (workouts.isEmpty()) {
                // Enhanced Empty State
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        WorkoutListColors.Primary.copy(alpha = 0.15f),
                                        WorkoutListColors.Secondary.copy(alpha = 0.05f)
                                    )
                                )
                            )
                            .shadow(
                                elevation = 8.dp,
                                shape = CircleShape,
                                clip = false
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.FitnessCenter,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = WorkoutListColors.Primary
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "No Workouts Yet",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = WorkoutListColors.Primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        "Start your fitness journey today!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Tap the + button to log your first workout",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    )
                }
            } else {
                // Workout List with Header
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp, bottom = 8.dp)
                        ) {
                            Text(
                                "Your Workouts",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp
                                ),
                                color = WorkoutListColors.Primary
                            )
                            Text(
                                "${workouts.size} workout${if (workouts.size > 1) "s" else ""} logged",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            )
                        }
                    }

                    items(workouts, key = { it.id }) { workout ->
                        EnhancedWorkoutCard(workout) { viewModel.deleteWorkout(workout) }
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }

            // Enhanced FAB
            ExtendedFloatingActionButton(
                onClick = onAddWorkout,
                icon = {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = "Add Workout",
                        modifier = Modifier.size(24.dp)
                    )
                },
                text = {
                    Text(
                        "Log Workout",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(50),
                        clip = false
                    ),
                containerColor = WorkoutListColors.Primary,
                contentColor = Color.White
            )
        }
    }
}

private fun workoutIcon(type: WorkoutType): ImageVector = when (type) {
    WorkoutType.WALKING -> Icons.AutoMirrored.Filled.DirectionsWalk
    WorkoutType.RUNNING -> Icons.AutoMirrored.Filled.DirectionsRun
    WorkoutType.CYCLING -> Icons.AutoMirrored.Filled.DirectionsBike
    WorkoutType.GYM -> Icons.Filled.FitnessCenter
}

private fun workoutColor(type: WorkoutType): Color = when (type) {
    WorkoutType.WALKING -> WorkoutListColors.Success
    WorkoutType.RUNNING -> WorkoutListColors.Warning
    WorkoutType.CYCLING -> WorkoutListColors.Secondary
    WorkoutType.GYM -> WorkoutListColors.Primary
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnhancedWorkoutCard(workout: Workout, onDelete: () -> Unit) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = 150)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                clip = false
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            workoutColor(workout.type).copy(alpha = 0.05f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon with gradient background
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                workoutColor(workout.type).copy(alpha = 0.3f),
                                workoutColor(workout.type).copy(alpha = 0.1f)
                            )
                        )
                    )
                    .shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        clip = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    workoutIcon(workout.type),
                    contentDescription = workout.type.label,
                    tint = workoutColor(workout.type),
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.padding(horizontal = 12.dp))

            // Workout details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    workout.type.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = WorkoutListColors.Dark
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Duration
                    Text(
                        "${workout.durationMin} min",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    )

                    if (workout.distanceKm > 0) {
                        Text(
                            "•",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                        )
                        Text(
                            "${workout.distanceKm} km",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        )
                    }

                    Text(
                        "•",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    )

                    // Calories with fire icon
                    Text(
                        "🔥 ${workout.caloriesBurned} kcal",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = WorkoutListColors.Calories,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                // Date
                Text(
                    DateUtils.formatDateTime(workout.date),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.padding(top = 2.dp)
                )

                // Notes with glass effect
                if (workout.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = WorkoutListColors.Primary.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            workout.notes,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        )
                    }
                }
            }

            // Delete button with hover effect
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        color = WorkoutListColors.Danger.copy(alpha = 0.1f)
                    )
            ) {
                Icon(
                    Icons.Filled.Delete,
                    contentDescription = "Delete",
                    tint = WorkoutListColors.Danger.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}