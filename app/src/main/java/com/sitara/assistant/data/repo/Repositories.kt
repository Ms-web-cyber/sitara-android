package com.sitara.assistant.data.repo

import com.sitara.assistant.data.db.AgentDao
import com.sitara.assistant.data.db.AgentEventEntity
import com.sitara.assistant.data.db.AgentTaskEntity
import com.sitara.assistant.data.db.AuditDao
import com.sitara.assistant.data.db.AuditEntity
import com.sitara.assistant.data.db.ConversationDao
import com.sitara.assistant.data.db.ConversationEntity
import com.sitara.assistant.data.db.McpConnectionEntity
import com.sitara.assistant.data.db.McpDao
import com.sitara.assistant.data.db.MemoryDao
import com.sitara.assistant.data.db.MemoryEntity
import com.sitara.assistant.data.db.MessageDao
import com.sitara.assistant.data.db.MessageEntity
import com.sitara.assistant.data.db.ProviderDao
import com.sitara.assistant.data.db.ProviderEntity
import com.sitara.assistant.data.db.ReminderDao
import com.sitara.assistant.data.db.ReminderEntity
import com.sitara.assistant.data.db.RoutineDao
import com.sitara.assistant.data.db.RoutineEntity
import com.sitara.assistant.data.db.SkillDao
import com.sitara.assistant.data.db.SkillEntity
import com.sitara.assistant.data.secure.SecretStore
import java.util.UUID

class ConversationRepository(
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao
) {
    val items = conversationDao.observeAll()

    fun messages(conversationId: String) = messageDao.observe(conversationId)

    suspend fun get(id: String): ConversationEntity? = conversationDao.get(id)

    suspend fun listMessages(id: String): List<MessageEntity> = messageDao.list(id)

    suspend fun create(title: String): ConversationEntity {
        val now = System.currentTimeMillis()
        val conversation = ConversationEntity(
            id = UUID.randomUUID().toString(),
            title = title.ifBlank { "New chat" }.take(80),
            createdAt = now,
            updatedAt = now
        )
        conversationDao.insert(conversation)
        return conversation
    }

    suspend fun rename(id: String, title: String) {
        conversationDao.rename(id, title.trim().ifBlank { "Untitled" }.take(80), System.currentTimeMillis())
    }

    suspend fun delete(id: String) = conversationDao.delete(id)

    suspend fun addMessage(
        conversationId: String,
        role: String,
        content: String,
        attachmentJson: String = "",
        status: String = "DONE"
    ): MessageEntity {
        val now = System.currentTimeMillis()
        val message = MessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            role = role,
            content = content,
            attachmentJson = attachmentJson,
            status = status,
            createdAt = now
        )
        messageDao.insert(message)
        conversationDao.touch(conversationId, now)
        return message
    }

    suspend fun deleteAfter(conversationId: String, after: Long) =
        messageDao.deleteAfter(conversationId, after)

    suspend fun deleteAll() {
        conversationDao.deleteAll()
        messageDao.deleteAll()
    }
}

class MemoryRepository(private val dao: MemoryDao) {
    val items = dao.observeAll()

    fun search(query: String) =
        if (query.isBlank()) dao.observeAll() else dao.search(query.trim())

    suspend fun listOnce(): List<MemoryEntity> = dao.listOnce()

    suspend fun add(text: String, kind: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        dao.insert(
            MemoryEntity(
                id = UUID.randomUUID().toString(),
                kind = kind,
                text = clean.take(2_000),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun update(id: String, text: String, kind: String, pinned: Boolean) {
        dao.update(id, text.trim().take(2_000), kind, pinned)
    }

    suspend fun setPinned(id: String, pinned: Boolean) = dao.setPinned(id, pinned)

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun deleteAll() = dao.deleteAll()
}

class ReminderRepository(private val dao: ReminderDao) {
    val items = dao.observeAll()

    suspend fun get(id: String): ReminderEntity? = dao.get(id)

    suspend fun enabled(): List<ReminderEntity> = dao.enabled()

    suspend fun add(
        title: String,
        notes: String,
        triggerAt: Long,
        repeatRule: String,
        repeatMinutes: Int = 0
    ): ReminderEntity {
        val reminder = ReminderEntity(
            id = UUID.randomUUID().toString(),
            title = title.trim().ifBlank { "Reminder" }.take(120),
            notes = notes.trim(),
            triggerAt = triggerAt,
            repeatRule = repeatRule,
            repeatMinutes = repeatMinutes,
            enabled = true
        )
        dao.insert(reminder)
        return reminder
    }

    suspend fun setEnabled(id: String, enabled: Boolean) = dao.setEnabled(id, enabled)

    suspend fun updateTrigger(id: String, at: Long, firedAt: Long? = null) =
        dao.updateTrigger(id, at, firedAt)

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun deleteAll() = dao.deleteAll()
}

class RoutineRepository(private val dao: RoutineDao) {
    val items = dao.observeAll()

    suspend fun get(id: String): RoutineEntity? = dao.get(id)

    suspend fun enabled(): List<RoutineEntity> = dao.enabled()

    suspend fun add(name: String, prompt: String, intervalMinutes: Int): RoutineEntity {
        val routine = RoutineEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "Routine" }.take(80),
            prompt = prompt.trim(),
            intervalMinutes = intervalMinutes.coerceAtLeast(15),
            createdAt = System.currentTimeMillis()
        )
        dao.insert(routine)
        return routine
    }

    suspend fun setEnabled(id: String, enabled: Boolean) = dao.setEnabled(id, enabled)

    suspend fun markRun(id: String, at: Long, status: String) = dao.markRun(id, at, status)

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun deleteAll() = dao.deleteAll()
}

class ProviderRepository(
    private val dao: ProviderDao,
    private val secrets: SecretStore
) {
    val items = dao.observeAll()
    val defaultFlow = dao.observeDefault()

    suspend fun default(): ProviderEntity? = dao.defaultProvider()

    suspend fun get(id: String): ProviderEntity? = dao.get(id)

    fun keyFor(provider: ProviderEntity): String? = secrets.get(provider.secretAlias)

    suspend fun save(
        id: String?,
        name: String,
        baseUrl: String,
        model: String,
        apiKey: String?,
        makeDefault: Boolean
    ): ProviderEntity {
        val providerId = id ?: UUID.randomUUID().toString()
        val alias = "provider_$providerId"
        if (apiKey != null) {
            if (apiKey.isBlank()) secrets.delete(alias) else secrets.put(alias, apiKey.trim())
        }
        val existing = dao.get(providerId)
        val provider = ProviderEntity(
            id = providerId,
            name = name.trim().ifBlank { "Provider" }.take(60),
            baseUrl = baseUrl.trim().trimEnd('/'),
            model = model.trim(),
            secretAlias = alias,
            isDefault = makeDefault || existing?.isDefault == true,
            lastTestAt = existing?.lastTestAt,
            lastTestOk = existing?.lastTestOk,
            lastTestMessage = existing?.lastTestMessage.orEmpty()
        )
        if (makeDefault) dao.clearDefaults()
        dao.insert(provider)
        return provider
    }

    suspend fun setDefault(id: String) {
        dao.clearDefaults()
        dao.makeDefault(id)
    }

    suspend fun markTest(id: String, ok: Boolean, message: String) =
        dao.markTest(id, System.currentTimeMillis(), ok, message.take(300))

    suspend fun delete(id: String) {
        val provider = dao.get(id)
        if (provider != null) secrets.delete(provider.secretAlias)
        dao.delete(id)
    }

    suspend fun deleteAll() {
        dao.deleteAll()
    }
}

class SkillRepository(private val dao: SkillDao) {
    val items = dao.observeAll()

