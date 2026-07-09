package com.example.opensource.ui.dashboard

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.DirectionsWalk
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.opensource.ui.FitTrackViewModel
import com.example.opensource.ui.components.SectionHeader
import com.example.opensource.ui.navigation.Routes
import kotlin.math.roundToInt

// Color Palette - Premium fitness aesthetic
private object DashboardColors {
    val Primary = Color(0xFF166A5B)
    val Secondary = Color(0xFF2563A6)
    val Accent = Color(0xFF7A5C1E)
    val Success = Color(0xFF2E7D5B)
    val Warning = Color(0xFFB7791F)
    val Danger = Color(0xFFC2413A)
    val Dark = Color(0xFF14211E)
    val Surface = Color(0xFFF7FAF8)
}

// Bottom Navigation Item Data Model - RENAMED to avoid conflict with FitTrackApp
private data class BottomNavItem(
    val label: String,
    val filledIcon: ImageVector,
    val outlineIcon: ImageVector,
    val route: String
)

/**
 * Main Dashboard Screen with Bottom Navigation
 */
@Composable
fun DashboardScreen(
    viewModel: FitTrackViewModel,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    onToggleDarkMode: () -> Unit,
    isDarkMode: Boolean
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val todayProgress by viewModel.todayProgress.collectAsStateWithLifecycle()
    val workouts by viewModel.workouts.collectAsStateWithLifecycle()

    var selectedNavIndex by remember { mutableStateOf(0) }

    val navItems = listOf(
        BottomNavItem("Home", Icons.Filled.Home, Icons.Outlined.Home, Routes.DASHBOARD),
        BottomNavItem("Steps", Icons.Filled.DirectionsWalk, Icons.Outlined.DirectionsWalk, Routes.STEPS),
        BottomNavItem("Burn", Icons.Filled.LocalFireDepartment, Icons.Outlined.LocalFireDepartment, Routes.CALORIES),
        BottomNavItem("Train", Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, Routes.WORKOUTS),
        BottomNavItem("Profile", Icons.Filled.Person, Icons.Outlined.Person, Routes.PROFILE)
    )

    // Extract values with safe defaults
    val userName = currentUser?.fullName.orEmpty()
    val steps = todayProgress?.steps ?: 0
    val stepGoal = currentUser?.dailyStepGoal ?: 10000
    val waterGlasses = todayProgress?.waterGlasses ?: 0
    val waterGoal = currentUser?.dailyWaterGoal ?: 8
    val caloriesBurned = todayProgress?.caloriesBurned ?: 0
    val caloriesGoal = currentUser?.dailyCalorieGoal ?: 2000
    val workoutsThisWeek = workouts.size

    val weeklyCaloriesTrend = remember(caloriesBurned) {
        val base = caloriesBurned.coerceAtLeast(200)
        listOf(0.55f, 0.7f, 0.5f, 0.82f, 0.68f, 0.9f, 1f).map { it * base }
    }

    // Calculate progress
    val stepProgress = if (stepGoal > 0) (steps.toFloat() / stepGoal).coerceIn(0f, 1f) else 0f
    val waterMl = waterGlasses * 250
    val waterGoalMl = waterGoal * 250
    val waterProgress = if (waterGoalMl > 0) (waterMl.toFloat() / waterGoalMl).coerceIn(0f, 1f) else 0f
    val caloriesProgress = if (caloriesGoal > 0) (caloriesBurned.toFloat() / caloriesGoal).coerceIn(0f, 1f) else 0f

    // Animated values
    val animatedStepProgress by animateFloatAsState(
        targetValue = stepProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "step_progress"
    )
    val animatedWaterProgress by animateFloatAsState(
        targetValue = waterProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "water_progress"
    )
    val animatedCaloriesProgress by animateFloatAsState(
        targetValue = caloriesProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "calories_progress"
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "hero_card") {
                HeroCard(
                    userName = userName,
                    caloriesBurned = caloriesBurned,
                    caloriesGoal = caloriesGoal,
                    progress = animatedCaloriesProgress,
                    onSettingsClick = onToggleDarkMode,
                    onLogoutClick = onLogout
                )
            }

            item(key = "progress_rings") {
                TripleProgressCard(
                    steps = steps,
                    stepGoal = stepGoal,
                    stepProgress = animatedStepProgress,
                    water = waterGlasses,
                    waterGoal = waterGoal,
                    waterProgress = animatedWaterProgress,
                    workouts = workoutsThisWeek,
                    onStepsClick = {
                        selectedNavIndex = 1
                        onNavigate(Routes.STEPS)
                    },
                    onWaterClick = { onNavigate(Routes.WATER) },
                    onWorkoutClick = {
                        selectedNavIndex = 3
                        onNavigate(Routes.WORKOUTS)
                    }
                )
            }

            item(key = "weekly_trend") {
                WeeklyTrendCard(
                    data = weeklyCaloriesTrend,
                    color = DashboardColors.Accent
                )
            }

            item(key = "stats_grid") {
                StatsGridCard(
                    caloriesBurned = caloriesBurned,
                    waterMl = waterMl,
                    waterGoalMl = waterGoalMl
                )
            }

            item(key = "quick_actions_header") {
                SectionHeader(
                    title = "Quick Access",
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item(key = "quick_actions") {
                QuickActionsGrid(
                    onStepsClick = {
                        selectedNavIndex = 1
                        onNavigate(Routes.STEPS)
                    },
                    onCaloriesClick = {
                        selectedNavIndex = 2
                        onNavigate(Routes.CALORIES)
                    },
                    onWorkoutClick = {
                        selectedNavIndex = 3
                        onNavigate(Routes.WORKOUTS)
                    },
                    onProfileClick = {
                        selectedNavIndex = 4
                        onNavigate(Routes.PROFILE)
                    }
                )
            }

            item(key = "bottom_space") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/**
 * Hero Card - Bold eyebrow-lifted design, now anchored by a circular ring metric
 */
@Composable
private fun HeroCard(
    userName: String,
    caloriesBurned: Int,
    caloriesGoal: Int,
    progress: Float,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(28.dp),
                clip = false
            ),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = DashboardColors.Primary
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            DashboardColors.Primary,
                            DashboardColors.Dark
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp)
            ) {
                // Header with controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PERFORMANCE",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "Welcome back, ${userName.ifEmpty { "Athlete" }}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 22.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() },
                                    onClick = onSettingsClick
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Settings,
                                contentDescription = "Settings",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DashboardColors.Danger.copy(alpha = 0.9f))
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() },
                                    onClick = onLogoutClick
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "↪",
                                fontSize = 16.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Ring + big number side by side
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    CircularProgressRing(
                        progress = progress,
                        trackColor = Color.White.copy(alpha = 0.18f),
                        progressBrush = Brush.sweepGradient(
                            listOf(DashboardColors.Success, DashboardColors.Secondary, DashboardColors.Success)
                        ),
                        size = 96.dp,
                        strokeWidth = 10.dp
                    ) {
                        Text(
                            text = "${(progress * 100).roundToInt()}%",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }

                    Column {
                        Text(
                            text = "Energy Burned Today",
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            Text(
                                text = caloriesBurned.toString(),
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 44.sp
                            )
                            Text(
                                text = "kcal",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Text(
                            text = "of $caloriesGoal kcal goal",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }
    }
}

/**
 * Triple Progress Card - Steps, Water, Workouts
 */
@Composable
private fun TripleProgressCard(
    steps: Int,
    stepGoal: Int,
    stepProgress: Float,
    water: Int,
    waterGoal: Int,
    waterProgress: Float,
    workouts: Int,
    onStepsClick: () -> Unit = {},
    onWaterClick: () -> Unit = {},
    onWorkoutClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(20.dp),
                clip = false
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            RingMetric(
                label = "Steps",
                valueText = steps.toString(),
                progress = stepProgress,
                color = DashboardColors.Secondary,
                icon = Icons.Filled.DirectionsWalk,
                onClick = onStepsClick
            )
            RingMetric(
                label = "Hydration",
                valueText = "${water}/${waterGoal}",
                progress = waterProgress,
                color = DashboardColors.Secondary,
                icon = Icons.Filled.LocalFireDepartment,
                onClick = onWaterClick
            )
            RingMetric(
                label = "Workouts",
                valueText = workouts.toString(),
                progress = (workouts / 5f).coerceIn(0f, 1f),
                color = DashboardColors.Success,
                icon = Icons.Filled.FitnessCenter,
                onClick = onWorkoutClick
            )
        }
    }
}

