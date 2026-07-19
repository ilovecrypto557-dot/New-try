package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.ChatMessageEntity
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

enum class AppScreen {
    Dashboard, Tasks, Goals, Coach, Premium
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var currentScreen by remember { mutableStateOf(AppScreen.Dashboard) }
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val dateStr = remember { SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(Date()) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(
                                text = dateStr.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.5.sp
                                ),
                                color = SophisticatedTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Focus",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                        }
                    }
                },
                actions = {
                    if (isPremium) {
                        Surface(
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                            color = Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(Brush.linearGradient(colors = listOf(GoldPremiumStart, GoldPremiumEnd)))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WorkspacePremium,
                                    contentDescription = "Premium Banner",
                                    tint = Color.Black,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "PREMIUM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black
                                )
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { currentScreen = AppScreen.Premium },
                            border = BorderStroke(1.dp, SophisticatedAccent.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Upgrade Icon",
                                tint = SophisticatedAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Go Premium",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SophisticatedAccent
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF2D2F31))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = SophisticatedAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SophisticatedSurface,
                tonalElevation = 0.dp,
                modifier = Modifier.border(width = 1.dp, color = Color.White.copy(alpha = 0.05f), shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                NavigationBarItem(
                    selected = currentScreen == AppScreen.Dashboard,
                    onClick = { currentScreen = AppScreen.Dashboard },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Focus", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        unselectedIconColor = SophisticatedTextSecondary,
                        unselectedTextColor = SophisticatedTextSecondary,
                        indicatorColor = Color(0xFF384954)
                    ),
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.Tasks,
                    onClick = { currentScreen = AppScreen.Tasks },
                    icon = { Icon(Icons.Default.TaskAlt, contentDescription = "Tasks") },
                    label = { Text("Tasks", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        unselectedIconColor = SophisticatedTextSecondary,
                        unselectedTextColor = SophisticatedTextSecondary,
                        indicatorColor = Color(0xFF384954)
                    ),
                    modifier = Modifier.testTag("nav_tasks")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.Goals,
                    onClick = { currentScreen = AppScreen.Goals },
                    icon = { Icon(Icons.Default.Flag, contentDescription = "Goals") },
                    label = { Text("Goals", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        unselectedIconColor = SophisticatedTextSecondary,
                        unselectedTextColor = SophisticatedTextSecondary,
                        indicatorColor = Color(0xFF384954)
                    ),
                    modifier = Modifier.testTag("nav_goals")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.Coach,
                    onClick = { currentScreen = AppScreen.Coach },
                    icon = { Icon(Icons.Default.Psychology, contentDescription = "AI Coach") },
                    label = { Text("Coach", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        unselectedIconColor = SophisticatedTextSecondary,
                        unselectedTextColor = SophisticatedTextSecondary,
                        indicatorColor = Color(0xFF384954)
                    ),
                    modifier = Modifier.testTag("nav_coach")
                )
                NavigationBarItem(
                    selected = currentScreen == AppScreen.Premium,
                    onClick = { currentScreen = AppScreen.Premium },
                    icon = { Icon(Icons.Default.WorkspacePremium, contentDescription = "Premium") },
                    label = { Text("Nexus", style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        unselectedIconColor = SophisticatedTextSecondary,
                        unselectedTextColor = SophisticatedTextSecondary,
                        indicatorColor = Color(0xFF384954)
                    ),
                    modifier = Modifier.testTag("nav_premium")
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                AppScreen.Dashboard -> DashboardScreen(viewModel = viewModel, onNavigateToTasks = { currentScreen = AppScreen.Tasks })
                AppScreen.Tasks -> TasksScreen(viewModel = viewModel)
                AppScreen.Goals -> GoalsScreen(viewModel = viewModel)
                AppScreen.Coach -> CoachScreen(viewModel = viewModel)
                AppScreen.Premium -> PremiumScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToTasks: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsState.collectAsStateWithLifecycle()
    val aiSuggestion by viewModel.aiSuggestion.collectAsStateWithLifecycle()
    val isSuggestionLoading by viewModel.isSuggestionLoading.collectAsStateWithLifecycle()

    val pendingHighTasks = remember(tasks) {
        tasks.filter { !it.isCompleted && it.priority.equals("High", ignoreCase = true) }.take(3)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // AI Motivational Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(32.dp)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(colors = listOf(GoldPremiumStart, GoldPremiumEnd))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Stars",
                            tint = Color.Black,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Daily Productivity Engine",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "AI-Driven goals and cloud synchronizer to keep your routine sharp.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SophisticatedTextSecondary
                        )
                    }
                }
            }
        }

        // Concentric Radial Progress Drawing (Canvas) - Sophisticated Pulse Meter
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            // Premium Analytics Badge
                            Surface(
                                modifier = Modifier.clip(RoundedCornerShape(12.dp)),
                                color = Color.Transparent
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Brush.linearGradient(colors = listOf(GoldPremiumStart, GoldPremiumEnd)))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "PREMIUM ANALYTICS",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.sp),
                                        color = Color.Black
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Productivity Score",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                              )
                        }

                        // Sleek SVG/Canvas circular indicator
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Canvas(modifier = Modifier.size(64.dp)) {
                                // Outer/Background ring
                                drawArc(
                                    color = Color(0xFF222426),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                )
                                // Active progress ring
                                drawArc(
                                    color = SophisticatedAccent,
                                    startAngle = -90f,
                                    sweepAngle = analytics.completionRate * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${(analytics.completionRate * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace),
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    val efficiencyDiff = 12
                    Text(
                        text = if (analytics.completedTasks > 0) {
                            "You're " + "${efficiencyDiff}% more efficient" + " than your last 7-day average. Peak focus at 10:15 AM."
                        } else {
                            "Ready to start? Log your first daily task to activate live productivity metrics."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SophisticatedTextSecondary,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Small horizontal legend list for completeness
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(SophisticatedAccent))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${analytics.completedTasks}/${analytics.totalTasks} Tasks",
                                style = MaterialTheme.typography.labelSmall,
                                color = SophisticatedTextSecondary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(CosmicTeal))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${(analytics.averageGoalProgress * 100).toInt()}% Goals Avg",
                                style = MaterialTheme.typography.labelSmall,
                                color = SophisticatedTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Gemini AI Task Optimizer Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Gemini Icon",
                                tint = CosmicVioletLight,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "AI Task Scheduler",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Button(
                            onClick = { viewModel.generateTaskOptimizationSuggestion() },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicViolet),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            enabled = !isSuggestionLoading,
                            modifier = Modifier.testTag("ai_optimize_button")
                        ) {
                            if (isSuggestionLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                            } else {
                                Text("Optimize", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.Black)
                            }
                        }
                    }

                    if (aiSuggestion != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                                .border(1.dp, CosmicBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "GEMINI ADVICE",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CosmicVioletLight
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { viewModel.clearAiSuggestion() },
                                        tint = CosmicTextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = aiSuggestion ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    lineHeight = 18.sp,
                                    color = Color.White
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap Optimize to let Gemini analyze your workload and map out the ideal daily roadmap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicTextSecondary
                        )
                    }
                }
            }
        }

        // Critical Task Focus list
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "High Priority Workload",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = onNavigateToTasks) {
                    Text("View All", style = MaterialTheme.typography.bodySmall, color = CosmicVioletLight)
                }
            }
        }

        if (pendingHighTasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "All High Priority Clear",
                            tint = CosmicTealLight,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No High Priority Tasks Pending!",
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicTextSecondary
                        )
                    }
                }
            }
        } else {
            items(pendingHighTasks, key = { it.id }) { task ->
                TaskRowItem(task = task, onCheckedChange = { viewModel.toggleTaskCompletion(task) })
            }
        }
    }
}

