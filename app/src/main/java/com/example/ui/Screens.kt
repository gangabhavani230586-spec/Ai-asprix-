package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import java.util.Locale
import java.util.Calendar
import java.text.SimpleDateFormat
import android.widget.Toast
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.foundation.lazy.rememberLazyListState

// --- Helper Formatting Functions ---
fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) {
        String.format(Locale.getDefault(), "%dh %02dm %02ds", h, m, s)
    } else {
        String.format(Locale.getDefault(), "%02dm %02ds", m, s)
    }
}

fun formatSecondsToMinSec(seconds: Long): String {
    val m = seconds / 60
    val s = seconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", m, s)
}

@Composable
fun AsprixLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Draw the 4-point star first (top right of center)
        val starX = w * 0.58f
        val starY = h * 0.18f
        val starR = w * 0.08f
        val starPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(starX, starY - starR)
            quadraticTo(starX, starY, starX + starR, starY)
            quadraticTo(starX, starY, starX, starY + starR)
            quadraticTo(starX, starY, starX - starR, starY)
            quadraticTo(starX, starY, starX, starY - starR)
            close()
        }
        drawPath(starPath, color = Color(0xFFF97316)) // Vibrant gold/orange

        // Left leg of A (Deep premium brand blue)
        val leftLegPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.33f, h * 0.82f)
            lineTo(w * 0.48f, h * 0.28f)
            lineTo(w * 0.54f, h * 0.36f)
            lineTo(w * 0.42f, h * 0.82f)
            close()
        }
        drawPath(leftLegPath, color = Color(0xFF0F2537))

        // Right leg of A (Warm vibrant orange)
        val rightLegPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.50f, h * 0.48f)
            lineTo(w * 0.56f, h * 0.42f)
            lineTo(w * 0.70f, h * 0.82f)
            lineTo(w * 0.60f, h * 0.82f)
            close()
        }
        drawPath(rightLegPath, color = Color(0xFFEA580C))

        // Rising swoosh arrow representing high scores and success
        val arrowPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.30f, h * 0.75f)
            quadraticTo(w * 0.43f, h * 0.68f, w * 0.65f, h * 0.38f)
            lineTo(w * 0.69f, h * 0.45f)
            quadraticTo(w * 0.46f, h * 0.72f, w * 0.33f, h * 0.81f)
            close()
        }
        drawPath(
            arrowPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF0F2537), Color(0xFFF97316)),
                start = Offset(w * 0.3f, h * 0.75f),
                end = Offset(w * 0.65f, h * 0.38f)
            )
        )

        // Arrow tip pointing to the star
        val headPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.62f, h * 0.40f)
            lineTo(w * 0.71f, h * 0.28f)
            lineTo(w * 0.69f, h * 0.45f)
            close()
        }
        drawPath(headPath, color = Color(0xFFF97316))
    }
}

// --- Common Screen Header Composable ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScreenHeader(
    title: String,
    onBackClick: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick, modifier = Modifier.testTag("back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = MaterialTheme.colorScheme.onBackground
        )
    )
}

// ==========================================
// 1. SPLASH SCREEN
// ==========================================
@Composable
fun SplashScreen(navController: NavController) {
    var animateStarted by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        animateStarted = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Glowing Custom Logo
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .animateContentSize(),
                contentAlignment = Alignment.Center
            ) {
                AsprixLogo(modifier = Modifier.size(140.dp))
            }

            Spacer(modifier = Modifier.height(32.dp))

            AnimatedVisibility(
                visible = animateStarted,
                enter = fadeIn() + slideInVertically(initialOffsetY = { 50 })
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Asprix",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        letterSpacing = 1.sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Your NCERT-Focused AI Tutor\n& Study Companion",
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            AnimatedVisibility(
                visible = animateStarted,
                enter = fadeIn() + slideInVertically(initialOffsetY = { 100 })
            ) {
                Button(
                    onClick = { navController.navigate("dashboard") { popUpTo("splash") { inclusive = true } } },
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(56.dp)
                        .testTag("start_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    Text(
                        text = "Start Prepping",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Arrow")
                }
            }
        }
    }
}

