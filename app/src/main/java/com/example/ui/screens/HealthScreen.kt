package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.CatAgeUtils
import com.example.data.CatProfile
import com.example.data.HealthEvent
import com.example.data.HealthEventType
import com.example.data.WeightLog
import com.example.ui.components.InfoPill
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthScreen(
    activeProfile: CatProfile?,
    weightLogs: List<WeightLog>,
    healthEvents: List<HealthEvent>,
    onAddWeight: (Double, String) -> Unit,
    onDeleteWeight: (WeightLog) -> Unit,
    onAddEvent: (HealthEventType, String, Long, Boolean, Boolean, String) -> Unit,
    onToggleEventCompleted: (HealthEvent) -> Unit,
    onDeleteEvent: (HealthEvent) -> Unit,
    onRequestCreateProfile: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = ปฏิทิน & วัคซีน, 1 = น้ำหนัก
    var showAddEventDialog by remember { mutableStateOf(false) }
    var showAddWeightDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Permission result handled gracefully; reminders still appear in-app calendar.
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 10.dp)
            ) {
                Text(
                    text = "ติดตามสุขภาพ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = activeProfile?.let { "สำหรับน้อง${it.name} • บันทึกน้ำหนัก วัคซีน และถ่ายพยาธิ" }
                        ?: "กรุณาสร้างโปรไฟล์น้องแมวเพื่อเริ่มบันทึกสุขภาพ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    ) {
                        Text("ปฏิทิน & วัคซีน")
                    }
                    SegmentedButton(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = { Icon(Icons.Outlined.MonitorWeight, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    ) {
                        Text("น้ำหนัก")
                    }
                }
            }

            if (activeProfile == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "ยังไม่มีโปรไฟล์น้องแมว",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "สร้างโปรไฟล์ก่อน เพื่อเริ่มบันทึกน้ำหนักและปฏิทินฉีดวัคซีน",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onRequestCreateProfile, shape = RoundedCornerShape(16.dp)) {
                            Text("สร้างโปรไฟล์น้องแมว")
                        }
                    }
                }
            } else if (selectedTab == 0) {
                CalendarAndEventsSection(
                    activeProfile = activeProfile,
                    events = healthEvents,
                    onToggleCompleted = onToggleEventCompleted,
                    onDeleteEvent = onDeleteEvent
                )
            } else {
                WeightTrackingSection(
                    logs = weightLogs,
                    onDeleteLog = onDeleteWeight
                )
            }
        }

        if (activeProfile != null) {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        showAddEventDialog = true
                    } else {
                        showAddWeightDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("health_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = if (selectedTab == 0) "เพิ่มนัดวัคซีนหรือถ่ายพยาธิ" else "บันทึกน้ำหนัก"
                )
            }
        }
    }

    if (showAddEventDialog) {
        AddHealthEventDialog(
            onDismiss = { showAddEventDialog = false },
            onSave = { type, title, dueDate, reminder, repeatMonthly, notes ->
                onAddEvent(type, title, dueDate, reminder, repeatMonthly, notes)
                showAddEventDialog = false
            }
        )
    }

    if (showAddWeightDialog) {
        AddWeightDialog(
            latestWeight = weightLogs.firstOrNull()?.weightKg,
            onDismiss = { showAddWeightDialog = false },
            onSave = { weight, note ->
                onAddWeight(weight, note)
                showAddWeightDialog = false
            }
        )
    }
}

