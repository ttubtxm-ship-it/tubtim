package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CatProfileDao {
    @Query("SELECT * FROM cat_profiles ORDER BY createdAt ASC")
    fun getAllProfiles(): Flow<List<CatProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: CatProfile): Long

    @Update
    suspend fun updateProfile(profile: CatProfile)

    @Delete
    suspend fun deleteProfile(profile: CatProfile)
}

@Dao
interface WeightLogDao {
    @Query("SELECT * FROM weight_logs WHERE catId = :catId ORDER BY recordedAt DESC")
    fun getWeightLogsForCat(catId: Int): Flow<List<WeightLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLog): Long

    @Delete
    suspend fun deleteWeightLog(log: WeightLog)
}

@Dao
interface HealthEventDao {
    @Query("SELECT * FROM health_events WHERE catId = :catId ORDER BY isCompleted ASC, dueDateEpochMs ASC")
    fun getEventsForCat(catId: Int): Flow<List<HealthEvent>>

    @Query("SELECT * FROM health_events ORDER BY isCompleted ASC, dueDateEpochMs ASC")
    fun getAllEvents(): Flow<List<HealthEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: HealthEvent): Long

    @Update
    suspend fun updateEvent(event: HealthEvent)

    @Delete
    suspend fun deleteEvent(event: HealthEvent)
}

@Dao
interface BehaviorLogDao {
    @Query("SELECT * FROM behavior_logs WHERE catId = :catId ORDER BY recordedAt DESC")
    fun getBehaviorLogsForCat(catId: Int): Flow<List<BehaviorLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBehaviorLog(log: BehaviorLog): Long

    @Delete
    suspend fun deleteBehaviorLog(log: BehaviorLog)
}

@Dao
interface MemoryPhotoDao {
    @Query("SELECT * FROM memory_photos WHERE catId = :catId ORDER BY takenAt DESC")
    fun getMemoriesForCat(catId: Int): Flow<List<MemoryPhoto>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(photo: MemoryPhoto): Long

    @Update
    suspend fun updateMemory(photo: MemoryPhoto)

    @Delete
    suspend fun deleteMemory(photo: MemoryPhoto)
}

@Dao
interface QaMessageDao {
    @Query("SELECT * FROM qa_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<QaMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: QaMessage): Long

    @Query("DELETE FROM qa_messages")
    suspend fun clearAllMessages()
}
