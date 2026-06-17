package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.LightGreen
import com.example.ui.theme.YellowAccent

import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.utils.TtsManager
import com.example.utils.Translator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: MainViewModel, navController: NavController) {
    val currentUser by viewModel.currentUser.collectAsState()
    val scrollState = rememberScrollState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    var isTtsEnabled by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val ttsManager = remember { TtsManager(context) }
    
    LaunchedEffect(currentLang) {
        ttsManager.setLanguage(currentLang)
    }

    DisposableEffect(Unit) {
        onDispose { ttsManager.shutdown() }
    }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AgriConnect AI",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreen,
                            letterSpacing = (-0.5).sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            Box(modifier = Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "SYSTEM ONLINE • ${currentUser?.role?.uppercase() ?: "USER"}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { 
                            isTtsEnabled = !isTtsEnabled
                            if (isTtsEnabled) {
                                ttsManager.speak("Welcome to AgriConnect AI dashboard. Navigate to Market, Fertilizer, Weather, Insights, Schemes, or Ask AI.")
                            } else {
                                ttsManager.stop()
                            }
                        }) {
                            Icon(if (isTtsEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff, contentDescription = "TTS", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { navController.navigate("settings") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { navController.navigate("notifications") }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { viewModel.logout(); navController.navigate("login") { popUpTo(0) } }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Weather & Soil Card (Gradient)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(DarkGreen, LightGreen)))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(Translator.tr("WEATHER & SOIL", currentLang), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.8f), letterSpacing = 2.sp)
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Text("28°C", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.CloudQueue, contentDescription = "Weather", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                        Text("Ideal for Harvesting", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White, modifier = Modifier.padding(top = 4.dp))
                    }
                    Box(modifier = Modifier.width(1.dp).height(60.dp).background(Color.White.copy(alpha = 0.2f)))
                    Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                        ProgressRow(Translator.tr("Humidity", currentLang), "64%", 0.64f)
                        Spacer(modifier = Modifier.height(8.dp))
                        ProgressRow(Translator.tr("Soil Moisture", currentLang), "42%", 0.42f)
                    }
                }
            }

            // Quick Actions Grid
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionItem(Translator.tr("Market", currentLang), Icons.Default.ShoppingCart, "marketplace", navController)
                    QuickActionItem(Translator.tr("Detect", currentLang), Icons.Default.BugReport, "disease_detection", navController)
                    QuickActionItem(Translator.tr("Fertilizer", currentLang), Icons.Default.Science, "fertilizer", navController)
                    QuickActionItem(Translator.tr("Weather", currentLang), Icons.Default.CloudQueue, "weather", navController)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionItem(Translator.tr("Insights", currentLang), Icons.Default.Analytics, "market_insights", navController)
                    QuickActionItem(Translator.tr("Schemes", currentLang), Icons.Default.AccountBalance, "schemes", navController)
                    QuickActionItem(Translator.tr("Predict", currentLang), Icons.Default.TrendingUp, "price_prediction", navController)
                    QuickActionItem(Translator.tr("Ask AI", currentLang), Icons.Default.ChatBubble, "ai_assistant", navController)
                }
            }

            // Market Insights Section
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.TrendingUp, contentDescription = null, tint = LightGreen, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(Translator.tr("Market Insights", currentLang), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Box(
                            modifier = Modifier
                                .background(LightGreen.copy(alpha = 0.1f), RoundedCornerShape(percent = 50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(Translator.tr("AI LIVE", currentLang), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
                        }
                    }

                    // Insight Row 1
                    InsightRow(Translator.tr("Sona Masuri Rice", currentLang), Translator.tr("Prediction", currentLang) + ": +12%", "₹2,450/q", Translator.tr("Hold", currentLang), true)
                    Spacer(modifier = Modifier.height(12.dp))
                    InsightRow(Translator.tr("Guntur Red Chilli", currentLang), Translator.tr("Prediction", currentLang) + ": -5%", "₹18,200/q", Translator.tr("Sell Now", currentLang), false)
                }
            }

            // AI Suggestion Banner
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkGreen.copy(alpha = 0.1f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { navController.navigate("ai_assistant") }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehindLeftBorder(YellowAccent)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).background(DarkGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = YellowAccent, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(Translator.tr("AI Assistant Suggestion", currentLang), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(Translator.tr("\"Current soil PH 6.4 is optimal for planting. Start sowing soon.\"", currentLang), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            // Re-adding the original user's app layout request:
            Text("${Translator.tr("Logged in as:", currentLang)} ${currentUser?.fullName ?: "User"}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }
    }
}

fun Modifier.drawBehindLeftBorder(color: Color) = this.border(
    width = 4.dp,
    color = color,
    shape = RoundedCornerShape(
        topStart = 24.dp,
        bottomStart = 24.dp,
        topEnd = 0.dp,
        bottomEnd = 0.dp
    )
).clip(RoundedCornerShape(24.dp))

@Composable
fun ProgressRow(label: String, value: String, progress: Float) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
            Text(value, fontSize = 11.sp, color = Color.White)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(4.dp)
                    .background(YellowAccent, CircleShape)
            )
        }
    }
}

@Composable
fun QuickActionItem(title: String, icon: ImageVector, route: String, navController: NavController) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { navController.navigate(route) }
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant),
            shadowElevation = 2.dp,
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(icon, contentDescription = title, tint = DarkGreen)
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(title.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, letterSpacing = (-0.5).sp)
    }
}

@Composable
fun InsightRow(title: String, subtitle: String, price: String, actionText: String, isPositive: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(if (isPositive) Color(0xFFFEF9C3).copy(alpha = 0.8f) else Color(0xFFFEE2E2).copy(alpha = 0.8f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(if (isPositive) "🌾" else "🌶️", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(price, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (isPositive) DarkGreen else MaterialTheme.colorScheme.onSurface)
            Text(actionText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isPositive) LightGreen else Color(0xFFEF4444))
        }
    }
}

