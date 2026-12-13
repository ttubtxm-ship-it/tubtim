package com.example.ui

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BehaviorAnalysisResult
import com.example.data.BehaviorLog
import com.example.data.CatAgeUtils
import com.example.data.CatProfile
import com.example.data.HealthEvent
import com.example.data.HealthEventType
import com.example.data.MeowCareAiService
import com.example.data.MeowCareDatabase
import com.example.data.MeowCareRepository
import com.example.data.MemoryPhoto
import com.example.data.QaMessage
import com.example.data.WeightLog
import com.example.data.reminder.ReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MeowCareViewModel"

sealed interface BehaviorAiState {
    data object Idle : BehaviorAiState
    data object Loading : BehaviorAiState
    data class Success(val result: BehaviorAnalysisResult) : BehaviorAiState
    data class Error(val message: String) : BehaviorAiState
}

sealed interface QaAiState {
    data object Idle : QaAiState
    data object Loading : QaAiState
    data class Streaming(val partialText: String) : QaAiState
    data class Error(val message: String) : QaAiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MeowCareViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MeowCareDatabase.getInstance(application)
    private val repository = MeowCareRepository(application, database)
    private val aiService = MeowCareAiService()

    val profiles: StateFlow<List<CatProfile>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCatId = MutableStateFlow<Int?>(null)

