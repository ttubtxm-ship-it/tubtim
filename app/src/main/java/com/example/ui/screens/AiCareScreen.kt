package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BehaviorAnalysisResult
import com.example.data.BehaviorLog
import com.example.data.CatAgeUtils
import com.example.data.CatProfile
import com.example.data.QaMessage
import com.example.ui.BehaviorAiState
import com.example.ui.QaAiState
import com.example.ui.components.InfoPill
import com.example.ui.theme.StatusHealthy
import com.example.ui.theme.StatusHealthyBg
import com.example.ui.theme.StatusUrgent
import com.example.ui.theme.StatusUrgentBg
import com.example.ui.theme.StatusWatch
import com.example.ui.theme.StatusWatchBg

@Composable
fun AiCareScreen(
    activeProfile: CatProfile?,
    initialTab: Int,
    behaviorLogs: List<BehaviorLog>,
    behaviorAiState: BehaviorAiState,
    qaMessages: List<QaMessage>,
    qaAiState: QaAiState,
    onAnalyzeBehavior: (eating: String, drinking: String, play: String, sleep: String, notes: String) -> Unit,
    onResetBehaviorAi: () -> Unit,
    onDeleteBehaviorLog: (BehaviorLog) -> Unit,
    onSendQaQuestion: (String) -> Unit,
    onClearQaChat: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 10.dp)
        ) {
            Text(
                text = "ผู้ช่วย AI ดูแลแมว",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = activeProfile?.let { "วิเคราะห์อาการและตอบคำถามสำหรับน้อง${it.name}" }
                    ?: "ช่วยวิเคราะห์พฤติกรรมและตอบคำถามสุขภาพแมวเป็นภาษาไทย",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) {
                    Text("เช็คอาการ AI")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Outlined.Forum, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) {
                    Text("ถามตอบ Q&A")
                }
            }
        }

        if (selectedTab == 0) {
            BehaviorAnalyzerTab(
                behaviorLogs = behaviorLogs,
                aiState = behaviorAiState,
                onAnalyze = onAnalyzeBehavior,
                onReset = onResetBehaviorAi,
                onDeleteLog = onDeleteBehaviorLog
            )
        } else {
            QaChatTab(
                messages = qaMessages,
                aiState = qaAiState,
                onSend = onSendQaQuestion,
                onClear = onClearQaChat
            )
        }
    }
}

