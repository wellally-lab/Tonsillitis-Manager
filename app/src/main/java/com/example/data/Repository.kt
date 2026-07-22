package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val symptomLogDao: SymptomLogDao,
    private val medicationCourseDao: MedicationCourseDao,
    private val doseReminderDao: DoseReminderDao
) {
    val allLogs: Flow<List<SymptomLog>> = symptomLogDao.getAllLogs()
    val allCourses: Flow<List<MedicationCourse>> = medicationCourseDao.getAllCourses()
    val activeCourse: Flow<MedicationCourse?> = medicationCourseDao.getActiveCourse()
    val allReminders: Flow<List<DoseReminder>> = doseReminderDao.getAllReminders()

    suspend fun insertLog(log: SymptomLog) {
        symptomLogDao.insertLog(log)
    }

    suspend fun deleteLogById(id: Int) {
        symptomLogDao.deleteLogById(id)
    }

    suspend fun insertCourse(course: MedicationCourse): Long {
        return medicationCourseDao.insertCourse(course)
    }

    suspend fun updateCourse(course: MedicationCourse) {
        medicationCourseDao.updateCourse(course)
    }

    suspend fun deleteCourseById(id: Int) {
        medicationCourseDao.deleteCourseById(id)
    }

    fun getRemindersForCourse(courseId: Int): Flow<List<DoseReminder>> {
        return doseReminderDao.getRemindersForCourse(courseId)
    }

    suspend fun insertReminders(reminders: List<DoseReminder>) {
        doseReminderDao.insertReminders(reminders)
    }

    suspend fun updateReminder(reminder: DoseReminder) {
        doseReminderDao.updateReminder(reminder)
    }

    suspend fun updateReminderStatus(id: Int, takenTime: Long?) {
        doseReminderDao.updateReminderStatus(id, takenTime)
    }
}
