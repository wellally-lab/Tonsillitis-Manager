package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@Composable
fun MedicationScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    // Form states
    var drugName by remember { mutableStateOf("阿莫西林胶囊") }
    var customDrugName by remember { mutableStateOf("") }
    var selectedDays by remember { mutableStateOf(7) }
    var selectedFrequency by remember { mutableStateOf(3) } // 3 times a day (every 8 hours)

    val preDefinedDrugs = listOf("阿莫西林胶囊", "头孢克肟分散片", "阿奇霉素片", "克拉霉素片", "其他(手动输入)")
    val preDefinedDays = listOf(3, 5, 7, 10, 14)
    val preDefinedFrequencies = listOf(
        1 to "1次/天 (每24小时)",
        2 to "2次/天 (每12小时)",
        3 to "3次/天 (每8小时)",
        4 to "4次/天 (每6小时)"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CoolBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = SlateText
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "开启抗生素服药疗程锁",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SlateText
            )
        }

        // Education Card on drug compliance
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AlertLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "科学用药",
                    tint = Color(0xFFE11D48),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "为什么抗生素必须吃满疗程？",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9F1239),
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "很多患者一感到“喉咙不疼、热退了”就擅自停止服用抗生素。此时体内的大部分细菌虽被抑制，但在扁桃体隐窝深处仍有顽固残留。过早停药极易导致病情反复，并给细菌提供了突变耐药的机会，导致下一次发炎时药物完全失效！规范服药、锁定疗程才是彻底消炎的基石。",
                        color = Color(0xFFBE123C),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Configuration Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // A. Drug Name Picker
                Text(
                    text = "1. 选择抗生素/抗炎药品种",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SlateText
                )

                // Grid list of drug chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    preDefinedDrugs.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { drug ->
                                val isSelected = drugName == drug
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) MintLight else CoolBackground)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) MintPrimary else Color.Transparent,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable {
                                            drugName = drug
                                        }
                                        .padding(vertical = 10.dp, horizontal = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = drug,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MintDark else SlateText
                                    )
                                }
                            }
                            if (rowItems.size < 2) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                if (drugName == "其他(手动输入)") {
                    OutlinedTextField(
                        value = customDrugName,
                        onValueChange = { customDrugName = it },
                        label = { Text("输入具体药物名称") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MintPrimary,
                            unfocusedBorderColor = SlateLight.copy(alpha = 0.3f),
                            focusedLabelColor = MintPrimary
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_drug_input")
                    )
                }

                HorizontalDivider(color = CoolBackground)

                // B. Days Picker
                Text(
                    text = "2. 医生建议用药天数 (疗程)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SlateText
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    preDefinedDays.forEach { days ->
                        val isSelected = selectedDays == days
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.2f)
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MintLight else CoolBackground)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) MintPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedDays = days }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$days",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MintDark else SlateText
                                )
                                Text(
                                    text = "天",
                                    fontSize = 10.sp,
                                    color = if (isSelected) MintDark else SlateLight
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = CoolBackground)

                // C. Frequency Picker
                Text(
                    text = "3. 每日服药频次",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SlateText
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    preDefinedFrequencies.forEach { (freq, label) ->
                        val isSelected = selectedFrequency == freq
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) MintLight else CoolBackground)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) MintPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedFrequency = freq }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedFrequency = freq },
                                colors = RadioButtonDefaults.colors(selectedColor = MintPrimary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MintDark else SlateText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Launch Course Button
                Button(
                    onClick = {
                        val finalName = if (drugName == "其他(手动输入)") {
                            customDrugName.ifBlank { "自定义抗炎药物" }
                        } else {
                            drugName
                        }
                        viewModel.startNewCourse(
                            drugName = finalName,
                            totalDays = selectedDays,
                            timesPerDay = selectedFrequency
                        )
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MintPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("activate_course_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.DateRange, contentDescription = "启动", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "启动并锁定本次疗程时钟",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
