package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Air
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.LightGreen
import com.example.utils.TtsManager

import com.example.utils.Translator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherScreen(viewModel: MainViewModel, navController: NavController) {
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
            TopAppBar(
                title = { Text(Translator.tr("Weather", currentLang), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        isTtsEnabled = !isTtsEnabled
                        if (!isTtsEnabled) ttsManager.stop()
                    }) {
                        Icon(
                            if (isTtsEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff, 
                            contentDescription = "Toggle Speech", tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CurrentWeatherCard(ttsManager, currentLang)
            }
            item {
                Text(Translator.tr("Weather Forecast", currentLang), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val days = listOf("Mon" to "28°C", "Tue" to "29°C", "Wed" to "27°C", "Thu" to "25°C", "Fri" to "26°C", "Sat" to "30°C", "Sun" to "31°C")
                    items(days.size) { index ->
                        DayWeatherCard(days[index].first, days[index].second)
                    }
                }
            }
            item {
                Text(Translator.tr("Farming Suggestions", currentLang), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(vertical = 8.dp))
                FarmingSuggestionCard(
                    title = Translator.tr("Irrigation recommendation", currentLang),
                    desc = "No rainfall expected in the next 3 days. Recommend deep irrigation for thirsty crops like rice and sugarcane.",
                    icon = Icons.Default.WaterDrop
                )
                Spacer(modifier = Modifier.height(12.dp))
                FarmingSuggestionCard(
                    title = Translator.tr("Harvest planning", currentLang),
                    desc = "Clear skies this weekend. Excellent conditions for harvesting grains and drying them outdoors.",
                    icon = Icons.Default.Info
                )
            }
        }
    }
}

@Composable
fun CurrentWeatherCard(ttsManager: TtsManager, currentLang: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkGreen),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(Translator.tr("Today's Condition", currentLang), color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                IconButton(onClick = {
                    ttsManager.speak("Today's condition is Partly Cloudy. Temperature is 28 degrees Celsius. Humidity is 64 percent. Wind speed is 12 kilometers per hour.")
                }) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Speak", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("28°C", fontSize = 48.sp, color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(16.dp))
                Icon(Icons.Default.CloudQueue, contentDescription = "Cloudy", tint = Color.White, modifier = Modifier.size(48.dp))
            }
            Text(Translator.tr("Partly Cloudy", currentLang), color = Color.White, fontSize = 18.sp, modifier = Modifier.padding(top = 4.dp))
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WeatherDetailItem(Icons.Default.WaterDrop, Translator.tr("Rainfall", currentLang), "0%")
                WeatherDetailItem(Icons.Default.Air, Translator.tr("Humidity", currentLang), "64%")
                WeatherDetailItem(Icons.Default.Air, Translator.tr("Wind Speed", currentLang), "12 km/h")
            }
        }
    }
}

@Composable
fun WeatherDetailItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = LightGreen, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
    }
}

@Composable
fun DayWeatherCard(day: String, temp: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(day, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))
            Icon(Icons.Default.CloudQueue, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(8.dp))
            Text(temp, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun FarmingSuggestionCard(title: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(LightGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Text(desc, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
