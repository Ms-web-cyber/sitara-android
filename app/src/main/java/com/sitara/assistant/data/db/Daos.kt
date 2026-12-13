package com.sitara.assistant.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :id")
    suspend fun get(id: String): ConversationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conversation: ConversationEntity)

    @Query("UPDATE conversations SET title = :title, updatedAt = :at WHERE id = :id")
    suspend fun rename(id: String, title: String, at: Long)

    @Query("UPDATE conversations SET updatedAt = :at WHERE id = :id")
    suspend fun touch(id: String, at: Long)

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM conversations")
    suspend fun deleteAll()
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    fun observe(conversationId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC")
    suspend fun list(conversationId: String): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: MessageEntity)

    @Query("UPDATE messages SET content = :content, status = :status WHERE id = :id")
    suspend fun update(id: String, content: String, status: String)

    @Query("DELETE FROM messages WHERE conversationId = :conversationId AND createdAt > :after")
    suspend fun deleteAfter(conversationId: String, after: Long)

    @Query("DELETE FROM messages")
    suspend fun deleteAll()
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY pinned DESC, createdAt DESC")
    fun observeAll(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories WHERE text LIKE '%' || :query || '%' ORDER BY pinned DESC, createdAt DESC")
    fun search(query: String): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM memories ORDER BY pinned DESC, createdAt DESC")
    suspend fun listOnce(): List<MemoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memory: MemoryEntity)

    @Query("UPDATE memories SET text = :text, kind = :kind, pinned = :pinned WHERE id = :id")
    suspend fun update(id: String, text: String, kind: String, pinned: Boolean)

    @Query("UPDATE memories SET pinned = :pinned WHERE id = :id")
    suspend fun setPinned(id: String, pinned: Boolean)

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM memories")
    suspend fun deleteAll()
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY enabled DESC, triggerAt ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun get(id: String): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE enabled = 1")
    suspend fun enabled(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: ReminderEntity)

    @Query("UPDATE reminders SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("UPDATE reminders SET triggerAt = :at, lastFiredAt = :firedAt WHERE id = :id")
    suspend fun updateTrigger(id: String, at: Long, firedAt: Long?)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM reminders")
    suspend fun deleteAll()
}

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun get(id: String): RoutineEntity?

    @Query("SELECT * FROM routines WHERE enabled = 1")
    suspend fun enabled(): List<RoutineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(routine: RoutineEntity)

    @Query("UPDATE routines SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("UPDATE routines SET lastRunAt = :at, lastStatus = :status WHERE id = :id")
    suspend fun markRun(id: String, at: Long, status: String)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM routines")
    suspend fun deleteAll()
}

@Dao
interface ProviderDao {
    @Query("SELECT * FROM providers ORDER BY isDefault DESC, name ASC")
    fun observeAll(): Flow<List<ProviderEntity>>

    @Query("SELECT * FROM providers ORDER BY isDefault DESC, name ASC LIMIT 1")
    fun observeDefault(): Flow<ProviderEntity?>

    @Query("SELECT * FROM providers ORDER BY isDefault DESC, name ASC LIMIT 1")
    suspend fun defaultProvider(): ProviderEntity?

    @Query("SELECT * FROM providers WHERE id = :id")
    suspend fun get(id: String): ProviderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(provider: ProviderEntity)

    @Query("UPDATE providers SET isDefault = 0")
    suspend fun clearDefaults()

    @Query("UPDATE providers SET isDefault = 1 WHERE id = :id")
    suspend fun makeDefault(id: String)

    @Query("UPDATE providers SET lastTestAt = :at, lastTestOk = :ok, lastTestMessage = :message WHERE id = :id")
    suspend fun markTest(id: String, at: Long, ok: Boolean, message: String)

    @Query("DELETE FROM providers WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM providers")
    suspend fun deleteAll()
}

@Dao
interface SkillDao {
    @Query("SELECT * FROM skills ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SkillEntity>>

    @Query("SELECT * FROM skills WHERE enabled = 1")
    suspend fun enabledOnce(): List<SkillEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(skill: SkillEntity)

    @Query("UPDATE skills SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("DELETE FROM skills WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM skills")
    suspend fun deleteAll()
}

@Dao
interface McpDao {
    @Query("SELECT * FROM mcp_connections ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<McpConnectionEntity>>

    @Query("SELECT * FROM mcp_connections WHERE id = :id")
    suspend fun get(id: String): McpConnectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(connection: McpConnectionEntity)

    @Query("UPDATE mcp_connections SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("UPDATE mcp_connections SET lastStatus = :status WHERE id = :id")
    suspend fun setStatus(id: String, status: String)

    @Query("DELETE FROM mcp_connections WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM mcp_connections")
    suspend fun deleteAll()
}

@Dao
interface AgentDao {
    @Query("SELECT * FROM agent_tasks ORDER BY createdAt DESC")
    fun observeTasks(): Flow<List<AgentTaskEntity>>

    @Query("SELECT * FROM agent_tasks WHERE id = :id")
    fun observeTask(id: String): Flow<AgentTaskEntity?>

    @Query("SELECT * FROM agent_tasks WHERE id = :id")
    suspend fun getTask(id: String): AgentTaskEntity?

    @Query("SELECT * FROM agent_events WHERE taskId = :taskId ORDER BY at ASC")
    fun observeEvents(taskId: String): Flow<List<AgentEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: AgentTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: AgentEventEntity)

    @Query("UPDATE agent_tasks SET status = :status, progress = :progress, output = :output, updatedAt = :at WHERE id = :id")
    suspend fun updateTask(id: String, status: String, progress: Int, output: String, at: Long)

    @Query("DELETE FROM agent_tasks WHERE id = :id")
    suspend fun deleteTask(id: String)

    @Query("DELETE FROM agent_tasks")
    suspend fun deleteAll()
}

@Dao
interface AuditDao {
    @Query("SELECT * FROM audit_log ORDER BY at DESC LIMIT :limit")
    fun observeRecent(limit: Int = 200): Flow<List<AuditEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: AuditEntity)

    @Query("DELETE FROM audit_log")
    suspend fun deleteAll()
}
