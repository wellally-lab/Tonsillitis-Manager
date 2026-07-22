package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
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
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExportScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.allLogs.collectAsState()
    val courses by viewModel.allCourses.collectAsState()
    val scrollState = rememberScrollState()

    var selectedMonthsRange by remember { mutableStateOf(12) }
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var generatedPdfFile by remember { mutableStateOf<File?>(null) }
    var showPdfSuccessDialog by remember { mutableStateOf(false) }

    // Filter logs for selected months
    val now = System.currentTimeMillis()
    val cutoffTime = now - (selectedMonthsRange * 30L * 24 * 60 * 60 * 1000)
    val filteredLogs = logs.filter { it.recordTime >= cutoffTime }

    // Stats
    val totalLogs = filteredLogs.size
    val highFeverLogs = filteredLogs.count { it.temperature >= 38.5f }
    val purulentLogs = filteredLogs.count { it.throatCondition.contains("化脓") }
    val avgTemp = if (totalLogs > 0) filteredLogs.map { it.temperature }.average() else 36.6
    val maxTemp = if (totalLogs > 0) filteredLogs.map { it.temperature }.maxOrNull() ?: 36.6f else 36.6f

    // Paradise criteria assessment
    val oneYearAgo = now - 365L * 24 * 60 * 60 * 1000
    // Episode is counted if severe swallowing pain (>= 3) or fever (>= 38.0)
    val pastYearEpisodes = logs.count { it.recordTime >= oneYearAgo && (it.painLevel >= 3 || it.temperature >= 38.0) }
    val meetsParadiseCriteria = pastYearEpisodes >= 7

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CoolBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title
        Text(
            text = "耳鼻喉线下就诊报告",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SlateText
        )
        Text(
            text = "扁桃体频繁发炎可能给心脏、肾脏或关节带来免疫反应损害。本工具帮助您自动汇总自检数据，生成结构化的随访评估PDF，方便医生诊疗及决策。",
            fontSize = 12.sp,
            color = SlateLight,
            lineHeight = 18.sp
        )

        // Range Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "统计范围:",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = SlateText
            )
            val ranges = listOf(3, 6, 12)
            val rangeLabels = listOf("近3个月", "近半年", "近1年")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ranges.forEachIndexed { idx, m ->
                    val isSel = selectedMonthsRange == m
                    Button(
                        onClick = { selectedMonthsRange = m },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSel) MintPrimary else Color.White,
                            contentColor = if (isSel) Color.White else SlateText
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .border(
                                width = 1.dp,
                                color = if (isSel) MintPrimary else SlateLight.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .testTag("range_$m")
                    ) {
                        Text(rangeLabels[idx], fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Paradise Surgical Indication Card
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
                        imageVector = if (meetsParadiseCriteria) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = "评估状态",
                        tint = if (meetsParadiseCriteria) Color(0xFFE11D48) else MintPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "扁桃体切除指征评估 (Paradise)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateText
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (meetsParadiseCriteria) AlertLight else MintLight,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "近1年相关症状频次: $pastYearEpisodes 次",
                            fontWeight = FontWeight.Bold,
                            color = if (meetsParadiseCriteria) Color(0xFF9F1239) else Color(0xFF0F766E),
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (meetsParadiseCriteria) {
                                "已经达到/接近Paradise临床切除指征(最近1年发作>=7次)。建议在耳鼻喉科面诊时出示本PDF报告，与医生商议是否需要进行扁桃体切除手术。"
                            } else {
                                "目前未达到绝对指征(1年内发作<7次)。建议继续保持温水润嗓、合理膳食、规范疗程用药，并做好日常症状打卡，防止反复发炎导致扁桃体慢性肥大。"
                            },
                            color = if (meetsParadiseCriteria) Color(0xFFBE123C) else Color(0xFF115E59),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "* 注：Paradise临床评估标准规定，最近1年发作>=7次；或连续2年每年发作>=5次；或连续3年每年发作>=3次（伴随吞咽痛及38.0℃以上发热或化脓等特征），视为扁桃体切除手术指征指涉范畴。",
                    fontSize = 10.sp,
                    color = SlateLight,
                    lineHeight = 14.sp
                )
            }
        }

        // Stats Summary Dashboard
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "症状统计明细 (${selectedMonthsRange}个月内)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateText
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stats grid
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("自检打卡", fontSize = 11.sp, color = SlateLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${totalLogs}次", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateText)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("高热 (>=38.5)", fontSize = 11.sp, color = SlateLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${highFeverLogs}次", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (highFeverLogs > 0) Color(0xFFE11D48) else SlateText)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("扁桃体化脓", fontSize = 11.sp, color = SlateLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${purulentLogs}次", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (purulentLogs > 0) Color(0xFFE11D48) else SlateText)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = CoolBackground)
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("最高体温", fontSize = 11.sp, color = SlateLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${String.format(Locale.CHINA, "%.1f", maxTemp)}°C", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (maxTemp >= 38.0) Color(0xFFE11D48) else MintDark)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("平均体温", fontSize = 11.sp, color = SlateLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${String.format(Locale.CHINA, "%.1f", avgTemp)}°C", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateText)
                    }
                    Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("进行疗程", fontSize = 11.sp, color = SlateLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${courses.size}个", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SlateText)
                    }
                }
            }
        }

        // Generate Report Trigger Button
        Button(
            onClick = {
                isGeneratingPdf = true
                viewModel.exportPdfReport(selectedMonthsRange) { file ->
                    isGeneratingPdf = false
                    generatedPdfFile = file
                    showPdfSuccessDialog = true
                }
            },
            enabled = !isGeneratingPdf,
            colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("export_pdf_btn")
        ) {
            if (isGeneratingPdf) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = "导出", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("导出 PDF 就诊报告", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showPdfSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showPdfSuccessDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "成功", tint = MintPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("就诊 PDF 报告导出成功", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "您的历史自检随访报告已成功生成，由于是本地端侧应用，文件安全保存在您手机的私有 Documents 目录下:",
                        fontSize = 12.sp,
                        color = SlateText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CoolBackground, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = generatedPdfFile?.name ?: "RunSaoGuanJia_Report.pdf",
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = SlateText
                        )
                    }
                    Text(
                        text = "💡 提示：线下就诊时，您可直接在应用中为医生出示本页的数据摘要图、症状日记以及喉镜影像复原图，辅助医生快速判定扁桃体反复情况。",
                        fontSize = 11.sp,
                        color = SlateLight,
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPdfSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary)
                ) {
                    Text("我知道了", color = Color.White)
                }
            },
            containerColor = Color.White
        )
    }
}
