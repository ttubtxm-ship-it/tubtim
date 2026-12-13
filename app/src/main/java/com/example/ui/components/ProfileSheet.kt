package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CatAgeUtils
import com.example.data.CatProfile

private val COMMON_BREEDS = listOf(
    "ไทย / พื้นเมือง",
    "สก็อตติชโฟลด์",
    "บริติชชอร์ตแฮร์",
    "เปอร์เซีย",
    "แร็กดอลล์",
    "อเมริกันชอร์ตแฮร์",
    "วิเชียรมาศ",
    "มันช์กิน"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditorSheet(
    existing: CatProfile?,
    onDismiss: () -> Unit,
    onSave: (name: String, breed: String, birthDateEpochMs: Long?, pickedAvatarUri: Uri?, notes: String) -> Unit,
    onDelete: ((CatProfile) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var breed by remember(existing) { mutableStateOf(existing?.breed.orEmpty()) }
    var birthDateMs by remember(existing) { mutableStateOf(existing?.birthDateEpochMs) }
    var notes by remember(existing) { mutableStateOf(existing?.notes.orEmpty()) }
    var pickedAvatarUri by remember(existing) { mutableStateOf<Uri?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedAvatarUri = uri
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = if (existing == null) "เพิ่มโปรไฟล์น้องแมว" else "แก้ไขโปรไฟล์น้องแมว",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "ไม่บังคับใส่วันเกิด — หากไม่ใส่ ระบบจะเริ่มต้นนับเป็นวัยแรกเกิดให้อัตโนมัติ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(16.dp))

            // Avatar picker
            Box(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.BottomEnd
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .clickable {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                ) {
                    if (pickedAvatarUri != null) {
                        AsyncImage(
                            model = pickedAvatarUri,
                            contentDescription = "รูปโปรไฟล์แมวที่เลือก",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(96.dp)
                        )
                    } else {
                        CatAvatarImage(
                            avatarUri = existing?.avatarUri,
                            contentDescription = "รูปโปรไฟล์แมว",
                            size = 96.dp
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = "เลือกรูปโปรไฟล์",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("ชื่อน้องแมว *") },
                placeholder = { Text("เช่น ส้มจี๊ด, โมจิ, ลัคกี้") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cat_name_input")
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("สายพันธุ์ (ไม่บังคับ)") },
                placeholder = { Text("เลือกด้านล่างหรือพิมพ์เอง") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cat_breed_input")
            )

            Spacer(Modifier.height(8.dp))

            // Quick breed chips (two rows wrapped via simple Row scrolling)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                COMMON_BREEDS.take(3).forEach { b ->
                    FilterChip(
                        selected = breed == b,
                        onClick = { breed = if (breed == b) "" else b },
                        label = { Text(b, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                COMMON_BREEDS.drop(3).take(3).forEach { b ->
                    FilterChip(
                        selected = breed == b,
                        onClick = { breed = if (breed == b) "" else b },
                        label = { Text(b, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Optional Birthday selector
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDatePicker = true }
                    .testTag("cat_birthday_picker_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Cake,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "วันเกิด (ไม่บังคับ)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = birthDateMs?.let {
                                "${CatAgeUtils.formatThaiDate(it)} • ${CatAgeUtils.formatAgeThai(it)}"
                            } ?: "ยังไม่ระบุ — เริ่มต้นนับเป็นแรกเกิด",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (birthDateMs != null) {
                        IconButton(onClick = { birthDateMs = null }) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = "ล้างวันเกิด"
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("หมายเหตุเพิ่มเติม (เช่น โรคประจำตัว, อาหารที่ชอบ)") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (existing != null && onDelete != null) {
                    OutlinedButton(
                        onClick = {
                            onDelete(existing)
                            onDismiss()
                        },
                        modifier = Modifier.height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "ลบโปรไฟล์",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Button(
                    onClick = {
                        onSave(name, breed, birthDateMs, pickedAvatarUri, notes)
                        onDismiss()
                    },
                    enabled = name.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_profile_button")
                ) {
                    Text(
                        text = if (existing == null) "บันทึกโปรไฟล์แมว" else "บันทึกการแก้ไข",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = birthDateMs ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        birthDateMs = state.selectedDateMillis
                        showDatePicker = false
                    }
                ) {
                    Text("ตกลง")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("ยกเลิก")
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
