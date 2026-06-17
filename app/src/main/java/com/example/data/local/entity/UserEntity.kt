package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val role: String,
    val address: String,
    val state: String,
    val district: String,
    val verificationStatus: String,
    val isVerified: Boolean = false,
    val isPhoneVerified: Boolean = false,
    val isEmailVerified: Boolean = false,
    val notificationToken: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginTime: Long = System.currentTimeMillis()
)
