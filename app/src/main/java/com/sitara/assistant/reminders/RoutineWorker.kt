package com.sitara.assistant.reminders

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sitara.assistant.SitaraApp
import com.sitara.assistant.ai.PromptBuilder
import kotlinx.coroutines.flow.first
import java.util.UUID

class RoutineWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val routineId = inputData.getString(KEY_ID) ?: return Result.failure()
        val container = (applicationContext as SitaraApp).container
        val routine = container.routines.get(routineId) ?: return Result.success()
        val settings = container.settings.settings.first()

        if (!settings.allowBackgroundAgents || settings.agentsPaused) {
            container.routines.markRun(routineId, System.currentTimeMillis(), "Skipped — background agents off")
            return Result.success()
        }
        if (routine.prompt.isBlank()) {
            container.routines.markRun(routineId, System.currentTimeMillis(), "Skipped — empty prompt")
            return Result.success()
        }

        val taskId = UUID.randomUUID().toString()
        val result = container.agentRunner.run(
            taskId = taskId,
            title = "Routine · ${routine.name}",
            prompt = PromptBuilder.routinePrompt(routine.name, routine.prompt)
        )
        val text = result.getOrNull()
        val status = if (result.isSuccess) "Done" else "Failed"
        container.routines.markRun(routineId, System.currentTimeMillis(), status)
        container.notifications.showRoutineResult(
            name = routine.name,
            output = text ?: (result.exceptionOrNull()?.message ?: "Routine failed."),
            ok = result.isSuccess
        )
        return Result.success()
    }

    companion object {
        const val KEY_ID = "routine_id"
    }
}
