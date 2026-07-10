package com.example.opensource.ui.workouts

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.opensource.data.local.entity.WorkoutType
import com.example.opensource.ui.appViewModel

// FitTrack page colors
private object WorkoutColors {
    val Primary = Color(0xFF166A5B)
    val Secondary = Color(0xFF2563A6)
    val Success = Color(0xFF2E7D5B)
    val Warning = Color(0xFFB7791F)
    val Danger = Color(0xFFC2413A)
    val Dark = Color(0xFF14211E)
    val Surface = Color(0xFFF7FAF8)
    val Gradient = listOf(Primary, Secondary)
    val Calories = Warning
}

@Composable
fun AddWorkoutScreen(onSaved: () -> Unit) {
    val viewModel = appViewModel { WorkoutsViewModel(it.repository, it.sessionManager) }

    var type by remember { mutableStateOf(WorkoutType.RUNNING) }
    var duration by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val durationInt = duration.toIntOrNull() ?: 0
    val estimated = viewModel.estimateCalories(type, durationInt, 70f)
    val isValid = durationInt > 0

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .shadow(
                                elevation = 4.dp,
                                shape = RoundedCornerShape(14.dp),
                                clip = false
                            )
                            .background(
                                brush = Brush.horizontalGradient(WorkoutColors.Gradient),
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FitnessCenter,
                            contentDescription = "Workout",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        "Log Workout",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp
                        ),
                        color = WorkoutColors.Primary
                    )
                }

                IconButton(
                    onClick = onSaved,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            color = WorkoutColors.Primary.copy(alpha = 0.1f)
                        )
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = WorkoutColors.Primary
                    )
                }
            }

            // Workout Type Selection
            Text(
                "Select Workout Type",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = WorkoutColors.Dark
                )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WorkoutType.entries.forEach { wt ->
                    EnhancedFilterChip(
                        selected = type == wt,
                        onClick = { type = wt },
                        label = wt.label,
                        icon = getWorkoutIcon(wt),
                        color = getWorkoutColor(wt)
                    )
                }
            }

            // Duration Input
            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it.filter(Char::isDigit) },
                label = { Text("Duration (minutes)") },
                placeholder = { Text("Enter duration") },
                leadingIcon = {
                    Icon(
                        Icons.Default.Timer,
                        contentDescription = null,
                        tint = WorkoutColors.Primary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WorkoutColors.Primary,
                    unfocusedBorderColor = WorkoutColors.Primary.copy(alpha = 0.3f),
                    focusedLabelColor = WorkoutColors.Primary
                ),
                supportingText = {
                    if (duration.isNotEmpty() && durationInt <= 0) {
                        Text(
                            "Please enter a valid duration",
                            color = WorkoutColors.Danger
                        )
                    }
                }
            )

            // Distance Input
            OutlinedTextField(
                value = distance,
                onValueChange = { distance = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Distance (km)") },
                placeholder = { Text("Optional") },
                leadingIcon = {
                    Icon(
                        Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = WorkoutColors.Primary
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WorkoutColors.Primary,
                    unfocusedBorderColor = WorkoutColors.Primary.copy(alpha = 0.3f),
                    focusedLabelColor = WorkoutColors.Primary
                )
            )

            // Notes Input
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes") },
                placeholder = { Text("Add any notes about your workout (optional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WorkoutColors.Primary,
                    unfocusedBorderColor = WorkoutColors.Primary.copy(alpha = 0.3f),
                    focusedLabelColor = WorkoutColors.Primary
                )
            )

            // Estimated Calories Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(16.dp),
                        clip = false
                    )
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                WorkoutColors.Primary.copy(alpha = 0.08f),
                                WorkoutColors.Secondary.copy(alpha = 0.08f)
                            )
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Estimated Calories Burned",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "~$estimated",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp
                                ),
                                color = WorkoutColors.Calories
                            )
                            Text(
                                "kcal",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = WorkoutColors.Calories
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        WorkoutColors.Calories.copy(alpha = 0.15f),
                                        WorkoutColors.Calories.copy(alpha = 0.05f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FitnessCenter,
                            contentDescription = "Calories",
                            tint = WorkoutColors.Calories,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Save Button
            Button(
                onClick = {
                    if (isValid) {
                        viewModel.addWorkout(
                            type,
                            durationInt,
                            distance.toFloatOrNull() ?: 0f,
                            notes,
                            onSaved
                        )
                    }
                },
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(16.dp),
                        clip = false
                    ),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isValid)
                        WorkoutColors.Primary
                    else
                        WorkoutColors.Primary.copy(alpha = 0.3f)
                )
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    "Save Workout",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun EnhancedFilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    icon: ImageVector,
    color: Color
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                label,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 13.sp
            )
        },
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (selected) Color.White else color
            )
        },
        modifier = Modifier
            .shadow(
                elevation = if (selected) 4.dp else 0.dp,
                shape = RoundedCornerShape(50),
                clip = false
            ),
        shape = RoundedCornerShape(50),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            labelColor = WorkoutColors.Dark,
            iconColor = color,
            selectedContainerColor = color,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White,
            disabledContainerColor = Color.White.copy(alpha = 0.5f),
            disabledLabelColor = WorkoutColors.Dark.copy(alpha = 0.3f),
            disabledLeadingIconColor = color.copy(alpha = 0.3f)
        ),
        border = if (!selected) {
            FilterChipDefaults.filterChipBorder(
                borderColor = color.copy(alpha = 0.3f),
                disabledBorderColor = color.copy(alpha = 0.3f),
                enabled = true,
                selected = false
            )
        } else null
    )
}

// ✅ Safe - Works with ANY WorkoutType in your enum
private fun getWorkoutIcon(type: WorkoutType): ImageVector {
    // Use FitnessCenter for all workout types
    return Icons.Default.FitnessCenter
}

private fun getWorkoutColor(type: WorkoutType): Color {
    // Use Primary color for all workout types
    return WorkoutColors.Primary
}