/**
 * A single clickable ring metric
 */
@Composable
private fun RingMetric(
    label: String,
    valueText: String,
    progress: Float,
    color: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CircularProgressRing(
            progress = progress,
            trackColor = color.copy(alpha = 0.14f),
            progressBrush = Brush.sweepGradient(listOf(color.copy(alpha = 0.5f), color)),
            size = 68.dp,
            strokeWidth = 7.dp
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = valueText,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 14.sp
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp
        )
    }
}

/**
 * Reusable circular progress ring drawn with Canvas
 */
@Composable
private fun CircularProgressRing(
    progress: Float,
    trackColor: Color,
    progressBrush: Brush,
    size: androidx.compose.ui.unit.Dp,
    strokeWidth: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit = {}
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )
            drawArc(
                brush = progressBrush,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = stroke
            )
        }
        content()
    }
}

/**
 * Weekly Trend Card - smooth curved line chart
 */
@Composable
private fun WeeklyTrendCard(
    data: List<Float>,
    color: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                clip = false
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Weekly Trend",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Calories burned, last 7 days",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(color.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = color,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${data.last().roundToInt()} kcal",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = color,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            CurvedLineChart(
                data = data,
                color = color,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

/**
 * Smooth curved line chart drawn on Canvas
 */
@Composable
private fun CurvedLineChart(
    data: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animatable = remember { Animatable(0f) }
    LaunchedEffect(data) {
        animatable.snapTo(0f)
        animatable.animateTo(1f, animationSpec = tween(900, easing = LinearOutSlowInEasing))
    }

    Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas

        val maxVal = data.max()
        val minVal = data.min()
        val range = (maxVal - minVal).takeIf { it > 0f } ?: 1f
        val topPad = 12.dp.toPx()
        val bottomPad = 4.dp.toPx()
        val chartHeight = size.height - topPad - bottomPad
        val stepX = size.width / (data.size - 1)

        val points = data.mapIndexed { i, v ->
            val normalized = (v - minVal) / range
            Offset(
                x = i * stepX,
                y = topPad + chartHeight - (normalized * chartHeight)
            )
        }

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.size - 1) {
                val p0 = points[i]
                val p1 = points[i + 1]
                val midX = (p0.x + p1.x) / 2f
                cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
            }
        }

        val reveal = animatable.value

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, size.height)
            lineTo(points.first().x, size.height)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.28f * reveal), color.copy(alpha = 0f))
            )
        )

        drawPath(
            path = linePath,
            color = color.copy(alpha = reveal),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        points.forEachIndexed { i, p ->
            val isLast = i == points.lastIndex
            drawCircle(
                color = color.copy(alpha = reveal),
                radius = (if (isLast) 5.dp else 3.dp).toPx(),
                center = p
            )
            drawCircle(
                color = Color.White.copy(alpha = reveal),
                radius = (if (isLast) 2.5.dp else 1.5.dp).toPx(),
                center = p
            )
        }
    }
}

