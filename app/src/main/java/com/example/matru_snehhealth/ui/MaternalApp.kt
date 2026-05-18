package com.example.matru_snehhealth.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.matru_snehhealth.data.*
import com.example.matru_snehhealth.ui.theme.AlertCrimson
import com.example.matru_snehhealth.ui.theme.PeachTertiary
import com.example.matru_snehhealth.ui.theme.RosePrimary
import com.example.matru_snehhealth.ui.theme.SafeGreen
import com.example.matru_snehhealth.ui.theme.TealSecondary
import com.example.matru_snehhealth.viewmodel.MaternalViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

// ----------------------------------------------------
// BOUNCE CLICK MICRO-ANIMATION
// ----------------------------------------------------
@Composable
fun Modifier.bounceClick(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.92f else 1f, label = "bounce")
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaternalAppScreen(viewModel: MaternalViewModel) {
    val currentTab by viewModel.currentTab.collectAsState()
    val motherName by viewModel.motherName.collectAsState()
    val lmpDate by viewModel.lmpDate.collectAsState()

    var showProfileDialog by remember { mutableStateOf(false) }

    // If Profile is not configured (LMP not set), prompt immediately
    LaunchedEffect(lmpDate) {
        if (lmpDate == 0L) {
            showProfileDialog = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChildCare,
                            contentDescription = "App Icon",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                        Column {
                            Text(
                                text = "Matru-Sneh Health",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (motherName.isNotEmpty()) {
                                Text(
                                    text = "Namaskara, $motherName",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Normal
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showProfileDialog = true }) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Edit Profile",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val items = listOf(
                    Triple(0, "Home", Icons.Outlined.Dashboard),
                    Triple(1, "Kicks", Icons.Outlined.FavoriteBorder),
                    Triple(2, "Nutrition", Icons.Outlined.Restaurant),
                    Triple(3, "Checkups", Icons.Outlined.CalendarMonth),
                    Triple(4, "Alerts", Icons.Outlined.WarningAmber)
                )

                items.forEach { (index, label, icon) ->
                    val selected = currentTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.setTab(index) },
                        label = { Text(label, fontSize = 10.sp) },
                        icon = {
                            Icon(
                                imageVector = if (selected) {
                                    when (index) {
                                        0 -> Icons.Filled.Dashboard
                                        1 -> Icons.Filled.Favorite
                                        2 -> Icons.Filled.Restaurant
                                        3 -> Icons.Filled.CalendarMonth
                                        else -> Icons.Filled.Warning
                                    }
                                } else icon,
                                contentDescription = label,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.9f)
                        )
                    )
                )
        ) {
            when (currentTab) {
                0 -> DashboardScreen(viewModel, onConfigureProfile = { showProfileDialog = true })
                1 -> KickCounterScreen(viewModel)
                2 -> NutritionTrackerScreen(viewModel)
                3 -> CheckupReminderScreen(viewModel)
                4 -> HealthAlertScreen(viewModel)
            }
        }
    }

    if (showProfileDialog) {
        ProfileSetupDialog(
            initialName = motherName,
            initialLmp = lmpDate,
            onDismiss = { if (lmpDate != 0L) showProfileDialog = false },
            onSave = { name, lmp ->
                viewModel.saveProfile(name, lmp)
                showProfileDialog = false
            }
        )
    }
}

