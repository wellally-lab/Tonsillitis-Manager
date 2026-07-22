package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DoseReminder
import com.example.data.MedicationCourse
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToMedication: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCourse by viewModel.activeCourse.collectAsState()
    val reminders by viewModel.activeCourseReminders.collectAsState()
    val scrollState = rememberScrollState()

    // Form Local States
    var tempVal by remember { mutableStateOf(36.5f) }
    var painLvl by remember { mutableStateOf(1) }
    val conditions = remember { mutableStateListOf<String>() }
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Grouping conditions list for simple checklist
    val availableConditions = listOf("红肿", "化脓", "白斑")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CoolBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Soothing Header Card with Generated Image Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_throat_banner),
                        contentDescription = "润嗓管家",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                )
                            )
                    )
                    Text(
                        text = "润嗓管家 · 咽喉守护",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "今日温馨提示",
                        fontWeight = FontWeight.Bold,
                        color = SlateText,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "多喝温水保持咽部湿润。避免辛辣刺激性食物。如出现持续吞咽极度困难或憋气，请立即前往医院就诊。",
                        color = SlateLight,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // 2. Medication Course Lock Card (抗生素用药锁)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "用药疗程",
                        tint = MintPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "抗生素疗程进度锁",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateText
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (activeCourse == null) {
                    // No active course state
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CoolBackground, RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "没有活动疗程",
                                tint = SlateLight,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "暂无进行中的抗生素疗程",
                                color = SlateLight,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onNavigateToMedication,
                                colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("start_course_btn")
                            ) {
                                Text("开启抗生素规范疗程", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // Active course state
                    val course = activeCourse!!
                    val totalDoses = reminders.size
                    val takenDoses = reminders.count { it.takenTime != null }
                    val progressRatio = if (totalDoses > 0) takenDoses.toFloat() / totalDoses else 0f

                    // Calculate days passed
                    val currentDay = (reminders.indexOfLast { it.takenTime != null } / (totalDoses / course.totalDays).coerceAtLeast(1)) + 1
                    val dayDisplay = minOf(course.totalDays, currentDay.coerceAtLeast(1))

                    Column {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = course.drugName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateText
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "服药进度: 第 $dayDisplay 天 / 共 ${course.totalDays} 天",
                                    fontSize = 12.sp,
                                    color = SlateLight
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "已打卡 $takenDoses/$totalDoses 次",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MintDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Progress bar
                        LinearProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MintPrimary,
                            trackColor = CoolBackground,
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Check for missed dose (any reminder that is scheduled and past, but not taken)
                        val nowTime = System.currentTimeMillis()
                        val hasMissedDose = reminders.any { it.scheduledTime < nowTime && it.takenTime == null }

                        if (hasMissedDose) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(AlertLight, RoundedCornerShape(12.dp))
                                    .border(1.dp, AlertRose, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "漏服警告",
                                        tint = Color(0xFFE11D48),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "⚠️ 检测到药物漏服剂量！",
                                            color = Color(0xFF9F1239),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "抗生素用药不规范、提早停药或漏服会导致病情反复发作、迁延不愈，甚至让致病细菌产生严重的耐药性。请点击下方今日服药时间表完成漏服补签或咨询医生。",
                                            color = Color(0xFFBE123C),
                                            fontSize = 11.sp,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        Text(
                            text = "今日服药时刻表 (点击圆圈打卡服药)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SlateLight
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Horizontal timeline list of today's doses
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Let's list the reminders. To keep it clean, we take the reminders that are on the active/current display period
                            items(reminders) { reminder ->
                                val date = Date(reminder.scheduledTime)
                                val timeLabel = SimpleDateFormat("MM-dd HH:mm", Locale.CHINA).format(date)
                                val isTaken = reminder.takenTime != null
                                val isOverdue = reminder.scheduledTime < nowTime && !isTaken

                                val boxBg = when {
                                    isTaken -> MintLight
                                    isOverdue -> AlertLight
                                    else -> CoolBackground
                                }

                                val borderStroke = when {
                                    isTaken -> MintPrimary
                                    isOverdue -> AlertRose
                                    else -> Color.Transparent
                                }

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = boxBg),
                                    modifier = Modifier
                                        .width(95.dp)
                                        .border(
                                            width = 1.dp,
                                            color = borderStroke,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            viewModel.toggleReminderTaken(reminder.id, !isTaken)
                                        }
                                        .testTag("reminder_item_${reminder.id}")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .fillMaxWidth()
                                    ) {
                                        Text(
                                            text = timeLabel,
                                            fontSize = 10.sp,
                                            color = SlateText,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Icon(
                                            imageVector = if (isTaken) Icons.Default.CheckCircle else Icons.Default.Notifications,
                                            contentDescription = if (isTaken) "已服药" else "未服药",
                                            tint = if (isTaken) MintPrimary else if (isOverdue) Color(0xFFE11D48) else SlateLight,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (isTaken) "已服药" else if (isOverdue) "已漏服" else "待服药",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isTaken) MintDark else if (isOverdue) Color(0xFFBE123C) else SlateText
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(
                                onClick = { viewModel.completeCourseManually() },
                                colors = ButtonDefaults.textButtonColors(contentColor = SlateLight)
                            ) {
                                Text("手动提前结束疗程", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // 3. Daily Symptom Log Form (今日快速打卡)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "记录症状",
                        tint = MintPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "今日扁桃体症状自检打卡",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateText
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // A. Temperature Slider
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "当前体温 (°C)",
                        fontWeight = FontWeight.Bold,
                        color = SlateText,
                        fontSize = 13.sp
                    )
                    val isFever = tempVal >= 38.0f
                    Text(
                        text = "${String.format(Locale.CHINA, "%.1f", tempVal)}°C",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = if (isFever) Color(0xFFE11D48) else MintDark,
                        modifier = Modifier
                            .background(
                                if (isFever) AlertLight else MintLight,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Slider(
                    value = tempVal,
                    onValueChange = { tempVal = Math.round(it * 10f) / 10f },
                    valueRange = 35.5f..41.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = MintPrimary,
                        activeTrackColor = MintPrimary,
                        inactiveTrackColor = CoolBackground
                    ),
                    modifier = Modifier.testTag("temp_slider")
                )

                if (tempVal >= 38.5f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AlertLight, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "⚠️ 体温已达 38.5℃ 或以上，属于中高热，请注意物理降温；必要时遵医嘱或说明书服用布洛芬等退热药物；若高热不退或伴吞咽困难呼吸不畅，应及时就诊！",
                            color = Color(0xFFBE123C),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // B. Pain level faces selection
                Text(
                    text = "吞咽痛感等级",
                    fontWeight = FontWeight.Bold,
                    color = SlateText,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                val painLabels = listOf("无感", "微痛", "影响进食", "难以下咽", "剧烈疼痛")
                val painEmojis = listOf("😊", "🙁", "😣", "😫", "🥵")

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (i in 1..5) {
                        val isSelected = painLvl == i
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MintLight else Color.Transparent)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) MintPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { painLvl = i }
                                .padding(vertical = 8.dp)
                                .testTag("pain_level_$i")
                        ) {
                            Text(text = painEmojis[i - 1], fontSize = 24.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = painLabels[i - 1],
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MintDark else SlateLight,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // C. Throat conditions selection
                Text(
                    text = "咽喉自检状况 (多选)",
                    fontWeight = FontWeight.Bold,
                    color = SlateText,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    availableConditions.forEach { cond ->
                        val isChecked = conditions.contains(cond)
                        FilterChip(
                            selected = isChecked,
                            onClick = {
                                if (isChecked) conditions.remove(cond) else conditions.add(cond)
                            },
                            label = { Text(cond) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MintPrimary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("chip_$cond")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // D. Dynamic Throat visualizer canvas!
                Text(
                    text = "咽喉状况模拟图 (反映勾选状况)",
                    fontWeight = FontWeight.Bold,
                    color = SlateText,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, SlateLight.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                ) {
                    val hasRedness = conditions.contains("红肿")
                    val hasPus = conditions.contains("化脓") || conditions.contains("白斑")
                    ThroatDrawing(
                        isNormal = conditions.isEmpty(),
                        isRed = hasRedness,
                        hasPus = hasPus,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Tags labels inside canvas
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "实时咽腔预览",
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // E. Submit log button
                Button(
                    onClick = {
                        viewModel.addSymptomLog(
                            temperature = tempVal,
                            painLevel = painLvl,
                            conditions = conditions.toList(),
                            photoPath = if (conditions.isNotEmpty() && (conditions.contains("红肿") || conditions.contains("化脓"))) "mock_throat_photo_${System.currentTimeMillis()}.jpg" else null
                        )
                        showSuccessDialog = true
                        // Reset form
                        tempVal = 36.5f
                        painLvl = 1
                        conditions.clear()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_log_btn")
                ) {
                    Text(
                        text = "提交今日自检自查日志",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("记录成功", fontWeight = FontWeight.Bold) },
            text = { Text("今日的扁桃体症状及体温数据已完全保存在本地手机沙盒中。") },
            confirmButton = {
                Button(
                    onClick = { showSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                ) {
                    Text("好的", color = Color.White)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun ThroatDrawing(isNormal: Boolean, isRed: Boolean, hasPus: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Mouth Background (dark plum red)
        drawRect(color = Color(0xFF4C1014), size = size)

        // 2. Soft Palate (拱形软腭 - lighter pink/red)
        val palateColor = if (isRed) Color(0xFFB91C1C) else Color(0xFFFDA4AF)
        drawPath(
            path = Path().apply {
                moveTo(0f, 0f)
                lineTo(0f, h * 0.45f)
                cubicTo(w * 0.2f, h * 0.25f, w * 0.4f, h * 0.2f, w / 2f, h * 0.35f)
                cubicTo(w * 0.6f, h * 0.2f, w * 0.8f, h * 0.25f, w, h * 0.45f)
                lineTo(w, 0f)
                close()
            },
            color = palateColor
        )

        // 3. Uvula (悬雍垂 hanging in the center)
        val uvulaColor = if (isRed) Color(0xFFDC2626) else Color(0xFFFB7185)
        val uvulaWidth = 35f
        val uvulaHeight = h * 0.25f
        drawPath(
            path = Path().apply {
                moveTo(w / 2f - uvulaWidth / 2f, h * 0.35f)
                quadraticTo(w / 2f, h * 0.35f + uvulaHeight, w / 2f + uvulaWidth / 2f, h * 0.35f)
                close()
            },
            color = uvulaColor
        )

        // 4. Left Tonsil (左侧扁桃体)
        val tonsilColor = if (isRed) Color(0xFFEF4444) else Color(0xFFFDA4AF)
        val leftRadius = if (isRed) w * 0.16f else w * 0.1f
        drawCircle(
            color = tonsilColor,
            radius = leftRadius,
            center = Offset(w * 0.18f, h * 0.45f)
        )

        // 5. Right Tonsil (右侧扁桃体)
        val rightRadius = if (isRed) w * 0.16f else w * 0.1f
        drawCircle(
            color = tonsilColor,
            radius = rightRadius,
            center = Offset(w * 0.82f, h * 0.45f)
        )

        // 6. Pus spot details if hasPus
        if (hasPus) {
            // Left tonsil white/yellow pus patches
            drawCircle(color = Color.White, radius = 9f, center = Offset(w * 0.15f, h * 0.42f))
            drawCircle(color = Color(0xFFFEF08A), radius = 6f, center = Offset(w * 0.22f, h * 0.47f))
            drawCircle(color = Color.White, radius = 7f, center = Offset(w * 0.19f, h * 0.49f))

            // Right tonsil white/yellow pus patches
            drawCircle(color = Color.White, radius = 8f, center = Offset(w * 0.85f, h * 0.44f))
            drawCircle(color = Color(0xFFFEF08A), radius = 10f, center = Offset(w * 0.78f, h * 0.48f))
            drawCircle(color = Color.White, radius = 5f, center = Offset(w * 0.82f, h * 0.41f))
        }

        // 7. Tongue (舌头 sitting at the bottom)
        val tongueColor = if (isRed) Color(0xFFFCA5A5) else Color(0xFFFDA4AF)
        drawPath(
            path = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.2f, h * 0.65f, w * 0.8f, h * 0.65f, w, h * 0.72f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            },
            color = tongueColor
        )
    }
}
