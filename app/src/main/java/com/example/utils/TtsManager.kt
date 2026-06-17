package com.example.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

class TtsManager(private val context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var pendingText: String? = null
    private var currentLangCode: String = "en"

    init {
        tts = TextToSpeech(context, this)
    }

    fun setLanguage(langCode: String) {
        currentLangCode = langCode
        if (isInitialized) {
            val locale = when (langCode) {
                "hi" -> Locale("hi", "IN")
                "te" -> Locale("te", "IN")
                "ta" -> Locale("ta", "IN")
                "kn" -> Locale("kn", "IN")
                "ml" -> Locale("ml", "IN")
                else -> Locale("en", "IN")
            }
            tts?.language = locale
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isInitialized = true
            setLanguage(currentLangCode)
            pendingText?.let {
                speak(it)
                pendingText = null
            }
        } else {
            Toast.makeText(context, "Voice synthesis not supported on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    fun speak(text: String) {
        Toast.makeText(context, "🗣️ ${text.take(40)}...", Toast.LENGTH_SHORT).show()
        if (isInitialized) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        } else {
            pendingText = text
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
