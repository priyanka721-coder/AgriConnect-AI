package com.example.data.repository

import android.graphics.Bitmap
import android.util.Base64
import com.example.BuildConfig
import com.example.networking.Content
import com.example.networking.GenerateContentRequest
import com.example.networking.InlineData
import com.example.networking.Part
import com.example.networking.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class AiRepository {
    private val apiKey = BuildConfig.GEMINI_API_KEY

    suspend fun getPricePrediction(cropName: String, location: String, language: String): String = withContext(Dispatchers.IO) {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") return@withContext "Gemini API key is missing or invalid. Please configure the Secrets panel."
        
        val prompt = "Analyze the historical market data and provide a future price prediction and a sell/wait recommendation for $cropName in $location. Be concise, provide the estimated price range per kg and a brief justification. IMPORTANT: You MUST respond entirely in the language corresponding to this language code: $language."
        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt))))
        )
        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response from AI."
        } catch (e: Exception) {
            "Error analyzing data: ${e.localizedMessage}"
        }
    }

    suspend fun getDiseaseAnalysis(bitmap: Bitmap, language: String): String = withContext(Dispatchers.IO) {
         if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") return@withContext "Gemini API key is missing or invalid. Please configure the Secrets panel."

        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
        val base64Image = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
        
        val prompt = "You are an expert agronomist. Analyze this crop image to detect any diseases. Provide the predicted disease name, a confidence score percentage, and a treatment recommendation. Keep it structured but concise. IMPORTANT: You MUST respond entirely in the language corresponding to this language code: $language."
        
        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                    )
                )
            )
        )
        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Could not analyze the image."
        } catch (e: Exception) {
            "Error analyzing image: ${e.localizedMessage}"
        }
    }
    
    suspend fun askFarmingAssistant(message: String, language: String): String = withContext(Dispatchers.IO) {
         if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") return@withContext "Gemini API key is missing or invalid."

        val request = GenerateContentRequest(
            systemInstruction = Content(parts = listOf(Part(text = "You are a highly helpful and expert farming assistant named AgriConnect AI. Answer questions related to agriculture, crops, climate, tools, and farming techniques. Provide clear, supportive, and practical advice. IMPORTANT: You MUST respond entirely in the language corresponding to this language code: $language. Do NOT use English if another language is requested."))),
            contents = listOf(Content(parts = listOf(Part(text = message))))
        )
        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response"
        } catch (e: Exception) {
            "Error: ${e.localizedMessage}"
        }
    }
}