/**
 * Stats Grid - detailed metrics
 */
@Composable
private fun StatsGridCard(
    caloriesBurned: Int,
    waterMl: Int,
    waterGoalMl: Int
) {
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
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Today's Breakdown",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBoxWithSparkline(
                    title = "Energy",
                    value = caloriesBurned,
                    unit = "kcal",
                    goal = 2000,
                    sparkline = listOf(0.1f, 0.25f, 0.2f, 0.5f, 0.4f, 0.7f, 0.65f, 1f)
                        .map { it * caloriesBurned.coerceAtLeast(50) },
                    color = DashboardColors.Warning,
                    modifier = Modifier.weight(1f)
                )

                StatBoxWithSparkline(
                    title = "Hydration",
                    value = waterMl,
                    unit = "ml",
                    goal = waterGoalMl,
                    sparkline = listOf(0.2f, 0.2f, 0.45f, 0.45f, 0.7f, 0.7f, 1f)
                        .map { it * waterMl.coerceAtLeast(50) },
                    color = DashboardColors.Secondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Stat box with a mini curved sparkline
 */
@Composable
private fun StatBoxWithSparkline(
    title: String,
    value: Int,
    unit: String,
    goal: Int,
    sparkline: List<Float>,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.08f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            fontSize = 10.sp
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = color,
                fontSize = 20.sp
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }

        CurvedLineChart(
            data = sparkline,
            color = color,
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
        )

        Text(
            text = "Goal: $goal $unit",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            fontSize = 9.sp
        )
    }
}

/**
 * Quick Actions Grid - 2x2 layout with navigation
 */
@Composable
private fun QuickActionsGrid(
    onStepsClick: () -> Unit,
    onCaloriesClick: () -> Unit,
    onWorkoutClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionTile(
                icon = Icons.Filled.DirectionsWalk,
                label = "Steps Log",
                color = DashboardColors.Secondary,
                onClick = onStepsClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionTile(
                icon = Icons.Filled.LocalFireDepartment,
                label = "Calories",
                color = DashboardColors.Warning,
                onClick = onCaloriesClick,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuickActionTile(
                icon = Icons.Filled.FitnessCenter,
                label = "Workouts",
                color = DashboardColors.Success,
                onClick = onWorkoutClick,
                modifier = Modifier.weight(1f)
            )
            QuickActionTile(
                icon = Icons.Filled.Person,
                label = "Profile",
                color = DashboardColors.Primary,
                onClick = onProfileClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Quick Action Tile - Clean card matching dashboard design
 */
@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                fontSize = 10.sp
            )
        }
    }
}

/**
 * Bottom Navigation Bar - Premium styling with elevated design
 */
@Composable
private fun BottomNavigationBar(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit
) {
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 12.dp
    ) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = { onItemSelected(index) },
                icon = {
                    Icon(
                        imageVector = if (selectedIndex == index) item.filledIcon else item.outlineIcon,
                        contentDescription = item.label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selectedIndex == index) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 9.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DashboardColors.Primary,
                    selectedTextColor = DashboardColors.Primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    indicatorColor = DashboardColors.Primary.copy(alpha = 0.12f)
                ),
                alwaysShowLabel = true
            )
        }
    }
}