@Composable
private fun CalendarAndEventsSection(
    activeProfile: CatProfile,
    events: List<HealthEvent>,
    onToggleCompleted: (HealthEvent) -> Unit,
    onDeleteEvent: (HealthEvent) -> Unit
) {
    val nowCal = remember { Calendar.getInstance() }
    var displayYear by remember { mutableIntStateOf(nowCal.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(nowCal.get(Calendar.MONTH)) }

    val eventDaysInMonth = remember(events, displayYear, displayMonth) {
        events.mapNotNull { ev ->
            val cal = Calendar.getInstance().apply { timeInMillis = ev.dueDateEpochMs }
            if (cal.get(Calendar.YEAR) == displayYear && cal.get(Calendar.MONTH) == displayMonth) {
                cal.get(Calendar.DAY_OF_MONTH) to ev.isCompleted
            } else null
        }.groupBy({ it.first }, { it.second })
    }

    val birthdayDayInMonth = remember(activeProfile.birthDateEpochMs, displayMonth) {
        activeProfile.birthDateEpochMs?.let { b ->
            val cal = Calendar.getInstance().apply { timeInMillis = b }
            if (cal.get(Calendar.MONTH) == displayMonth) cal.get(Calendar.DAY_OF_MONTH) else null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Monthly Calendar Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = {
                            if (displayMonth == 0) {
                                displayMonth = 11
                                displayYear -= 1
                            } else {
                                displayMonth -= 1
                            }
                        }) {
                            Icon(Icons.Outlined.ChevronLeft, contentDescription = "เดือนก่อนหน้า")
                        }
                        Text(
                            text = CatAgeUtils.formatMonthYear(displayYear, displayMonth),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = {
                            if (displayMonth == 11) {
                                displayMonth = 0
                                displayYear += 1
                            } else {
                                displayMonth += 1
                            }
                        }) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "เดือนถัดไป")
                        }
                    }

                    val weekdays = listOf("อา", "จ", "อ", "พ", "พฤ", "ศ", "ส")
                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdays.forEach { d ->
                            Text(
                                text = d,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))

                    val monthCal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, displayYear)
                        set(Calendar.MONTH, displayMonth)
                        set(Calendar.DAY_OF_MONTH, 1)
                    }
                    val firstDayOffset = monthCal.get(Calendar.DAY_OF_WEEK) - 1
                    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7

                    for (row in 0 until totalCells / 7) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        ) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNum = cellIndex - firstDayOffset + 1
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (dayNum in 1..daysInMonth) {
                                        val isToday = displayYear == nowCal.get(Calendar.YEAR) &&
                                            displayMonth == nowCal.get(Calendar.MONTH) &&
                                            dayNum == nowCal.get(Calendar.DAY_OF_MONTH)
                                        val dayEvents = eventDaysInMonth[dayNum]
                                        val isBirthday = birthdayDayInMonth == dayNum

                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isToday -> MaterialTheme.colorScheme.primary
                                                            isBirthday -> MaterialTheme.colorScheme.tertiaryContainer
                                                            else -> Color.Transparent
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$dayNum",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = when {
                                                        isToday -> MaterialTheme.colorScheme.onPrimary
                                                        isBirthday -> MaterialTheme.colorScheme.onTertiaryContainer
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    },
                                                    fontWeight = if (isToday || dayEvents != null || isBirthday) {
                                                        FontWeight.Bold
                                                    } else FontWeight.Normal
                                                )
                                            }
                                            if (dayEvents != null || isBirthday) {
                                                val dotColor = when {
                                                    dayEvents?.any { !it } == true -> MaterialTheme.colorScheme.primary
                                                    isBirthday -> MaterialTheme.colorScheme.tertiary
                                                    else -> MaterialTheme.colorScheme.secondary
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 1.dp)
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        LegendDot(color = MaterialTheme.colorScheme.primary, label = "นัดที่ต้องทำ")
                        LegendDot(color = MaterialTheme.colorScheme.secondary, label = "เสร็จแล้ว")
                        LegendDot(color = MaterialTheme.colorScheme.tertiary, label = "วันเกิด")
                    }
                }
            }
        }

        item {
            Text(
                text = "รายการวัคซีน & ถ่ายพยาธิ (${events.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (events.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ยังไม่มีรายการนัดหมาย กดปุ่ม + ด้านล่างขวาเพื่อเพิ่มนัดฉีดวัคซีนหรือถ่ายพยาธิรายเดือนพร้อมแจ้งเตือน",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(events, key = { it.id }) { event ->
                val typeLabel = runCatching { HealthEventType.valueOf(event.type).labelThai }
                    .getOrDefault("นัดสุขภาพ")
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (event.isCompleted) {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggleCompleted(event) }) {
                            Icon(
                                imageVector = if (event.isCompleted) {
                                    Icons.Outlined.CheckCircle
                                } else {
                                    Icons.Outlined.RadioButtonUnchecked
                                },
                                contentDescription = "เปลี่ยนสถานะ",
                                tint = if (event.isCompleted) {
                                    MaterialTheme.colorScheme.secondary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = if (event.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                text = "$typeLabel • ${CatAgeUtils.formatThaiDate(event.dueDateEpochMs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (event.notes.isNotBlank()) {
                                Text(
                                    text = event.notes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (event.repeatMonthly) {
                                    InfoPill(
                                        label = "เตือนทุกเดือน",
                                        icon = Icons.Outlined.Repeat,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                if (event.reminderEnabled && !event.isCompleted) {
                                    InfoPill(
                                        label = "เปิดแจ้งเตือน",
                                        icon = Icons.Outlined.NotificationsActive,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDeleteEvent(event) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "ลบนัดหมาย",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeightTrackingSection(
    logs: List<WeightLog>,
    onDeleteLog: (WeightLog) -> Unit
) {
    val chartLogs = remember(logs) { logs.sortedBy { it.recordedAt } }
    val latest = logs.firstOrNull()
    val previous = logs.getOrNull(1)
    val delta = if (latest != null && previous != null) latest.weightKg - previous.weightKg else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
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
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "น้ำหนักล่าสุด",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = latest?.let { "%.2f".format(it.weightKg) } ?: "—",
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "กก.",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        if (delta != null) {
                            Spacer(Modifier.width(12.dp))
                            val sign = if (delta >= 0) "+" else ""
                            InfoPill(
                                label = "$sign${"%.2f".format(delta)} กก.",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                    }

                    if (chartLogs.size >= 2) {
                        Spacer(Modifier.height(16.dp))
                        val lineColor = MaterialTheme.colorScheme.primary
                        val pointColor = MaterialTheme.colorScheme.secondary
                        val gridColor = MaterialTheme.colorScheme.outlineVariant
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            val minW = (chartLogs.minOf { it.weightKg } - 0.2).coerceAtLeast(0.0)
                            val maxW = chartLogs.maxOf { it.weightKg } + 0.2
                            val range = (maxW - minW).coerceAtLeast(0.5)
                            val padH = 16.dp.toPx()
                            val padV = 12.dp.toPx()
                            val w = size.width - padH * 2
                            val h = size.height - padV * 2

                            for (i in 0..3) {
                                val y = padV + h * i / 3f
                                drawLine(
                                    color = gridColor,
                                    start = Offset(padH, y),
                                    end = Offset(size.width - padH, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            val points = chartLogs.mapIndexed { index, item ->
                                val x = padH + w * index / (chartLogs.size - 1).coerceAtLeast(1)
                                val normalized = ((item.weightKg - minW) / range).toFloat()
                                val y = padV + h * (1f - normalized)
                                Offset(x, y)
                            }

                            val path = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    lineTo(points[i].x, points[i].y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = lineColor,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                            points.forEach { pt ->
                                drawCircle(color = pointColor, radius = 5.dp.toPx(), center = pt)
                                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
                            }
                        }
                    } else {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "บันทึกอย่างน้อย 2 ครั้งเพื่อแสดงกราฟแนวโน้มการเติบโตของน้องแมว",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "ประวัติการชั่งน้ำหนัก (${logs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (logs.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "ยังไม่มีประวัติน้ำหนัก กดปุ่ม + ด้านล่างขวาเพื่อบันทึกครั้งแรก",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(logs, key = { it.id }) { log ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "%.2f กิโลกรัม".format(log.weightKg),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = CatAgeUtils.formatThaiDate(log.recordedAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (log.note.isNotBlank()) {
                                Text(
                                    text = log.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteLog(log) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "ลบประวัติน้ำหนัก",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddHealthEventDialog(
    onDismiss: () -> Unit,
    onSave: (HealthEventType, String, Long, Boolean, Boolean, String) -> Unit
) {
    var selectedType by remember { mutableStateOf(HealthEventType.VACCINE) }
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dueDateMs by remember { mutableStateOf(CatAgeUtils.nextMonthSameDay(System.currentTimeMillis())) }
    var reminderEnabled by remember { mutableStateOf(true) }
    var repeatMonthly by remember { mutableStateOf(true) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("เพิ่มนัดหมายสุขภาพ", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HealthEventType.entries.forEach { t ->
                        FilterChip(
                            selected = selectedType == t,
                            onClick = { selectedType = t },
                            label = { Text(t.labelThai, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("รายการ (เช่น วัคซีนรวมเข็ม 2, หยอดหลัง)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showDatePicker = true }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "วันที่นัด: ${CatAgeUtils.formatThaiDate(dueDateMs)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("แจ้งเตือนบนอุปกรณ์", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("ตั้งรอบตรวจทุกๆ เดือน", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = repeatMonthly, onCheckedChange = { repeatMonthly = it })
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("หมายเหตุ / ชื่อคลินิก (ไม่บังคับ)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(selectedType, title, dueDateMs, reminderEnabled, repeatMonthly, notes)
            }) {
                Text("บันทึก")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ยกเลิก") }
        }
    )

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dueDateMs)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dueDateMs = it }
                    showDatePicker = false
                }) { Text("ตกลง") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("ยกเลิก") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
private fun AddWeightDialog(
    latestWeight: Double?,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var weightText by remember { mutableStateOf(latestWeight?.let { "%.2f".format(it) }.orEmpty()) }
    var note by remember { mutableStateOf("") }
    val parsedWeight = weightText.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("บันทึกน้ำหนักน้องแมว", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("น้ำหนัก (กิโลกรัม)") },
                    placeholder = { Text("เช่น 3.45") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("หมายเหตุ (ไม่บังคับ)") },
                    placeholder = { Text("เช่น ชั่งก่อนอาหารเช้า") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { parsedWeight?.let { onSave(it, note) } },
                enabled = parsedWeight != null && parsedWeight > 0.0
            ) {
                Text("บันทึก")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("ยกเลิก") }
        }
    )
}
