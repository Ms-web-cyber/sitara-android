package com.sitara.assistant.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ConversationEntity::class,
        MessageEntity::class,
        MemoryEntity::class,
        ReminderEntity::class,
        RoutineEntity::class,
        ProviderEntity::class,
        SkillEntity::class,
        McpConnectionEntity::class,
        AgentTaskEntity::class,
        AgentEventEntity::class,
        AuditEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SitaraDatabase : RoomDatabase() {
    abstract fun conversations(): ConversationDao
    abstract fun messages(): MessageDao
    abstract fun memories(): MemoryDao
    abstract fun reminders(): ReminderDao
    abstract fun routines(): RoutineDao
    abstract fun providers(): ProviderDao
    abstract fun skills(): SkillDao
    abstract fun mcp(): McpDao
    abstract fun agents(): AgentDao
    abstract fun audit(): AuditDao

    companion object {
        @Volatile
        private var instance: SitaraDatabase? = null

        fun get(context: Context): SitaraDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SitaraDatabase::class.java,
                    "sitara.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
