package com.example.matru_snehhealth.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kick_entries")
data class KickEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val kickCount: Int,
    val dateString: String // format "yyyy-MM-dd" for daily aggregation
)

@Entity(tableName = "nutrition_entries")
data class NutritionEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealType: String, // "WATER", "IRON", "CALCIUM", "PROTEIN", "FRUITS_VEG"
    val quantity: Float, // e.g. liters of water, pills of iron, grams of protein
    val timestamp: Long,
    val dateString: String // format "yyyy-MM-dd"
)

@Entity(tableName = "checkup_entries")
data class CheckupEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long, // timestamp
    val gestationalWeek: Int,
    val doctorName: String,
    val weightKg: Double,
    val systolicBp: Int,
    val diastolicBp: Int,
    val notes: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "health_alert_logs")
data class HealthAlertLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val warningSign: String, // "Severe Headache", "High BP", "Vaginal Bleeding", "Low Kick Activity", "Swelling of Hands/Face"
    val severity: String, // "HIGH", "MEDIUM"
    val timestamp: Long,
    val recommendation: String
)
