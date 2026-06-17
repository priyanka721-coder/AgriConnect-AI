package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val buyerId: String,
    val sellerId: String,
    val cropId: String,
    val quantity: Double,
    val amount: Double,
    val paymentStatus: String, // Pending, Paid
    val deliveryStatus: String, // Processing, Shipped, Delivered
    val createdAt: Long = System.currentTimeMillis()
)
