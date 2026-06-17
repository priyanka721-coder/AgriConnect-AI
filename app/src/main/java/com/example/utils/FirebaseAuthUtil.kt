package com.example.utils

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirebaseAuthUtil {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val firestore by lazy { FirebaseFirestore.getInstance() }

    suspend fun signInWithEmail(email: String, password: String): Boolean {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun signUpWithEmail(email: String, password: String): Boolean {
        return try {
            auth.createUserWithEmailAndPassword(email, password).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun saveUserDetails(
        uid: String,
        name: String,
        language: String,
        village: String,
        district: String,
        state: String
    ): Boolean {
        return try {
            val userMap = hashMapOf(
                "name" to name,
                "language" to language,
                "village" to village,
                "district" to district,
                "state" to state
            )
            firestore.collection("users").document(uid).set(userMap).await()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getUserDetails(uid: String): Map<String, Any>? {
        return try {
            val snapshot = firestore.collection("users").document(uid).get().await()
            snapshot.data
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
    
    fun getLanguageCode(lang: String): String {
        return when (lang.lowercase()) {
            "hindi" -> "hi"
            "telugu" -> "te"
            else -> "en"
        }
    }
}