// ----------------------------------------------------
// PROFILE SETUP DIALOG
// ----------------------------------------------------
@Composable
fun ProfileSetupDialog(
    initialName: String,
    initialLmp: Long,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var lmpDateString by remember {
        mutableStateOf(
            if (initialLmp > 0L) {
                SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(initialLmp))
            } else ""
        )
    }
    var errorText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .shadow(16.dp, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ChildCare,
                    contentDescription = null,
                    tint = RosePrimary,
                    modifier = Modifier.size(50.dp)
                )

                Text(
                    text = "Welcome to Matru-Sneh 🌸",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Configure your maternal profile for offline gestation calculations, nutrition budgets, and health schedules.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Mother's Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = lmpDateString,
                    onValueChange = { lmpDateString = it },
                    label = { Text("LMP Date (DD/MM/YYYY)") },
                    placeholder = { Text("e.g. 15/12/2025") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText.isNotEmpty()) {
                    Text(
                        text = errorText,
                        color = AlertCrimson,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = {
                        if (name.trim().isEmpty()) {
                            errorText = "Please enter your name"
                            return@Button
                        }
                        val parsedDate = try {
                            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            format.isLenient = false
                            format.parse(lmpDateString)
                        } catch (e: Exception) {
                            null
                        }
                        if (parsedDate == null) {
                            errorText = "Please enter a valid date in DD/MM/YYYY"
                            return@Button
                        }
                        if (parsedDate.time > System.currentTimeMillis()) {
                            errorText = "LMP Date cannot be in the future"
                            return@Button
                        }
                        errorText = ""
                        onSave(name.trim(), parsedDate.time)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Save & Begin Journey 🌸", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 0: DASHBOARD / HOME
// ----------------------------------------------------
@Composable
fun DashboardScreen(viewModel: MaternalViewModel, onConfigureProfile: () -> Unit) {
    val motherName by viewModel.motherName.collectAsState()
    val lmpDate by viewModel.lmpDate.collectAsState()
    val kicksToday by viewModel.kicksToday.collectAsState()
    val nutritionToday by viewModel.nutritionToday.collectAsState()
    val allCheckups by viewModel.allCheckups.collectAsState()

    val totalKicksToday = kicksToday.sumOf { it.kickCount }
    val (weeks, days) = viewModel.getGestationalWeeksAndDays()
    val edd = viewModel.getEstimatedDueDateString()

    // Upcoming Checkup
    val nextCheckup = allCheckups
        .filter { !it.isCompleted && it.date >= System.currentTimeMillis() }
        .minByOrNull { it.date }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(24.dp))
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(RosePrimary, PeachTertiary)
                            )
                        )
                        .padding(20.dp)
                        .fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (motherName.isNotEmpty()) "Congratulations, $motherName! 🌸" else "Welcome to Matru-Sneh! 🌸",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "We are tracking your healthy pregnancy day-by-day. Take rest and monitor health.",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Pregnancy timeline summary
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = RosePrimary)
                        Text("Pregnancy Progress 🍼", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    if (lmpDate == 0L) {
                        Text(
                            text = "Please set your Last Menstrual Period (LMP) to view weekly development.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                        Button(
                            onClick = onConfigureProfile,
                            colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Set LMP Date", fontSize = 12.sp)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "$weeks Weeks, $days Days Along",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = RosePrimary
                                )
                                Text(
                                    text = "Estimated Delivery: $edd",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            Text(
                                text = "Month ${(weeks / 4) + 1}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealSecondary,
                                modifier = Modifier
                                    .background(TealSecondary.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { (weeks / 40f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = RosePrimary,
                            trackColor = RosePrimary.copy(alpha = 0.2f)
                        )

                        // Rural advice card depending on gestational week
                        val gestationalTip = when {
                            weeks < 13 -> "1st Trimester: Take Folic Acid / Iron regularly. Drink clean water, eat lentils, and avoid heavy weights."
                            weeks < 28 -> "2nd Trimester: Get Tetanus Toxoid injections. Add eggs, leafy greens, and calcium pills to your daily diet."
                            else -> "3rd Trimester: Visit your local ASHA worker/hospital. Count baby kicks daily. Prepare emergency transport."
                        }
                        Text(
                            text = gestationalTip,
                            fontSize = 12.sp,
                            color = SafeGreen,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .background(SafeGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        )
                    }
                }
            }
        }

        // Daily Tracker Summary Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Today's Health Tracking 📈", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Kick box
                        Card(
                            colors = CardDefaults.cardColors(containerColor = RosePrimary.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .bounceClick { viewModel.setTab(1) }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = RosePrimary, modifier = Modifier.size(28.dp))
                                Text("Baby Kicks", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = RosePrimary)
                                Text("$totalKicksToday Kicks", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = RosePrimary)
                                Text("Target: 10+", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        }

                        // Nutrition box
                        val progressMap = viewModel.getTodayNutritionProgress()
                        val loggedWater = progressMap["WATER"] ?: 0f
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SafeGreen.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .bounceClick { viewModel.setTab(2) }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.LocalDrink, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(28.dp))
                                Text("Water Logged", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SafeGreen)
                                Text(String.format(Locale.US, "%.1f L", loggedWater), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = SafeGreen)
                                Text("Target: 3.0 L", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }

        // Checkup Quick Status
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = TealSecondary)
                        Text("Next Doctor Visit 📅", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }

                    if (nextCheckup == null) {
                        Text(
                            text = "No upcoming checkups planned. Log your doctor visit to stay safe.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Button(
                            onClick = { viewModel.setTab(3) },
                            colors = ButtonDefaults.buttonColors(containerColor = TealSecondary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Schedule Checkup", fontSize = 12.sp)
                        }
                    } else {
                        val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(nextCheckup.date))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = dateStr,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TealSecondary
                                )
                                Text(
                                    text = "Dr: ${nextCheckup.doctorName} (Week ${nextCheckup.gestationalWeek})",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                            Button(
                                onClick = { viewModel.toggleCheckupCompletion(nextCheckup) },
                                colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Done", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 1: KICK COUNTER / MOVEMENT TRACKER
// ----------------------------------------------------
@Composable
fun KickCounterScreen(viewModel: MaternalViewModel) {
    val isSessionActive by viewModel.isKickSessionActive.collectAsState()
    val kickCount by viewModel.kickSessionCount.collectAsState()
    val elapsedSeconds by viewModel.kickSessionSeconds.collectAsState()
    val kicksToday by viewModel.kicksToday.collectAsState()
    val allKicks by viewModel.allKicks.collectAsState()

    val totalKicksToday = kicksToday.sumOf { it.kickCount }

    val timerString = String.format(
        Locale.US,
        "%02d:%02d",
        elapsedSeconds / 60,
        elapsedSeconds % 60
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Explanation Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Why track kicks? 👶", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RosePrimary)
                Text(
                    text = "A healthy baby usually kicks at least 10 times in 2 hours. Reduced baby movements can indicate distress. Save daily sessions to track fetal health.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        // Timer and Counter Ring Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isSessionActive) "Active Session" else "Start Counting",
                        fontWeight = FontWeight.Bold,
                        color = if (isSessionActive) RosePrimary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = timerString,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = TealSecondary,
                        modifier = Modifier
                            .background(TealSecondary.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Interactive Glowing/Bouncing Kick Button
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(180.dp)
                        .bounceClick {
                            viewModel.incrementKick()
                        }
                ) {
                    // Pulsing Outer Rings (glowing design)
                    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = if (isSessionActive) 1.25f else 1.05f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1200, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "scale"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = pulseScale
                                scaleY = pulseScale
                            }
                            .background(RosePrimary.copy(alpha = 0.1f), CircleShape)
                    )

                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(RosePrimary, RosePrimary.copy(alpha = 0.8f))
                                ),
                                CircleShape
                            )
                            .shadow(8.dp, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$kickCount",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "KICKS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Text(
                    text = "Tap the heart above when you feel a kick!",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                // Session controllers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isSessionActive) {
                        OutlinedButton(
                            onClick = { viewModel.stopKickSession(resetOnly = true) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCrimson),
                            border = BorderStroke(1.dp, AlertCrimson),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { viewModel.saveKickSession() },
                            colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Session", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.startKickSession() },
                            colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Start Timer ⏱️", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Sessions Log list
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Session Logs 📜", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Today: $totalKicksToday kicks", color = RosePrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                if (allKicks.isEmpty()) {
                    Text(
                        text = "No kick sessions recorded yet. Start counting when baby is active.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                } else {
                    allKicks.take(6).forEach { entry ->
                        val timeStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(entry.timestamp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${entry.kickCount} Kicks logged",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = RosePrimary
                                )
                                Text(
                                    text = timeStr,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteKick(entry) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertCrimson.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 2: NUTRITION & DAILY INTAKE
// ----------------------------------------------------
@Composable
fun NutritionTrackerScreen(viewModel: MaternalViewModel) {
    val nutritionToday by viewModel.nutritionToday.collectAsState()
    val progressMap = viewModel.getTodayNutritionProgress()

    val categories = listOf(
        Triple("WATER", "Water Intake", Pair("Liters", 3f)),
        Triple("IRON", "Iron Pills", Pair("Pills", 1f)),
        Triple("CALCIUM", "Calcium Pills", Pair("Pills", 1f)),
        Triple("PROTEIN", "Protein (Lentils/Eggs/Milk)", Pair("Servings", 3f)),
        Triple("FRUITS_VEG", "Fruits & Vegetables", Pair("Servings", 3f))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Nutrition Guidelines 🍎", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SafeGreen)
                Text(
                    text = "A mother's daily diet must support fetal growth. Eat iron rich foods (greens, jaggery) and calcium (milk, ragi) daily, and drink clean water.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        Text("Today's Food Progress 🍽️", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        // Loop over the nutrition rows
        categories.forEach { (key, label, unitPair) ->
            val loggedVal = progressMap[key] ?: 0f
            val target = unitPair.second
            val unit = unitPair.first

            val percent = (loggedVal / target).coerceIn(0f, 1f)

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val icon = when (key) {
                                "WATER" -> Icons.Default.LocalDrink
                                "IRON" -> Icons.Default.Circle
                                "CALCIUM" -> Icons.Default.Thermostat
                                "PROTEIN" -> Icons.Default.BakeryDining
                                else -> Icons.Default.Eco
                            }
                            val color = when (key) {
                                "WATER" -> TealSecondary
                                "IRON" -> AlertCrimson
                                "CALCIUM" -> RosePrimary
                                else -> SafeGreen
                            }
                            Icon(icon, contentDescription = null, tint = color)
                            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Text(
                            text = String.format(Locale.US, "%.1f / %.0f %s", loggedVal, target, unit),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (percent >= 1f) SafeGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }

                    LinearProgressIndicator(
                        progress = { percent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (percent >= 1f) SafeGreen else RosePrimary,
                        trackColor = MaterialTheme.colorScheme.background
                    )

                    // Quick Log Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val addText = when (key) {
                            "WATER" -> "+ 0.5 L"
                            "IRON", "CALCIUM" -> "+ 1 Pill"
                            else -> "+ 1 Serve"
                        }
                        val addVal = when (key) {
                            "WATER" -> 0.5f
                            else -> 1.0f
                        }

                        TextButton(
                            onClick = { viewModel.logNutrition(key, addVal) },
                            colors = ButtonDefaults.textButtonColors(contentColor = RosePrimary),
                            modifier = Modifier.bounceClick { viewModel.logNutrition(key, addVal) }
                        ) {
                            Text(addText, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // Daily Log List
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Today's Food Log 📜", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                if (nutritionToday.isEmpty()) {
                    Text(
                        text = "No nutrition inputs recorded today. Use the buttons above to log.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                } else {
                    nutritionToday.forEach { entry ->
                        val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(entry.timestamp))
                        val cleanType = entry.mealType.replace("_", " ")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "$cleanType: +${entry.quantity}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = timeStr,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteNutrition(entry) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertCrimson.copy(alpha = 0.7f), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 3: CHECKUPS & CLINIC TIMELINE
// ----------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckupReminderScreen(viewModel: MaternalViewModel) {
    val allCheckups by viewModel.allCheckups.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Antenatal Schedule 📅", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = TealSecondary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Schedule", fontSize = 12.sp)
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Clinical Checkups Guidelines 🏥", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TealSecondary)
                Text(
                    text = "A safe pregnancy requires at least 4 health checkups: before 12 weeks, at 20 weeks, at 28 weeks, and at 36 weeks. Monitor weight & blood pressure at each visit.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        if (allCheckups.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Outlined.EventAvailable, contentDescription = null, modifier = Modifier.size(50.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    Text(
                        text = "No medical checkups planned yet.\nSchedule one to track doctor notes offline.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(allCheckups) { checkup ->
                    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(checkup.date))
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (checkup.isCompleted) SafeGreen.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (checkup.isCompleted) SafeGreen.copy(alpha = 0.3f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = dateStr,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (checkup.isCompleted) SafeGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Week ${checkup.gestationalWeek}",
                                        fontSize = 11.sp,
                                        color = TealSecondary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .background(TealSecondary.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Text(
                                    text = "Doctor: ${checkup.doctorName}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                if (checkup.weightKg > 0.0 || (checkup.systolicBp > 0 && checkup.diastolicBp > 0)) {
                                    Text(
                                        text = "Weight: ${checkup.weightKg} kg  |  BP: ${checkup.systolicBp}/${checkup.diastolicBp} mmHg",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Normal
                                    )
                                }

                                if (checkup.notes.isNotEmpty()) {
                                    Text(
                                        text = "Notes: ${checkup.notes}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }

                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Checkbox(
                                    checked = checkup.isCompleted,
                                    onCheckedChange = { viewModel.toggleCheckupCompletion(checkup) },
                                    colors = CheckboxDefaults.colors(checkedColor = SafeGreen)
                                )
                                IconButton(onClick = { viewModel.deleteCheckup(checkup) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertCrimson.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCheckupDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { date, doc, weight, sys, dia, notes ->
                viewModel.addCheckup(date, doc, weight, sys, dia, notes)
                showAddDialog = false
            }
        )
    }
}

// ----------------------------------------------------
// ADD CHECKUP DIALOG
// ----------------------------------------------------
@Composable
fun AddCheckupDialog(
    onDismiss: () -> Unit,
    onAdd: (Long, String, Double, Int, Int, String) -> Unit
) {
    var doctorName by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var systolicText by remember { mutableStateOf("") }
    var diastolicText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dateString by remember {
        val nextWeek = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 7) }
        mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(nextWeek.time))
    }

    var errorText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add Clinic Checkup 🏥",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TealSecondary
                )

                OutlinedTextField(
                    value = dateString,
                    onValueChange = { dateString = it },
                    label = { Text("Appointment Date (DD/MM/YYYY)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = doctorName,
                    onValueChange = { doctorName = it },
                    label = { Text("Doctor / Asha Worker Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = systolicText,
                        onValueChange = { systolicText = it },
                        label = { Text("BP Systolic") },
                        placeholder = { Text("e.g. 120") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = diastolicText,
                        onValueChange = { diastolicText = it },
                        label = { Text("BP Diastolic") },
                        placeholder = { Text("e.g. 80") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Medical Advice / Prescriptions") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText.isNotEmpty()) {
                    Text(errorText, color = AlertCrimson, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val dateParsed = try {
                                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                                sdf.isLenient = false
                                sdf.parse(dateString)?.time ?: 0L
                            } catch (e: Exception) {
                                0L
                            }
                            if (dateParsed == 0L) {
                                errorText = "Please enter a valid date (DD/MM/YYYY)"
                                return@Button
                            }
                            if (doctorName.trim().isEmpty()) {
                                errorText = "Please enter doctor's name"
                                return@Button
                            }

                            val weightVal = weightText.toDoubleOrNull() ?: 0.0
                            val sysVal = systolicText.toIntOrNull() ?: 0
                            val diaVal = diastolicText.toIntOrNull() ?: 0

                            onAdd(dateParsed, doctorName.trim(), weightVal, sysVal, diaVal, notes.trim())
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealSecondary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Add Checkup", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ----------------------------------------------------
// SCREEN 4: HEALTH ALERTS & RISK CALCULATOR
// ----------------------------------------------------
@Composable
fun HealthAlertScreen(viewModel: MaternalViewModel) {
    val allLogs by viewModel.allAlertLogs.collectAsState()
    val context = LocalContext.current

    // Questionnaire states
    var hasHeadache by remember { mutableStateOf(false) }
    var hasBlurryVision by remember { mutableStateOf(false) }
    var hasBleeding by remember { mutableStateOf(false) }
    var hasSwelling by remember { mutableStateOf(false) }
    var hasLowKicks by remember { mutableStateOf(false) }

    var systolicText by remember { mutableStateOf("") }
    var diastolicText by remember { mutableStateOf("") }

    var testTriggered by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("") }
    var resultSeverity by remember { mutableStateOf("SAFE") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High alert hotline card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AlertCrimson.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, AlertCrimson),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, tint = AlertCrimson)
                    Text("Emergency Contact Numbers 📞", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AlertCrimson)
                }
                Text(
                    text = "If you experience bleeding, severe cramps, or water leakage, do not wait. Call immediate medical help.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Call Ambulance button (108)
                    Button(
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                data = android.net.Uri.parse("tel:108")
                            }
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Ambulance (108)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    // Call Pregnancy Line button (102)
                    Button(
                        onClick = {
                            val intent = android.content.Intent(android.content.Intent.ACTION_DIAL).apply {
                                data = android.net.Uri.parse("tel:102")
                            }
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TealSecondary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Maternal Care (102)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Active Symptom Checker Form
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Rapid High-Risk Assessment 🩺", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                Text(
                    text = "Tick any warnings you are currently experiencing today for a clinical advice scan.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = hasHeadache, onCheckedChange = { hasHeadache = it })
                    Text("Severe headache / dizziness", fontSize = 13.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = hasBlurryVision, onCheckedChange = { hasBlurryVision = it })
                    Text("Blurred vision or double vision", fontSize = 13.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = hasBleeding, onCheckedChange = { hasBleeding = it })
                    Text("Vaginal bleeding or fluid leakage ⚠️", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AlertCrimson)
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = hasSwelling, onCheckedChange = { hasSwelling = it })
                    Text("Sudden swelling of face, hands, or feet", fontSize = 13.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(checked = hasLowKicks, onCheckedChange = { hasLowKicks = it })
                    Text("Low baby movements (<10 kicks in 2 hours)", fontSize = 13.sp)
                }

                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                Text("Enter Current Blood Pressure (BP):", fontSize = 13.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = systolicText,
                        onValueChange = { systolicText = it },
                        label = { Text("Systolic (Upper)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = diastolicText,
                        onValueChange = { diastolicText = it },
                        label = { Text("Diastolic (Lower)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = {
                        val sys = systolicText.toIntOrNull() ?: 120
                        val dia = diastolicText.toIntOrNull() ?: 80

                        val log = viewModel.assessAndLogWarningSigns(
                            hasHeadache = hasHeadache,
                            hasBlurryVision = hasBlurryVision,
                            hasBleeding = hasBleeding,
                            hasSwelling = hasSwelling,
                            hasLowKicks = hasLowKicks,
                            systolic = sys,
                            diastolic = dia
                        )

                        testTriggered = true
                        if (log == null) {
                            resultText = "✅ SAFE: No immediate risk symptoms identified. Continue regular nutrition and schedules!"
                            resultSeverity = "SAFE"
                        } else {
                            resultText = log.recommendation
                            resultSeverity = log.severity
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Scan Symptoms 🔍", fontWeight = FontWeight.Bold)
                }

                if (testTriggered) {
                    Text(
                        text = resultText,
                        color = if (resultSeverity == "HIGH") AlertCrimson else if (resultSeverity == "MEDIUM") RosePrimary else SafeGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(
                                if (resultSeverity == "HIGH") AlertCrimson.copy(alpha = 0.05f)
                                else if (resultSeverity == "MEDIUM") RosePrimary.copy(alpha = 0.05f)
                                else SafeGreen.copy(alpha = 0.05f),
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.dp,
                                if (resultSeverity == "HIGH") AlertCrimson.copy(alpha = 0.3f)
                                else if (resultSeverity == "MEDIUM") RosePrimary.copy(alpha = 0.3f)
                                else SafeGreen.copy(alpha = 0.3f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(14.dp)
                    )
                }
            }
        }

        // Assessment Log list
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("High-Risk Logs History 📜", fontWeight = FontWeight.Bold, fontSize = 15.sp)

                if (allLogs.isEmpty()) {
                    Text(
                        text = "No severe health symptoms logged yet. Stay healthy!",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                } else {
                    allLogs.forEach { log ->
                        val timeStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(log.timestamp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = log.warningSign,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = AlertCrimson
                                )
                                Text(
                                    text = "Severity: ${log.severity} | $timeStr",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteAlertLog(log) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AlertCrimson.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }
}
