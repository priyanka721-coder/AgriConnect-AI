package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "disease_reports")
data class DiseaseReportEntity(
    @PrimaryKey val reportId: String,
    val userId: String,
    val cropImageBase64: String?,
    val diseaseName: String,
    val confidenceScore: Double,
    val treatmentRecommendation: String,
    val createdAt: Long = System.currentTimeMillis()
)
