package com.sitara.assistant.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conversationId")]
)
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    /** user | assistant */
    val role: String,
    val content: String,
    /** JSON object: name, mime, text, imagePath */
    val attachmentJson: String = "",
    /** DONE | STOPPED | ERROR */
    val status: String = "DONE",
    val createdAt: Long
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey val id: String,
    /** FACT | COMMITMENT | PREFERENCE */
    val kind: String = "FACT",
    val text: String,
    val pinned: Boolean = false,
    val createdAt: Long,
    val source: String = "You"
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val notes: String = "",
    /** next scheduled trigger, epoch millis */
    val triggerAt: Long,
    /** NONE | DAILY | WEEKDAYS | MINUTES */
    val repeatRule: String = "NONE",
    /** used when repeatRule == MINUTES */
    val repeatMinutes: Int = 0,
    val enabled: Boolean = true,
    val lastFiredAt: Long? = null
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey val id: String,
    val name: String,
    val prompt: String,
    val intervalMinutes: Int = 1440,
    val enabled: Boolean = true,
    val createdAt: Long,
    val lastRunAt: Long? = null,
    val lastStatus: String = "Never run"
)

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val baseUrl: String,
    val model: String,
    /** key name inside SecretStore, never the key itself */
    val secretAlias: String,
    val isDefault: Boolean = false,
    val lastTestAt: Long? = null,
    val lastTestOk: Boolean? = null,
    val lastTestMessage: String = ""
)

@Entity(tableName = "skills")
data class SkillEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val instructions: String,
    val enabled: Boolean = true,
    val createdAt: Long
)

@Entity(tableName = "mcp_connections")
data class McpConnectionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val url: String,
    /** HTTP | SSE */
    val transport: String = "HTTP",
    val authAlias: String = "",
    val enabled: Boolean = false,
    val lastStatus: String = "Not tested",
    val createdAt: Long
)

@Entity(tableName = "agent_tasks")
data class AgentTaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val prompt: String,
    /** QUEUED | RUNNING | DONE | FAILED | CANCELLED */
    val status: String = "QUEUED",
    val progress: Int = 0,
    val output: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "agent_events",
    foreignKeys = [
        ForeignKey(
            entity = AgentTaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("taskId")]
)
data class AgentEventEntity(
    @PrimaryKey val id: String,
    val taskId: String,
    val at: Long,
    val text: String
)

@Entity(tableName = "audit_log")
data class AuditEntity(
    @PrimaryKey val id: String,
    val at: Long,
    val actor: String,
    val action: String,
    val decision: String,
    val outcome: String,
    val detail: String = ""
)
