package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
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
fun SchemesScreen(viewModel: MainViewModel, navController: NavController) {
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

    val schemes = listOf(
        SchemeModel("PM-KISAN", "Pradhan Mantri Kisan Samman Nidhi. Eligible farmers receive ₹6,000 per year in 3 equal installments.", "All landholding farmers' families", "₹6,000 per year direct income support", "Aadhaar Card, Bank Account, Land Records"),
        SchemeModel("PMFBY", "Pradhan Mantri Fasal Bima Yojana. Comprehensive crop insurance from pre-sowing to post-harvest.", "Farmers growing notified crops", "Crop insurance against natural calamities", "Aadhaar Card, Land Records, Crop Sowing Certificate"),
        SchemeModel("Kisan Credit Card (KCC)", "Provides farmers with timely access to credit for agricultural needs.", "Farmers, Tenant farmers, Sharecroppers", "Low-interest loans up to ₹3 lakh", "Aadhaar, PAN, Land Records, Recent Photos"),
        SchemeModel("Soil Health Card", "Issues soil health cards to farmers to promote balanced use of fertilizers.", "All active farmers", "Crop-wise recommendations of nutrients and fertilizers", "Farmer registered details, Soil Sample"),
        SchemeModel("Rythu Bharosa", "Financial assistance to farmers in Andhra Pradesh.", "Farmers in AP with up to 5 acres of land", "₹13,500 per year", "Aadhaar, AP Land Records, Bank Account")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Translator.tr("Schemes", currentLang), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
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
            items(schemes) { scheme ->
                SchemeCard(scheme, ttsManager, currentLang)
            }
        }
    }
}

@Composable
fun SchemeCard(scheme: SchemeModel, ttsManager: TtsManager, currentLang: String) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).background(LightGreen.copy(alpha=0.2f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(scheme.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    ttsManager.speak("${scheme.name}. ${scheme.description}. Benefits: ${scheme.benefits}.")
                }) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Speak", tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(Translator.tr(scheme.description, currentLang), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (isExpanded) {
                Divider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.surfaceVariant)
                SchemeDetail(Translator.tr("Eligibility", currentLang), Translator.tr(scheme.eligibility, currentLang))
                SchemeDetail(Translator.tr("Benefits", currentLang), Translator.tr(scheme.benefits, currentLang))
                SchemeDetail(Translator.tr("Required Docs", currentLang), Translator.tr(scheme.documents, currentLang))
                
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { /* TODO Apply */ },
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(Translator.tr("Apply Now", currentLang))
                }
            }
        }
    }
}


@Composable
fun SchemeDetail(title: String, desc: String) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
        Text(desc, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

data class SchemeModel(
    val name: String,
    val description: String,
    val eligibility: String,
    val benefits: String,
    val documents: String
)