    val activeProfile: StateFlow<CatProfile?> = combine(profiles, _selectedCatId) { list, selectedId ->
        list.firstOrNull { it.id == selectedId } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val weightLogs: StateFlow<List<WeightLog>> = activeProfile
        .flatMapLatest { cat ->
            if (cat == null) flowOf(emptyList()) else repository.getWeightLogs(cat.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val healthEvents: StateFlow<List<HealthEvent>> = activeProfile
        .flatMapLatest { cat ->
            if (cat == null) flowOf(emptyList()) else repository.getHealthEvents(cat.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val behaviorLogs: StateFlow<List<BehaviorLog>> = activeProfile
        .flatMapLatest { cat ->
            if (cat == null) flowOf(emptyList()) else repository.getBehaviorLogs(cat.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<MemoryPhoto>> = activeProfile
        .flatMapLatest { cat ->
            if (cat == null) flowOf(emptyList()) else repository.getMemories(cat.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val qaMessages: StateFlow<List<QaMessage>> = repository.allQaMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _behaviorAiState = MutableStateFlow<BehaviorAiState>(BehaviorAiState.Idle)
    val behaviorAiState: StateFlow<BehaviorAiState> = _behaviorAiState.asStateFlow()

    private val _qaAiState = MutableStateFlow<QaAiState>(QaAiState.Idle)
    val qaAiState: StateFlow<QaAiState> = _qaAiState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun selectCat(catId: Int) {
        _selectedCatId.value = catId
    }

    fun saveCatProfile(
        existing: CatProfile?,
        name: String,
        breed: String,
        birthDateEpochMs: Long?,
        pickedAvatarUri: Uri?,
        notes: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            _snackbarMessage.value = "กรุณากรอกชื่อน้องแมว"
            return
        }
        viewModelScope.launch {
            val savedAvatarPath = if (pickedAvatarUri != null) {
                repository.copyImageToInternalStorage(pickedAvatarUri, folder = "avatars")
            } else {
                existing?.avatarUri
            }
            val profile = CatProfile(
                id = existing?.id ?: 0,
                name = cleanName,
                breed = breed.trim(),
                birthDateEpochMs = birthDateEpochMs,
                avatarUri = savedAvatarPath,
                notes = notes.trim(),
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
            val savedId = repository.saveProfile(profile)
            _selectedCatId.value = savedId
            ReminderScheduler.scheduleBirthdayReminder(
                getApplication(),
                profile.copy(id = savedId)
            )
            _snackbarMessage.value = if (existing == null) "เพิ่มโปรไฟล์ $cleanName เรียบร้อย" else "อัปเดตโปรไฟล์ $cleanName เรียบร้อย"
        }
    }

    fun deleteCatProfile(profile: CatProfile) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            _snackbarMessage.value = "ลบโปรไฟล์ ${profile.name} แล้ว"
        }
    }

    fun addWeightLog(weightKg: Double, note: String, recordedAt: Long = System.currentTimeMillis()) {
        val cat = activeProfile.value ?: return
        if (weightKg <= 0.0 || weightKg > 30.0) {
            _snackbarMessage.value = "กรุณาระบุน้ำหนักระหว่าง 0.05 – 30.0 กก."
            return
        }
        viewModelScope.launch {
            repository.addWeightLog(
                WeightLog(
                    catId = cat.id,
                    weightKg = weightKg,
                    note = note.trim(),
                    recordedAt = recordedAt
                )
            )
            _snackbarMessage.value = "บันทึกน้ำหนัก %.2f กก. แล้ว".format(weightKg)
        }
    }

    fun deleteWeightLog(log: WeightLog) {
        viewModelScope.launch {
            repository.deleteWeightLog(log)
        }
    }

    fun addHealthEvent(
        type: HealthEventType,
        title: String,
        dueDateEpochMs: Long,
        reminderEnabled: Boolean,
        repeatMonthly: Boolean,
        notes: String
    ) {
        val cat = activeProfile.value ?: return
        val cleanTitle = title.trim().ifEmpty { type.labelThai }
        viewModelScope.launch {
            val event = HealthEvent(
                catId = cat.id,
                type = type.name,
                title = cleanTitle,
                dueDateEpochMs = dueDateEpochMs,
                isCompleted = false,
                reminderEnabled = reminderEnabled,
                repeatMonthly = repeatMonthly,
                notes = notes.trim()
            )
            val id = repository.saveHealthEvent(event)
            ReminderScheduler.scheduleEventReminder(
                getApplication(),
                event.copy(id = id),
                cat.name
            )
            _snackbarMessage.value = "เพิ่มนัด${type.labelThai}ในปฏิทินแล้ว"
        }
    }

    fun toggleHealthEventCompleted(event: HealthEvent) {
        val cat = activeProfile.value ?: return
        viewModelScope.launch {
            val updated = event.copy(isCompleted = !event.isCompleted)
            repository.saveHealthEvent(updated)
            if (updated.isCompleted) {
                ReminderScheduler.cancelEventReminder(getApplication(), updated.id)
                if (updated.repeatMonthly) {
                    val nextDate = CatAgeUtils.nextMonthSameDay(updated.dueDateEpochMs)
                    val nextEvent = HealthEvent(
                        catId = updated.catId,
                        type = updated.type,
                        title = updated.title,
                        dueDateEpochMs = nextDate,
                        isCompleted = false,
                        reminderEnabled = updated.reminderEnabled,
                        repeatMonthly = true,
                        notes = updated.notes
                    )
                    val nextId = repository.saveHealthEvent(nextEvent)
                    ReminderScheduler.scheduleEventReminder(
                        getApplication(),
                        nextEvent.copy(id = nextId),
                        cat.name
                    )
                    _snackbarMessage.value = "บันทึกเรียบร้อย และตั้งรอบเดือนถัดไป (${CatAgeUtils.formatShortDate(nextDate)}) ให้แล้ว"
                    return@launch
                }
            } else {
                ReminderScheduler.scheduleEventReminder(getApplication(), updated, cat.name)
            }
            _snackbarMessage.value = if (updated.isCompleted) "ทำเครื่องหมายเสร็จสิ้นแล้ว" else "เปลี่ยนกลับเป็นยังไม่เสร็จ"
        }
    }

    fun deleteHealthEvent(event: HealthEvent) {
        viewModelScope.launch {
            ReminderScheduler.cancelEventReminder(getApplication(), event.id)
            repository.deleteHealthEvent(event)
            _snackbarMessage.value = "ลบนัดหมายแล้ว"
        }
    }

    fun addMemoryPhoto(pickedUri: Uri, caption: String) {
        val cat = activeProfile.value ?: run {
            _snackbarMessage.value = "กรุณาสร้างโปรไฟล์แมวก่อนเพิ่มรูปความทรงจำ"
            return
        }
        viewModelScope.launch {
            val internalPath = repository.copyImageToInternalStorage(pickedUri, folder = "memories")
            if (internalPath == null) {
                _snackbarMessage.value = "ไม่สามารถบันทึกรูปภาพได้ กรุณาลองใหม่"
                return@launch
            }
            repository.addMemory(
                MemoryPhoto(
                    catId = cat.id,
                    imageUri = internalPath,
                    caption = caption.trim(),
                    takenAt = System.currentTimeMillis()
                )
            )
            _snackbarMessage.value = "บันทึกรูปเข้าคลังความทรงจำแล้ว"
        }
    }

    fun updateMemoryCaption(photo: MemoryPhoto, newCaption: String) {
        viewModelScope.launch {
            repository.updateMemory(photo.copy(caption = newCaption.trim()))
            _snackbarMessage.value = "แก้ไขคำบรรยายแล้ว"
        }
    }

    fun deleteMemory(photo: MemoryPhoto) {
        viewModelScope.launch {
            repository.deleteMemory(photo)
            _snackbarMessage.value = "ลบรูปความทรงจำแล้ว"
        }
    }

    fun analyzeCatBehavior(
        eatingStatus: String,
        drinkingStatus: String,
        playfulness: String,
        sleepStatus: String,
        notes: String
    ) {
        val cat = activeProfile.value
        val catInfo = if (cat != null) {
            "ชื่อ ${cat.name}, สายพันธุ์ ${cat.breed.ifBlank { "ไม่ระบุ" }}, อายุ ${CatAgeUtils.formatAgeThai(cat.birthDateEpochMs)}"
        } else {
            "แมวทั่วไป (ยังไม่สร้างโปรไฟล์)"
        }
        viewModelScope.launch {
            _behaviorAiState.value = BehaviorAiState.Loading
            try {
                val result = aiService.analyzeBehavior(
                    catInfo = catInfo,
                    eatingStatus = eatingStatus,
                    drinkingStatus = drinkingStatus,
                    playfulness = playfulness,
                    sleepStatus = sleepStatus,
                    notes = notes
                )
                _behaviorAiState.value = BehaviorAiState.Success(result)
                if (cat != null) {
                    repository.addBehaviorLog(
                        BehaviorLog(
                            catId = cat.id,
                            eatingStatus = eatingStatus,
                            drinkingStatus = drinkingStatus,
                            playfulness = playfulness,
                            sleepStatus = sleepStatus,
                            userNotes = notes.trim(),
                            aiStatusLevel = result.statusLevel,
                            aiSummary = result.summary,
                            aiCause = result.possibleCause,
                            aiConsequence = result.consequence,
                            aiRecommendations = result.recommendations.joinToString("\n• ", prefix = if (result.recommendations.isNotEmpty()) "• " else "")
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Behavior analysis timed out", e)
                _behaviorAiState.value = BehaviorAiState.Error("การวิเคราะห์ใช้เวลานานเกินกำหนด กรุณาลองใหม่อีกครั้ง")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Behavior analysis failed", e)
                _behaviorAiState.value = BehaviorAiState.Error(
                    e.localizedMessage ?: "เกิดข้อผิดพลาดในการเชื่อมต่อ AI กรุณาลองใหม่อีกครั้ง"
                )
            }
        }
    }

    fun resetBehaviorAiState() {
        _behaviorAiState.value = BehaviorAiState.Idle
    }

    fun deleteBehaviorLog(log: BehaviorLog) {
        viewModelScope.launch {
            repository.deleteBehaviorLog(log)
        }
    }

    fun sendQaQuestion(question: String) {
        val cleanQuestion = question.trim()
        if (cleanQuestion.isEmpty() || _qaAiState.value is QaAiState.Loading || _qaAiState.value is QaAiState.Streaming) {
            return
        }
        val currentHistory = qaMessages.value
        val cat = activeProfile.value
        val catContext = if (cat != null) {
            "ชื่อ ${cat.name}, สายพันธุ์ ${cat.breed.ifBlank { "ไม่ระบุ" }}, อายุ ${CatAgeUtils.formatAgeThai(cat.birthDateEpochMs)}"
        } else {
            ""
        }

        viewModelScope.launch {
            repository.addQaMessage("user", cleanQuestion)
            _qaAiState.value = QaAiState.Loading
            try {
                val fullReply = aiService.sendQaMessageStream(
                    history = currentHistory,
                    userMessage = cleanQuestion,
                    catContext = catContext,
                    onChunk = { partial ->
                        _qaAiState.value = QaAiState.Streaming(partial)
                    }
                )
                if (fullReply.isNotBlank()) {
                    repository.addQaMessage("model", fullReply)
                    _qaAiState.value = QaAiState.Idle
                } else {
                    _qaAiState.value = QaAiState.Error("AI ไม่ได้ส่งคำตอบกลับมา กรุณาลองใหม่")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Q&A stream timed out", e)
                _qaAiState.value = QaAiState.Error("การตอบคำถามใช้เวลานานเกินกำหนด กรุณาลองใหม่")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Q&A stream failed", e)
                _qaAiState.value = QaAiState.Error(
                    e.localizedMessage ?: "ไม่สามารถเชื่อมต่อ AI ได้ กรุณาลองใหม่อีกครั้ง"
                )
            }
        }
    }

    fun clearQaChat() {
        viewModelScope.launch {
            repository.clearQaHistory()
            _qaAiState.value = QaAiState.Idle
        }
    }
}
