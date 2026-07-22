package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SymptomLog::class, MedicationCourse::class, DoseReminder::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun symptomLogDao(): SymptomLogDao
    abstract fun medicationCourseDao(): MedicationCourseDao
    abstract fun doseReminderDao(): DoseReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "run_sao_guan_jia_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
