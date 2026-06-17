package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.ui.theme.DarkGreen
import com.example.utils.TtsManager
import java.util.Locale

import com.example.utils.Translator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(viewModel: MainViewModel, navController: NavController) {
    var query by remember { mutableStateOf("") }
    val response by viewModel.aiResponse.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var isTtsEnabled by remember { mutableStateOf(true) }

    val context = LocalContext.current
    val ttsManager = remember { TtsManager(context) }

    val currentLang by viewModel.currentLanguage.collectAsState()
    
    LaunchedEffect(currentLang) {
        ttsManager.setLanguage(currentLang)
    }

    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val spokenText = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)
            if (!spokenText.isNullOrBlank()) {
                query = spokenText
                viewModel.askFarmingAssistant(query)
                query = ""
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { 
            ttsManager.shutdown()
            viewModel.clearAiResponse() 
        }
    }

    LaunchedEffect(response) {
        if (!response.isNullOrBlank() && isTtsEnabled) {
            ttsManager.setLanguage(currentLang)
            ttsManager.speak(response!!)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Translator.tr("Ask AI", currentLang), color = MaterialTheme.colorScheme.primary) },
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
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(androidx.compose.ui.Alignment.Center))
                } else if (response != null) {
                    Text(text = response!!, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                } else {
                    Text(
                        text = "I am AgriConnect AI. Ask me about farming, crop care, market prices, or weather patterns. You can type or use the voice input.",
                        fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            val langCode = when (currentLang) {
                                "hi" -> "hi-IN"
                                "te" -> "te-IN"
                                "ta" -> "ta-IN"
                                "kn" -> "kn-IN"
                                "ml" -> "ml-IN"
                                else -> "en-IN"
                            }
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, langCode)
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak now...")
                        }
                        try {
                            speechRecognizerLauncher.launch(intent)
                        } catch (e: Exception) {
                            android.widget.Toast.makeText(context, "Voice input not supported", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask a question...") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (query.isNotBlank()) {
                            ttsManager.stop() // Stop previous speech
                            viewModel.askFarmingAssistant(query)
                            query = ""
                        }
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