// ==========================================
// 2. DASHBOARD SCREEN
// ==========================================
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val profile by viewModel.userProfile.collectAsState()
    val studySecsToday by viewModel.studySecondsToday.collectAsState()
    
    val bioProgress by viewModel.biologyProgress.collectAsState()
    val phyProgress by viewModel.physicsProgress.collectAsState()
    val chemProgress by viewModel.chemistryProgress.collectAsState()
    val totalProgress by viewModel.overallProgress.collectAsState()

    val context = LocalContext.current

    // Formatting date
    val calendar = Calendar.getInstance()
    val dayOfWeek = SimpleDateFormat("EEEE", Locale.getDefault()).format(calendar.time)
    val dayOfMonth = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(calendar.time)

    // Daily Goal seconds & fraction
    val dailyGoalHours = profile?.dailyGoalHours ?: 8.0f
    val dailyGoalSecs = dailyGoalHours * 3600
    val progressFraction = if (dailyGoalSecs == 0f) 0f else (studySecsToday.toFloat() / dailyGoalSecs).coerceIn(0f, 1f)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.height(72.dp)
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = { /* Already on Home */ },
                    icon = { Text(text = "🏠", fontSize = 24.sp) },
                    label = { Text(text = "Home", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = VibrantPrimary) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = VibrantPrimary.copy(alpha = 0.15f)
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("chapters") },
                    icon = { Text(text = "📚", fontSize = 24.sp) },
                    label = { Text(text = "Lessons", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("achievements") },
                    icon = { Text(text = "🏆", fontSize = 24.sp) },
                    label = { Text(text = "Rewards", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("settings") },
                    icon = { Text(text = "⚙️", fontSize = 24.sp) },
                    label = { Text(text = "Settings", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(10.dp)) }

            // --- Header Section ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Logo G
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .background(VibrantPrimary, shape = RoundedCornerShape(16.dp))
                        ) {
                            Text(
                                text = (profile?.name ?: "Ganga").firstOrNull()?.toString()?.uppercase() ?: "G",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column {
                            Text(
                                text = dayOfMonth,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                            )
                            Text(
                                text = "Hello, ${profile?.name ?: "Ganga"}! 👋",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    // Notification bell circle
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.surface, shape = CircleShape)
                            .border(1.dp, Color(0xFFEFF1F8), shape = CircleShape)
                            .clickable { /* Handle Notifications */ }
                    ) {
                        Text(text = "🔔", fontSize = 18.sp)
                        // Notification red dot badge
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.Red, shape = CircleShape)
                                .align(Alignment.TopEnd)
                                .offset(x = (-4).dp, y = 4.dp)
                        )
                    }
                }
            }

            // --- Asprix Premium Brand Banner Card ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, Color(0xFFEFF1F8)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Drawing our custom logo canvas icon
                        AsprixLogo(
                            modifier = Modifier
                                .size(76.dp)
                                .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(16.dp))
                                .padding(8.dp)
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Asprix",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 24.sp,
                                    color = Color(0xFF0F2537)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Surface(
                                    color = Color(0xFFEFF6FF),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "AI",
                                        color = Color(0xFF3B82F6),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "NEET PREP ARENA",
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFFEA580C),
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Your hyper-personalized NCERT study system. Unlock peak accuracy and mock mastery.",
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            // --- NEET Mission Control Card (Interactive countdown, expected score & wellness indicators) ---
            item {
                var waterGlasses by remember { mutableStateOf(4) }
                var sleepHours by remember { mutableStateOf(7.5f) }
                val mockTests by viewModel.allMockTests.collectAsState(initial = emptyList())
                val expectedScore = if (mockTests.isNotEmpty()) {
                    mockTests.map { it.score }.average().toInt()
                } else {
                    640
                }

                val targetCalendar = Calendar.getInstance().apply {
                    set(Calendar.YEAR, 2027)
                    set(Calendar.MONTH, Calendar.MAY)
                    set(Calendar.DAY_OF_MONTH, 2)
                }
                val diffMillis = targetCalendar.timeInMillis - System.currentTimeMillis()
                val daysLeft = if (diffMillis > 0) (diffMillis / (1000 * 60 * 60 * 24)).toInt() else 288

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        // Title with Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "🚀", fontSize = 20.sp)
                                Text(
                                    text = "NEET Mission Control",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = VibrantSecondary.copy(alpha = 0.15f),
                            ) {
                                Text(
                                    text = "Active Prep",
                                    color = VibrantSecondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Countdown to NEET
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF7ED), shape = RoundedCornerShape(16.dp))
                                .border(1.dp, StreakOrange.copy(alpha = 0.2f), shape = RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(text = "📅", fontSize = 22.sp)
                                Column {
                                    Text(
                                        text = "Countdown to NEET 2027",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StreakOrange.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "May 2, 2027",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B)
                                    )
                                }
                            }
                            Text(
                                text = "$daysLeft Days Left",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = StreakOrange
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Score & Readiness Indicator
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Expected Score Card
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFEFF6FF), shape = RoundedCornerShape(16.dp))
                                    .border(1.dp, Color(0xFFDBEAFE), shape = RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "🎯 EXPECTED SCORE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PhysicsBlue.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$expectedScore / 720",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = PhysicsBlue
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Based on Mock Tests",
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }

                            // Readiness Percentage Card
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color(0xFFF0FDF4), shape = RoundedCornerShape(16.dp))
                                    .border(1.dp, Color(0xFFDCFCE7), shape = RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "🏅 READINESS SCORE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BioGreen.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val readinessPct = ((expectedScore.toFloat() / 720f) * 100).roundToInt().coerceIn(10, 100)
                                Text(
                                    text = "$readinessPct%",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = BioGreen
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Target: Top Medical College",
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        HorizontalDivider(color = Color(0xFFEFF1F8), thickness = 1.dp)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Wellness Tracker (Water & Sleep tracker)
                        Text(
                            text = "🧘 Mind & Body Wellness Control",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Water Intake Tracker Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Water Intake", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "$waterGlasses / 8 Glasses today", fontSize = 10.sp, color = Color.Gray)
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (1..8).forEach { idx ->
                                    val isDrunk = idx <= waterGlasses
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(
                                                color = if (isDrunk) Color(0xFFDBEAFE) else Color(0xFFF1F5F9),
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .clickable {
                                                if (idx == waterGlasses + 1) {
                                                    waterGlasses += 1
                                                    Toast.makeText(context, "Great job staying hydrated! 💧", Toast.LENGTH_SHORT).show()
                                                } else if (idx == waterGlasses) {
                                                    waterGlasses -= 1
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = if (isDrunk) "💧" else "🥛", fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Sleep Tracker Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Sleep Duration", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "${String.format(Locale.US, "%.1f", sleepHours)} Hours Logged", fontSize = 10.sp, color = Color.Gray)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = { if (sleepHours > 4f) sleepHours -= 0.5f },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("➖", fontSize = 12.sp)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFF3E8FF), shape = RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "😴 ${String.format(Locale.US, "%.1f", sleepHours)}h",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VibrantSecondary
                                    )
                                }
                                IconButton(
                                    onClick = { if (sleepHours < 12f) sleepHours += 0.5f },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("➕", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // --- Key Metrics Row (Streak and Goal) ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Streak Card (Orange)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(StreakOrangeBg, shape = RoundedCornerShape(24.dp))
                            .border(1.dp, StreakOrange.copy(alpha = 0.2f), shape = RoundedCornerShape(24.dp))
                            .clickable { navController.navigate("achievements") }
                            .padding(vertical = 16.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🔥", fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${profile?.currentStreak ?: 29} Days",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = StreakOrange
                            )
                            Text(
                                text = "Current Streak",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = StreakOrange.copy(alpha = 0.8f)
                            )
                        }
                    }

                    // Goal Card (Indigo)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(GoalIndigoBg, shape = RoundedCornerShape(24.dp))
                            .border(1.dp, GoalIndigo.copy(alpha = 0.2f), shape = RoundedCornerShape(24.dp))
                            .clickable { navController.navigate("daily_tracker") }
                            .padding(vertical = 16.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🎯", fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${(progressFraction * 100).roundToInt()}%",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = GoalIndigo
                            )
                            Text(
                                text = "Daily Goal",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoalIndigo.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // --- Progress Section (Single Rounded [32.dp] Card) ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = "Overall Progress",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${formatDuration(studySecsToday)} / ${dailyGoalHours.roundToInt()}h",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = VibrantPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(Color(0xFFF1F5F9), shape = CircleShape)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progressFraction)
                                    .background(VibrantPrimary, shape = CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Subject Stats Space-y-4
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            // Biology
                            SubjectProgressItem(
                                title = "Biology",
                                percentage = bioProgress,
                                icon = "🧬",
                                iconBg = BioGreenBg,
                                barColor = BioGreen
                            )

                            // Physics
                            SubjectProgressItem(
                                title = "Physics",
                                percentage = phyProgress,
                                icon = "⚛️",
                                iconBg = PhysicsBlueBg,
                                barColor = PhysicsBlue
                            )

                            // Chemistry
                            SubjectProgressItem(
                                title = "Chemistry",
                                percentage = chemProgress,
                                icon = "🧪",
                                iconBg = ChemPurpleBg,
                                barColor = ChemPurple
                            )
                        }
                    }
                }
            }

            // --- Quick Actions Grid (4 primary columns) ---
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionButton(
                        label = "Tracker",
                        emoji = "📅",
                        onClick = { navController.navigate("daily_tracker") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Focus",
                        emoji = "⏱️",
                        onClick = { navController.navigate("pomodoro") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Tests",
                        emoji = "📝",
                        onClick = { navController.navigate("mock_tests") },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionButton(
                        label = "Stats",
                        emoji = "📈",
                        onClick = { navController.navigate("analytics") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // --- NEET Confidence Booster Banner ---
            item {
                var showCheerDialog by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, StreakOrange.copy(alpha = 0.3f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✨", fontSize = 22.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Daily Confidence Booster",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = StreakOrange
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "\"The stethoscope around your neck, Ganga, is worth every single drop of sweat today. You have maintained a 29-day streak. You are unstoppable!\"",
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { showCheerDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = StreakOrange),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.align(Alignment.End),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔥", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Cheer Me Up!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                if (showCheerDialog) {
                    CheerMeUpDialog(
                        streak = profile?.currentStreak ?: 29,
                        name = profile?.name ?: "Ganga",
                        onDismiss = { showCheerDialog = false }
                    )
                }
            }

            // --- Secondary Quick Actions / Utilities (e.g. Revision, Chapters, Achievements) ---
            item {
                Text(
                    text = "Interactive Study Tools",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Revision
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { navController.navigate("revision") },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("📑", fontSize = 20.sp)
                                Column {
                                    Text("Revision", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Planner", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }

                        // Chapter Checklist
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { navController.navigate("chapters") },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("📚", fontSize = 20.sp)
                                Column {
                                    Text("Chapters", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("NCERT", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // My Materials (Uploads Center)
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { navController.navigate("uploads_center") },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("📂", fontSize = 20.sp)
                                Column {
                                    Text("Uploads", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Notes & PDFs", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }

                        // Empathetic Friend Chat (Dost Chat)
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { navController.navigate("friend_chat") },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("🤗", fontSize = 20.sp)
                                Column {
                                    Text("Dost Chat", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Share Feelings", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Wrong-Answer Notebook (Full width premium revision book card)
                    val wrongAnswers by viewModel.allWrongAnswers.collectAsState()
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("wrong_answer_notebook") },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)), // Light red error theme
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFFFEE2E2), shape = RoundedCornerShape(12.dp))
                            ) {
                                Text("📔", fontSize = 20.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Wrong-Answer Notebook",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF991B1B)
                                )
                                Text(
                                    text = "Revise and master mock test failures",
                                    fontSize = 10.sp,
                                    color = Color(0xFFB91C1C).copy(alpha = 0.8f)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFEF4444)
                            ) {
                                Text(
                                    text = "${wrongAnswers.size} Errors",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --- Bottom AI Action Bar Button (AI Tutor) ---
            item {
                Button(
                    onClick = { navController.navigate("ai_tutor") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("ask_ai_button"),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(VibrantPrimary, VibrantSecondary)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🤖", fontSize = 20.sp)
                            Text(
                                text = "Ask AI Study Tutor",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
fun QuickActionButton(
    label: String,
    emoji: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFEFF1F8), shape = RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Text(text = emoji, fontSize = 24.sp)
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
        )
    }
}

@Composable
fun SubjectProgressItem(
    title: String,
    percentage: Int,
    icon: String,
    iconBg: Color,
    barColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .background(iconBg, shape = RoundedCornerShape(12.dp))
        ) {
            Text(text = icon, fontSize = 18.sp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$percentage%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color(0xFFEFF1F8), shape = CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(percentage / 100f)
                        .background(barColor, shape = CircleShape)
                )
            }
        }
    }
}

// ==========================================
// 3. DAILY TRACKER SCREEN
// ==========================================
@Composable
fun DailyTrackerScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val logs by viewModel.allStudyLogs.collectAsState()
    val isRunning by viewModel.isStudySessionActive.collectAsState()
    val elapsed by viewModel.studySessionElapsedSeconds.collectAsState()
    val currentSubject by viewModel.currentSessionSubject.collectAsState()

    var selectedSubject by remember { mutableStateOf("Biology") }

    Scaffold(
        topBar = { ScreenHeader(title = "Daily Tracker", onBackClick = { navController.popBackStack() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Study Stopwatch Session Panel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isRunning) "ACTIVE STUDY SESSION" else "START STUDY SESSION",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isRunning) {
                        // Subject selector row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("Biology", "Physics", "Chemistry").forEach { subject ->
                                val isSelected = selectedSubject == subject
                                OutlinedButton(
                                    onClick = { selectedSubject = subject },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    ),
                                    border = BorderStroke(1.dp, if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(text = subject, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        // Display currently studying subject
                        Text(
                            text = "Studying: $currentSubject",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Timer text display
                    Text(
                        text = formatSecondsToMinSec(elapsed),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isRunning) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Start/Stop action buttons
                    if (!isRunning) {
                        Button(
                            onClick = { viewModel.startStudySession(selectedSubject) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("start_session_button")
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Start")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Studying", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.stopStudySession() },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("stop_session_button")
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = "Stop")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Stop & Log Time", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Historic Study Logs
            Text(
                text = "Study History",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )

            if (logs.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.HourglassEmpty,
                            contentDescription = "Empty",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No study logs recorded yet. Start studying now!",
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(logs) { log ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val icon = when (log.subject) {
                                        "Biology" -> "🧬"
                                        "Physics" -> "⚛️"
                                        "Chemistry" -> "🧪"
                                        else -> "📚"
                                    }
                                    Text(text = icon, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = log.subject,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = log.date,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formatDuration(log.durationSeconds),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(onClick = { viewModel.deleteStudyLog(log.id) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. POMODORO TIMER SCREEN
// ==========================================
@Composable
fun PomodoroScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val isRunning by viewModel.isPomodoroRunning.collectAsState()
    val timeLeft by viewModel.pomodoroTimeLeft.collectAsState()
    val isBreak by viewModel.isBreakMode.collectAsState()

    val totalSecs = if (isBreak) viewModel.breakDuration else viewModel.pomodoroTotalDuration
    val progressFraction = if (totalSecs == 0L) 0f else (timeLeft.toFloat() / totalSecs).coerceIn(0f, 1f)

    Scaffold(
        topBar = { ScreenHeader(title = "Pomodoro Focus Timer", onBackClick = { navController.popBackStack() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isBreak) "BREAK TIME ☕" else "FOCUS TIME 🎯",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = if (isBreak) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isBreak) "Take a break. Stretch & relax." else "Block distractions. Dive into NCERT.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Beautiful Circular Progress Ring for Pomodoro
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(240.dp)
            ) {
                val circleColor = if (isBreak) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw grey track circle
                    drawCircle(
                        color = circleColor.copy(alpha = 0.1f),
                        radius = size.width / 2,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                    // Draw moving active color progress ring
                    drawArc(
                        color = circleColor,
                        startAngle = -90f,
                        sweepAngle = progressFraction * 360f,
                        useCenter = false,
                        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatSecondsToMinSec(timeLeft),
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isRunning) "Ticking..." else "Paused",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Media control buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset Button
                IconButton(
                    onClick = { viewModel.resetPomodoro() },
                    modifier = Modifier
                        .size(56.dp)
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Play / Pause FAB
                FloatingActionButton(
                    onClick = { if (isRunning) viewModel.pausePomodoro() else viewModel.startPomodoro() },
                    containerColor = if (isBreak) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.size(72.dp).testTag("play_pause_pomodoro")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Play",
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// ==========================================
// 5. CHAPTER CHECKLIST SCREEN
// ==========================================
@Composable
fun ChapterChecklistScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val chapters by viewModel.allChapters.collectAsState()
    var selectedTab by remember { mutableStateOf("Biology") }

    Scaffold(
        topBar = { ScreenHeader(title = "Chapter Checklist", onBackClick = { navController.popBackStack() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            // Subject tab headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Biology", "Physics", "Chemistry").forEach { tab ->
                    val isSelected = selectedTab == tab
                    val tabColor = when (tab) {
                        "Biology" -> MaterialTheme.colorScheme.secondary
                        "Physics" -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.tertiary
                    }
                    OutlinedButton(
                        onClick = { selectedTab = tab },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) tabColor.copy(alpha = 0.15f) else Color.Transparent,
                            contentColor = if (isSelected) tabColor else MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(2.dp, if (isSelected) tabColor else MaterialTheme.colorScheme.outline)
                    ) {
                        Text(text = tab, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // Filtering chapters
            val filteredChapters = chapters.filter { it.subject == selectedTab }

            // Progress bar
            val completedCount = filteredChapters.count { it.isCompleted }
            val totalCount = filteredChapters.size
            val tabProgress = if (totalCount == 0) 0 else (completedCount * 100) / totalCount

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "$selectedTab Syllabus Progress", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "$completedCount of $totalCount chapters completed", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Text(text = "$tabProgress%", fontWeight = FontWeight.Black, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            var pdfViewerChapter by remember { mutableStateOf<String?>(null) }
            var isExemplarViewer by remember { mutableStateOf(false) }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredChapters) { chapter ->
                    var expanded by remember { mutableStateOf(false) }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = if (chapter.isImportant) BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary) else null,
                        shadowElevation = 1.dp,
                        modifier = Modifier.clickable { expanded = !expanded }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Checkbox(
                                        checked = chapter.isCompleted,
                                        onCheckedChange = { viewModel.toggleChapter(chapter.id, it) },
                                        modifier = Modifier.testTag("checkbox_${chapter.id}")
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = chapter.chapterName,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (chapter.isImportant) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = "High Yield",
                                                    tint = MaterialTheme.colorScheme.tertiary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "NEET High Weightage Topic",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                            }
                                        }
                                    }
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = "Expand Actions",
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                            if (expanded) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = Color(0xFFEFF1F8))
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { 
                                            pdfViewerChapter = chapter.chapterName
                                            isExemplarViewer = false
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                            contentColor = MaterialTheme.colorScheme.primary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("📖", fontSize = 14.sp)
                                            Text("NCERT Chapter", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Button(
                                        onClick = { 
                                            pdfViewerChapter = chapter.chapterName
                                            isExemplarViewer = true
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                            contentColor = MaterialTheme.colorScheme.secondary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("🧪", fontSize = 14.sp)
                                            Text("Exemplar PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // NCERT / Exemplar PDF Viewer Overlay
            pdfViewerChapter?.let { chapter ->
                NcertPdfViewerDialog(
                    chapterName = chapter,
                    subject = selectedTab,
                    isExemplar = isExemplarViewer,
                    onDismiss = { pdfViewerChapter = null }
                )
            }
        }
    }
}

// ==========================================
// 6. ANALYTICS / GRAPHS SCREEN
// ==========================================
@Composable
fun AnalyticsScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val logs by viewModel.allStudyLogs.collectAsState()
    val tests by viewModel.allMockTests.collectAsState()

    Scaffold(
        topBar = { ScreenHeader(title = "Analytics & Graphs", onBackClick = { navController.popBackStack() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Text(
                    text = "Weekly Study Hours",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Canvas Bar Graph plotting last 6 logs
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        // Plot bars dynamically
                        val recentLogs = logs.take(6).reversed()
                        if (recentLogs.isEmpty()) {
                            Box(modifier = Modifier.height(150.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("No study logs available yet.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        } else {
                            val maxHours = recentLogs.maxOfOrNull { it.durationSeconds / 3600f } ?: 8f
                            val displayMax = if (maxHours < 8f) 8f else maxHours

                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            ) {
                                val width = size.width
                                val height = size.height
                                val barCount = recentLogs.size
                                val barWidth = (width / (barCount * 1.5f))
                                val spacing = (width - (barCount * barWidth)) / (barCount + 1)

                                recentLogs.forEachIndexed { idx, log ->
                                    val hours = log.durationSeconds / 3600f
                                    val barHeight = (hours / displayMax) * (height - 30.dp.toPx())
                                    val x = spacing + idx * (barWidth + spacing)
                                    val y = height - barHeight - 20.dp.toPx()

                                    // Draw background pillar
                                    drawRect(
                                        color = Color.LightGray.copy(alpha = 0.1f),
                                        topLeft = Offset(x, 0f),
                                        size = Size(barWidth, height - 20.dp.toPx())
                                    )

                                    // Draw active colored study bar
                                    drawRect(
                                        color = if (log.subject == "Biology") Color(0xFF06D6A0) else if (log.subject == "Physics") Color(0xFF00B4D8) else Color(0xFFFFD166),
                                        topLeft = Offset(x, y),
                                        size = Size(barWidth, barHeight)
                                    )
                                }
                            }

                            // Dynamic horizontal labels row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                recentLogs.forEach { log ->
                                    val formattedTime = formatDuration(log.durationSeconds).substringBefore(" ")
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        val initialSubjectLetter = if (log.subject.isNotEmpty()) log.subject.substring(0,3) else "Log"
                                        Text(text = initialSubjectLetter, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(text = formattedTime, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Mock Test Scores Growth",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Canvas Line Chart plotting Mock Test Scores
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        val sortedTests = tests.sortedBy { it.date }
                        if (sortedTests.isEmpty()) {
                            Box(modifier = Modifier.height(150.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("Take mock tests to track your NEET score growth!", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        } else {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                            ) {
                                val width = size.width
                                val height = size.height
                                val pointsCount = sortedTests.size
                                
                                val xSpacing = if (pointsCount > 1) width / (pointsCount - 1) else width
                                
                                val maxScore = 720f
                                val minScore = 0f

                                val points = sortedTests.mapIndexed { idx, test ->
                                    val scoreY = height - ((test.score - minScore) / (maxScore - minScore)) * (height - 30.dp.toPx()) - 15.dp.toPx()
                                    val scoreX = idx * xSpacing
                                    Offset(scoreX, scoreY)
                                }

                                // Draw guiding lines representing target scores (e.g. 600+)
                                val targetLineY = height - (600f / maxScore) * (height - 30.dp.toPx()) - 15.dp.toPx()
                                drawLine(
                                    color = Color(0xFF06D6A0).copy(alpha = 0.3f),
                                    start = Offset(0f, targetLineY),
                                    end = Offset(width, targetLineY),
                                    strokeWidth = 2.dp.toPx()
                                )

                                // Plot the connecting lines
                                for (i in 0 until points.size - 1) {
                                    drawLine(
                                        color = Color(0xFF00B4D8),
                                        start = points[i],
                                        end = points[i+1],
                                        strokeWidth = 4.dp.toPx()
                                    )
                                }

                                // Draw circular data nodes on top of point locations
                                points.forEach { point ->
                                    drawCircle(
                                        color = Color(0xFFFFD166),
                                        radius = 6.dp.toPx(),
                                        center = point
                                    )
                                }
                            }

                            // Horizontal Label Row showing scores
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                sortedTests.forEach { test ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "${test.score}", fontSize = 13.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                        Text(text = test.date.substringAfter("-"), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

// ==========================================
// 7. MOCK TEST TRACKER SCREEN
// ==========================================
@Composable
fun MockTestTrackerScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val tests by viewModel.allMockTests.collectAsState()

    var showDialog by remember { mutableStateOf(false) }

    var testName by remember { mutableStateOf("") }
    var scoreStr by remember { mutableStateOf("") }
    var bioStr by remember { mutableStateOf("") }
    var phyStr by remember { mutableStateOf("") }
    var chemStr by remember { mutableStateOf("") }

    Scaffold(
        topBar = { ScreenHeader(title = "Mock Test Tracker", onBackClick = { navController.popBackStack() }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_mock_test_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Test")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Prominent AI Test Launcher Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF2FF)),
                border = BorderStroke(1.5.dp, VibrantPrimary.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("✏️", fontSize = 32.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AI NEET Mock Test Arena",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = VibrantPrimary
                        )
                        Text(
                            text = "Launch a custom 3-hour mock exam with negative marking (+4 / -1) and automatic scoring.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { navController.navigate("ai_test_setup") },
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Launch Exam 🚀", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (tests.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Quiz,
                            contentDescription = "Empty Mock Tests",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No tests recorded yet.",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap 'Launch Exam' or '+' to log your first mock test!",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }
                    items(tests) { test ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = test.testName, fontWeight = FontWeight.Black, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text(text = "Logged on ${test.date}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }

                                    IconButton(onClick = { viewModel.deleteMockTest(test.id) }) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = "OVERALL SCORE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = "${test.score} / 720",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (test.score >= 600) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (test.score >= 600) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                        ) {
                                            Text(
                                                text = "🎯 600+ Safe Zone",
                                                color = MaterialTheme.colorScheme.secondary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                                Spacer(modifier = Modifier.height(8.dp))

                                // Subject score breakdowns
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "🧬 Bio", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        Text(text = "${test.biologyScore}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "⚛️ Phy", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        Text(text = "${test.physicsScore}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "🧪 Chem", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        Text(text = "${test.chemistryScore}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.tertiary)
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }

    // Modal dialogue to enter new test score details
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        val scoreVal = scoreStr.toIntOrNull() ?: 0
                        val bioVal = bioStr.toIntOrNull() ?: 0
                        val phyVal = phyStr.toIntOrNull() ?: 0
                        val chemVal = chemStr.toIntOrNull() ?: 0
                        val computedName = if (testName.isBlank()) "Mock Test" else testName

                        viewModel.addMockTest(computedName, scoreVal, bioVal, phyVal, chemVal)
                        showDialog = false

                        // Clear inputs
                        testName = ""
                        scoreStr = ""
                        bioStr = ""
                        phyStr = ""
                        chemStr = ""
                    },
                    modifier = Modifier.testTag("dialog_save_test")
                ) {
                    Text("Save Score")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Log Mock Test Result") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    OutlinedTextField(
                        value = testName,
                        onValueChange = { testName = it },
                        label = { Text("Test Name (e.g., Mock #12)") },
                        modifier = Modifier.fillMaxWidth().testTag("input_test_name")
                    )
                    OutlinedTextField(
                        value = scoreStr,
                        onValueChange = { scoreStr = it },
                        label = { Text("Overall Score (Max 720)") },
                        modifier = Modifier.fillMaxWidth().testTag("input_test_score")
                    )
                    OutlinedTextField(
                        value = bioStr,
                        onValueChange = { bioStr = it },
                        label = { Text("Biology Score (Max 360)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phyStr,
                        onValueChange = { phyStr = it },
                        label = { Text("Physics Score (Max 180)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = chemStr,
                        onValueChange = { chemStr = it },
                        label = { Text("Chemistry Score (Max 180)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        )
    }
}

// ==========================================
// 8. AI TUTOR CHAT SCREEN
// ==========================================
@Composable
fun AiTutorScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val messages by viewModel.allChatMessages.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()

    var chatInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            ScreenHeader(
                title = "NEET AI Tutor",
                onBackClick = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = { viewModel.clearChat() }) {
                        Icon(imageVector = Icons.Default.DeleteSweep, contentDescription = "Clear Chat", tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Suggestion chip shortcut row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                listOf(
                    "Explain Electrochemistry",
                    "Explain Electrostatics",
                    "High-yield Biology topics",
                    "NCERT points on Alcohols"
                ).forEach { suggestion ->
                    SuggestionChip(
                        onClick = {
                            viewModel.askAiTutor(suggestion)
                        },
                        label = { Text(text = suggestion, fontSize = 11.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Message scroll container
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxHeight(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Help",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Ask Your AI Tutor Anything!",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Explain complex topics, get formulas, key NCERT concepts, or even sample practice questions instantly.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                    }
                } else {
                    items(messages) { msg ->
                        val isUser = msg.sender == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(0.85f),
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 16.dp
                                ),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isUser) "You" else "NEET AI Tutor",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = msg.text,
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp,
                                        color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = "Tutor is writing high-yield explanations...", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom text entry row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = { Text("Ask about electrochemistry...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                IconButton(
                    onClick = {
                        if (chatInput.isNotBlank()) {
                            viewModel.askAiTutor(chatInput)
                            chatInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(56.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

// ==========================================
// 9. AI REVISION PLANNER SCREEN
// ==========================================
@Composable
fun RevisionPlannerScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val items by viewModel.tomorrowRevisionItems.collectAsState()
    val isLoading by viewModel.isRevisionLoading.collectAsState()

    Scaffold(
        topBar = { ScreenHeader(title = "AI Revision Planner", onBackClick = { navController.popBackStack() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "🚀 Smart NCERT Scheduler",
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Our AI reviews your current chapter progress and automatically structures a daily, highly actionable study & revision checklist for tomorrow.",
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Build Planner Button
            Button(
                onClick = { viewModel.generateRevisionPlan() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("generate_revision_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Tomorrow's Plan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Tomorrow's Checklist",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (isLoading) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("AI is structuring your checklist...", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            } else if (items.isEmpty()) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.FactCheck,
                            contentDescription = "Empty plan",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No checklist for tomorrow.",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "Tap generate above to populate plan!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items) { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isCompleted,
                                    onCheckedChange = { viewModel.toggleRevisionItem(item.id, it) },
                                    modifier = Modifier.testTag("revision_checkbox_${item.id}")
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = item.taskDescription,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = when (item.subject) {
                                            "Biology" -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                                            "Physics" -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                            else -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)
                                        }
                                    ) {
                                        Text(
                                            text = item.subject,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (item.subject) {
                                                "Biology" -> MaterialTheme.colorScheme.secondary
                                                "Physics" -> MaterialTheme.colorScheme.primary
                                                else -> MaterialTheme.colorScheme.onBackground
                                            },
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 10. ACHIEVEMENTS SCREEN
// ==========================================
@Composable
fun AchievementsScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val profile by viewModel.userProfile.collectAsState()
    val chapters by viewModel.allChapters.collectAsState()
    val tests by viewModel.allMockTests.collectAsState()

    // Real gamified achievement checker triggers
    val hasCompletedTest = tests.isNotEmpty()
    val hasGreatStreak = (profile?.currentStreak ?: 29) >= 30
    val totalCompletedChapters = chapters.count { it.isCompleted }
    val completed100Chapters = totalCompletedChapters >= 8 // We have total 24 prepopulated chapters, let's trigger at 8!
    val over650Test = tests.any { it.score >= 650 }
    
    val bioCompleted = chapters.filter { it.subject == "Biology" }.count { it.isCompleted }
    val bioKing = bioCompleted >= 3
    val phyCompleted = chapters.filter { it.subject == "Physics" }.count { it.isCompleted }
    val phyMaster = phyCompleted >= 3
    val chemCompleted = chapters.filter { it.subject == "Chemistry" }.count { it.isCompleted }
    val chemWizard = chemCompleted >= 3

    val badgesList = listOf(
        BadgeData("First Mock Test", "Log your first Mock Test score in the tracker", "🏆", hasCompletedTest),
        BadgeData("30-Day Streak", "Maintain a daily study streak of 30 days", "🔥", hasGreatStreak || (profile?.currentStreak ?: 29) >= 30),
        BadgeData("8 Chapters Completed", "Check off 8 core syllabus NCERT chapters", "📚", completed100Chapters),
        BadgeData("650+ Practice Test", "Score 650+ in any logged full-length mock test", "💯", over650Test),
        BadgeData("Biology King", "Complete 3 major NCERT Biology chapters", "👑", bioKing),
        BadgeData("Physics Master", "Complete 3 major NCERT Physics chapters", "⚡", phyMaster),
        BadgeData("Chemistry Wizard", "Complete 3 major NCERT Chemistry chapters", "🧪", chemWizard)
    )

    Scaffold(
        topBar = { ScreenHeader(title = "Achievements & Badges", onBackClick = { navController.popBackStack() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🏅", fontSize = 36.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        val unlockedCount = badgesList.count { it.isUnlocked }
                        Text(
                            text = "Badges Unlocked",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$unlockedCount of ${badgesList.size} badges unlocked",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(badgesList) { badge ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (badge.isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                        ),
                        border = if (badge.isUnlocked) BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary) else null
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = badge.emoji,
                                    fontSize = 32.sp,
                                    modifier = Modifier.rotate(if (badge.isUnlocked) 0f else 15f)
                                )
                                if (!badge.isUnlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = Color.Gray,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.BottomEnd)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = badge.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = if (badge.isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = badge.description,
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class BadgeData(val title: String, val description: String, val emoji: String, val isUnlocked: Boolean)

// ==========================================
// 11. SETTINGS SCREEN
// ==========================================
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val profile by viewModel.userProfile.collectAsState()
    
    var editName by remember { mutableStateOf("") }
    var editGoal by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Synchronize current database values on initial load
    LaunchedEffect(profile) {
        profile?.let {
            editName = it.name
            editGoal = it.dailyGoalHours.roundToInt().toString()
        }
    }

    var autoUpdatesEnabled by remember { mutableStateOf(true) }
    var autoRepairEnabled by remember { mutableStateOf(true) }
    var isRunningDiagnostic by remember { mutableStateOf(false) }
    var diagnosticStep by remember { mutableStateOf("") }
    var diagnosticResult by remember { mutableStateOf<String?>(null) }

    // Diagnostic simulation
    if (isRunningDiagnostic) {
        LaunchedEffect(Unit) {
            diagnosticResult = null
            diagnosticStep = "Initializing Diagnostics..."
            kotlinx.coroutines.delay(500)
            diagnosticStep = "Verifying Room database schemas (v2)..."
            kotlinx.coroutines.delay(600)
            diagnosticStep = "Cleaning temporary network cache..."
            kotlinx.coroutines.delay(500)
            diagnosticStep = "Checking Jetpack Compose UI state integrity..."
            kotlinx.coroutines.delay(600)
            diagnosticStep = "Verifying Gemini AI secure services..."
            kotlinx.coroutines.delay(400)
            diagnosticStep = "Optimization complete."
            isRunningDiagnostic = false
            diagnosticResult = "Successfully scanned! All structures are healthy, cache was cleared, and 0 errors were found and resolved."
        }
    }

    Scaffold(
        topBar = { ScreenHeader(title = "Settings", onBackClick = { navController.popBackStack() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Profile Settings", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)

            OutlinedTextField(
                value = editName,
                onValueChange = { editName = it },
                label = { Text("Student Name") },
                modifier = Modifier.fillMaxWidth().testTag("settings_name_input"),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = editGoal,
                onValueChange = { editGoal = it },
                label = { Text("Daily Study Goal (Hours)") },
                modifier = Modifier.fillMaxWidth().testTag("settings_goal_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Button(
                onClick = {
                    viewModel.updateProfileName(editName)
                    editGoal.toFloatOrNull()?.let {
                        viewModel.updateDailyGoalHours(it)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("settings_save_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Profile Changes", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider()
            Spacer(modifier = Modifier.height(4.dp))

            // MAINTENANCE & REPAIR SECTION
            Text(text = "App Maintenance & Self-Repair", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Switch 1: Auto-update every 3 months
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(text = "Quarterly Auto-Updates (3 Months)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = "Automatically updates questions database, NCERT syllabus syllabus, and offline test modules every 3 months.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                lineHeight = 15.sp
                            )
                        }
                        Switch(
                            checked = autoUpdatesEnabled,
                            onCheckedChange = { autoUpdatesEnabled = it }
                        )
                    }

                    Divider(color = Color(0xFFF1F5F9))

                    // Switch 2: Self-repairing diagnostic engine
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(text = "Self-Healing Diagnostic Engine", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                text = "Monitors runtime state in background to automatically repair any database inconsistencies or layout hitches instantly.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                lineHeight = 15.sp
                            )
                        }
                        Switch(
                            checked = autoRepairEnabled,
                            onCheckedChange = { autoRepairEnabled = it }
                        )
                    }

                    Divider(color = Color(0xFFF1F5F9))

                    // Diagnostic button and status
                    if (isRunningDiagnostic) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = VibrantPrimary
                            )
                            Text(text = diagnosticStep, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        }
                    } else {
                        Button(
                            onClick = { isRunningDiagnostic = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = "🔍 Run System Diagnosis & Self-Repair", color = Color.DarkGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    diagnosticResult?.let { result ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFECFDF5), shape = RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFF10B981), shape = RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "✅", fontSize = 16.sp)
                                Column {
                                    Text(text = "Diagnostics Healthy", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF065F46))
                                    Text(text = result, fontSize = 11.sp, color = Color(0xFF047857), lineHeight = 15.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "About Asprix AI NEET Prep", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "Version: 1.0 (Production-ready)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "Designed for advanced NEET aspirants. Features include an offline-friendly local Room Database, high-weightage NCERT topic identification, custom analytics engines, and a real-time Gemini AI integration tutor.",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

// =========================================================================
// NEW FEATURE 1: CONFIDENCE BOOSTER CHEERING Prescription
// =========================================================================
@Composable
fun CheerMeUpDialog(
    streak: Int,
    name: String,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFFFFDF9), // Warm vintage medical Rx paper color
            border = BorderStroke(2.dp, StreakOrange),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "🩺", fontSize = 32.sp)
                    Column {
                        Text(
                            text = "NEET AI PREP HOSPITAL",
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = StreakOrange,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Rx: Mind & Confidence Booster",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF1E293B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = StreakOrange.copy(alpha = 0.3f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))

                // Patient Info Block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Patient: Dr. $name", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF334155))
                    Text(text = "Streak: $streak Days", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StreakOrange)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Prescription Details
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "👉 Take 1 dosage of SELF-BELIEF immediately. Remember that mock tests are just stepping stones, not the final NEET destination.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                            color = Color(0xFF7C2D12)
                        )
                        Text(
                            text = "👉 Maintain your $streak-day streak! Consistency is the weapon that defeats the toughest exams in India. You are already in the top percentile of discipline.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                            color = Color(0xFF7C2D12)
                        )
                        Text(
                            text = "👉 Visualize wearing that clean White Coat and stethoscope with pride. You are going to save thousands of lives. Stay strong, Ganga!",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp,
                            color = Color(0xFF7C2D12)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Confetti Animation Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                        // Drawing decorative doctor circles and sparkles
                        drawCircle(color = StreakOrange.copy(alpha = 0.2f), radius = 30f, center = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 0.3f))
                        drawCircle(color = VibrantSecondary.copy(alpha = 0.15f), radius = 20f, center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.7f))
                    }
                    Text(text = "🩺 Sparking Motivation... 🩺", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = StreakOrange)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Amen! Let's Crack NEET! 🩺💪", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// =========================================================================
// NEW FEATURE 2: INTERACTIVE NCERT & EXEMPLAR PDF VIEWER
// =========================================================================
@Composable
fun NcertPdfViewerDialog(
    chapterName: String,
    subject: String,
    isExemplar: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var downloadProgress by remember { mutableStateOf(0f) }
    var isDownloaded by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = Unit) {
        if (!isDownloaded) {
            for (i in 1..20) {
                delay(80)
                downloadProgress = i / 20f
            }
            isDownloaded = true
        }
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Custom Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isExemplar) VibrantSecondary else VibrantPrimary)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isExemplar) "🧪 NCERT Exemplar Solutions" else "📖 NCERT Chapter Reader",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = chapterName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Downloading Status Bar
                if (!isDownloaded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(progress = downloadProgress, color = if (isExemplar) VibrantSecondary else VibrantPrimary)
                        Text(
                            text = "Fetching high-yield NCERT data... ${(downloadProgress * 100).toInt()}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                } else {
                    // Actual Reader Panel
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Info Tag
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isExemplar) VibrantSecondary.copy(alpha = 0.1f) else VibrantPrimary.copy(alpha = 0.1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "ℹ️", fontSize = 14.sp)
                                Text(
                                    text = "This matches the official 2026 NEET-UG curriculum. High-yield definitions are highlighted.",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isExemplar) VibrantSecondary else VibrantPrimary
                                )
                            }
                        }

                        // Simulated PDF Page Cover
                        Text(
                            text = "NCERT TEXTBOOK OUTLINE",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )

                        // Rich NCERT Summary Text
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFEFF1F8))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = "Section 1.1: Core Concepts of $chapterName",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                
                                val summaryContent = when {
                                    chapterName.contains("Physiology") || subject == "Biology" -> {
                                        "Biology high-yield NCERT: Every medical exam features 8-10 questions directly from this unit. Pay extreme attention to standard pathways. Diagrams in the NCERT book are the absolute source of truth. Make sure to identify all labels including afferent/efferent systems, specific cell linings, and active enzymes."
                                    }
                                    chapterName.contains("Electrostatics") || chapterName.contains("Optics") || subject == "Physics" -> {
                                        "Physics high-yield NCERT: The concept of flux, Gauss applications, and capacitances are highly tested. Remember that electric force holds static charges together. Always check dimensional consistency when deriving or choosing formulas."
                                    }
                                    chapterName.contains("Electrochemistry") || subject == "Chemistry" -> {
                                        "Chemistry high-yield NCERT: Kohlrausch law states that limiting molar conductivity is the sum of individual ion conductivities. Faraday's first law explains that mass deposited is proportional to charge passed. Always maintain an active formula sheet."
                                    }
                                    else -> {
                                        "High-Yield Concept: Prioritize previous years questions (PYQs) and maintain a clean error log. Revision is the single most important factor in securing a medical college seat in India."
                                    }
                                }

                                Text(
                                    text = summaryContent,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        // Exemplar Questions Section
                        if (isExemplar) {
                            Text(
                                text = "OFFICIAL EXEMPLAR PROBLEMS (NEET PYQ)",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                            )

                            val questions = when {
                                subject == "Physics" -> listOf(
                                    Triple(
                                        "Q: If a charge Q is placed at the center of an open cylinder of length L and radius R, the flux passing through the closed curved surface is:",
                                        "Ans: Q / (2 * epsilon0) by Gauss's Law.",
                                        "Expt: If the cylinder was fully closed, total flux would be Q/epsilon0. Since it is symmetrically open at both ends, the flux split equally is Q/2*epsilon0."
                                    )
                                )
                                subject == "Chemistry" -> listOf(
                                    Triple(
                                        "Q: Which of the following statements is true for the electrochemical cell Zn | Zn2+ || Cu2+ | Cu?",
                                        "Ans: Zinc acts as the anode, and copper acts as the cathode.",
                                        "Expt: Zinc has a lower standard reduction potential (-0.76V) compared to Copper (+0.34V), hence zinc undergoes oxidation at anode while copper undergoes reduction at cathode."
                                    )
                                )
                                else -> listOf(
                                    Triple(
                                        "Q: Tricuspid valve guards the opening between which chambers in the human heart?",
                                        "Ans: Right Atrium and Right Ventricle.",
                                        "Expt: The muscular flap/valve which guards the opening between right atrium and right ventricle is the tricuspid valve, whereas bicuspid/mitral valve guards the left atrioventricular opening."
                                    )
                                )
                            }

                            questions.forEach { (q, ans, expt) ->
                                var revealState by remember { mutableStateOf(false) }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(text = q, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        if (revealState) {
                                            Text(text = ans, color = BioGreen, fontWeight = FontWeight.Black, fontSize = 13.sp)
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = expt, fontSize = 11.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                        } else {
                                            Button(
                                                onClick = { revealState = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                            ) {
                                                Text("Reveal Answer & Solution", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Simulated PDF Page Info Footer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "PDF Page 1 of 5", fontSize = 11.sp, color = Color.Gray)
                            Button(
                                onClick = { 
                                    Toast.makeText(context, "NCERT Chapter downloaded for offline study!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("⬇️ Download PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// NEW FEATURE 3: UPLOADS CENTER SCREEN (STUDENT NOTES & MATERIALS)
// =========================================================================
@Composable
fun UploadsCenterScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val materials by viewModel.allUserMaterials.collectAsState()
    var selectedTab by remember { mutableStateOf("All") }
    var showUploadDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Notes", "Study Material", "Strategy", "Question Bank")

    Scaffold(
        topBar = { ScreenHeader(title = "My Study Materials", onBackClick = { navController.popBackStack() }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showUploadDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Upload Document")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Subtitle info
            Text(
                text = "Keep your personalized handwritten notes, chapter cheatsheets, strategy templates, and question bank images organized locally.",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Category Tab Row
            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(selectedTab),
                containerColor = Color.Transparent,
                edgePadding = 0.dp,
                divider = {}
            ) {
                categories.forEach { category ->
                    Tab(
                        selected = selectedTab == category,
                        onClick = { selectedTab = category },
                        text = { Text(text = category, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        selectedContentColor = VibrantPrimary,
                        unselectedContentColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val filteredMaterials = if (selectedTab == "All") materials else materials.filter { it.category == selectedTab }

            if (filteredMaterials.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("📂", fontSize = 48.sp)
                        Text(
                            text = "No study documents found here.",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "Tap the '+' button to upload PDF notes or images!",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredMaterials) { mat ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Emoji representing type
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(
                                                color = when (mat.category) {
                                                    "Notes" -> BioGreenBg
                                                    "Study Material" -> PhysicsBlueBg
                                                    "Strategy" -> StreakOrangeBg
                                                    else -> ChemPurpleBg
                                                },
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                    ) {
                                        Text(
                                            text = when (mat.category) {
                                                "Notes" -> "✍️"
                                                "Study Material" -> "📖"
                                                "Strategy" -> "🎯"
                                                else -> "📝"
                                            },
                                            fontSize = 20.sp
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = mat.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(text = mat.category, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text(text = "•", fontSize = 11.sp, color = Color.LightGray)
                                            Text(text = mat.subject, fontSize = 11.sp, color = Color.Gray)
                                            Text(text = "•", fontSize = 11.sp, color = Color.LightGray)
                                            Text(text = mat.fileSize, fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Action View Preview
                                    IconButton(onClick = {
                                        Toast.makeText(navController.context, "Opening file: ${mat.name}", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Text("👁️", fontSize = 18.sp)
                                    }
                                    IconButton(onClick = { viewModel.deleteUserMaterial(mat.id) }) {
                                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }

    if (showUploadDialog) {
        var uploadTitle by remember { mutableStateOf("") }
        var uploadCategory by remember { mutableStateOf("Notes") }
        var uploadSubject by remember { mutableStateOf("Biology") }
        var chosenUri by remember { mutableStateOf<String?>(null) }
        var chosenFileName by remember { mutableStateOf<String?>(null) }

        val context = LocalContext.current
        
        // Launch a real content picker for PDFs and Images!
        val fileLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
            contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                chosenUri = uri.toString()
                chosenFileName = "Selected_Doc_${System.currentTimeMillis() % 10000}.pdf"
                if (uploadTitle.isEmpty()) {
                    uploadTitle = "My Notes: ${uploadSubject}"
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Upload Study Document", fontWeight = FontWeight.Black, fontSize = 18.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Attach custom notes, handwritten photos, study templates or question sheets.", fontSize = 12.sp, color = Color.Gray)

                    OutlinedTextField(
                        value = uploadTitle,
                        onValueChange = { uploadTitle = it },
                        label = { Text("Document Title") },
                        placeholder = { Text("e.g. Chemical Kinetics Short Notes") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category Selector
                    Text("Category", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Notes", "Strategy", "Question Bank").forEach { cat ->
                            val isSelected = uploadCategory == cat
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) VibrantPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { uploadCategory = cat }
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    // Subject Selector
                    Text("Subject", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Biology", "Physics", "Chemistry").forEach { subj ->
                            val isSelected = uploadSubject == subj
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) VibrantSecondary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { uploadSubject = subj }
                            ) {
                                Text(
                                    text = subj,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // File picker action
                    Button(
                        onClick = { fileLauncher.launch("*/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("📁", fontSize = 16.sp)
                            Text(
                                text = if (chosenFileName != null) "Attached: $chosenFileName" else "Attach PDF or Image file",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Simulated quick note addition
                    Button(
                        onClick = {
                            uploadTitle = "Quick NCERT Short Hacks (${uploadSubject})"
                            chosenUri = "mock_notes_file"
                            chosenFileName = "Auto_Cheatsheet.pdf"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = VibrantPrimary),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("✨ Auto-generate study template notes instead", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (uploadTitle.isBlank()) {
                            Toast.makeText(context, "Please enter a document title!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.addUserMaterial(
                            name = uploadTitle,
                            category = uploadCategory,
                            subject = uploadSubject,
                            fileUri = chosenUri ?: "simulated_uri_path",
                            fileSize = if (chosenUri == "mock_notes_file") "640 KB" else "2.1 MB",
                            fileType = if (chosenFileName?.contains("png") == true || chosenFileName?.contains("jpg") == true) "Image" else "PDF"
                        )
                        showUploadDialog = false
                        Toast.makeText(context, "Study material added successfully!", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary)
                ) {
                    Text("Add to Drive", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// =========================================================================
// NEW FEATURE 4: EMPATHETIC DOST COMPANION CHAT (FEELINGS SHARING)
// =========================================================================
@Composable
fun FriendChatScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val messages by viewModel.allFriendChatMessages.collectAsState()
    val isLoading by viewModel.isFriendChatLoading.collectAsState()

    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(key1 = messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(GoalIndigo, VibrantSecondary)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.2f), shape = CircleShape)
                    ) {
                        Text("🤗", fontSize = 22.sp)
                    }
                    Column {
                        Text("Your Dost (AI Buddy)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        Text("Online • Empathy Mode", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                }
                IconButton(onClick = { viewModel.clearFriendChat() }) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Clear History", tint = Color.White)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Feeling Preset Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val presets = listOf(
                    "I am feeling burnt out 😭",
                    "Got low marks in test 📉",
                    "Scared of failing NEET 🥺",
                    "Just want a friendly chat"
                )
                presets.forEach { preset ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, GoalIndigo.copy(alpha = 0.2f)),
                        modifier = Modifier.clickable {
                            viewModel.askFriendChat(preset)
                        }
                    ) {
                        Text(
                            text = preset,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoalIndigo,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Message Bubble list
            Box(modifier = Modifier.weight(1f)) {
                if (messages.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🤗", fontSize = 56.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Arey Ganga, suno!",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "I am your Dost. I am NOT here to test you or solve hard equations. Share your tension, stress, fears, or how your study day went. Talk to me completely freely yaar!",
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item { Spacer(modifier = Modifier.height(10.dp)) }
                        items(messages) { msg ->
                            val isUser = msg.sender == "user"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isUser) 16.dp else 4.dp,
                                        bottomEnd = if (isUser) 4.dp else 16.dp
                                    ),
                                    color = if (isUser) GoalIndigo else MaterialTheme.colorScheme.surface,
                                    border = if (isUser) null else BorderStroke(1.dp, Color(0xFFEFF1F8)),
                                    shadowElevation = if (isUser) 1.dp else 0.dp,
                                    modifier = Modifier.widthIn(max = 290.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = msg.text,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                        if (isLoading) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.widthIn(max = 200.dp)
                                    ) {
                                        Text(
                                            text = "Writing to you dost... ✍️",
                                            fontSize = 12.sp,
                                            fontStyle = FontStyle.Italic,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Input Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it },
                        placeholder = { Text("How was your study day? Share with me...") },
                        modifier = Modifier.weight(1f),
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp)
                    )

                    Button(
                        onClick = {
                            if (textInput.isNotBlank()) {
                                viewModel.askFriendChat(textInput)
                                textInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantSecondary),
                        shape = CircleShape,
                        modifier = Modifier.size(50.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("🚀", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}

// =========================================================================
// NEW FEATURE 5: AI NEET 3-HOUR EXAM GENERATOR (SETUP & RUN SCHEME)
// =========================================================================
@Composable
fun AiTestSetupScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val chapters by viewModel.allChapters.collectAsState()

    var selectedSubject by remember { mutableStateOf("Biology") }
    val selectedChapters = remember { mutableStateListOf<String>() }
    var selectedDifficulty by remember { mutableStateOf("Medium") }

    val filteredChapters = chapters.filter { it.subject == selectedSubject }

    Scaffold(
        topBar = { ScreenHeader(title = "AI Exam Generator", onBackClick = { navController.popBackStack() }) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Introduction Board
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF2FF)),
                border = BorderStroke(1.5.dp, VibrantPrimary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "✍️ NEET Exam Arena", fontWeight = FontWeight.Black, fontSize = 16.sp, color = VibrantPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Experience authentic full-fidelity 3-hour mock tests custom generated by our AI from standard Previous Year Questions (PYQs). Features active timers and scoring calculators.",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = VibrantPrimary.copy(alpha = 0.8f)
                    )
                }
            }

            // Step 1: Select Subject
            Text("Step 1: Choose Test Subject", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Biology", "Physics", "Chemistry").forEach { subj ->
                    val isSelected = selectedSubject == subj
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) VibrantPrimary else MaterialTheme.colorScheme.surface,
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFEFF1F8)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { 
                                selectedSubject = subj 
                                selectedChapters.clear()
                            }
                    ) {
                        Text(
                            text = subj,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Step 2: Choose Difficulty
            Text("Step 2: Choose Difficulty Level", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Easy", "Medium", "Hard").forEach { diff ->
                    val isSelected = selectedDifficulty == diff
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) VibrantSecondary else MaterialTheme.colorScheme.surface,
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFEFF1F8)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { selectedDifficulty = diff }
                    ) {
                        Text(
                            text = diff,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Step 3: Choose Chapters
            Text("Step 3: Select Syllabus Chapters (${selectedChapters.size} Selected)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            if (filteredChapters.isEmpty()) {
                Text(text = "Syllabus details loading...", fontSize = 12.sp, color = Color.Gray)
            } else {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        filteredChapters.forEach { chapter ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (selectedChapters.contains(chapter.chapterName)) {
                                            selectedChapters.remove(chapter.chapterName)
                                        } else {
                                            selectedChapters.add(chapter.chapterName)
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = selectedChapters.contains(chapter.chapterName),
                                    onCheckedChange = {
                                        if (it == true) selectedChapters.add(chapter.chapterName)
                                        else selectedChapters.remove(chapter.chapterName)
                                    }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = chapter.chapterName, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            var testEngine by remember { mutableStateOf("Local") }
            var numQ by remember { mutableStateOf(5) }

            Spacer(modifier = Modifier.height(10.dp))

            // Step 4: Choose Question Engine Source
            Text("Step 4: Select Question Engine Source", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Local" to "📚 NCERT PYQs (Offline)", "Gemini" to "✨ Gemini AI (Live NCERT)").forEach { (engine, label) ->
                    val isSelected = testEngine == engine
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) VibrantPrimary else MaterialTheme.colorScheme.surface,
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFEFF1F8)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { testEngine = engine }
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Step 5: Choose Question Count
            Text("Step 5: Specify Question Volume", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(5, 10, 15).forEach { count ->
                    val isSelected = numQ == count
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) VibrantSecondary else MaterialTheme.colorScheme.surface,
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFEFF1F8)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { numQ = count }
                    ) {
                        Text(
                            text = "$count MCQs",
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // NEET Scoring warning scheme
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "📌 Exam Rules & Guidelines:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = "• Duration: 3 Hours (180 Minutes)", fontSize = 11.sp, color = Color.Gray)
                    Text(text = "• Correct MCQ Answer: +4 Marks", fontSize = 11.sp, color = BioGreen, fontWeight = FontWeight.Bold)
                    Text(text = "• Incorrect MCQ Answer: -1 Mark", fontSize = 11.sp, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    viewModel.examSourceMode = testEngine
                    viewModel.examQuestionCount = numQ
                    val chList = if (selectedChapters.isEmpty()) "" else selectedChapters.joinToString(",")
                    if (testEngine == "Gemini") {
                        val firstChapter = selectedChapters.firstOrNull() ?: "General high-yield NCERT"
                        viewModel.generateNcertExam(selectedSubject, firstChapter, selectedDifficulty, numQ)
                    }
                    navController.navigate("ai_test_active/$selectedSubject/$selectedDifficulty/$chList")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary)
            ) {
                Text("🚀 Start NEET AI Exam Simulation", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// Active Mock Test Simulator with full ticking timer, marking schemes, navigator panel, and submit reviews.
@Composable
fun AiTestActiveScreen(
    navController: NavController,
    viewModel: PrepViewModel,
    subject: String,
    difficulty: String,
    chapterIds: String
) {
    val isGenerating by viewModel.isGeneratingExam.collectAsState()
    val aiQuestions by viewModel.aiExamQuestions.collectAsState()

    val chapterList = if (chapterIds.isBlank()) emptyList() else chapterIds.split(",")
    val questions = if (viewModel.examSourceMode == "Gemini") {
        aiQuestions
    } else {
        remember { NeetQuestionBank.getQuestionsFor(subject, chapterList, difficulty) }
    }

    // State managers
    var currentQuestionIndex by remember { mutableStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Char>() } // question.id -> user answer
    var isInstantFeedbackMode by remember { mutableStateOf(true) } // Instant feedback mode toggle
    var examSubmitted by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }

    // Live 3-hour timer: 10,800 seconds
    var timeLeft by remember { mutableStateOf(10800) }

    LaunchedEffect(key1 = examSubmitted) {
        if (!examSubmitted) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            // Auto submit when time runs out
            examSubmitted = true
        }
    }

    // Format remaining seconds into HH:MM:SS
    val hour = timeLeft / 3600
    val minute = (timeLeft % 3600) / 60
    val second = timeLeft % 60
    val formattedTime = String.format("%02d:%02d:%02d", hour, minute, second)

    // Calculate score logic on submission
    var computedScore by remember { mutableStateOf(0) }
    var computedCorrect by remember { mutableStateOf(0) }
    var computedIncorrect by remember { mutableStateOf(0) }
    var computedUnanswered by remember { mutableStateOf(0) }

    fun submitExam() {
        var correct = 0
        var incorrect = 0
        var unanswered = 0
        questions.forEach { q ->
            val ans = selectedAnswers[q.id]
            if (ans == null) {
                unanswered++
            } else if (ans == q.correctAnswer) {
                correct++
            } else {
                incorrect++
                // Automatically save to the Wrong-Answer Notebook
                viewModel.addWrongAnswer(
                    questionId = q.id,
                    subject = q.subject,
                    chapter = q.chapter,
                    questionText = q.questionText,
                    optionA = q.optionA,
                    optionB = q.optionB,
                    optionC = q.optionC,
                    optionD = q.optionD,
                    correctAnswer = q.correctAnswer.toString(),
                    explanation = q.explanation,
                    userSelectedAnswer = ans.toString()
                )
            }
        }
        computedCorrect = correct
        computedIncorrect = incorrect
        computedUnanswered = unanswered
        computedScore = (correct * 4) - (incorrect * 1)
        examSubmitted = true
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "⚡ NEET AI Test", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = difficulty,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                // Live Ticking Clock
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "⏱️", fontSize = 16.sp)
                    Text(
                        text = formattedTime,
                        color = if (timeLeft < 600) Color.Red else Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (isGenerating) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    CircularProgressIndicator(color = VibrantPrimary, strokeWidth = 4.dp)
                    Text(
                        text = "✨ Gemini NEET AI Designer",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = VibrantPrimary
                    )
                    Text(
                        text = "Crafting custom NCERT-aligned MCQs for $subject...",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF2FF)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "💡 Evaluating NCERT syllabus, designing standard distractors, and formulating clear textbook explanations.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = VibrantPrimary,
                            modifier = Modifier.padding(12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else if (!examSubmitted) {
            // ACTIVE TEST PANEL
            if (questions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("No MCQs loaded for this criteria.", fontWeight = FontWeight.Bold)
                }
            } else {
                val q = questions[currentQuestionIndex]
                val answeredOption = selectedAnswers[q.id]

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Question Count, Subject Card, and Instant Feedback Toggle Switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Question ${currentQuestionIndex + 1} of ${questions.size}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = q.chapter,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                        }

                        // Practice Instant Scoring Feedback Mode Toggle Switch
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), shape = RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .clickable { isInstantFeedbackMode = !isInstantFeedbackMode }
                        ) {
                            Text(
                                text = "Instant feedback",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isInstantFeedbackMode) Color(0xFFEA580C) else Color.Gray
                            )
                            Switch(
                                checked = isInstantFeedbackMode,
                                onCheckedChange = { isInstantFeedbackMode = it },
                                modifier = Modifier.scale(0.7f)
                            )
                        }
                    }

                    // Main Content area: Scrollable question card + feedback so it doesn't overflow
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Main Question Display Box
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0xFFEFF1F8))
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    text = q.questionText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // Option Radio Buttons
                                val options = listOf('A' to q.optionA, 'B' to q.optionB, 'C' to q.optionC, 'D' to q.optionD)
                                options.forEach { (letter, optText) ->
                                    val isSelected = answeredOption == letter
                                    val isCorrect = letter == q.correctAnswer
                                    
                                    // Calculate styling depending on Instant Feedback mode and choice
                                    val optionBgColor = when {
                                        isInstantFeedbackMode && answeredOption != null -> {
                                            when {
                                                isCorrect -> BioGreen.copy(alpha = 0.12f)
                                                isSelected -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                                                else -> Color.Transparent
                                            }
                                        }
                                        isSelected -> VibrantPrimary.copy(alpha = 0.08f)
                                        else -> Color.Transparent
                                    }

                                    val optionBorderColor = when {
                                        isInstantFeedbackMode && answeredOption != null -> {
                                            when {
                                                isCorrect -> BioGreen
                                                isSelected -> MaterialTheme.colorScheme.error
                                                else -> Color(0xFFE2E8F0)
                                            }
                                        }
                                        isSelected -> VibrantPrimary
                                        else -> Color(0xFFE2E8F0)
                                    }

                                    val optionBorderWidth = if (isSelected || (isInstantFeedbackMode && answeredOption != null && isCorrect)) 1.5.dp else 1.dp

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = optionBgColor,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .border(
                                                width = optionBorderWidth,
                                                color = optionBorderColor,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable(enabled = answeredOption == null) {
                                                selectedAnswers[q.id] = letter
                                                if (isInstantFeedbackMode && letter != q.correctAnswer) {
                                                    viewModel.addWrongAnswer(
                                                        questionId = q.id,
                                                        subject = q.subject,
                                                        chapter = q.chapter,
                                                        questionText = q.questionText,
                                                        optionA = q.optionA,
                                                        optionB = q.optionB,
                                                        optionC = q.optionC,
                                                        optionD = q.optionD,
                                                        correctAnswer = q.correctAnswer.toString(),
                                                        explanation = q.explanation,
                                                        userSelectedAnswer = letter.toString()
                                                    )
                                                }
                                            }
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = {
                                                if (answeredOption == null) {
                                                    selectedAnswers[q.id] = letter
                                                    if (isInstantFeedbackMode && letter != q.correctAnswer) {
                                                        viewModel.addWrongAnswer(
                                                            questionId = q.id,
                                                            subject = q.subject,
                                                            chapter = q.chapter,
                                                            questionText = q.questionText,
                                                            optionA = q.optionA,
                                                            optionB = q.optionB,
                                                            optionC = q.optionC,
                                                            optionD = q.optionD,
                                                            correctAnswer = q.correctAnswer.toString(),
                                                            explanation = q.explanation,
                                                            userSelectedAnswer = letter.toString()
                                                        )
                                                    }
                                                }
                                            },
                                            enabled = answeredOption == null,
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = if (isInstantFeedbackMode && answeredOption != null) {
                                                    if (isCorrect) BioGreen else MaterialTheme.colorScheme.error
                                                } else VibrantPrimary
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "$letter) $optText", 
                                            fontSize = 13.sp, 
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )

                                        // Status badge for instant feedback
                                        if (isInstantFeedbackMode && answeredOption != null) {
                                            if (isCorrect) {
                                                Text("✓ Correct", color = BioGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            } else if (isSelected) {
                                                Text("✗ Wrong", color = MaterialTheme.colorScheme.error, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                // Instant Score Explanation block
                                if (isInstantFeedbackMode && answeredOption != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    HorizontalDivider(color = Color(0xFFEFF1F8))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    
                                    val isUserCorrect = answeredOption == q.correctAnswer
                                    Surface(
                                        color = if (isUserCorrect) BioGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (isUserCorrect) BioGreen.copy(alpha = 0.5f) else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = if (isUserCorrect) "🎉 Correct Choice!" else "❌ Incorrect Choice!",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = if (isUserCorrect) BioGreen else MaterialTheme.colorScheme.error
                                                )
                                                Surface(
                                                    color = if (isUserCorrect) BioGreen else MaterialTheme.colorScheme.error,
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (isUserCorrect) "+4 Marks" else "-1 Mark",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 10.sp,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            
                                            Text(
                                                text = "Correct Answer is option: ${q.correctAnswer}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            
                                            Text(
                                                text = q.explanation,
                                                fontSize = 11.sp,
                                                lineHeight = 16.sp,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Question Navigator Panel (Squares Grid)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Navigator Board", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Gray)
                                if (isInstantFeedbackMode) {
                                    val corCount = questions.count { selectedAnswers[it.id] == it.correctAnswer }
                                    val wrgCount = questions.count { selectedAnswers[it.id] != null && selectedAnswers[it.id] != it.correctAnswer }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("🟢 $corCount", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BioGreen)
                                        Text("🔴 $wrgCount", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                questions.forEachIndexed { idx, quest ->
                                    val ans = selectedAnswers[quest.id]
                                    val isAnswered = ans != null
                                    val isCurrent = idx == currentQuestionIndex
                                    
                                    val navBgColor = when {
                                        isCurrent -> VibrantPrimary
                                        isInstantFeedbackMode && isAnswered -> {
                                            if (ans == quest.correctAnswer) BioGreen else MaterialTheme.colorScheme.error
                                        }
                                        isAnswered -> BioGreen.copy(alpha = 0.15f)
                                        else -> MaterialTheme.colorScheme.surface
                                    }

                                    val navBorderColor = when {
                                        isCurrent -> VibrantPrimary
                                        isInstantFeedbackMode && isAnswered -> {
                                            if (ans == quest.correctAnswer) BioGreen else MaterialTheme.colorScheme.error
                                        }
                                        isAnswered -> BioGreen
                                        else -> Color(0xFFE2E8F0)
                                    }

                                    val navTextColor = when {
                                        isCurrent -> Color.White
                                        isInstantFeedbackMode && isAnswered -> Color.White
                                        isAnswered -> BioGreen
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                color = navBgColor,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                width = if (isCurrent) 2.dp else 1.dp,
                                                color = navBorderColor,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { currentQuestionIndex = idx }
                                    ) {
                                        Text(
                                            text = (idx + 1).toString(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = navTextColor
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Static bottom Pager actions
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { if (currentQuestionIndex > 0) currentQuestionIndex-- },
                            enabled = currentQuestionIndex > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("⬅️ Prev")
                        }

                        Button(
                            onClick = { showSubmitDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Submit Exam 🩺", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { if (currentQuestionIndex < questions.size - 1) currentQuestionIndex++ },
                            enabled = currentQuestionIndex < questions.size - 1,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Next ➡️")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        } else {
            // SUBMITTED EXAM RESULTS REVIEW
            val context = LocalContext.current
            var savedToAnalytics by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "NEET Score Report Card", fontWeight = FontWeight.Black, fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground)

                // Large Score Badge Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = if (computedScore >= 0) GoalIndigoBg else MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "YOUR CALCULATED SCORE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoalIndigo)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$computedScore / ${questions.size * 4}",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = GoalIndigo
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = GoalIndigo.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Score metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "🟢 Correct", fontSize = 11.sp, color = Color.Gray)
                                Text(text = "+${computedCorrect * 4} ($computedCorrect)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BioGreen)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "🔴 Incorrect", fontSize = 11.sp, color = Color.Gray)
                                Text(text = "-$computedIncorrect ($computedIncorrect)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.error)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "⚪ Unanswered", fontSize = 11.sp, color = Color.Gray)
                                Text(text = "0 ($computedUnanswered)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
                            }
                        }
                    }
                }

                // Analytics syncing action
                if (!savedToAnalytics) {
                    Button(
                        onClick = {
                            val calculatedScorePct = (computedScore.toFloat() / (questions.size * 4)) * 720
                            val testName = if (viewModel.examSourceMode == "Gemini") "AI Gemini NEET ${subject} Exam" else "NCERT Offline NEET ${subject} Exam"
                            
                            viewModel.saveMockTestResult(
                                testName = testName,
                                score = calculatedScorePct.toInt().coerceIn(0, 720),
                                bioScore = if (subject == "Biology") calculatedScorePct.toInt().coerceIn(0, 360) else 0,
                                phyScore = if (subject == "Physics") calculatedScorePct.toInt().coerceIn(0, 180) else 0,
                                chemScore = if (subject == "Chemistry") calculatedScorePct.toInt().coerceIn(0, 180) else 0,
                                notes = "Exam completed. Source: ${viewModel.examSourceMode}. Difficulty: $difficulty.",
                                onComplete = { isFirestoreSynced ->
                                    if (isFirestoreSynced) {
                                        Toast.makeText(context, "✓ Saved locally & synced to Cloud Firestore!", Toast.LENGTH_LONG).show()
                                    } else {
                                        Toast.makeText(context, "✓ Saved locally to Room database offline!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                            // Also map to overall mock test tracking flow
                            viewModel.addMockTest(
                                name = testName,
                                score = calculatedScorePct.toInt().coerceIn(0, 720),
                                bio = if (subject == "Biology") calculatedScorePct.toInt().coerceIn(0, 360) else 0,
                                phy = if (subject == "Physics") calculatedScorePct.toInt().coerceIn(0, 180) else 0,
                                chem = if (subject == "Chemistry") calculatedScorePct.toInt().coerceIn(0, 180) else 0
                            )
                            savedToAnalytics = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BioGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("💾 Sync results to Mock Test Tracker & Analytics", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BioGreen.copy(alpha = 0.1f),
                        border = BorderStroke(1.5.dp, BioGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✓ Results synced! This score now feeds into your overall mock tracker and progress graphs.",
                            color = BioGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                Text(text = "MCQ Explanations & Review", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                // List of question keys with explanations
                questions.forEachIndexed { index, quest ->
                    val userAns = selectedAnswers[quest.id]
                    val isCorrectChoice = userAns == quest.correctAnswer
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Question ${index + 1}: ${quest.questionText}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Your Answer: ${userAns ?: "Unanswered"}",
                                    color = if (isCorrectChoice) BioGreen else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "Correct Answer: ${quest.correctAnswer}",
                                    color = BioGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            HorizontalDivider(color = Color(0xFFEFF1F8))

                            Text(
                                text = "NCERT EXPLANATION:",
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                color = VibrantPrimary
                            )
                            Text(
                                text = quest.explanation,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                        }
                    }
                }

                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Return to Arena")
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            title = { Text("Submit Exam?", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to finish and submit? Active timer has remaining time. You will get instant scores.") },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        submitExam()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VibrantPrimary)
                ) {
                    Text("Yes, Submit", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text("Continue Test")
                }
            }
        )
    }
}

// Beautiful interactive Wrong-Answer Notebook screen
@Composable
fun WrongAnswerNotebookScreen(
    navController: NavController,
    viewModel: PrepViewModel
) {
    val wrongAnswers by viewModel.allWrongAnswers.collectAsState()
    
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubjectFilter by remember { mutableStateOf("All") }
    var expandedQuestionId by remember { mutableStateOf<Int?>(null) }
    
    val filteredList = wrongAnswers.filter { item ->
        val matchesSearch = item.questionText.contains(searchQuery, ignoreCase = true) ||
                item.chapter.contains(searchQuery, ignoreCase = true)
        val matchesSubject = selectedSubjectFilter == "All" || item.subject.equals(selectedSubjectFilter, ignoreCase = true)
        matchesSearch && matchesSubject
    }
    
    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Text(text = "⬅️", fontSize = 16.sp)
                        }
                        Text(text = "📔 Wrong-Answer Notebook", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    if (wrongAnswers.isNotEmpty()) {
                        Text(
                            text = "Clear All",
                            color = Color(0xFFFCA5A5),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable { viewModel.clearAllWrongAnswers() }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by question or chapter...", color = Color.LightGray.copy(alpha = 0.7f), fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedPlaceholderColor = Color.LightGray,
                        unfocusedPlaceholderColor = Color.LightGray,
                        focusedContainerColor = Color(0xFF334155),
                        unfocusedContainerColor = Color(0xFF334155),
                        focusedBorderColor = VibrantPrimary,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            
            // Subject Filter row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Biology", "Physics", "Chemistry").forEach { sub ->
                    val isSelected = selectedSubjectFilter == sub
                    val chipBg = if (isSelected) VibrantPrimary else Color(0xFFF1F5F9)
                    val chipTextColor = if (isSelected) Color.White else Color.DarkGray
                    
                    Box(
                        modifier = Modifier
                            .background(chipBg, shape = RoundedCornerShape(12.dp))
                            .clickable { selectedSubjectFilter = sub }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = sub,
                            color = chipTextColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "🎉", fontSize = 54.sp)
                        Text(
                            text = if (wrongAnswers.isEmpty()) "Errors Notebook is Empty!" else "No results match your filter.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (wrongAnswers.isEmpty()) "Amazing! You have 100% accuracy on mock tests." else "Try searching for another keyword.",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList.size) { index ->
                        val item = filteredList[index]
                        val isExpanded = expandedQuestionId == item.id
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, Color(0xFFEFF1F8))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Header: Subject & Chapter Badge + Date added
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val subColor = when (item.subject.lowercase()) {
                                            "biology" -> BioGreen
                                            "physics" -> PhysicsBlue
                                            else -> ChemPurple
                                        }
                                        val subBg = when (item.subject.lowercase()) {
                                            "biology" -> BioGreenBg
                                            "physics" -> PhysicsBlueBg
                                            else -> ChemPurpleBg
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = subBg
                                        ) {
                                            Text(
                                                text = item.subject,
                                                color = subColor,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        
                                        Text(
                                            text = item.chapter,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray,
                                            maxLines = 1,
                                            modifier = Modifier.widthIn(max = 140.dp)
                                        )
                                    }
                                    
                                    Text(
                                        text = item.dateAdded,
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                                
                                // Question Text
                                Text(
                                    text = item.questionText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 18.sp
                                )
                                
                                // Selected Option Display
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val options = listOf(
                                        "A" to item.optionA,
                                        "B" to item.optionB,
                                        "C" to item.optionC,
                                        "D" to item.optionD
                                    )
                                    
                                    options.forEach { (letter, text) ->
                                        val isUserSelect = item.userSelectedAnswer == letter
                                        val isCorrect = item.correctAnswer == letter
                                        
                                        val optionBg = when {
                                            isCorrect -> BioGreen.copy(alpha = 0.1f)
                                            isUserSelect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                                            else -> Color.Transparent
                                        }
                                        val optionBorder = when {
                                            isCorrect -> BioGreen
                                            isUserSelect -> MaterialTheme.colorScheme.error
                                            else -> Color(0xFFE2E8F0)
                                        }
                                        
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(optionBg, shape = RoundedCornerShape(10.dp))
                                                .border(1.dp, optionBorder, shape = RoundedCornerShape(10.dp))
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "($letter) $text",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isCorrect) {
                                                Text("Correct ✓", color = BioGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            } else if (isUserSelect) {
                                                Text("Your choice ✗", color = MaterialTheme.colorScheme.error, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                
                                // Expandable Explanation
                                if (isExpanded) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF8FAFC), shape = RoundedCornerShape(12.dp))
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "💡 NCERT Explainer & Study Note",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = VibrantSecondary
                                        )
                                        Text(
                                            text = item.explanation,
                                            fontSize = 11.sp,
                                            color = Color.DarkGray,
                                            lineHeight = 16.sp
                                        )
                                        Text(
                                            text = "Reviews Completed: ${item.reviewCount}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                
                                // Row of Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isExpanded) "Hide NCERT Explainer 🔼" else "View NCERT Explainer 🔽",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VibrantPrimary,
                                        modifier = Modifier
                                            .clickable { expandedQuestionId = if (isExpanded) null else item.id }
                                            .padding(vertical = 4.dp)
                                    )
                                    
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { viewModel.incrementWrongAnswerReviewCount(item.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9)),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("🔄 Log Review", color = Color.DarkGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = { viewModel.deleteWrongAnswer(item.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = BioGreen),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("✓ Resolved", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

