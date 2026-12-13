package com.sitara.assistant.agent

import com.sitara.assistant.ai.ChatMessage
import com.sitara.assistant.ai.LlmProvider
import com.sitara.assistant.ai.OpenAiCompatibleProvider
import com.sitara.assistant.ai.PromptBuilder
import com.sitara.assistant.ai.ProviderConfig
import com.sitara.assistant.data.db.AgentTaskEntity
import com.sitara.assistant.data.prefs.SettingsStore
import com.sitara.assistant.data.repo.AgentRepository
import com.sitara.assistant.data.repo.AuditRepository
import com.sitara.assistant.data.repo.MemoryRepository
import com.sitara.assistant.data.repo.ProviderRepository
import com.sitara.assistant.data.repo.SkillRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Runs one prompt as a visible background task. It deliberately has no tool
 * execution: Android version 1 does not touch other apps or files on its own.
 */
class AgentRunner(
    private val agents: AgentRepository,
    private val providers: ProviderRepository,
    private val memories: MemoryRepository,
    private val skills: SkillRepository,
    private val settings: SettingsStore,
    private val audit: AuditRepository,
    private val llm: LlmProvider = OpenAiCompatibleProvider()
) {
    suspend fun run(taskId: String, title: String, prompt: String): Result<String> {
        val now = System.currentTimeMillis()
        agents.insertTask(
            AgentTaskEntity(
                id = taskId,
                title = title.take(80),
                prompt = prompt.take(8_000),
                status = "QUEUED",
                progress = 0,
                output = "",
                createdAt = now,
                updatedAt = now
            )
        )
        agents.event(taskId, "Task queued.")
        try {
            val current = settings.settings.first()
            if (current.agentsPaused) return fail(taskId, "Global pause is on.")
            if (!current.allowBackgroundAgents) {
                return fail(taskId, "Background agents are off. Turn them on in Safety.")
            }
            val provider = providers.default() ?: return fail(taskId, "No AI provider configured.")
            if (provider.model.isBlank()) return fail(taskId, "Provider has no model selected.")
            val apiKey = withContext(Dispatchers.IO) { providers.keyFor(provider) }
            agents.updateTask(taskId, "RUNNING", 15, "")
            agents.event(taskId, "Running on ${provider.name} · ${provider.model}")

            val memory = if (current.memoryEnabled) memories.listOnce() else emptyList()
            val skillList = skills.enabled()
            val config = ProviderConfig(provider.baseUrl, provider.model, apiKey)
            val messages = listOf(
                ChatMessage("system", PromptBuilder.system(current, memory, skillList)),
                ChatMessage("user", prompt)
            )

            val result = llm.complete(config, messages)
            return result.fold(
                onSuccess = { text ->
                    agents.updateTask(taskId, "DONE", 100, text)
                    agents.event(taskId, "Task finished.")
                    audit.log("Agent", "agent.run", "allow", "done", title.take(120))
                    Result.success(text)
                },
                onFailure = { error -> fail(taskId, error.message ?: "Agent failed.") }
            )
        } catch (e: CancellationException) {
            agents.updateTask(taskId, "CANCELLED", 0, "Stopped by the user.")
            agents.event(taskId, "Stopped by the user.")
            audit.log("You", "agent.cancel", "deny", "cancelled", title.take(120))
            throw e
        } catch (e: Exception) {
            return fail(taskId, e.message ?: "Agent failed.")
        }
    }

    private suspend fun fail(taskId: String, message: String): Result<String> {
        agents.updateTask(taskId, "FAILED", 0, message)
        agents.event(taskId, message)
        audit.log("Agent", "agent.run", "allow", "error", message.take(160))
        return Result.failure(IllegalStateException(message))
    }
}
