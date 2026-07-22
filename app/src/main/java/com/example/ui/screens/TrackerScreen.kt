package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SymptomLog
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TrackerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.allLogs.collectAsState()
    var selectedLogForDialog by remember { mutableStateOf<SymptomLog?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CoolBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Tracker Screen Title & Description
        Text(
            text = "咽喉症状日记与自检历史",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SlateText
        )
        Text(
            text = "以下是您在手机本地保存的日常自查自测历史。医生在评估扁桃体手术指征时，常需精确分析近1年的发炎频次与伴随体温。",
            fontSize = 12.sp,
            color = SlateLight,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (logs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "无记录",
                        tint = SlateLight,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "目前没有任何症状日记",
                        fontWeight = FontWeight.Bold,
                        color = SlateText,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "请前往【今日概览】提交您的第一条自查记录。",
                        color = SlateLight,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(logs) { log ->
                    SymptomLogCard(
                        log = log,
                        onViewDetails = { selectedLogForDialog = log },
                        onDelete = { viewModel.deleteLog(log.id) }
                    )
                }
            }
        }
    }

    // Detail Dialog rendering throat simulator
    if (selectedLogForDialog != null) {
        val log = selectedLogForDialog!!
        val isRed = log.throatCondition.contains("红肿")
        val hasPus = log.throatCondition.contains("化脓") || log.throatCondition.contains("白斑")
        val formattedDate = SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.CHINA).format(Date(log.recordTime))

        AlertDialog(
            onDismissRequest = { selectedLogForDialog = null },
            title = {
                Text(
                    text = "咽喉自检自测复原图",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = SlateText
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "记录时间: $formattedDate",
                        fontSize = 12.sp,
                        color = SlateLight,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    // Resurrected Throat simulation
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        ThroatDrawing(
                            isNormal = log.throatCondition == "健康" || log.throatCondition == "良好",
                            isRed = isRed,
                            hasPus = hasPus,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CoolBackground),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "• 体温状况: ${log.temperature} ℃",
                                fontSize = 12.sp,
                                color = SlateText,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "• 自检状况: ${log.throatCondition}",
                                fontSize = 12.sp,
                                color = SlateText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val painStr = when(log.painLevel) {
                                1 -> "无感 - 吞咽没有任何痛觉"
                                2 -> "微痛 - 吞咽略有干涩及微痒"
                                3 -> "影响进食 - 吞咽硬质食物有明显刺痛感"
                                4 -> "难以下咽 - 仅能吞服流质食物"
                                5 -> "剧烈疼痛 - 喝温水或咽口水都有火烧般痛感"
                                else -> "无"
                            }
                            Text(
                                text = "• 痛觉评估: $painStr",
                                fontSize = 12.sp,
                                color = SlateText
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedLogForDialog = null },
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                ) {
                    Text("返回", color = Color.White)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun SymptomLogCard(
    log: SymptomLog,
    onViewDetails: () -> Unit,
    onDelete: () -> Unit
) {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)
    val timeLabel = sdf.format(Date(log.recordTime))
    val isFever = log.temperature >= 38.0f

    val painEmojis = listOf("😊", "🙁", "😣", "😫", "🥵")
    val painLabels = listOf("无痛", "微痛", "影响进食", "难以下咽", "剧烈疼痛")

    val emoji = if (log.painLevel in 1..5) painEmojis[log.painLevel - 1] else "😷"
    val label = if (log.painLevel in 1..5) painLabels[log.painLevel - 1] else "其他"

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("symptom_log_card_${log.id}")
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = timeLabel,
                        fontSize = 12.sp,
                        color = SlateLight,
                        fontWeight = FontWeight.Bold
                    )

                    // Fever Badge
                    if (isFever) {
                        Box(
                            modifier = Modifier
                                .background(AlertLight, RoundedCornerShape(4.dp))
                                .border(0.5.dp, AlertRose, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "发热",
                                color = Color(0xFFBE123C),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Temperature
                    Column {
                        Text(text = "体温", fontSize = 10.sp, color = SlateLight)
                        Text(
                            text = "${log.temperature}°C",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFever) Color(0xFFE11D48) else MintDark
                        )
                    }

                    // Pain Rating
                    Column {
                        Text(text = "痛感", fontSize = 10.sp, color = SlateLight)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = emoji, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                color = SlateText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Conditions
                    Column(modifier = Modifier.padding(start = 4.dp)) {
                        Text(text = "状态", fontSize = 10.sp, color = SlateLight)
                        Text(
                            text = log.throatCondition,
                            fontSize = 13.sp,
                            color = SlateText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Right side buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // View Photo button
                Button(
                    onClick = onViewDetails,
                    colors = ButtonDefaults.buttonColors(containerColor = MintLight),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("view_details_btn_${log.id}")
                ) {
                    Text("咽部图", color = MintDark, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_log_btn_${log.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "删除日志",
                        tint = Color(0xFFFDA4AF),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