    suspend fun enabled(): List<SkillEntity> = dao.enabledOnce()

    suspend fun add(name: String, description: String, instructions: String) {
        dao.insert(
            SkillEntity(
                id = UUID.randomUUID().toString(),
                name = name.trim().ifBlank { "Skill" }.take(60),
                description = description.trim().take(300),
                instructions = instructions.trim().take(4_000),
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setEnabled(id: String, enabled: Boolean) = dao.setEnabled(id, enabled)

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun deleteAll() = dao.deleteAll()
}

class McpRepository(
    private val dao: McpDao,
    private val secrets: SecretStore
) {
    val items = dao.observeAll()

    suspend fun get(id: String): McpConnectionEntity? = dao.get(id)

    fun tokenFor(connection: McpConnectionEntity): String? =
        if (connection.authAlias.isBlank()) null else secrets.get(connection.authAlias)

    suspend fun add(
        name: String,
        url: String,
        transport: String,
        token: String?
    ): McpConnectionEntity {
        val id = UUID.randomUUID().toString()
        val alias = "mcp_$id"
        if (!token.isNullOrBlank()) secrets.put(alias, token.trim())
        val connection = McpConnectionEntity(
            id = id,
            name = name.trim().ifBlank { "Connection" }.take(60),
            url = url.trim(),
            transport = transport,
            authAlias = if (token.isNullOrBlank()) "" else alias,
            createdAt = System.currentTimeMillis()
        )
        dao.insert(connection)
        return connection
    }

    suspend fun setEnabled(id: String, enabled: Boolean) = dao.setEnabled(id, enabled)

    suspend fun setStatus(id: String, status: String) = dao.setStatus(id, status)

    suspend fun delete(id: String) {
        val connection = dao.get(id)
        if (connection != null && connection.authAlias.isNotBlank()) {
            secrets.delete(connection.authAlias)
        }
        dao.delete(id)
    }

    suspend fun deleteAll() = dao.deleteAll()
}

class AgentRepository(private val dao: AgentDao) {
    val tasks = dao.observeTasks()

    fun task(id: String) = dao.observeTask(id)
    fun events(id: String) = dao.observeEvents(id)

    suspend fun get(id: String): AgentTaskEntity? = dao.getTask(id)

    suspend fun insertTask(task: AgentTaskEntity) = dao.insertTask(task)

    suspend fun event(taskId: String, text: String) {
        dao.insertEvent(
            AgentEventEntity(
                id = UUID.randomUUID().toString(),
                taskId = taskId,
                at = System.currentTimeMillis(),
                text = text
            )
        )
    }

    suspend fun updateTask(id: String, status: String, progress: Int, output: String) =
        dao.updateTask(id, status, progress, output, System.currentTimeMillis())

    suspend fun delete(id: String) = dao.deleteTask(id)

    suspend fun deleteAll() = dao.deleteAll()
}

class AuditRepository(private val dao: AuditDao) {
    val recent = dao.observeRecent(250)

    suspend fun log(
        actor: String,
        action: String,
        decision: String,
        outcome: String,
        detail: String = ""
    ) {
        dao.insert(
            AuditEntity(
                id = UUID.randomUUID().toString(),
                at = System.currentTimeMillis(),
                actor = actor,
                action = action,
                decision = decision,
                outcome = outcome,
                detail = detail.take(500)
            )
        )
    }

    suspend fun clear() = dao.deleteAll()
}
