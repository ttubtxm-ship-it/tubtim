package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CatProfile::class,
        WeightLog::class,
        HealthEvent::class,
        BehaviorLog::class,
        MemoryPhoto::class,
        QaMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MeowCareDatabase : RoomDatabase() {
    abstract fun catProfileDao(): CatProfileDao
    abstract fun weightLogDao(): WeightLogDao
    abstract fun healthEventDao(): HealthEventDao
    abstract fun behaviorLogDao(): BehaviorLogDao
    abstract fun memoryPhotoDao(): MemoryPhotoDao
    abstract fun qaMessageDao(): QaMessageDao

    companion object {
        @Volatile
        private var INSTANCE: MeowCareDatabase? = null

        fun getInstance(context: Context): MeowCareDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MeowCareDatabase::class.java,
                    "meowcare_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