@Composable
private fun BehaviorAnalyzerTab(
    behaviorLogs: List<BehaviorLog>,
    aiState: BehaviorAiState,
    onAnalyze: (String, String, String, String, String) -> Unit,
    onReset: () -> Unit,
    onDeleteLog: (BehaviorLog) -> Unit
) {
    val eatingOptions = listOf("กินปกติ", "กินน้อยลง", "ไม่ยอมกิน", "กินมากกว่าปกติ")
    val drinkingOptions = listOf("ดื่มปกติ", "ดื่มน้อยลง", "ไม่ดื่มน้ำ", "ดื่มน้ำมากผิดปกติ")
    val playOptions = listOf("สดใส เล่นปกติ", "ซึมลงเล็กน้อย", "ไม่เล่น เก็บตัว")
    val sleepOptions = listOf("นอนปกติ", "นอนมากเกินไป", "กระสับกระส่าย")

    var eating by remember { mutableStateOf(eatingOptions.first()) }
    var drinking by remember { mutableStateOf(drinkingOptions.first()) }
    var play by remember { mutableStateOf(playOptions.first()) }
    var sleep by remember { mutableStateOf(sleepOptions.first()) }
    var notes by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "เช็คพฤติกรรมน้องแมววันนี้",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "เลือกลักษณะที่สังเกตได้ แล้วให้ AI ช่วยสรุปสาเหตุและผลสืบเนื่อง",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    ChipSelectorRow(
                        label = "การกินอาหาร",
                        options = eatingOptions,
                        selected = eating,
                        onSelect = { eating = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    ChipSelectorRow(
                        label = "การดื่มน้ำ",
                        options = drinkingOptions,
                        selected = drinking,
                        onSelect = { drinking = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    ChipSelectorRow(
                        label = "เวลาเล่น / ความสดใส",
                        options = playOptions,
                        selected = play,
                        onSelect = { play = it }
                    )
                    Spacer(Modifier.height(8.dp))
                    ChipSelectorRow(
                        label = "การนอนหลับ",
                        options = sleepOptions,
                        selected = sleep,
                        onSelect = { sleep = it }
                    )
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("เล่าอาการเพิ่มเติม (เช่น อาเจียน ขับถ่ายผิดปกติ)") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("behavior_notes_input")
                    )

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onAnalyze(eating, drinking, play, sleep, notes) },
                        enabled = aiState !is BehaviorAiState.Loading,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("analyze_behavior_button")
                    ) {
                        if (aiState is BehaviorAiState.Loading) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("AI กำลังวิเคราะห์อาการ...")
                        } else {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("ให้ AI วิเคราะห์อาการ", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // AI Result Card
        when (aiState) {
            is BehaviorAiState.Success -> {
                item {
                    BehaviorResultCard(result = aiState.result, onReset = onReset)
                }
            }
            is BehaviorAiState.Error -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "ไม่สามารถวิเคราะห์ได้ในขณะนี้",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
            else -> Unit
        }

        // History
        if (behaviorLogs.isNotEmpty()) {
            item {
                Text(
                    text = "ประวัติการวิเคราะห์ที่ผ่านมา (${behaviorLogs.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(behaviorLogs, key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = CatAgeUtils.formatThaiDate(log.recordedAt),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (log.aiStatusLevel.isNotBlank()) {
                                    StatusBadge(statusLevel = log.aiStatusLevel)
                                }
                                IconButton(
                                    onClick = { onDeleteLog(log) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = "ลบประวัติ",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${log.eatingStatus} • ${log.drinkingStatus} • ${log.playfulness} • ${log.sleepStatus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (log.aiSummary.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(text = log.aiSummary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BehaviorResultCard(result: BehaviorAnalysisResult, onReset: () -> Unit) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.HealthAndSafety,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "ผลวิเคราะห์จาก AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(statusLevel = result.statusLevel)
            }

            ResultBlock(title = "สรุปลักษณะอาการ", content = result.summary)
            ResultBlock(title = "สาเหตุที่อาจเป็นไปได้", content = result.possibleCause)
            ResultBlock(title = "ผลสืบเนื่องที่ควรระวัง", content = result.consequence)

            if (result.recommendations.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "คำแนะนำในการดูแล",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    result.recommendations.forEach { rec ->
                        Text(
                            text = "• $rec",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Text(
                text = "หมายเหตุ: ข้อมูลนี้เป็นการประเมินเบื้องต้นโดย AI ไม่สามารถใช้แทนการวินิจฉัยของสัตวแพทย์ได้",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TextButton(onClick = onReset, modifier = Modifier.align(Alignment.End)) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("ล้างผลวิเคราะห์")
            }
        }
    }
}

@Composable
private fun ResultBlock(title: String, content: String) {
    if (content.isBlank()) return
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun StatusBadge(statusLevel: String) {
    val (bg, fg) = when (statusLevel) {
        "ปกติ" -> StatusHealthyBg to StatusHealthy
        "ควรพบสัตวแพทย์" -> StatusUrgentBg to StatusUrgent
        else -> StatusWatchBg to StatusWatch
    }
    InfoPill(label = statusLevel, containerColor = bg, contentColor = fg)
}

@Composable
private fun ChipSelectorRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(options) { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    label = { Text(option, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }
}

@Composable
private fun QaChatTab(
    messages: List<QaMessage>,
    aiState: QaAiState,
    onSend: (String) -> Unit,
    onClear: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickQuestions = listOf(
        "ลูกแมวควรเริ่มฉีดวัคซีนตอนกี่เดือน?",
        "แมวไม่กินอาหาร 1 วันควรทำอย่างไร?",
        "วิธีทำให้แมวดื่มน้ำมากขึ้น?",
        "ควรถ่ายพยาธิแมวบ่อยแค่ไหน?"
    )

    LaunchedEffect(messages.size, aiState) {
        val count = messages.size + if (aiState is QaAiState.Streaming || aiState is QaAiState.Loading) 1 else 0
        if (count > 0) {
            listState.animateScrollToItem(count - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        if (messages.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClear) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ล้างบทสนทนา", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && aiState is QaAiState.Idle) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "สวัสดีครับ! ถามเรื่องสุขภาพแมวได้เลย",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "ลองแตะคำถามยอดนิยมด้านล่าง หรือพิมพ์คำถามที่สงสัยเกี่ยวกับน้องแมวของคุณ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                            Spacer(Modifier.height(10.dp))
                            quickQuestions.forEach { q ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    onClick = { onSend(q) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                ) {
                                    Text(
                                        text = q,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                ChatBubble(isUser = msg.role == "user", text = msg.text)
            }

            when (aiState) {
                is QaAiState.Loading -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("กำลังคิดคำตอบ...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                is QaAiState.Streaming -> {
                    item {
                        ChatBubble(isUser = false, text = aiState.partialText)
                    }
                }
                is QaAiState.Error -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
                else -> Unit
            }
        }

        // Input Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("พิมพ์คำถามสุขภาพแมว...") },
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qa_input_field")
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (input.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (input.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (input.isNotBlank()) {
                                val text = input
                                input = ""
                                onSend(text)
                            }
                        },
                        enabled = input.isNotBlank() && aiState !is QaAiState.Loading && aiState !is QaAiState.Streaming,
                        modifier = Modifier.testTag("qa_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = "ส่งคำถาม"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(isUser: Boolean, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            color = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            },
            contentColor = if (isUser) {
                MaterialTheme.colorScheme.onPrimary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            tonalElevation = if (isUser) 0.dp else 1.dp,
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}
