package com.example.ui

import android.app.Application
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = AppRepository(
        db.symptomLogDao(),
        db.medicationCourseDao(),
        db.doseReminderDao()
    )

    // Flow of all symptoms
    val allLogs: StateFlow<List<SymptomLog>> = repository.allLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Flow of historical courses
    val allCourses: StateFlow<List<MedicationCourse>> = repository.allCourses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Active course
    val activeCourse: StateFlow<MedicationCourse?> = repository.activeCourse
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Reminders for the active course
    val activeCourseReminders: StateFlow<List<DoseReminder>> = activeCourse.flatMapLatest { course ->
        if (course != null) {
            repository.getRemindersForCourse(course.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Temporary log form state
    var selectedTemperature = 36.5f
    var selectedPainLevel = 1
    val selectedConditions = mutableStateListOf<String>()
    var currentPhotoPath: String? = null

    init {
        // Automatically pre-populate realistic mock data if empty, so the user has immediate reports & logs
        viewModelScope.launch {
            repository.allLogs.first().let {
                if (it.isEmpty()) {
                    seedDemoData()
                }
            }
        }
    }

    private fun seedDemoData() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val oneDay = 24 * 60 * 60 * 1000L

            // Logs representing typical recurrent tonsillitis episodes over the last year
            val logs = listOf(
                SymptomLog(
                    recordTime = now - 1 * oneDay,
                    temperature = 36.5f,
                    painLevel = 1,
                    throatCondition = "健康",
                    localPhotoPath = null
                ),
                SymptomLog(
                    recordTime = now - 12 * oneDay,
                    temperature = 38.8f,
                    painLevel = 4,
                    throatCondition = "红肿,化脓",
                    localPhotoPath = "demo_inflamed_1.jpg"
                ),
                SymptomLog(
                    recordTime = now - 13 * oneDay,
                    temperature = 39.1f,
                    painLevel = 5,
                    throatCondition = "化脓,红肿,白斑",
                    localPhotoPath = "demo_inflamed_2.jpg"
                ),
                SymptomLog(
                    recordTime = now - 14 * oneDay,
                    temperature = 38.2f,
                    painLevel = 3,
                    throatCondition = "红肿",
                    localPhotoPath = null
                ),
                SymptomLog(
                    recordTime = now - 45 * oneDay,
                    temperature = 38.6f,
                    painLevel = 4,
                    throatCondition = "红肿,化脓",
                    localPhotoPath = null
                ),
                SymptomLog(
                    recordTime = now - 90 * oneDay,
                    temperature = 39.3f,
                    painLevel = 5,
                    throatCondition = "红肿,化脓,白斑",
                    localPhotoPath = "demo_inflamed_3.jpg"
                ),
                SymptomLog(
                    recordTime = now - 150 * oneDay,
                    temperature = 38.7f,
                    painLevel = 4,
                    throatCondition = "红肿,化脓",
                    localPhotoPath = null
                ),
                SymptomLog(
                    recordTime = now - 220 * oneDay,
                    temperature = 39.0f,
                    painLevel = 5,
                    throatCondition = "化脓,红肿",
                    localPhotoPath = null
                ),
                SymptomLog(
                    recordTime = now - 300 * oneDay,
                    temperature = 38.4f,
                    painLevel = 4,
                    throatCondition = "红肿",
                    localPhotoPath = null
                )
            )

            for (log in logs) {
                repository.insertLog(log)
            }

            // A completed medication course 2 weeks ago
            val courseId = repository.insertCourse(
                MedicationCourse(
                    drugName = "阿莫西林克拉维酸钾",
                    totalDays = 7,
                    startDate = now - 18 * oneDay,
                    isCompleted = true
                )
            )

            val reminders = mutableListOf<DoseReminder>()
            for (i in 0 until 21) { // 3 times a day for 7 days
                val scheduled = (now - 18 * oneDay) + (i * 8 * 60 * 60 * 1000L)
                reminders.add(
                    DoseReminder(
                        courseId = courseId.toInt(),
                        scheduledTime = scheduled,
                        takenTime = scheduled + (10 * 60 * 1000L) // Taken 10 mins late
                    )
                )
            }
            repository.insertReminders(reminders)
        }
    }

    // Insert new log
    fun addSymptomLog(
        temperature: Float,
        painLevel: Int,
        conditions: List<String>,
        photoPath: String?
    ) {
        viewModelScope.launch {
            val condStr = if (conditions.isEmpty()) "健康" else conditions.joinToString(",")
            val log = SymptomLog(
                recordTime = System.currentTimeMillis(),
                temperature = temperature,
                painLevel = painLevel,
                throatCondition = condStr,
                localPhotoPath = photoPath
            )
            repository.insertLog(log)
        }
    }

    // Delete a log
    fun deleteLog(id: Int) {
        viewModelScope.launch {
            repository.deleteLogById(id)
        }
    }

    // Create a new medication course with scheduled reminders
    fun startNewCourse(drugName: String, totalDays: Int, timesPerDay: Int) {
        viewModelScope.launch {
            // First complete/deactivate any existing courses
            val currentActive = repository.activeCourse.first()
            if (currentActive != null) {
                repository.updateCourse(currentActive.copy(isCompleted = true))
            }

            val now = System.currentTimeMillis()
            val course = MedicationCourse(
                drugName = drugName,
                totalDays = totalDays,
                startDate = now,
                isCompleted = false
            )

            val courseId = repository.insertCourse(course).toInt()

            // Calculate interval in hours
            val intervalMs = (24 / timesPerDay) * 60 * 60 * 1000L
            val totalDoses = totalDays * timesPerDay
            val reminders = mutableListOf<DoseReminder>()

            for (i in 0 until totalDoses) {
                // First dose starts shortly, subsequent doses spaced by interval
                val scheduledTime = now + (i * intervalMs)
                reminders.add(
                    DoseReminder(
                        courseId = courseId,
                        scheduledTime = scheduledTime,
                        takenTime = null
                    )
                )
            }

            repository.insertReminders(reminders)
        }
    }

    // Mark a reminder taken or untaken
    fun toggleReminderTaken(id: Int, isTaken: Boolean) {
        viewModelScope.launch {
            val takenTime = if (isTaken) System.currentTimeMillis() else null
            repository.updateReminderStatus(id, takenTime)

            // Auto complete course if all are taken
            val active = activeCourse.value
            if (active != null) {
                val rems = repository.getRemindersForCourse(active.id).first()
                val updatedRemList = rems.map {
                    if (it.id == id) it.copy(takenTime = takenTime) else it
                }
                val allTaken = updatedRemList.all { it.takenTime != null }
                if (allTaken) {
                    repository.updateCourse(active.copy(isCompleted = true))
                }
            }
        }
    }

    // Manually complete a course early
    fun completeCourseManually() {
        viewModelScope.launch {
            val active = activeCourse.value
            if (active != null) {
                repository.updateCourse(active.copy(isCompleted = true))
            }
        }
    }

    // Export PDF Report function
    fun exportPdfReport(rangeMonths: Int, onComplete: (File?) -> Unit) {
        viewModelScope.launch {
            try {
                val logs = repository.allLogs.first()
                val courses = repository.allCourses.first()

                // Filter logs based on date range
                val cutoffTime = System.currentTimeMillis() - (rangeMonths * 30L * 24 * 60 * 60 * 1000)
                val filteredLogs = logs.filter { it.recordTime >= cutoffTime }

                val pdfDocument = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas

                val paint = Paint()
                paint.isAntiAlias = true

                // Header section
                paint.color = Color.parseColor("#334155")
                paint.textSize = 20f
                paint.isFakeBoldText = true
                canvas.drawText("【润嗓管家】扁桃体炎诊疗随访报告", 50f, 60f, paint)

                paint.strokeWidth = 1.5f
                paint.color = Color.parseColor("#4FD1C5")
                canvas.drawLine(50f, 80f, 545f, 80f, paint)

                // Meta Info
                paint.isFakeBoldText = false
                paint.textSize = 10f
                paint.color = Color.parseColor("#475569")
                val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(Date())
                canvas.drawText("生成时间: $dateStr (端侧本地生成)", 50f, 105f, paint)
                canvas.drawText("筛选范围: 最近 ${rangeMonths} 个月", 350f, 105f, paint)

                // Stats Section
                paint.color = Color.parseColor("#F1F5F9")
                canvas.drawRect(50f, 125f, 545f, 225f, paint)

                val totalLogs = filteredLogs.size
                val highFeverLogs = filteredLogs.count { it.temperature >= 38.5f }
                val purulentLogs = filteredLogs.count { it.throatCondition.contains("化脓") }
                val avgTemp = if (totalLogs > 0) filteredLogs.map { it.temperature }.average() else 36.6
                val maxTemp = if (totalLogs > 0) filteredLogs.map { it.temperature }.maxOrNull() ?: 36.6f else 36.6f

                paint.color = Color.parseColor("#334155")
                paint.isFakeBoldText = true
                paint.textSize = 12f
                canvas.drawText("数据统计摘要", 65f, 145f, paint)

                paint.isFakeBoldText = false
                paint.textSize = 10f
                paint.color = Color.parseColor("#475569")
                canvas.drawText("随访日志条数: ${totalLogs} 条", 65f, 170f, paint)
                canvas.drawText("中高发热 (>=38.5℃): ${highFeverLogs} 次", 65f, 190f, paint)
                canvas.drawText("最高发热记录: ${String.format(Locale.CHINA, "%.1f", maxTemp)}℃", 65f, 210f, paint)

                canvas.drawText("扁桃体化脓记录: ${purulentLogs} 次", 280f, 170f, paint)
                canvas.drawText("平均体温记录: ${String.format(Locale.CHINA, "%.1f", avgTemp)}℃", 280f, 190f, paint)
                canvas.drawText("进行用药疗程: ${courses.size} 个", 280f, 210f, paint)

                // Surgical Indications Card
                paint.color = Color.parseColor("#F8FAFC")
                canvas.drawRect(50f, 240f, 545f, 370f, paint)

                paint.color = Color.parseColor("#334155")
                paint.isFakeBoldText = true
                paint.textSize = 12f
                canvas.drawText("扁桃体切除手术指征评估 (Paradise标准)", 65f, 260f, paint)

                // Let's count episodes (grouped symptoms within close periods or severe pain)
                // In Paradise criteria: 7 episodes in past year
                val oneYearAgo = System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000
                val severeEpisodesPastYear = logs.count { it.recordTime >= oneYearAgo && (it.painLevel >= 3 || it.temperature >= 38.0) }
                val meetsSurgical = severeEpisodesPastYear >= 7

                paint.isFakeBoldText = false
                paint.textSize = 10f
                paint.color = Color.parseColor("#475569")
                canvas.drawText("• 近1年发作频次 (伴吞咽痛及中高热): ${severeEpisodesPastYear} 次 / 7次(指征标准)", 65f, 285f, paint)
                canvas.drawText("• 临床参考指标: 1年内发作 >= 7次；或连续2年每年发作 >= 5次；或连续3年每年发作 >= 3次", 65f, 305f, paint)

                // Conclusion status highlight
                paint.isFakeBoldText = true
                if (meetsSurgical) {
                    paint.color = Color.parseColor("#FDA4AF")
                    canvas.drawRect(65f, 320f, 530f, 355f, paint)
                    paint.color = Color.parseColor("#991B1B")
                    canvas.drawText("结论: 发作频次已达手术指征要求 (>= 7次)。建议线下交由耳鼻喉专科医生评估是否进行切除。", 75f, 341f, paint)
                } else {
                    paint.color = Color.parseColor("#E6FFFA")
                    canvas.drawRect(65f, 320f, 530f, 355f, paint)
                    paint.color = Color.parseColor("#0F766E")
                    canvas.drawText("结论: 目前近1年发作未完全达到手术绝对指征。建议配合抗生素规范用药，继续本地记录随访。", 75f, 341f, paint)
                }

                // Table detail header
                paint.color = Color.parseColor("#334155")
                paint.isFakeBoldText = true
                paint.textSize = 12f
                canvas.drawText("就诊参考记录明细 (最多显示近10条)", 50f, 400f, paint)

                // Table header
                paint.textSize = 9f
                paint.color = Color.parseColor("#94A3B8")
                canvas.drawText("记录时间", 50f, 425f, paint)
                canvas.drawText("体温", 180f, 425f, paint)
                canvas.drawText("痛感分级", 250f, 425f, paint)
                canvas.drawText("伴随状况", 340f, 425f, paint)
                canvas.drawText("本地影像", 460f, 425f, paint)

                paint.strokeWidth = 1f
                paint.color = Color.parseColor("#CBD5E1")
                canvas.drawLine(50f, 435f, 545f, 435f, paint)

                // Table rows
                paint.color = Color.parseColor("#334155")
                paint.isFakeBoldText = false
                paint.textSize = 9f
                var y = 455f
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)

                val displayLogs = filteredLogs.take(10)
                for (log in displayLogs) {
                    canvas.drawText(sdf.format(Date(log.recordTime)), 50f, y, paint)
                    canvas.drawText("${log.temperature}℃", 180f, y, paint)

                    val painStr = when (log.painLevel) {
                        1 -> "无感(1)"
                        2 -> "微痛(2)"
                        3 -> "影响进食(3)"
                        4 -> "难以下咽(4)"
                        5 -> "剧烈疼痛(5)"
                        else -> "其他"
                    }
                    canvas.drawText(painStr, 250f, y, paint)
                    canvas.drawText(log.throatCondition, 340f, y, paint)
                    canvas.drawText(if (log.localPhotoPath != null) "有(应用沙盒)" else "无", 460f, y, paint)

                    paint.color = Color.parseColor("#F1F5F9")
                    canvas.drawLine(50f, y + 8f, 545f, y + 8f, paint)
                    paint.color = Color.parseColor("#334155")
                    y += 24f
                }

                // Medical tips
                paint.color = Color.parseColor("#E2E8F0")
                canvas.drawRect(50f, 700f, 545f, 780f, paint)

                paint.color = Color.parseColor("#475569")
                paint.textSize = 9f
                paint.isFakeBoldText = true
                canvas.drawText("耳鼻喉专科就诊贴士:", 65f, 720f, paint)
                paint.isFakeBoldText = false
                canvas.drawText("1. 扁桃体过度肥大导致睡眠憋气、打鼾或吞咽困难者，即使发作次数不达标亦应积极看诊。", 65f, 738f, paint)
                canvas.drawText("2. 每次开具抗生素，请遵医嘱吃满规定疗程（通常 5-10 天），中途擅自停药极易复发或形成耐药细菌。", 65f, 755f, paint)
                canvas.drawText("3. 线下就诊时，可直接向医生展示此报告和历史自检咽喉留影，以便做出精准治疗决策。", 65f, 770f, paint)

                // Footer
                paint.color = Color.parseColor("#94A3B8")
                paint.textSize = 8f
                canvas.drawText("本应用由“润嗓管家”提供纯本地化安全隐私支持。本报告不作为最终医学诊断凭证，仅供临床辅助参考。", 50f, 805f, paint)

                pdfDocument.finishPage(page)

                // Write file to internal app documents directory
                val filesDir = getApplication<Application>().getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    ?: getApplication<Application>().filesDir
                val file = File(filesDir, "RunSaoGuanJia_Report_${rangeMonths}m_${System.currentTimeMillis()}.pdf")

                val outputStream = FileOutputStream(file)
                pdfDocument.writeTo(outputStream)
                pdfDocument.close()
                outputStream.close()

                onComplete(file)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(null)
            }
        }
    }
}

// Custom simple list helper for Jetpack Compose state tracking
fun <T> mutableStateListOf() = androidx.compose.runtime.mutableStateListOf<T>()
