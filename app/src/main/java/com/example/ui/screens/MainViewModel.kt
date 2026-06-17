package com.example.ui.screens

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CropEntity
import com.example.data.local.entity.UserEntity
import com.example.data.repository.AiRepository
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appRepository = AppRepository(application.applicationContext)
    private val aiRepository = AiRepository()

    val currentUserId = appRepository.currentUserId.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser = _currentUser.asStateFlow()

    val allCrops = appRepository.getAllCrops().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse = _aiResponse.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _simulatedOtp = MutableStateFlow<String?>(null)
    val simulatedOtp = _simulatedOtp.asStateFlow()

    private val _otpSuccess = MutableStateFlow(false)
    val otpSuccess = _otpSuccess.asStateFlow()
    
    private val _loginError = MutableStateFlow<String?>(null)
    val loginError = _loginError.asStateFlow()

    private val _notifications = MutableStateFlow<List<com.example.data.local.entity.NotificationEntity>>(emptyList())
    val notifications = _notifications.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    private val _currentLanguage = MutableStateFlow("en")
    val currentLanguage = _currentLanguage.asStateFlow()

    fun setDarkMode(isDark: Boolean) {
        _isDarkMode.value = isDark
    }

    fun setLanguage(lang: String) {
        _currentLanguage.value = lang
    }

    init {
        viewModelScope.launch {
            appRepository.prePopulateData()
            currentUserId.collect { id ->
                if (id != null) {
                    appRepository.getUserById(id).collect { user ->
                        _currentUser.value = user
                    }
                    
                    // also load notifications
                    appRepository.getNotificationsByUser(id).collect { notifs ->
                        _notifications.value = notifs
                    }
                    
                } else {
                    _currentUser.value = null
                    _notifications.value = emptyList()
                }
            }
        }
    }

    fun sendOtp(phone: String) {
        viewModelScope.launch {
            // Simulate sending OTP (e.g. Firebase SMS)
            val otp = "123456" // Hardcoded for simulation, in real app Firebase handles this
            _simulatedOtp.value = otp
            // Wait, usually the UI should not see this, but for testing we show a toast
        }
    }

    fun login(uid: String) {
        viewModelScope.launch {
            var user: UserEntity? = appRepository.getUserById(uid).firstOrNull()

            if (user == null) {
                // Try fetching from Firestore
                val details = com.example.utils.FirebaseAuthUtil.getUserDetails(uid)
                if (details != null) {
                    user = UserEntity(
                        userId = uid,
                        fullName = details["name"] as? String ?: "User",
                        email = "",
                        phoneNumber = details["phone"] as? String ?: "",
                        role = "Farmer",
                        address = details["village"] as? String ?: "",
                        state = details["state"] as? String ?: "",
                        district = details["district"] as? String ?: "",
                        verificationStatus = "Verified",
                        isVerified = true,
                        isPhoneVerified = true
                    )
                    appRepository.registerUser(user)
                } else {
                    // Create dummy local user as fallback
                    user = UserEntity(
                        userId = uid,
                        fullName = "Farmer",
                        email = "",
                        phoneNumber = "",
                        role = "Farmer",
                        address = "",
                        state = "",
                        district = "",
                        verificationStatus = "Verified",
                        isVerified = true,
                        isPhoneVerified = true
                    )
                    appRepository.registerUser(user)
                }
            }

            user?.let { u ->
                appRepository.loginUser(u.userId)
                val notification = com.example.data.local.entity.NotificationEntity(
                    notificationId = UUID.randomUUID().toString(),
                    userId = u.userId,
                    title = "Login Successful",
                    message = "Login Successful. You have successfully signed in to AgriConnect AI."
                )
                appRepository.insertNotification(notification)
            }
        }
    }

    fun register(fullName: String, email: String, phone: String, role: String) {
        // Handled through login(uid) now
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun logout() {
        viewModelScope.launch {
            appRepository.logout()
        }
    }

    fun askFarmingAssistant(message: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = aiRepository.askFarmingAssistant(message, _currentLanguage.value)
            _aiResponse.value = response
            _isLoading.value = false
        }
    }
    
    fun clearAiResponse() {
        _aiResponse.value = null
    }

    fun getDiseaseAnalysis(bitmap: Bitmap) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = aiRepository.getDiseaseAnalysis(bitmap, _currentLanguage.value)
            _aiResponse.value = response
            _isLoading.value = false
        }
    }

    fun getPricePrediction(cropName: String, location: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val response = aiRepository.getPricePrediction(cropName, location, _currentLanguage.value)
            _aiResponse.value = response
            _isLoading.value = false
        }
    }
    
    fun addCrop(name: String, category: String, qty: Double, price: Double, desc: String, loc: String) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val crop = CropEntity(
                cropId = UUID.randomUUID().toString(),
                cropName = name,
                category = category,
                quantity = qty,
                pricePerKg = price,
                description = desc,
                imageUrl = "https://images.unsplash.com/photo-1592924357228-91a4daadcfea?q=80&w=600&auto=format&fit=crop",
                sellerId = user.userId,
                location = loc,
                harvestDate = System.currentTimeMillis(),
                status = "Available"
            )
            appRepository.insertCrop(crop)
        }
    }
}
