package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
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
fun FertilizerScreen(viewModel: MainViewModel, navController: NavController) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    var selectedCrop by remember { mutableStateOf("Rice") }
    val crops = listOf("Tomato", "Rice", "Cotton", "Wheat", "Maize")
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
                title = { Text(Translator.tr("Fertilizer Advisor", currentLang), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Dropdown to select crop
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Select Crop", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        crops.forEach { crop ->
                            FilterChip(
                                selected = selectedCrop == crop,
                                onClick = { selectedCrop = crop },
                                label = { Text(crop) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    val info = getFertilizerInfoForCrop(selectedCrop)
                    FertilizerDetailCard(info, ttsManager, isTtsEnabled, currentLang)
                }
            }
        }
    }
}

@Composable
fun FertilizerDetailCard(info: FertilizerInfo, ttsManager: TtsManager, isTtsEnabled: Boolean, currentLang: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Science, contentDescription = null, tint = LightGreen, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Recommendations for ${Translator.tr(info.crop, currentLang)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    val text = "Fertilizer recommendations for ${info.crop}. Recommended chemical fertilizer: ${info.chemicalFertilizer}. Quantity: ${info.quantity}. Organic option: ${info.organicOption}. Best time to apply: ${info.bestTime}. Application method: ${info.method}. Estimated cost: ${info.estimatedCost}."
                    ttsManager.speak(text)
                }) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Speak", tint = MaterialTheme.colorScheme.primary)
                }
            }
            Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.surfaceVariant)
            
            DetailRow(Translator.tr("Chemical Fertilizer", currentLang), Translator.tr(info.chemicalFertilizer, currentLang))
            DetailRow(Translator.tr("Quantity", currentLang), info.quantity)
            DetailRow(Translator.tr("Organic Option", currentLang), Translator.tr(info.organicOption, currentLang))
            DetailRow(Translator.tr("Application Method", currentLang), info.method)
            DetailRow(Translator.tr("Best Time to Apply", currentLang), info.bestTime)
            DetailRow(Translator.tr("Estimated Cost (per Acre)", currentLang), info.estimatedCost)
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(text = label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
        Text(text = value, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 2.dp))
    }
}

data class FertilizerInfo(
    val crop: String,
    val chemicalFertilizer: String,
    val quantity: String,
    val organicOption: String,
    val method: String,
    val bestTime: String,
    val estimatedCost: String
)

fun getFertilizerInfoForCrop(crop: String): FertilizerInfo {
    return when (crop) {
        "Rice" -> FertilizerInfo("Rice", "Urea (Nitrogen-heavy), DAP", "100 kg Urea + 50 kg DAP / acre", "Neem Cake, Vermicompost", "Broadcasting", "Basal dose at sowing, Top dressing at tillering", "₹2,500 - ₹3,000")
        "Tomato" -> FertilizerInfo("Tomato", "NPK 19:19:19, Calcium Nitrate", "50 kg NPK / acre", "Bone Meal, Cow Dung Manure", "Drip fertigation or ring placement", "Every 15-20 days during flowering/fruiting", "₹4,000 - ₹5,000")
        "Cotton" -> FertilizerInfo("Cotton", "NPK 10:26:26, MOP", "70 kg NPK / acre", "Compost, Castor cake", "Deep placement", "Basal dose, then squared flowering", "₹3,500")
        "Wheat" -> FertilizerInfo("Wheat", "Urea, SSP", "80 kg Urea, 100 kg SSP / acre", "Farmyard Manure", "Drill placement with seeds", "Before irrigation", "₹2,800")
        "Maize" -> FertilizerInfo("Maize", "Urea, Zinc Sulphate", "120 kg Urea, 10 kg Zinc / acre", "Poultry Manure", "Band placement", "V6 and V10 leaf stages", "₹3,200")
        else -> FertilizerInfo(crop, "Generic NPK blend", "50 kg / acre", "Farmyard Manure", "Broadcasting", "At sowing", "₹2,000")
    }
}
