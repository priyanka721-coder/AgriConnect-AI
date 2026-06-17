package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crops")
data class CropEntity(
    @PrimaryKey val cropId: String,
    val cropName: String,
    val category: String,
    val quantity: Double, // in Kg
    val pricePerKg: Double,
    val description: String,
    val imageUrl: String?, // Or base64 string
    val sellerId: String,
    val location: String,
    val harvestDate: Long,
    val status: String, // Available, Sold Out
    val createdAt: Long = System.currentTimeMillis()
)
