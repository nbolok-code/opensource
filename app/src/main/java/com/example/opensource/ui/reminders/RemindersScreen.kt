package com.example.opensource.ui.reminders

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box              // ← ADD THIS IMPORT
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.opensource.data.local.entity.ReminderType
import com.example.opensource.ui.appViewModel
import com.example.opensource.ui.components.SectionHeader
import com.example.opensource.util.DateUtils

// Dashboard Colors
private object ReminderColors {
    val Primary = Color(0xFF7C3AED)        // Deep Violet
    val Secondary = Color(0xFF06B6D4)      // Cyan
    val Success = Color(0xFF10B981)        // Emerald
    val Warning = Color(0xFFFB923C)        // Amber
    val Danger = Color(0xFFEF4444)         // Red
    val Dark = Color(0xFF0F172A)           // Deep Navy
    val Surface = Color(0xFFF8FAFC)        // Frost
    val Gradient = listOf(Color(0xFF7C3AED), Color(0xFF06B6D4))
}

@Composable
fun RemindersScreen() {
    val viewModel = appViewModel { RemindersViewModel(it.repository, it.sessionManager) }
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var type by remember { mutableStateOf(ReminderType.WATER) }
    var title by remember { mutableStateOf("") }
    var hour by remember { mutableIntStateOf(8) }
    var minute by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ReminderColors.Primary.copy(alpha = 0.05f),
                        ReminderColors.Secondary.copy(alpha = 0.05f)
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
                text = "Reminders",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ReminderColors.Primary,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Set daily reminders for your fitness goals",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // New Reminder Section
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
                    // Header with Icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    ReminderColors.Primary.copy(alpha = 0.12f),
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = ReminderColors.Primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            "New Reminder",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ReminderColors.Primary
                        )
                    }

                    // Reminder Type Chips
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ReminderType.entries.forEach { rt ->
                            FilterChip(
                                selected = type == rt,
                                onClick = { type = rt },
                                label = { Text(rt.label) },
                                modifier = Modifier
                            )
                        }
                    }

                    // Message Input
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Message") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = ReminderColors.Primary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ReminderColors.Primary,
                            unfocusedBorderColor = ReminderColors.Primary.copy(alpha = 0.3f),
                            focusedLabelColor = ReminderColors.Primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Time Picker and Add Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, h, m -> hour = h; minute = m },
                                    hour, minute, true
                                ).show()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Default.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(DateUtils.formatTime(hour, minute))
                        }

                        Button(
                            onClick = {
                                val msg = title.ifBlank { "${type.label} reminder" }
                                viewModel.addReminder(context, type, msg, hour, minute)
                                title = ""
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .shadow(
                                    elevation = 4.dp,
                                    shape = RoundedCornerShape(12.dp),
                                    clip = false
                                ),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ReminderColors.Primary
                            )
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                "Add",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Your Reminders Section
        item {
            SectionHeader("Your Reminders")
        }

        if (reminders.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = ReminderColors.Primary.copy(alpha = 0.08f)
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
                                    ReminderColors.Primary.copy(alpha = 0.12f),
                                    RoundedCornerShape(14.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = ReminderColors.Primary.copy(alpha = 0.5f),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No reminders yet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ReminderColors.Dark
                        )
                        Text(
                            "Add your first reminder to stay on track!",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        items(reminders, key = { it.id }) { reminder ->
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
                    // Reminder Type Icon
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                ReminderColors.Primary.copy(alpha = 0.12f),
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (reminder.type == ReminderType.WATER)
                                Icons.Default.WaterDrop
                            else
                                Icons.Default.Notifications,
                            contentDescription = null,
                            tint = ReminderColors.Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.size(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                reminder.type.label,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = ReminderColors.Dark
                            )
                            Text(
                                "·",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            )
                            Text(
                                DateUtils.formatTime(reminder.hour, reminder.minute),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                        Text(
                            reminder.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }

                    Switch(
                        checked = reminder.enabled,
                        onCheckedChange = { viewModel.toggle(context, reminder, it) },
                        modifier = Modifier
                    )

                    IconButton(
                        onClick = { viewModel.delete(context, reminder) }
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Delete",
                            tint = ReminderColors.Danger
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