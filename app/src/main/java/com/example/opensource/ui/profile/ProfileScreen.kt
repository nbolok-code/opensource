package com.example.opensource.ui.profile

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.fittrack.domain.HealthCalculators
import com.example.fittrack.ui.appViewModel
import com.example.fittrack.ui.components.SectionHeader

// FitTrack page colors
private object ProfileColors {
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
fun ProfileScreen(onLoggedOut: () -> Unit) {
    val viewModel = appViewModel { ProfileViewModel(it.repository, it.sessionManager) }
    val user by viewModel.user.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(user) {
        val u = user
        if (u != null && !initialized) {
            name = u.name
            age = if (u.age > 0) u.age.toString() else ""
            gender = u.gender
            height = if (u.heightCm > 0) u.heightCm.toInt().toString() else ""
            weight = if (u.weightKg > 0) u.weightKg.toInt().toString() else ""
            initialized = true
        }
    }

    val bmi = HealthCalculators.bmi(weight.toFloatOrNull() ?: 0f, height.toFloatOrNull() ?: 0f)

    Column(
            modifier = Modifier
                    .fillMaxSize()
                    .background(
                            brush = Brush.verticalGradient(
                                    colors = listOf(
                                            ProfileColors.Primary.copy(alpha = 0.05f),
                                            ProfileColors.Secondary.copy(alpha = 0.05f)
                                    )
                            )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
                text = "Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = ProfileColors.Primary,
                modifier = Modifier.fillMaxWidth()
        )

        // Profile Card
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
                            .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                        modifier = Modifier
                                .size(88.dp)
                                .shadow(
                                        elevation = 4.dp,
                                        shape = CircleShape,
                                        clip = false
                                )
                                .background(
                                        brush = Brush.horizontalGradient(ProfileColors.Gradient),
                                        CircleShape
                                ),
                        contentAlignment = Alignment.Center
                ) {
                    Text(
                            (user?.name?.firstOrNull()?.uppercase() ?: "?"),
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                        user?.name ?: "",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfileColors.Dark
                )

                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                            Icons.Default.Email,
                            contentDescription = null,
                            tint = ProfileColors.Primary,
                            modifier = Modifier.size(14.dp)
                    )
                    Text(
                            user?.email ?: "",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                if (bmi > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                            modifier = Modifier
                                    .padding(horizontal = 12.dp),
                            colors = CardDefaults.cardColors(
                                    containerColor = ProfileColors.Primary.copy(alpha = 0.12f)
                            ),
                            shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                                "BMI ${String.format("%.1f", bmi)} · ${HealthCalculators.bmiCategory(bmi)}",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ProfileColors.Primary
                        )
                    }
                }
            }
        }

        // Personal Information Section
        SectionHeader("Personal Information")

        OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                leadingIcon = {
                    Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = ProfileColors.Primary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ProfileColors.Primary,
                        unfocusedBorderColor = ProfileColors.Primary.copy(alpha = 0.3f),
                        focusedLabelColor = ProfileColors.Primary
                ),
                modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
                value = age,
                onValueChange = { age = it.filter(Char::isDigit) },
                label = { Text("Age") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ProfileColors.Primary,
                        unfocusedBorderColor = ProfileColors.Primary.copy(alpha = 0.3f),
                        focusedLabelColor = ProfileColors.Primary
                ),
                modifier = Modifier.fillMaxWidth()
        )

        // Gender Chips
        Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Male", "Female", "Other").forEach { g ->
                FilterChip(
                        selected = gender == g,
                        onClick = { gender = g },
                        label = { Text(g) },
                        modifier = Modifier
                )
            }
        }

        Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                    value = height,
                    onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Height (cm)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ProfileColors.Primary,
                            unfocusedBorderColor = ProfileColors.Primary.copy(alpha = 0.3f),
                            focusedLabelColor = ProfileColors.Primary
                    ),
                    modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Weight (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ProfileColors.Primary,
                            unfocusedBorderColor = ProfileColors.Primary.copy(alpha = 0.3f),
                            focusedLabelColor = ProfileColors.Primary
                    ),
                    modifier = Modifier.weight(1f)
            )
        }

        // Save Profile Button
        Button(
                onClick = {
                    viewModel.saveProfile(
                            name,
                            age.toIntOrNull() ?: 0,
                            gender,
                            height.toFloatOrNull() ?: 0f,
                            weight.toFloatOrNull() ?: 0f
                    )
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
                        containerColor = ProfileColors.Primary
                )
        ) {
            Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                    "Save Profile",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
            )
        }

        // Settings Section
        SectionHeader("Settings")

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
            Row(
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                        modifier = Modifier
                                .size(36.dp)
                                .background(
                                        ProfileColors.Primary.copy(alpha = 0.12f),
                                        RoundedCornerShape(10.dp)
                                ),
                        contentAlignment = Alignment.Center
                ) {
                    Icon(
                            Icons.Default.Settings,
                            contentDescription = null,
                            tint = ProfileColors.Primary,
                            modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.size(12.dp))
                Column(
                        modifier = Modifier.weight(1f)
                ) {
                    Text(
                            "Light Mode",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = ProfileColors.Dark
                    )
                    Text(
                            "FitTrack is using a light, high-contrast theme",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
                Switch(
                        checked = false,
                        onCheckedChange = { },
                        enabled = false,
                        modifier = Modifier
                )
            }
        }

        // Logout Button
        Button(
                onClick = { viewModel.logout(onLoggedOut) },
                colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileColors.Danger
                ),
                modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(
                                elevation = 4.dp,
                                shape = RoundedCornerShape(14.dp),
                                clip = false
                        ),
                shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                    "Log Out",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

