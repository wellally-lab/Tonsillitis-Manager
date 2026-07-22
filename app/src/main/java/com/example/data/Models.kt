package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "symptom_logs")
data class SymptomLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val recordTime: Long,
    val temperature: Float,
    val painLevel: Int, // 1 to 5
    val throatCondition: String, // Comma-separated like "红肿,化脓"
    val localPhotoPath: String? = null // local photo filename
)

@Entity(tableName = "medication_courses")
data class MedicationCourse(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val drugName: String,
    val totalDays: Int,
    val startDate: Long,
    val isCompleted: Boolean = false
)

@Entity(
    tableName = "dose_reminders",
    foreignKeys = [
        ForeignKey(
            entity = MedicationCourse::class,
            parentColumns = ["id"],
            childColumns = ["courseId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class DoseReminder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val scheduledTime: Long,
    val takenTime: Long? = null // timestamp of action, null if not taken
)
