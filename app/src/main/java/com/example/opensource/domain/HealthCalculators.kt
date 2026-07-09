package com.example.opensource.domain

import kotlin.math.pow

object HealthCalculators {
    
    fun calculateBMI(weightKg: Float, heightCm: Float): Float {
        val heightM = heightCm / 100
        return weightKg / (heightM.pow(2))
    }

    fun getBMICategory(bmi: Float): String = when {
        bmi < 18.5 -> "Underweight"
        bmi in 18.5..24.9 -> "Normal weight"
        bmi in 25.0..29.9 -> "Overweight"
        else -> "Obese"
    }

    fun calculateCaloriesBurned(met: Float, weightKg: Float, durationMinutes: Int): Float {
        return (met * weightKg * durationMinutes) / 60
    }

    fun calculateDailyCalorieNeeds(
        weightKg: Float,
        heightCm: Float,
        age: Int,
        gender: String,
        activityLevel: Float
    ): Int {
        // Using Harris-Benedict formula
        val bmr = if (gender.equals("Male", ignoreCase = true)) {
            88.362 + (13.397 * weightKg) + (4.799 * heightCm) - (5.677 * age)
        } else {
            447.593 + (9.247 * weightKg) + (3.098 * heightCm) - (4.330 * age)
        }
        return (bmr * activityLevel).toInt()
    }

    fun calculateIdealWeight(heightCm: Float, gender: String): Pair<Float, Float> {
        // Devine formula
        val baseWeight = if (gender.equals("Male", ignoreCase = true)) 50f else 45.5f
        val perInch = if (gender.equals("Male", ignoreCase = true)) 2.3f else 2.2f
        val height = heightCm / 2.54f // Convert to inches
        val idealWeight = baseWeight + (perInch * (height - 60))
        val range = 2.5f
        return Pair(idealWeight - range, idealWeight + range)
    }
}
