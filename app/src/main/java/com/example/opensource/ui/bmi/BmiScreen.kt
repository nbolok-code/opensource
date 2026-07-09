package com.example.opensource.ui.bmi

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.opensource.domain.HealthCalculators
import com.example.opensource.ui.appViewModel

// FitTrack page colors
private object BmiColors {
    val Primary = Color(0xFF166A5B)
    val Secondary = Color(0xFF2563A6)
    val Accent = Color(0xFF7A5C1E)
    val Success = Color(0xFF2E7D5B)
    val Warning = Color(0xFFB7791F)
    val Danger = Color(0xFFC2413A)
    val Dark = Color(0xFF14211E)
    val Surface = Color(0xFFF7FAF8)
    val Gradient = listOf(Primary, Secondary)

    // BMI Category Colors
    val Underweight = Warning
    val Normal = Success
    val Overweight = Accent
    val Obese = Danger
}

@Composable
fun BmiScreen() {
    val viewModel = appViewModel { BmiViewModel(it.repository, it.sessionManager) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }

    LaunchedEffect(state) {
        if (height.isEmpty() && state.heightCm > 0) height = state.heightCm.toInt().toString()
        if (weight.isEmpty() && state.weightKg > 0) weight = state.weightKg.toInt().toString()
    }

    val h = height.toFloatOrNull() ?: 0f
    val w = weight.toFloatOrNull() ?: 0f
    val bmi = HealthCalculators.bmi(w, h)
    val category = HealthCalculators.bmiCategory(bmi)
    val color = when (category) {
        "Underweight" -> BmiColors.Underweight
        "Normal" -> BmiColors.Normal
        "Overweight" -> BmiColors.Overweight
        "Obese" -> BmiColors.Obese
        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BmiColors.Primary.copy(alpha = 0.05f),
                        BmiColors.Secondary.copy(alpha = 0.05f)
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            text = "BMI Calculator",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = BmiColors.Primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Calculate and track your Body Mass Index",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // BMI Result Card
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
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // BMI Icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            brush = Brush.horizontalGradient(BmiColors.Gradient),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MonitorWeight,
                        contentDescription = "BMI",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    if (bmi > 0) String.format("%.1f", bmi) else "--",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (bmi > 0) color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                )

                Text(
                    if (bmi > 0) category else "Enter your details",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (bmi > 0) color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                if (bmi > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        HealthCalculators.bmiAdvice(bmi),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Input Fields
        OutlinedTextField(
            value = height,
            onValueChange = { height = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Height (cm)") },
            leadingIcon = {
                Icon(
                    Icons.Default.Straighten,
                    contentDescription = null,
                    tint = BmiColors.Primary
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BmiColors.Primary,
                unfocusedBorderColor = BmiColors.Primary.copy(alpha = 0.3f),
                focusedLabelColor = BmiColors.Primary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = weight,
            onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text("Weight (kg)") },
            leadingIcon = {
                Icon(
                    Icons.Default.MonitorWeight,
                    contentDescription = null,
                    tint = BmiColors.Primary
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BmiColors.Primary,
                unfocusedBorderColor = BmiColors.Primary.copy(alpha = 0.3f),
                focusedLabelColor = BmiColors.Primary
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Save Button
        Button(
            onClick = { if (h > 0 && w > 0) viewModel.save(h, w) },
            enabled = h > 0 && w > 0,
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
                containerColor = BmiColors.Primary
            )
        ) {
            Icon(
                Icons.Default.TrendingUp,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                "Save to Profile",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // BMI Scale
        BmiScale()
    }
}

@Composable
private fun BmiScale() {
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "BMI Categories",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = BmiColors.Primary
            )

            ScaleRow("Underweight", "< 18.5", BmiColors.Underweight)
            ScaleRow("Normal", "18.5 – 24.9", BmiColors.Normal)
            ScaleRow("Overweight", "25 – 29.9", BmiColors.Overweight)
            ScaleRow("Obese", "≥ 30", BmiColors.Obese)
        }
    }
}

@Composable
private fun ScaleRow(label: String, range: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(
                color.copy(alpha = 0.08f),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color, RoundedCornerShape(3.dp))
            )
            Text(
                label,
                color = color,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
        Text(
            range,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            fontSize = 14.sp
        )
    }
}