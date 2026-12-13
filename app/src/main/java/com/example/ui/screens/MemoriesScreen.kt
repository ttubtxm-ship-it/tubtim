package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CatAgeUtils
import com.example.data.CatProfile
import com.example.data.MemoryPhoto
import java.io.File

@Composable
fun MemoriesScreen(
    activeProfile: CatProfile?,
    memories: List<MemoryPhoto>,
    onAddMemory: (Uri, String) -> Unit,
    onUpdateCaption: (MemoryPhoto, String) -> Unit,
    onDeleteMemory: (MemoryPhoto) -> Unit,
    onRequestCreateProfile: () -> Unit
) {
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var captionDraft by remember { mutableStateOf("") }
    var viewingPhoto by remember { mutableStateOf<MemoryPhoto?>(null) }
    var editingPhoto by remember { mutableStateOf<MemoryPhoto?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingUri = uri
            captionDraft = ""
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp, bottom = 10.dp)
            ) {
                Text(
                    text = "คลังเก็บความทรงจำ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = activeProfile?.let { "อัลบั้มรูปสุดน่ารักของน้อง${it.name} (${memories.size} รูป)" }
                        ?: "เก็บทุกช่วงเวลาสำคัญของน้องแมวไว้ในเครื่องอย่างปลอดภัย",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (activeProfile == null || memories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_memories_1797150493556),
                            contentDescription = "คลังความทรงจำยังว่าง",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = if (activeProfile == null) {
                                "สร้างโปรไฟล์น้องแมวก่อนเริ่มเก็บรูป"
                            } else {
                                "ยังไม่มีรูปภาพในคลังความทรงจำ"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "บันทึกรูปวันแรกที่เจอกัน รอยยิ้ม หรือช่วงเวลาขี้เล่น เก็บไว้ดูได้ตลอดแม้ไม่มีอินเทอร์เน็ต",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = {
                                if (activeProfile == null) {
                                    onRequestCreateProfile()
                                } else {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (activeProfile == null) "สร้างโปรไฟล์น้องแมว" else "เพิ่มรูปแรกเลย",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(memories, key = { it.id }) { photo ->
                        // Polaroid-style card
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewingPhoto = photo }
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                AsyncImage(
                                    model = File(photo.imageUri),
                                    contentDescription = photo.caption.ifBlank { "รูปความทรงจำน้องแมว" },
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = photo.caption.ifBlank { "ช่วงเวลาแสนพิเศษ" },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = CatAgeUtils.formatShortDate(photo.takenAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeProfile != null) {
            FloatingActionButton(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp)
                    .testTag("add_memory_fab")
            ) {
                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "เพิ่มรูปความทรงจำ")
            }
        }
    }

    // Add caption dialog right after picking photo
    if (pendingUri != null) {
        AlertDialog(
            onDismissRequest = { pendingUri = null },
            title = { Text("เพิ่มคำบรรยายรูปความทรงจำ", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AsyncImage(
                        model = pendingUri,
                        contentDescription = "รูปที่เลือก",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    OutlinedTextField(
                        value = captionDraft,
                        onValueChange = { captionDraft = it },
                        label = { Text("บันทึกความทรงจำสั้นๆ (ไม่บังคับ)") },
                        placeholder = { Text("เช่น หลับปุ๋ยรับแดดเช้า") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    pendingUri?.let { onAddMemory(it, captionDraft) }
                    pendingUri = null
                }) {
                    Text("บันทึกรูป")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUri = null }) { Text("ยกเลิก") }
            }
        )
    }

    // Full-screen viewer dialog
    viewingPhoto?.let { photo ->
        Dialog(onDismissRequest = { viewingPhoto = null }) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    AsyncImage(
                        model = File(photo.imageUri),
                        contentDescription = photo.caption.ifBlank { "รูปความทรงจำ" },
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = photo.caption.ifBlank { "ช่วงเวลาแสนพิเศษ" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = CatAgeUtils.formatThaiDate(photo.takenAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = {
                            editingPhoto = photo
                            captionDraft = photo.caption
                            viewingPhoto = null
                        }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "แก้ไขคำบรรยาย")
                        }
                        IconButton(onClick = {
                            onDeleteMemory(photo)
                            viewingPhoto = null
                        }) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "ลบรูป",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    // Edit caption dialog
    editingPhoto?.let { photo ->
        AlertDialog(
            onDismissRequest = { editingPhoto = null },
            title = { Text("แก้ไขคำบรรยาย", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = captionDraft,
                    onValueChange = { captionDraft = it },
                    label = { Text("คำบรรยาย") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateCaption(photo, captionDraft)
                    editingPhoto = null
                }) {
                    Text("บันทึก")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPhoto = null }) { Text("ยกเลิก") }
            }
        )
    }
}