@Composable
fun TaskRowItem(
    task: TaskEntity,
    onCheckedChange: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_${task.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) Color.White.copy(alpha = 0.02f) else Color.White.copy(alpha = 0.04f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (task.isCompleted) Color.White.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onCheckedChange() },
                colors = CheckboxDefaults.colors(
                    checkedColor = SophisticatedAccent,
                    uncheckedColor = SophisticatedTextSecondary,
                    checkmarkColor = Color.Black
                )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (task.isCompleted) SophisticatedTextSecondary else Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = SophisticatedTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category Badge
                    Surface(
                        color = CosmicTeal.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, CosmicTeal.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = task.category,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = CosmicTeal,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    // Priority Badge
                    val pColor = when (task.priority.lowercase()) {
                        "high" -> CosmicRed
                        "medium" -> CosmicOrange
                        else -> SophisticatedTextSecondary
                    }
                    Surface(
                        color = pColor.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, pColor.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = task.priority,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = pColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.DragIndicator,
                contentDescription = "Drag Handle",
                tint = SophisticatedTextSecondary.copy(alpha = 0.5f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(viewModel: MainViewModel) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    var showAddTaskDialog by remember { mutableStateOf(false) }

    // Categories filter
    val categories = listOf("All", "Work", "Personal", "Health", "Finance", "Study")
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredTasks = remember(tasks, selectedCategory) {
        if (selectedCategory == "All") tasks else tasks.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Category scroll row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CosmicViolet,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.TaskAlt,
                            contentDescription = "No Tasks",
                            tint = CosmicTextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Tasks Found!",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = CosmicTextSecondary
                        )
                        Text(
                            text = "Tap the '+' button to add your first daily task.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        SwipeToDeleteRowContainer(
                            onDelete = { viewModel.deleteTask(task.id) }
                        ) {
                            TaskRowItem(
                                task = task,
                                onCheckedChange = { viewModel.toggleTaskCompletion(task) }
                            )
                        }
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddTaskDialog = true },
            containerColor = CosmicViolet,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_task_fab"),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Task")
        }

        if (showAddTaskDialog) {
            AddTaskDialog(
                onDismiss = { showAddTaskDialog = false },
                onAdd = { title, desc, cat, priority, date ->
                    viewModel.addTask(title, desc, cat, priority, date)
                    showAddTaskDialog = false
                }
            )
        }
    }
}

