package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MeowCareRepository(
    private val context: Context,
    private val database: MeowCareDatabase
) {
    private val profileDao = database.catProfileDao()
    private val weightDao = database.weightLogDao()
    private val eventDao = database.healthEventDao()
    private val behaviorDao = database.behaviorLogDao()
    private val memoryDao = database.memoryPhotoDao()
    private val qaDao = database.qaMessageDao()

    val allProfiles: Flow<List<CatProfile>> = profileDao.getAllProfiles()
    val allEvents: Flow<List<HealthEvent>> = eventDao.getAllEvents()
    val allQaMessages: Flow<List<QaMessage>> = qaDao.getAllMessages()

    fun getWeightLogs(catId: Int): Flow<List<WeightLog>> = weightDao.getWeightLogsForCat(catId)
    fun getHealthEvents(catId: Int): Flow<List<HealthEvent>> = eventDao.getEventsForCat(catId)
    fun getBehaviorLogs(catId: Int): Flow<List<BehaviorLog>> = behaviorDao.getBehaviorLogsForCat(catId)
    fun getMemories(catId: Int): Flow<List<MemoryPhoto>> = memoryDao.getMemoriesForCat(catId)

    suspend fun saveProfile(profile: CatProfile): Int {
        return if (profile.id == 0) {
            profileDao.insertProfile(profile).toInt()
        } else {
            profileDao.updateProfile(profile)
            profile.id
        }
    }

    suspend fun deleteProfile(profile: CatProfile) = profileDao.deleteProfile(profile)

    suspend fun addWeightLog(log: WeightLog) = weightDao.insertWeightLog(log)
    suspend fun deleteWeightLog(log: WeightLog) = weightDao.deleteWeightLog(log)

    suspend fun saveHealthEvent(event: HealthEvent): Int {
        return if (event.id == 0) {
            eventDao.insertEvent(event).toInt()
        } else {
            eventDao.updateEvent(event)
            event.id
        }
    }

    suspend fun deleteHealthEvent(event: HealthEvent) = eventDao.deleteEvent(event)

    suspend fun addBehaviorLog(log: BehaviorLog) = behaviorDao.insertBehaviorLog(log)
    suspend fun deleteBehaviorLog(log: BehaviorLog) = behaviorDao.deleteBehaviorLog(log)

    suspend fun addMemory(photo: MemoryPhoto) = memoryDao.insertMemory(photo)
    suspend fun updateMemory(photo: MemoryPhoto) = memoryDao.updateMemory(photo)
    suspend fun deleteMemory(photo: MemoryPhoto) = memoryDao.deleteMemory(photo)

    suspend fun addQaMessage(role: String, text: String) {
        qaDao.insertMessage(QaMessage(role = role, text = text))
    }

    suspend fun clearQaHistory() = qaDao.clearAllMessages()

    /**
     * Copies an image selected via the zero-permission Android Photo Picker into
     * app-internal storage so it remains readable across restarts without storage permissions.
     */
    suspend fun copyImageToInternalStorage(sourceUri: Uri, folder: String = "memories"): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetDir = File(context.filesDir, folder).apply { mkdirs() }
                val destFile = File(targetDir, "${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                destFile.absolutePath
            }.getOrNull()
        }
}
