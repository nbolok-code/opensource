package com.example.opensource.ui.theme

import androidx.compose.ui.graphics.Color

// ===== MATERIAL THEME COLORS (Default) =====
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650A4)
val PurpleGrey40 = Color(0xFF625B71)
val Pink40 = Color(0xFF7D5260)

// ===== FITTRACK BRAND PALETTE =====
val BrandViolet = Color(0xFF166A5B)
val BrandVioletDark = Color(0xFF0F4A40)
val BrandVioletLight = Color(0xFF64B6A5)
val BrandVioletVeryLight = Color(0xFFE4F3EF)

val BrandCyan = Color(0xFF2563A6)
val BrandCyanDark = Color(0xFF1E4E83)
val BrandCyanLight = Color(0xFF7BA7D8)
val BrandCyanVeryLight = Color(0xFFE6F0FA)

val BrandMagenta = Color(0xFF7A5C1E)
val BrandMagentaDark = Color(0xFF5B4315)
val BrandMagentaLight = Color(0xFFD7B86A)

// Status Colors
val BrandSuccess = Color(0xFF2E7D5B)
val BrandWarning = Color(0xFFB7791F)
val BrandDanger = Color(0xFFC2413A)

// Legacy (Keep for backward compatibility)
val BrandTeal = Color(0xFF00BFA5)
val BrandTealDark = Color(0xFF00897B)
val BrandBlue = Color(0xFF0288D1)
val BrandBlueLight = Color(0xFF4FC3F7)
val BrandOrange = Color(0xFFFF7043)
val BrandGreen = Color(0xFF66BB6A)
val BrandAmber = Color(0xFFFFCA28)
val BrandRed = Color(0xFFEF5350)

// ===== LIGHT THEME =====
val LightBackground = Color(0xFFF7FAF8)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEAF1EE)
val LightOnSurface = Color(0xFF14211E)
val LightOnSurfaceVariant = Color(0xFF596763)

// ===== DARK THEME =====
val DarkBackground = Color(0xFF0F0F1A)
val DarkSurface = Color(0xFF1A1A2E)
val DarkSurfaceVariant = Color(0xFF2D2D44)
val DarkOnSurface = Color(0xFFE5E7EB)
val DarkOnSurfaceVariant = Color(0xFF9CA3AF)

// ===== GRADIENTS =====
val VioletCyanGradient = listOf(BrandViolet, BrandCyan)
val VioletMagentaGradient = listOf(BrandViolet, BrandMagenta)
val CyanMagentaGradient = listOf(BrandCyan, BrandMagenta)

// ===== BMI CATEGORY COLORS =====
val BmiUnderweight = BrandWarning
val BmiNormal = BrandSuccess
val BmiOverweight = BrandOrange
val BmiObese = BrandDanger

// ===== CHART COLORS =====
val ChartViolet = BrandViolet
val ChartCyan = BrandCyan
val ChartMagenta = BrandMagenta
val ChartSuccess = BrandSuccess
val ChartWarning = BrandWarning
val ChartDanger = BrandDanger