package com.sitara.assistant.core

import android.content.Context
import com.sitara.assistant.agent.AgentRunner
import com.sitara.assistant.ai.LlmProvider
import com.sitara.assistant.ai.OpenAiCompatibleProvider
import com.sitara.assistant.data.db.SitaraDatabase
import com.sitara.assistant.data.prefs.SettingsStore
import com.sitara.assistant.data.repo.AgentRepository
import com.sitara.assistant.data.repo.AuditRepository
import com.sitara.assistant.data.repo.ConversationRepository
import com.sitara.assistant.data.repo.McpRepository
import com.sitara.assistant.data.repo.MemoryRepository
import com.sitara.assistant.data.repo.ProviderRepository
import com.sitara.assistant.data.repo.ReminderRepository
import com.sitara.assistant.data.repo.RoutineRepository
import com.sitara.assistant.data.repo.SkillRepository
import com.sitara.assistant.data.secure.SecretStore
import com.sitara.assistant.notifications.Notifications
import com.sitara.assistant.reminders.ReminderScheduler
import com.sitara.assistant.reminders.RoutineScheduler
import com.sitara.assistant.voice.Speaker
import com.sitara.assistant.voice.SpeechInput

/**
 * One process-wide container. Small enough for a single-module app, but every
 * screen only sees repositories, never the database or OkHttp directly.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val database = SitaraDatabase.get(appContext)

    val settings = SettingsStore(appContext)
    val secrets = SecretStore(appContext)

    val conversations = ConversationRepository(database.conversations(), database.messages())
    val memories = MemoryRepository(database.memories())
    val reminders = ReminderRepository(database.reminders())
    val routines = RoutineRepository(database.routines())
    val providers = ProviderRepository(database.providers(), secrets)
    val skills = SkillRepository(database.skills())
    val mcp = McpRepository(database.mcp(), secrets)
    val agents = AgentRepository(database.agents())
    val audit = AuditRepository(database.audit())

    val llm: LlmProvider = OpenAiCompatibleProvider()

    val agentRunner = AgentRunner(
        agents = agents,
        providers = providers,
        memories = memories,
        skills = skills,
        settings = settings,
        audit = audit,
        llm = llm
    )

    val notifications = Notifications(appContext)
    val scheduler = ReminderScheduler(appContext)
    val routineScheduler = RoutineScheduler(appContext)

    val speaker: Speaker by lazy { Speaker(appContext) }
    val speechInput: SpeechInput by lazy { SpeechInput(appContext) }

    fun databaseSizeBytes(): Long {
        val dbFile = appContext.getDatabasePath("sitara.db")
        val extras = listOf("sitara.db-wal", "sitara.db-shm")
        return (listOf(dbFile) + extras.map { appContext.getDatabasePath(it) })
            .sumOf { if (it.exists()) it.length() else 0L }
    }

    fun clearCache() {
        appContext.cacheDir.deleteRecursively()
    }

    /** Only for "delete everything" — attachment files are referenced by stored chats. */
    fun clearAttachments() {
        java.io.File(appContext.filesDir, "attachments").deleteRecursively()
    }
}
