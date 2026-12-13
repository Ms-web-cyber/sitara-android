package com.sitara.assistant.vm

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sitara.assistant.BuildConfig
import com.sitara.assistant.SitaraApp
import com.sitara.assistant.agent.McpTester
import com.sitara.assistant.ai.ChatMessage
import com.sitara.assistant.ai.PromptBuilder
import com.sitara.assistant.ai.ProviderConfig
import com.sitara.assistant.data.db.AgentEventEntity
import com.sitara.assistant.data.db.McpConnectionEntity
import com.sitara.assistant.data.db.MessageEntity
import com.sitara.assistant.data.db.ProviderEntity
import com.sitara.assistant.data.db.ReminderEntity
import com.sitara.assistant.data.db.RoutineEntity
import com.sitara.assistant.data.db.SkillEntity
import com.sitara.assistant.data.prefs.AppSettings
import com.sitara.assistant.data.repo.Attachments
import com.sitara.assistant.data.repo.MessageAttachment
import com.sitara.assistant.util.MemoryCapture
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SitaraViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val c = (application as SitaraApp).container

    // ---------------------------------------------------------------- settings

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    var ready by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            c.settings.settings.collect {
                _settings.value = it
                ready = true
            }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            val next = transform(_settings.value)
            c.settings.save(next)
            _settings.value = next
        }
    }

    // ------------------------------------------------------------------- lists

    val conversations = c.conversations.items
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val memories = c.memories.items
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val reminders = c.reminders.items
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val routines = c.routines.items
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val providers = c.providers.items
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val skills = c.skills.items
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val mcpConnections = c.mcp.items
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val agentTasks = c.agents.tasks
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val auditEvents = c.audit.recent
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // -------------------------------------------------------------------- chat

    var activeConversationId by mutableStateOf<String?>(null)
        private set
    var activeTitle by mutableStateOf("New chat")
        private set
    var messages by mutableStateOf<List<MessageEntity>>(emptyList())
        private set
    var streamingText by mutableStateOf("")
        private set
    var chatBusy by mutableStateOf(false)
        private set
    var chatError by mutableStateOf<String?>(null)
        private set
    var pendingAttachment by mutableStateOf<MessageAttachment?>(null)
        private set
    var attachmentBusy by mutableStateOf(false)
        private set
    var attachmentError by mutableStateOf<String?>(null)
        private set

    private var messagesJob: Job? = null
    private var replyJob: Job? = null

    fun clearChatError() {
        chatError = null
    }

    fun clearAttachmentError() {
        attachmentError = null
    }

    fun openConversation(id: String) {
        activeConversationId = id
        chatError = null
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            c.conversations.get(id)?.let { activeTitle = it.title }
            c.conversations.messages(id).collect { messages = it }
        }
    }

    fun newConversation() {
        replyJob?.cancel()
        messagesJob?.cancel()
        activeConversationId = null
        activeTitle = "New chat"
        messages = emptyList()
        streamingText = ""
        chatBusy = false
        chatError = null
        pendingAttachment = null
    }

    fun openLatestConversation() {
        val latest = conversations.value.firstOrNull()
        if (latest != null) openConversation(latest.id) else newConversation()
    }

    fun attach(uri: Uri) {
        viewModelScope.launch {
            attachmentBusy = true
            attachmentError = null
            Attachments.process(app, uri)
                .onSuccess { pendingAttachment = it }
                .onFailure { attachmentError = it.message ?: "Attachment add nahi hua." }
            attachmentBusy = false
        }
    }

    fun clearAttachment() {
        pendingAttachment = null
        attachmentError = null
    }

    fun sendMessage(raw: String) {
        if (chatBusy) return
        val text = raw.trim()
        val attachment = pendingAttachment
        if (text.isBlank() && attachment == null) return
        chatBusy = true
        chatError = null
        replyJob = viewModelScope.launch {
            try {
                val conversationId = withContext(Dispatchers.IO) {
                    val conversation = activeConversationId?.let { c.conversations.get(it) }
                        ?: c.conversations.create(
                            text.ifBlank { attachment?.name ?: "New chat" }.take(60)
                        )
                    c.conversations.addMessage(
                        conversationId = conversation.id,
                        role = "user",
                        content = text,
                        attachmentJson = attachment?.toJson().orEmpty()
                    )
                    conversation.id
                }
                pendingAttachment = null
                runCatching { captureMemory(text) }
                if (activeConversationId != conversationId) openConversation(conversationId)
                reply(conversationId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                chatError = e.message ?: "Message bhejne me problem aayi."
            } finally {
                chatBusy = false
                streamingText = ""
                replyJob = null
            }
        }
    }

    private suspend fun reply(conversationId: String) {
        val provider = c.providers.default()
        if (provider == null) {
            chatError = "Koi AI provider set nahi hai. Settings → Models & Providers me add karo."
            return
        }
        if (provider.model.isBlank()) {
            chatError = "Provider me model select nahi hai."
            return
        }
        val key = withContext(Dispatchers.IO) { c.providers.keyFor(provider) }
        if (key.isNullOrBlank() && !isLocalProvider(provider.baseUrl)) {
            chatError = "Is provider ki API key missing hai."
            return
        }
        val current = _settings.value
        val memory = if (current.memoryEnabled) c.memories.listOnce() else emptyList()
        val skillList = c.skills.enabled()
        val system = PromptBuilder.system(current, memory, skillList)
        val history = c.conversations.listMessages(conversationId)

        val apiMessages = mutableListOf<ChatMessage>()
        apiMessages.add(ChatMessage("system", system))
        history.takeLast(24).forEach { message ->
            val attachment = MessageAttachment.fromJson(message.attachmentJson)
            val image = if (message.role == "user") attachment?.dataUrl() else null
            val content = if (attachment != null && attachment.text.isNotBlank()) {
                "${message.content}\n\n[Attached file: ${attachment.name}]\n${attachment.text}"
            } else {
                message.content
            }
            if (content.isNotBlank() || image != null) {
                apiMessages.add(ChatMessage(message.role, content, image))
            }
        }
        if (apiMessages.size <= 1) {
            chatError = "Is conversation me bhejne ke liye kuch nahi hai."
            return
        }

        val builder = StringBuilder()
        var lastPush = 0L
        val result: Result<Unit> = try {
            c.llm.stream(
                ProviderConfig(provider.baseUrl, provider.model, key),
                apiMessages
            ) { chunk ->
                builder.append(chunk)
                val now = System.currentTimeMillis()
                if (now - lastPush > 70) {
                    lastPush = now
                    withContext(Dispatchers.Main) { streamingText = builder.toString() }
                }
            }
        } catch (e: CancellationException) {
            val partial = builder.toString()
            withContext(NonCancellable + Dispatchers.IO) {
                if (partial.isNotBlank()) {
                    c.conversations.addMessage(
                        conversationId, "assistant", partial, status = "STOPPED"
                    )
                }
            }
            throw e
        }

        val text = builder.toString()
        withContext(Dispatchers.Main) { streamingText = text }
        if (result.isSuccess && text.isNotBlank()) {
            c.conversations.addMessage(conversationId, "assistant", text)
            if (_settings.value.speakReplies) {
                c.speaker.speak(text, _settings.value.speechRate, _settings.value.speechPitch)
            }
            c.audit.log("Sitara", "chat.reply", "allow", "done", "${text.length} chars · ${provider.name}")
        } else if (result.isFailure) {
            chatError = result.exceptionOrNull()?.message ?: "Reply fail ho gaya."
            c.audit.log(
                "Sitara", "chat.reply", "allow", "error",
                result.exceptionOrNull()?.message.orEmpty()
            )
        } else {
            chatError = "Provider ne khali jawab diya."
        }
    }

    fun stopReply() {
        replyJob?.cancel()
    }

    fun regenerate() {
        val conversationId = activeConversationId ?: return
        if (chatBusy) return
        chatBusy = true
        chatError = null
        replyJob = viewModelScope.launch {
            try {
                val removed = withContext(Dispatchers.IO) {
                    val all = c.conversations.listMessages(conversationId)
                    val lastUser = all.lastOrNull { it.role == "user" }
                        ?: return@withContext false
                    c.conversations.deleteAfter(conversationId, lastUser.createdAt)
                    true
                }
                if (removed) {
                    reply(conversationId)
                } else {
                    chatError = "Regenerate ke liye koi message nahi hai."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                chatError = e.message ?: "Regenerate fail hua."
            } finally {
                chatBusy = false
                streamingText = ""
                replyJob = null
            }
        }
    }

    fun renameConversation(id: String, title: String) {
        viewModelScope.launch {
            c.conversations.rename(id, title)
            if (id == activeConversationId) activeTitle = title.take(80)
        }
    }

    fun deleteConversation(id: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            c.conversations.delete(id)
            if (id == activeConversationId) newConversation()
            onDone()
        }
    }

    fun speak(text: String) {
        val current = _settings.value
        c.speaker.speak(text, current.speechRate, current.speechPitch)
    }

    fun stopSpeaking() {
        c.speaker.stop()
    }

    // ------------------------------------------------------------------ memory

    fun addMemory(text: String, kind: String) {
        viewModelScope.launch {
            c.memories.add(text, kind)
            c.audit.log("You", "memory.add", "allow", "saved", kind)
        }
    }

    fun updateMemory(id: String, text: String, kind: String, pinned: Boolean) {
        viewModelScope.launch { c.memories.update(id, text, kind, pinned) }
    }

    fun toggleMemoryPinned(id: String, pinned: Boolean) {
        viewModelScope.launch { c.memories.setPinned(id, pinned) }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            c.memories.delete(id)
            c.audit.log("You", "memory.forget", "allow", "deleted", "")
        }
    }

    fun forgetAllMemories() {
        viewModelScope.launch {
            c.memories.deleteAll()
            c.audit.log("You", "memory.forget_all", "allow", "deleted", "")
        }
    }

    /**
     * Sitara stores a memory only when the user explicitly asks for it
     * ("remember this" / "yaad rakho"). The sentence is kept verbatim so the
     * user can review and delete exactly what was saved — nothing is inferred
     * silently in the background. Respects the memory pause toggle and skips
     * exact duplicates.
     */
    private fun captureMemory(text: String) {
        if (!_settings.value.memoryEnabled) return
        val fact = MemoryCapture.extract(text) ?: return
        val kind = if (fact.startsWith("User name:")) "FACT" else "PREFERENCE"
        viewModelScope.launch {
            val exists = runCatching {
                c.memories.listOnce().any { it.text.equals(fact, ignoreCase = true) }
            }.getOrDefault(true)
            if (exists) return@launch
            c.memories.add(fact, kind)
            c.audit.log("You", "memory.capture", "allow", kind, fact.take(80))
        }
    }

    // --------------------------------------------------------------- reminders

    fun addReminder(
        title: String,
        notes: String,
        triggerAt: Long,
        repeatRule: String,
        repeatMinutes: Int
    ) {
        viewModelScope.launch {
            val reminder = c.reminders.add(title, notes, triggerAt, repeatRule, repeatMinutes)
            c.scheduler.schedule(reminder)
            c.audit.log("You", "reminder.create", "allow", "scheduled", reminder.title)
        }
    }

    fun setReminderEnabled(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            c.reminders.setEnabled(reminder.id, enabled)
            if (enabled) c.scheduler.schedule(reminder.copy(enabled = true))
            else {
                c.scheduler.cancel(reminder.id)
                c.notifications.cancelReminder(reminder.id)
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            c.scheduler.cancel(reminder.id)
            c.notifications.cancelReminder(reminder.id)
            c.reminders.delete(reminder.id)
            c.audit.log("You", "reminder.delete", "allow", "deleted", reminder.title)
        }
    }

    // ---------------------------------------------------------------- routines

    fun addRoutine(name: String, prompt: String, intervalMinutes: Int) {
        viewModelScope.launch {
            val routine = c.routines.add(name, prompt, intervalMinutes)
            c.routineScheduler.sync(routine)
            c.audit.log("You", "routine.create", "allow", "scheduled", routine.name)
        }
    }

    fun setRoutineEnabled(routine: RoutineEntity, enabled: Boolean) {
        viewModelScope.launch {
            c.routines.setEnabled(routine.id, enabled)
            c.routineScheduler.sync(routine.copy(enabled = enabled))
        }
    }

    fun runRoutineNow(routine: RoutineEntity) {
        viewModelScope.launch {
            c.routineScheduler.runNow(routine.id)
            c.routines.markRun(routine.id, System.currentTimeMillis(), "Queued now")
            c.audit.log("You", "routine.run_now", "allow", "queued", routine.name)
        }
    }

    fun deleteRoutine(routine: RoutineEntity) {
        viewModelScope.launch {
            c.routineScheduler.cancel(routine.id)
            c.routines.delete(routine.id)
            c.audit.log("You", "routine.delete", "allow", "deleted", routine.name)
        }
    }

    // --------------------------------------------------------------- providers

    var providerTest by mutableStateOf<String?>(null)
        private set
    var providerTesting by mutableStateOf(false)
        private set
    var testingProviderId by mutableStateOf<String?>(null)
        private set

    fun clearProviderTest() {
        providerTest = null
    }

    fun saveProvider(
        id: String?,
        name: String,
        baseUrl: String,
        model: String,
        apiKey: String?,
        makeDefault: Boolean,
        onSaved: (ProviderEntity) -> Unit = {}
    ) {
        if (baseUrl.isBlank() || model.isBlank()) {
            providerTest = "Base URL aur model zaroori hai."
            return
        }
        viewModelScope.launch {
            val provider = withContext(Dispatchers.IO) {
                c.providers.save(id, name, baseUrl, model, apiKey, makeDefault)
            }
            c.audit.log("You", "provider.save", "allow", "saved", "${provider.name} · ${provider.model}")
            if (makeDefault) updateSettings { it.copy(activeProviderId = provider.id) }
            providerTest = "Saved. Ab connection test karo."
            onSaved(provider)
        }
    }

    fun testProvider(id: String) {
        if (providerTesting) return
        providerTesting = true
        testingProviderId = id
        providerTest = null
        viewModelScope.launch {
            val provider = c.providers.get(id)
            if (provider == null) {
                providerTest = "Provider nahi mila."
                providerTesting = false
                testingProviderId = null
                return@launch
            }
            val key = withContext(Dispatchers.IO) { c.providers.keyFor(provider) }
            val result = withContext(Dispatchers.IO) {
                c.llm.test(ProviderConfig(provider.baseUrl, provider.model, key))
            }
            result.fold(
                onSuccess = { message ->
                    c.providers.markTest(id, true, message)
                    providerTest = "✓ $message"
                    c.audit.log("You", "provider.test", "allow", "ok", provider.name)
                },
                onFailure = { error ->
                    val message = error.message ?: "Connection failed."
                    c.providers.markTest(id, false, message)
                    providerTest = "✗ $message"
                    c.audit.log("You", "provider.test", "allow", "error", message.take(160))
                }
            )
            providerTesting = false
            testingProviderId = null
        }
    }

    fun setDefaultProvider(id: String) {
        viewModelScope.launch {
            c.providers.setDefault(id)
            updateSettings { it.copy(activeProviderId = id) }
        }
    }

    fun deleteProvider(provider: ProviderEntity) {
        viewModelScope.launch {
            c.providers.delete(provider.id)
            c.audit.log("You", "provider.delete", "allow", "deleted", provider.name)
        }
    }

    // ------------------------------------------------------------------ skills

    fun addSkill(name: String, description: String, instructions: String) {
        viewModelScope.launch {
            c.skills.add(name, description, instructions)
            c.audit.log("You", "skill.add", "allow", "installed", name)
        }
    }

    fun setSkillEnabled(skill: SkillEntity, enabled: Boolean) {
        viewModelScope.launch {
            c.skills.setEnabled(skill.id, enabled)
            c.audit.log("You", "skill.toggle", "allow", if (enabled) "on" else "off", skill.name)
        }
    }

    fun deleteSkill(skill: SkillEntity) {
        viewModelScope.launch {
            c.skills.delete(skill.id)
            c.audit.log("You", "skill.delete", "allow", "deleted", skill.name)
        }
    }

    // -------------------------------------------------------------- connections

    var mcpTestingId by mutableStateOf<String?>(null)
        private set

    fun addMcpConnection(
        name: String,
        url: String,
        transport: String,
        token: String?,
        onAdded: (McpConnectionEntity) -> Unit = {}
    ) {
        if (url.isBlank()) return
        viewModelScope.launch {
            val connection = withContext(Dispatchers.IO) {
                c.mcp.add(name, url, transport, token)
            }
            c.audit.log("You", "mcp.add", "allow", "saved", connection.name)
            onAdded(connection)
        }
    }

    fun testMcpConnection(connection: McpConnectionEntity) {
        if (mcpTestingId != null) return
        mcpTestingId = connection.id
        viewModelScope.launch {
            val token = withContext(Dispatchers.IO) { c.mcp.tokenFor(connection) }
            val result = McpTester.test(connection.url, token)
            result.fold(
                onSuccess = {
                    c.mcp.setStatus(connection.id, "OK — $it")
                    c.audit.log("You", "mcp.test", "allow", "ok", connection.name)
                },
                onFailure = {
                    val message = it.message ?: "Handshake failed."
                    c.mcp.setStatus(connection.id, "Failed — $message")
                    c.audit.log("You", "mcp.test", "allow", "error", message.take(160))
                }
            )
            mcpTestingId = null
        }
    }

    fun setMcpEnabled(connection: McpConnectionEntity, enabled: Boolean) {
        viewModelScope.launch {
            c.mcp.setEnabled(connection.id, enabled)
            c.audit.log("You", "mcp.toggle", "allow", if (enabled) "on" else "off", connection.name)
        }
    }

    fun deleteMcpConnection(connection: McpConnectionEntity) {
        viewModelScope.launch {
            c.mcp.delete(connection.id)
            c.audit.log("You", "mcp.delete", "allow", "deleted", connection.name)
        }
    }

    // ------------------------------------------------------------------ agents

    var activeAgentId by mutableStateOf<String?>(null)
        private set
    var agentError by mutableStateOf<String?>(null)
        private set
    private var agentJob: Job? = null

    fun clearAgentError() {
        agentError = null
    }

    fun runAgent(title: String, prompt: String) {
        val current = _settings.value
        if (!current.allowBackgroundAgents) {
            agentError = "Pehle Safety me background agents on karo."
            return
        }
        if (current.agentsPaused) {
            agentError = "Global pause on hai. Safety se resume karo."
            return
        }
        if (prompt.isBlank()) return
        agentError = null
        val id = UUID.randomUUID().toString()
        activeAgentId = id
        agentJob = viewModelScope.launch {
            c.agentRunner.run(id, title.ifBlank { "Agent task" }, prompt)
        }
    }

    fun agentEvents(id: String): Flow<List<AgentEventEntity>> = c.agents.events(id)

    fun openAgent(id: String) {
        activeAgentId = id
    }

    fun closeAgent() {
        activeAgentId = null
    }

    fun cancelAgent(id: String) {
        agentJob?.cancel()
        viewModelScope.launch {
            c.agents.updateTask(id, "CANCELLED", 0, "Stopped by the user.")
            c.agents.event(id, "Stopped by the user.")
            c.audit.log("You", "agent.cancel", "deny", "cancelled", "")
        }
    }

    fun deleteAgent(id: String) {
        viewModelScope.launch { c.agents.delete(id) }
    }

    // ------------------------------------------------------------------- voice

    var listening by mutableStateOf(false)
        private set
    var transcript by mutableStateOf("")
        private set
    var voiceError by mutableStateOf<String?>(null)
        private set

    fun startListening() {
        voiceError = null
        transcript = ""
        listening = true
        c.speechInput.start(
            onPartial = { transcript = it },
            onFinal = { transcript = it },
            onError = { voiceError = it },
            onEnd = { listening = false }
        )
    }

    fun stopListening() {
        c.speechInput.stop()
        listening = false
    }

    fun clearTranscript() {
        transcript = ""
    }

    fun clearVoiceError() {
        voiceError = null
    }

    // ------------------------------------------------------------ export / data

    suspend fun buildExportJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "Sitara")
        root.put("version", BuildConfig.VERSION_NAME)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("schema", 1)

        val conversationsArray = JSONArray()
        c.conversations.items.first().forEach { conversation ->
            val item = JSONObject()
            item.put("id", conversation.id)
            item.put("title", conversation.title)
            item.put("createdAt", conversation.createdAt)
            item.put("updatedAt", conversation.updatedAt)
            val messagesArray = JSONArray()
            c.conversations.listMessages(conversation.id).forEach { message ->
                messagesArray.put(
                    JSONObject()
                        .put("role", message.role)
                        .put("content", message.content)
                        .put("status", message.status)
                        .put("createdAt", message.createdAt)
                )
            }
            item.put("messages", messagesArray)
            conversationsArray.put(item)
        }
        root.put("conversations", conversationsArray)

        val memoryArray = JSONArray()
        c.memories.items.first().forEach {
            memoryArray.put(
                JSONObject()
                    .put("kind", it.kind)
                    .put("text", it.text)
                    .put("pinned", it.pinned)
                    .put("createdAt", it.createdAt)
            )
        }
        root.put("memories", memoryArray)

        val remindersArray = JSONArray()
        c.reminders.items.first().forEach {
            remindersArray.put(
                JSONObject()
                    .put("title", it.title)
                    .put("notes", it.notes)
                    .put("triggerAt", it.triggerAt)
                    .put("repeatRule", it.repeatRule)
                    .put("repeatMinutes", it.repeatMinutes)
                    .put("enabled", it.enabled)
            )
        }
        root.put("reminders", remindersArray)

        val routinesArray = JSONArray()
        c.routines.items.first().forEach {
            routinesArray.put(
                JSONObject()
                    .put("name", it.name)
                    .put("prompt", it.prompt)
                    .put("intervalMinutes", it.intervalMinutes)
                    .put("enabled", it.enabled)
                    .put("lastStatus", it.lastStatus)
            )
        }
        root.put("routines", routinesArray)

        val providerArray = JSONArray()
        c.providers.items.first().forEach {
            providerArray.put(
                JSONObject()
                    .put("name", it.name)
                    .put("baseUrl", it.baseUrl)
                    .put("model", it.model)
                    .put("isDefault", it.isDefault)
                    .put("lastTestOk", it.lastTestOk ?: JSONObject.NULL)
            )
        }
        root.put("providers", providerArray)

        val skillsArray = JSONArray()
        c.skills.items.first().forEach {
            skillsArray.put(
                JSONObject()
                    .put("name", it.name)
                    .put("description", it.description)
                    .put("instructions", it.instructions)
                    .put("enabled", it.enabled)
            )
        }
        root.put("skills", skillsArray)

        val connectionsArray = JSONArray()
        c.mcp.items.first().forEach {
            connectionsArray.put(
                JSONObject()
                    .put("name", it.name)
                    .put("url", it.url)
                    .put("transport", it.transport)
                    .put("enabled", it.enabled)
            )
        }
        root.put("connections", connectionsArray)
        root.put("audit", c.audit.recent.first().size)
        root.put("note", "API keys and MCP tokens are never exported.")
        root.toString(2)
    }

    fun exportTo(uri: Uri, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching {
                val json = buildExportJson()
                withContext(Dispatchers.IO) {
                    app.contentResolver.openOutputStream(uri)?.use {
                        it.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Export file open nahi hui.")
                }
            }.isSuccess
            if (ok) {
                c.audit.log("You", "data.export", "allow", "exported", "settings and chats, no secrets")
            }
            onDone(ok)
        }
    }

    suspend fun diagnostics(): String = withContext(Dispatchers.IO) {
        val conversationsCount = c.conversations.items.first().size
        val providerList = c.providers.items.first()
        val dbSize = c.databaseSizeBytes() / 1024
        buildString {
            appendLine("SITARA diagnostics")
            appendLine("version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine("android: ${android.os.Build.VERSION.SDK_INT} (${android.os.Build.DEVICE})")
            appendLine("database: $dbSize KB")
            appendLine("conversations: $conversationsCount")
            appendLine("memories: ${c.memories.items.first().size}")
            appendLine("reminders: ${c.reminders.items.first().size}")
            appendLine("routines: ${c.routines.items.first().size}")
            appendLine("agents: ${c.agents.tasks.first().size}")
            appendLine("skills: ${c.skills.items.first().size}")
            appendLine("connections: ${c.mcp.items.first().size}")
            appendLine("providers: ${providerList.size}")
            providerList.forEach { provider ->
                appendLine("  - ${provider.name}: ${provider.model}, lastTest=${provider.lastTestOk}")
            }
            appendLine("exact alarms: ${c.scheduler.canUseExactAlarms()}")
            appendLine("background agents: ${_settings.value.allowBackgroundAgents}, paused: ${_settings.value.agentsPaused}")
            append("No keys, tokens, message bodies or personal data are included.")
        }
    }

    /** Database bytes to cache/attachment bytes. */
    suspend fun storageBytes(): Pair<Long, Long> = withContext(Dispatchers.IO) {
        val database = c.databaseSizeBytes()
        val cache = listOf(
            app.cacheDir,
            java.io.File(app.filesDir, "attachments")
        ).sumOf { dir ->
            dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
        database to cache
    }

    fun clearCacheFiles(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { c.clearCache() }
            onDone()
        }
    }

    fun clearAuditLog() {
        viewModelScope.launch { c.audit.clear() }
    }

    fun resetBehaviorDefaults() {
        updateSettings {
            it.copy(
                accent = "mint",
                themeMode = "dark",
                orbStyle = "orb",
                orbSize = 1f,
                animation = 1f,
                reduceMotion = false,
                memoryEnabled = true,
                speakReplies = false,
                speechRate = 1f,
                speechPitch = 1f,
                allowNetworkIntegrations = false,
                allowBackgroundAgents = false,
                allowRemoteSkills = false,
                agentsPaused = false
            )
        }
    }

    fun deleteEverything(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching {
                c.reminders.enabled().forEach { c.scheduler.cancel(it.id) }
                c.routines.enabled().forEach { c.routineScheduler.cancel(it.id) }
                c.conversations.deleteAll()
                c.memories.deleteAll()
                c.reminders.deleteAll()
                c.routines.deleteAll()
                c.providers.deleteAll()
                c.skills.deleteAll()
                c.mcp.deleteAll()
                c.agents.deleteAll()
                c.audit.clear()
                c.secrets.clearAll()
                c.settings.reset()
                c.clearCache()
                c.clearAttachments()
            }.onFailure { chatError = it.message ?: "Delete failed." }
            newConversation()
            onDone()
        }
    }

    private fun isLocalProvider(baseUrl: String): Boolean {
        val lower = baseUrl.lowercase()
        return lower.contains("127.0.0.1") || lower.contains("localhost") || lower.contains("10.0.2.2")
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { c.speechInput.stop() }
        runCatching { c.speaker.stop() }
    }
}
