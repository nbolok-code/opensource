package com.example.opensource.ui.goals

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fittrack.data.local.entity.GoalPeriod
import com.example.fittrack.data.local.entity.GoalType
import com.example.fittrack.ui.appViewModel
import com.example.fittrack.ui.components.SectionHeader

// FitTrack page colors
private object GoalColors {
    val Primary = Color(0xFF166A5B)
    val Secondary = Color(0xFF2563A6)
    val Success = Color(0xFF2E7D5B)
    val Warning = Color(0xFFB7791F)
    val Danger = Color(0xFFC2413A)
    val Dark = Color(0xFF14211E)
    val Surface = Color(0xFFF7FAF8)
    val Gradient = listOf(Primary, Secondary)
}

@Composable
fun GoalsScreen() {
    val viewModel = appViewModel { GoalsViewModel(it.repository, it.sessionManager) }
    val goals by viewModel.goals.collectAsStateWithLifecycle()

    var type by remember { mutableStateOf(GoalType.STEPS) }
    var target by remember { mutableStateOf("") }
    var period by remember { mutableStateOf(GoalPeriod.DAILY) }

    LazyColumn(
            modifier = Modifier
                    .fillMaxSize()
                    .background(
                            brush = Brush.verticalGradient(
                                    colors = listOf(
                                            GoalColors.Primary.copy(alpha = 0.05f),
                                            GoalColors.Secondary.copy(alpha = 0.05f)
                                    )
                            )
                    )
                    .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                    text = "Your Goals",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoalColors.Primary,
                    modifier = Modifier.fillMaxWidth()
            )
            Text(
                    text = "Set and track your fitness goals",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Set a Goal Section
        item {
            Card(
                    modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                    elevation = 4.dp,
                                    shape = RoundedCornerShape(20.dp),
                                    clip = false
                            ),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                            containerColor = Color.White
                    )
            ) {
                Column(
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Goal Icon
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                                modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                                GoalColors.Primary.copy(alpha = 0.12f),
                                                RoundedCornerShape(10.dp)
                                        ),
                                contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                    Icons.Default.TrackChanges,
                                    contentDescription = null,
                                    tint = GoalColors.Primary,
                                    modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                                "Set a New Goal",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GoalColors.Primary
                        )
                    }

                    // Goal Type Chips
                    Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoalType.entries.forEach { gt ->
                            FilterChip(
                                    selected = type == gt,
                                    onClick = { type = gt },
                                    label = { Text(gt.label) },
                                    modifier = Modifier
                            )
                        }
                    }

                    // Target Input
                    OutlinedTextField(
                            value = target,
                            onValueChange = { target = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Target (${type.unit})") },
                            leadingIcon = {
                                Icon(
                                        Icons.Default.Task,
                                        contentDescription = null,
                                        tint = GoalColors.Primary
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoalColors.Primary,
                                    unfocusedBorderColor = GoalColors.Primary.copy(alpha = 0.3f),
                                    focusedLabelColor = GoalColors.Primary
                            ),
                            modifier = Modifier.fillMaxWidth()
                    )

                    // Period Chips
                    Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GoalPeriod.entries.forEach { gp ->
                            FilterChip(
                                    selected = period == gp,
                                    onClick = { period = gp },
                                    label = { Text(gp.label) },
                                    modifier = Modifier
                            )
                        }
                    }

                    // Save Button
                    Button(
                            onClick = {
                                val t = target.toFloatOrNull() ?: 0f
                                if (t > 0) {
                                    viewModel.saveGoal(type, t, period)
                                    target = ""
                                }
                            },
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .shadow(
                                            elevation = 4.dp,
                                            shape = RoundedCornerShape(14.dp),
                                            clip = false
                                    ),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                    containerColor = GoalColors.Primary
                            )
                    ) {
                        Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                                "Save Goal",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Your Goals Section
        item {
            SectionHeader("Your Goals")
        }

        if (goals.isEmpty()) {
            item {
                Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                                containerColor = GoalColors.Primary.copy(alpha = 0.08f)
                        )
                ) {
                    Column(
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                                modifier = Modifier
                                        .size(56.dp)
                                        .background(
                                                GoalColors.Primary.copy(alpha = 0.12f),
                                                RoundedCornerShape(14.dp)
                                        ),
                                contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                    Icons.Default.TrackChanges,
                                    contentDescription = null,
                                    tint = GoalColors.Primary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                                "No goals set yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = GoalColors.Dark
                        )
                        Text(
                                "Start by setting your first fitness goal!",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        items(goals, key = { it.id }) { goal ->
            Card(
                    modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                    elevation = 2.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    clip = false
                            ),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                            containerColor = Color.White
                    )
            ) {
                Row(
                        modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    // Goal Type Icon
                    Box(
                            modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                            GoalColors.Primary.copy(alpha = 0.12f),
                                            RoundedCornerShape(10.dp)
                                    ),
                            contentAlignment = Alignment.Center
                    ) {
                        Icon(
                                Icons.Default.Task,
                                contentDescription = null,
                                tint = GoalColors.Primary,
                                modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.size(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                                goal.type.label,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = GoalColors.Dark
                        )
                        Text(
                                "${goal.target.toInt()} ${goal.type.unit} · ${goal.period.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                fontSize = 12.sp
                        )
                    }

                    IconButton(
                            onClick = { viewModel.deleteGoal(goal) }
                    ) {
                        Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Delete",
                                tint = GoalColors.Danger
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
