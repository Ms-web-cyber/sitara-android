package com.sitara.assistant.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.sitara.assistant.SitaraApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(EXTRA_ID) ?: return
        val action = intent.action ?: ACTION_FIRE
        val pendingResult = goAsync()
        val app = context.applicationContext as SitaraApp
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val container = app.container
                val reminder = container.reminders.get(reminderId) ?: return@launch
                val now = System.currentTimeMillis()
                when (action) {
                    ACTION_DONE -> {
                        container.reminders.setEnabled(reminderId, false)
                        container.scheduler.cancel(reminderId)
                        container.notifications.cancelReminder(reminderId)
                        container.audit.log("You", "reminder.done", "allow", "done", reminder.title)
                    }
                    ACTION_SNOOZE -> {
                        val at = now + 10 * 60_000L
                        container.reminders.updateTrigger(reminderId, at)
                        container.scheduler.schedule(reminder.copy(triggerAt = at))
                        container.notifications.cancelReminder(reminderId)
                        container.audit.log("You", "reminder.snooze", "allow", "snoozed 10m", reminder.title)
                    }
                    else -> {
                        if (!reminder.enabled) return@launch
                        container.notifications.showReminder(reminder)
                        val next = container.scheduler.nextAfter(reminder, now)
                        if (next == null) {
                            container.reminders.updateTrigger(reminderId, reminder.triggerAt, now)
                            container.reminders.setEnabled(reminderId, false)
                        } else {
                            container.reminders.updateTrigger(reminderId, next, now)
                            container.scheduler.schedule(reminder.copy(triggerAt = next, enabled = true))
                        }
                        container.audit.log("Sitara", "reminder.fire", "allow", "notified", reminder.title)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_FIRE = "com.sitara.assistant.reminder.FIRE"
        const val ACTION_DONE = "com.sitara.assistant.reminder.DONE"
        const val ACTION_SNOOZE = "com.sitara.assistant.reminder.SNOOZE"
        const val EXTRA_ID = "reminder_id"
    }
}
