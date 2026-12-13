package com.sitara.assistant.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sitara.assistant.SitaraApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Re-arms alarms after reboot, app update or a clock/timezone change. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val app = context.applicationContext as SitaraApp
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val container = app.container
                container.reminders.enabled().forEach { reminder ->
                    container.scheduler.schedule(reminder)
                }
                container.routines.enabled().forEach { routine ->
                    container.routineScheduler.sync(routine)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
