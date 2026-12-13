package com.sitara.assistant.reminders

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.sitara.assistant.data.db.RoutineEntity
import java.util.concurrent.TimeUnit

class RoutineScheduler(private val context: Context) {

    fun sync(routine: RoutineEntity) {
        val workManager = WorkManager.getInstance(context)
        if (!routine.enabled) {
            workManager.cancelUniqueWork(workName(routine.id))
            return
        }
        val interval = routine.intervalMinutes.coerceAtLeast(15).toLong()
        val request = PeriodicWorkRequestBuilder<RoutineWorker>(interval, TimeUnit.MINUTES)
            .setInputData(data(routine.id))
            .setConstraints(networkConstraints())
            .build()
        workManager.enqueueUniquePeriodicWork(
            workName(routine.id),
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun runNow(id: String) {
        val request = OneTimeWorkRequestBuilder<RoutineWorker>()
            .setInputData(data(id))
            .setConstraints(networkConstraints())
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    fun cancel(id: String) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(id))
    }

    private fun data(id: String): Data =
        Data.Builder().putString(RoutineWorker.KEY_ID, id).build()

    private fun networkConstraints(): Constraints =
        Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    private fun workName(id: String) = "sitara_routine_$id"
}
