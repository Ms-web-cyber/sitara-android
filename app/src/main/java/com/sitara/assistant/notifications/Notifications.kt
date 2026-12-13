package com.sitara.assistant.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.sitara.assistant.MainActivity
import com.sitara.assistant.R
import com.sitara.assistant.data.db.ReminderEntity
import com.sitara.assistant.reminders.ReminderReceiver

class Notifications(private val context: Context) {

    init {
        createChannels()
    }

    private fun createChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_REMINDERS,
                context.getString(R.string.notif_channel_reminders),
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = context.getString(R.string.notif_channel_reminders_desc) }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ROUTINES,
                context.getString(R.string.notif_channel_routines),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.notif_channel_routines_desc) }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_AGENTS,
                context.getString(R.string.notif_channel_agents),
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = context.getString(R.string.notif_channel_agents_desc) }
        )
    }

    fun showReminder(reminder: ReminderEntity) {
        val open = openIntent(10_000 + idFor(reminder.id))
        val done = actionIntent(ReminderReceiver.ACTION_DONE, reminder.id, 20_000 + idFor(reminder.id))
        val snooze = actionIntent(ReminderReceiver.ACTION_SNOOZE, reminder.id, 30_000 + idFor(reminder.id))
        val builder = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(reminder.title)
            .setContentText(reminder.notes.ifBlank { "Sitara reminder" })
            .setStyle(NotificationCompat.BigTextStyle().bigText(reminder.notes.ifBlank { reminder.title }))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .addAction(0, "Done", done)
            .addAction(0, "Snooze 10m", snooze)
        notify(idFor(reminder.id), builder.build())
    }

    fun cancelReminder(id: String) {
        runCatching { NotificationManagerCompat.from(context).cancel(idFor(id)) }
    }

    fun showRoutineResult(name: String, output: String, ok: Boolean) {
        val builder = NotificationCompat.Builder(context, CHANNEL_ROUTINES)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (ok) "Routine done · $name" else "Routine failed · $name")
            .setContentText(output.take(140))
            .setStyle(NotificationCompat.BigTextStyle().bigText(output.take(1_500)))
            .setContentIntent(openIntent(40_000))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        notify(40_000 + name.hashCode(), builder.build())
    }

    fun showAgentResult(title: String, output: String, ok: Boolean) {
        val builder = NotificationCompat.Builder(context, CHANNEL_AGENTS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(if (ok) "Agent finished · $title" else "Agent stopped · $title")
            .setContentText(output.take(140))
            .setStyle(NotificationCompat.BigTextStyle().bigText(output.take(1_200)))
            .setContentIntent(openIntent(50_000))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        notify(50_000 + title.hashCode(), builder.build())
    }

    fun showTest() {
        val builder = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Sitara notifications ready")
            .setContentText("Reminders and routine results will show up here.")
            .setContentIntent(openIntent(60_000))
            .setAutoCancel(true)
        notify(60_000, builder.build())
    }

    private fun notify(id: Int, notification: android.app.Notification) {
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Notification permission denied; the in-app UI still shows the item.
        }
    }

    private fun openIntent(requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun actionIntent(action: String, reminderId: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            putExtra(ReminderReceiver.EXTRA_ID, reminderId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun idFor(id: String): Int = id.hashCode() and 0x7fffffff

    companion object {
        const val CHANNEL_REMINDERS = "sitara_reminders"
        const val CHANNEL_ROUTINES = "sitara_routines"
        const val CHANNEL_AGENTS = "sitara_agents"
    }
}
