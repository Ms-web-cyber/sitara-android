package com.sitara.assistant.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.sitara.assistant.data.db.ReminderEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneId

class ReminderScheduler(private val context: Context) {

    fun schedule(reminder: ReminderEntity) {
        if (!reminder.enabled) {
            cancel(reminder.id)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = firePendingIntent(reminder.id)
        val triggerAt = reminder.triggerAt.coerceAtLeast(System.currentTimeMillis() + 1_000)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } catch (_: SecurityException) {
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        }
    }

    fun cancel(id: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(firePendingIntent(id))
    }

    fun canUseExactAlarms(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    /**
     * Next trigger after [from], or null when the reminder is one-shot.
     * Repeated reminders keep their original wall-clock time.
     */
    fun nextAfter(reminder: ReminderEntity, from: Long): Long? {
        val zone = ZoneId.systemDefault()
        return when (reminder.repeatRule) {
            "DAILY" -> {
                var next = Instant.ofEpochMilli(reminder.triggerAt).atZone(zone)
                while (next.toInstant().toEpochMilli() <= from) next = next.plusDays(1)
                next.toInstant().toEpochMilli()
            }
            "WEEKDAYS" -> {
                var next = Instant.ofEpochMilli(reminder.triggerAt).atZone(zone)
                while (next.toInstant().toEpochMilli() <= from ||
                    next.dayOfWeek == DayOfWeek.SATURDAY ||
                    next.dayOfWeek == DayOfWeek.SUNDAY
                ) {
                    next = next.plusDays(1)
                }
                next.toInstant().toEpochMilli()
            }
            "MINUTES" -> {
                val interval = reminder.repeatMinutes.coerceAtLeast(1) * 60_000L
                if (reminder.triggerAt > from) reminder.triggerAt else from + interval
            }
            else -> null
        }
    }

    private fun firePendingIntent(id: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_FIRE
            putExtra(ReminderReceiver.EXTRA_ID, id)
        }
        return PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