@Composable
fun SwipeToDeleteRowContainer(
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onDelete,
            colors = IconButtonDefaults.iconButtonColors(containerColor = CosmicRed.copy(alpha = 0.15f))
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CosmicRed)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Work") }
    var priority by remember { mutableStateOf("Medium") }
    var dueDate by remember { mutableStateOf(System.currentTimeMillis()) }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth)
            dueDate = cal.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_task_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, CosmicBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "New Productivity Task",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CosmicTextPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Category selector
                Column {
                    Text("Category", style = MaterialTheme.typography.bodySmall, color = CosmicTextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Work", "Personal", "Health", "Finance", "Study").forEach { cat ->
                            val selected = category == cat
                            Surface(
                                color = if (selected) CosmicTeal else CosmicBorder,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { category = cat }
                            ) {
                                Text(
                                    text = cat,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    color = if (selected) Color.White else CosmicTextPrimary,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                // Priority selector
                Column {
                    Text("Priority", style = MaterialTheme.typography.bodySmall, color = CosmicTextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("High", "Medium", "Low").forEach { p ->
                            val selected = priority == p
                            val color = when (p) {
                                "High" -> CosmicRed
                                "Medium" -> CosmicOrange
                                else -> CosmicViolet
                            }
                            Surface(
                                color = if (selected) color else CosmicBorder,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { priority = p }
                            ) {
                                Text(
                                    text = p,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    color = if (selected) Color.White else CosmicTextPrimary,
                                    style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Due Date selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Due Date", style = MaterialTheme.typography.bodySmall, color = CosmicTextSecondary)
                        Text(
                            text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(dueDate)),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Icon(Icons.Default.CalendarToday, contentDescription = "Pick Date", tint = CosmicVioletLight)
                }

                // Save buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, CosmicBorder)
                    ) {
                        Text("Cancel", color = CosmicTextPrimary)
                    }
                    Button(
                        onClick = { if (title.isNotEmpty()) onAdd(title, desc, category, priority, dueDate) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("task_save_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicViolet),
                        enabled = title.isNotEmpty()
                    ) {
                        Text("Add Task", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun GoalsScreen(viewModel: MainViewModel) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val isImageGenerating by viewModel.isImageGenerating.collectAsStateWithLifecycle()
    var showAddGoalDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Productivity Vision Boards",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 12.dp)
            )

            if (goals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = "No Goals",
                            tint = CosmicTextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Goals Set Yet!",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = CosmicTextSecondary
                        )
                        Text(
                            text = "Set micro or macro goals, track metric status, and generate AI Vision Boards to inspire your route.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(goals, key = { it.id }) { goal ->
                        GoalCard(
                            goal = goal,
                            isGenerating = isImageGenerating == goal.id,
                            onUpdateProgress = { val newValue = goal.currentValue + 1; viewModel.updateGoalProgress(goal, newValue) },
                            onGenerateVision = { size -> viewModel.generateVisionBoardForGoal(goal, size) },
                            onDelete = { viewModel.deleteGoal(goal.id) }
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { showAddGoalDialog = true },
            containerColor = CosmicTeal,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_goal_fab"),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Goal")
        }

        if (showAddGoalDialog) {
            AddGoalDialog(
                onDismiss = { showAddGoalDialog = false },
                onAdd = { title, desc, targetVal, unit, date ->
                    viewModel.addGoal(title, desc, targetVal, unit, date)
                    showAddGoalDialog = false
                }
            )
        }
    }
}

@Composable
fun GoalCard(
    goal: GoalEntity,
    isGenerating: Boolean,
    onUpdateProgress: () -> Unit,
    onGenerateVision: (String) -> Unit,
    onDelete: () -> Unit
) {
    var selectedSize by remember { mutableStateOf("1K") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_item_${goal.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.04f)),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column {
            // Header Image loaded from local generated files dir
            if (goal.imageUrl.isNotEmpty()) {
                val imageFile = remember(goal.imageUrl) { File(goal.imageUrl) }
                if (imageFile.exists()) {
                    AsyncImage(
                        model = imageFile,
                        contentDescription = "AI Goal Vision Board",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            } else {
                // Placeholder gradient card top
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(SophisticatedAccent, CosmicTeal)
                            )
                        )
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        if (goal.description.isNotEmpty()) {
                            Text(
                                text = goal.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = SophisticatedTextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDelete,
                        colors = IconButtonDefaults.iconButtonColors(containerColor = CosmicRed.copy(alpha = 0.08f))
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Goal", tint = CosmicRed)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Info
                val progressPercent = (goal.currentValue / goal.targetValue).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Progress: ${goal.currentValue.toInt()}/${goal.targetValue.toInt()} ${goal.unit}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = "${(progressPercent * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = CosmicTeal
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { progressPercent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = CosmicTeal,
                    trackColor = Color.White.copy(alpha = 0.08f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Goal Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Update value button
                    Button(
                        onClick = onUpdateProgress,
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicTeal, contentColor = Color.Black),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Log Progress", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log ${goal.unit}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                    }

                    // Vision Board generation with Gemini
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Size Affordance selector (1K, 2K, 4K)
                        Box(modifier = Modifier.padding(end = 6.dp)) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(2.dp)
                            ) {
                                listOf("1K", "2K", "4K").forEach { s ->
                                    val sel = selectedSize == s
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (sel) SophisticatedAccent else Color.Transparent)
                                            .clickable { selectedSize = s }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(s, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = if (sel) Color.Black else SophisticatedTextSecondary)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onGenerateVision(selectedSize) },
                            colors = ButtonDefaults.buttonColors(containerColor = SophisticatedAccent, contentColor = Color.Black),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            enabled = !isGenerating,
                            modifier = Modifier.testTag("generate_vision_${goal.id}")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = "AI Vision Board", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("AI Vision", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGoalDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Float, String, Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var targetValue by remember { mutableStateOf("10") }
    var unit by remember { mutableStateOf("Hours") }
    var dueDate by remember { mutableStateOf(System.currentTimeMillis() + 30 * 24 * 3600 * 1000L) } // 1 Month

    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth)
            dueDate = cal.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_goal_dialog"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, CosmicBorder)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "New Vision Goal",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CosmicTextPrimary
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal Title") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_title_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description & Manifest Details") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = targetValue,
                        onValueChange = { targetValue = it },
                        label = { Text("Target Value") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (e.g. Hours)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Target Completion Date", style = MaterialTheme.typography.bodySmall, color = CosmicTextSecondary)
                        Text(
                            text = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date(dueDate)),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Icon(Icons.Default.CalendarToday, contentDescription = "Pick Date", tint = CosmicTealLight)
                }

                // Save buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, CosmicBorder)
                    ) {
                        Text("Cancel", color = CosmicTextPrimary)
                    }
                    Button(
                        onClick = {
                            if (title.isNotEmpty()) {
                                val targetVal = targetValue.toFloatOrNull() ?: 10f
                                onAdd(title, desc, targetVal, unit, dueDate)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("goal_save_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicTeal),
                        enabled = title.isNotEmpty()
                    ) {
                        Text("Set Goal", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun CoachScreen(viewModel: MainViewModel) {
    val messages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    var inputMessage by remember { mutableStateOf("") }

    val listState = rememberLazyListState()

    // Scroll to bottom when new messages arrive
    LaunchedEffect(messages.size, isChatLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Coach Banner Header
        Surface(
            color = CosmicViolet.copy(alpha = 0.08f),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, CosmicBorder)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CosmicViolet),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Psychology, contentDescription = "AI Coach Logo", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "AI Productivity Coach",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Guiding your workflow & time management securely.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = CosmicTextSecondary
                    )
                }
            }
        }

        // Chat Message Area
        Box(modifier = Modifier.weight(1f)) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = "Empty Chat",
                        tint = CosmicTextSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Meet your Coach!",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                        color = CosmicTextPrimary
                    )
                    Text(
                        text = "I'm your Gemini-powered personal advisor. Ask me to optimize your task categories, break down targets, or advise on focus habits.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CosmicTextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Spark prompt chip lists
                    Text("Try asking:", style = MaterialTheme.typography.labelMedium, color = CosmicVioletLight)
                    Spacer(modifier = Modifier.height(8.dp))
                    listOf(
                        "Help me structure my work tasks today",
                        "How do I beat evening procrastination?",
                        "Structure a realistic study roadmap"
                    ).forEach { suggestion ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CosmicBorder,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .clickable { inputMessage = suggestion }
                        ) {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages) { message ->
                        ChatMessageRow(message = message)
                    }

                    if (isChatLoading) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(CosmicViolet),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = "AI Coach Logo", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = CosmicBorder,
                                    shape = RoundedCornerShape(topStart = 0.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 12.dp)
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = CosmicVioletLight)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Coach is formulating logic...", style = MaterialTheme.typography.bodySmall, color = CosmicTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Input Box
        Surface(
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, CosmicBorder)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = { Text("Message AI Coach...", color = CosmicTextSecondary) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text"),
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 3
                )
                Spacer(modifier = Modifier.width(8.dp))
                FloatingActionButton(
                    onClick = {
                        if (inputMessage.trim().isNotEmpty()) {
                            viewModel.sendChatMessage(inputMessage)
                            inputMessage = ""
                        }
                    },
                    containerColor = CosmicViolet,
                    contentColor = Color.White,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_send_button"),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send")
                }
            }
        }
    }
}

@Composable
fun ChatMessageRow(message: ChatMessageEntity) {
    val isUser = message.isUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CosmicViolet)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Psychology, contentDescription = "AI", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Surface(
            color = if (isUser) CosmicViolet else CosmicSlate,
            shape = if (isUser) {
                RoundedCornerShape(topStart = 16.dp, topEnd = 0.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
            } else {
                RoundedCornerShape(topStart = 0.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
            },
            border = BorderStroke(1.dp, if (isUser) CosmicVioletLight else CosmicBorder)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                color = Color.White,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CosmicTeal)
                    .align(Alignment.Top),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Person, contentDescription = "User", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun PremiumScreen(viewModel: MainViewModel) {
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    val isUserLoggedIn by viewModel.isUserLoggedIn.collectAsStateWithLifecycle()
    val userEmail by viewModel.userEmail.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Subscription Tier card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CosmicSlate),
            border = BorderStroke(1.dp, if (isPremium) CosmicOrange else CosmicBorder),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isPremium) "Elite Member Status" else "Developer Sandbox Tier",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = if (isPremium) "All Premium Sync & Charts Unlocked!" else "Free Trial (Locking Advanced Stats)",
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicTextSecondary
                        )
                    }
                    Icon(
                        imageVector = if (isPremium) Icons.Default.WorkspacePremium else Icons.Default.Lock,
                        contentDescription = "Tier Lock",
                        tint = if (isPremium) CosmicOrange else CosmicTextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Feature grid comparison
                listOf(
                    "Cloud Synchronization across devices" to true,
                    "Advanced completion rate analytics" to true,
                    "Dynamic vision boards with high resolutions" to true,
                    "Offline local SQLite Room database" to false // free
                ).forEach { feat ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val active = isPremium || !feat.second
                        Icon(
                            imageVector = if (active) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = "Available Feature",
                            tint = if (active) CosmicTealLight else CosmicTextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = feat.first,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (active) CosmicTextPrimary else CosmicTextSecondary.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { viewModel.togglePremiumStatus() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subscribe_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPremium) CosmicRed else CosmicOrange
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isPremium) "Revert to Free Tier" else "Subscribe (Simulate Checkout)",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Authentication & Synchronization Card (Firestore + Firebase Auth)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CosmicSlate),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, CosmicBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Cloud Backup & Synchronizer",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Syncs tasks, goals, progress states, and vision boards to secure Google Firestore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CosmicTextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isUserLoggedIn) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudSync, contentDescription = "Cloud Connected", tint = CosmicTealLight)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Firestore Cloud Active", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                Text(userEmail, style = MaterialTheme.typography.labelSmall, color = CosmicTextSecondary)
                            }
                        }
                        Button(
                            onClick = { viewModel.signOut() },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicBorder),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Disconnect", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudOff, contentDescription = "Offline Mode", tint = CosmicOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("Guest Offline Sandbox", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                Text("Local SQLite room persistence", style = MaterialTheme.typography.labelSmall, color = CosmicTextSecondary)
                            }
                        }
                        Button(
                            onClick = { viewModel.signInWithFirebaseSimulated() },
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicTeal),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("signin_button")
                        ) {
                            Text("Google Sign In", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Advanced Analytics section (Locked under subscription)
        Text(
            text = "Advanced Analytics Core",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(top = 8.dp)
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Task completion rate metrics card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CosmicSlate),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CosmicBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Workload Load Log",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Priority stats
                        listOf(
                            "High Urgency" to analytics.highPriorityCount to CosmicRed,
                            "Medium Urgency" to analytics.mediumPriorityCount to CosmicOrange,
                            "Low Urgency" to analytics.lowPriorityCount to CosmicViolet
                        ).forEach { stat ->
                            val label = stat.first.first
                            val count = stat.first.second
                            val color = stat.second

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(label, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(
                                    text = "$count tasks",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }

                // Category distribution charts
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CosmicSlate),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CosmicBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Category Weight Ratios",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        if (analytics.categoryBreakdown.isEmpty()) {
                            Text(
                                "No active categories mapped yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CosmicTextSecondary
                            )
                        } else {
                            val maxTasks = analytics.categoryBreakdown.values.maxOrNull()?.toFloat() ?: 1.0f
                            analytics.categoryBreakdown.forEach { (cat, count) ->
                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(cat, style = MaterialTheme.typography.bodySmall)
                                        Text("$count", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { count / maxTasks },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape),
                                        color = CosmicTeal,
                                        trackColor = CosmicBorder
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Lock Overlay if not Premium
            if (!isPremium) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.85f))
                        .clickable(enabled = false) {}, // Intercept clicks
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked stats",
                            tint = CosmicOrange,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Premium Analytics Vault Locked",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Subscribe to Elite Tier to unlock work loads, ratio distributions, and cloud backup sync logs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CosmicTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
