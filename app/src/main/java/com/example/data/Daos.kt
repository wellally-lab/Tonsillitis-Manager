package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SymptomLogDao {
    @Query("SELECT * FROM symptom_logs ORDER BY recordTime DESC")
    fun getAllLogs(): Flow<List<SymptomLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SymptomLog)

    @Query("DELETE FROM symptom_logs WHERE id = :id")
    suspend fun deleteLogById(id: Int)
}

@Dao
interface MedicationCourseDao {
    @Query("SELECT * FROM medication_courses ORDER BY startDate DESC")
    fun getAllCourses(): Flow<List<MedicationCourse>>

    @Query("SELECT * FROM medication_courses WHERE isCompleted = 0 LIMIT 1")
    fun getActiveCourse(): Flow<MedicationCourse?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: MedicationCourse): Long

    @Update
    suspend fun updateCourse(course: MedicationCourse)

    @Query("DELETE FROM medication_courses WHERE id = :id")
    suspend fun deleteCourseById(id: Int)
}

@Dao
interface DoseReminderDao {
    @Query("SELECT * FROM dose_reminders WHERE courseId = :courseId ORDER BY scheduledTime ASC")
    fun getRemindersForCourse(courseId: Int): Flow<List<DoseReminder>>

    @Query("SELECT * FROM dose_reminders ORDER BY scheduledTime ASC")
    fun getAllReminders(): Flow<List<DoseReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<DoseReminder>)

    @Update
    suspend fun updateReminder(reminder: DoseReminder)

    @Query("UPDATE dose_reminders SET takenTime = :takenTime WHERE id = :id")
    suspend fun updateReminderStatus(id: Int, takenTime: Long?)
}
