package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class HealthEventType(val labelThai: String) {
    VACCINE("วัคซีน"),
    DEWORMING("ถ่ายพยาธิ"),
    CHECKUP("ตรวจสุขภาพ")
}

@Entity(tableName = "cat_profiles")
data class CatProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val breed: String = "",
    val birthDateEpochMs: Long? = null, // null = เริ่มต้นตั้งแต่แรกเกิด / ไม่ระบุวันเกิด
    val avatarUri: String? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_logs")
data class WeightLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val catId: Int,
    val weightKg: Double,
    val note: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "health_events")
data class HealthEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val catId: Int,
    val type: String = HealthEventType.VACCINE.name,
    val title: String,
    val dueDateEpochMs: Long,
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = true,
    val repeatMonthly: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "behavior_logs")
data class BehaviorLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val catId: Int,
    val eatingStatus: String,
    val drinkingStatus: String,
    val playfulness: String,
    val sleepStatus: String,
    val userNotes: String = "",
    val aiStatusLevel: String = "",
    val aiSummary: String = "",
    val aiCause: String = "",
    val aiConsequence: String = "",
    val aiRecommendations: String = "",
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "memory_photos")
data class MemoryPhoto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val catId: Int,
    val imageUri: String,
    val caption: String = "",
    val takenAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "qa_messages")
data class QaMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val role: String, // "user" or "model"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
