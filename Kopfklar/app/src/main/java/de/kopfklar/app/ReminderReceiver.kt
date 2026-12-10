package de.kopfklar.app

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel("kopfklar_reminders",
                "Kopfklar-Erinnerungen", NotificationManager.IMPORTANCE_HIGH))
        }
        val title = intent.getStringExtra("title") ?: "Deine Aufgabe"
        val id = intent.getLongExtra("taskId", 1L)
        val snooze = Intent(context, SnoozeReceiver::class.java).apply {
            putExtra("taskId", id); putExtra("title", title); putExtra("minutes", 10)
        }
        val snoozePi = PendingIntent.getBroadcast(context, id.toInt() + 700000, snooze,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = Notification.Builder(context, "kopfklar_reminders")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Kopfklar erinnert dich")
            .setContentText(title)
            .setContentIntent(open).setAutoCancel(true)
            .addAction(android.R.drawable.ic_lock_idle_alarm, "In 10 Min.", snoozePi)
            .build()
        manager.notify((id % 100000).toInt(), notification)
        if (intent.getBooleanExtra("snoozed", false).not()) ReminderScheduler.scheduleAll(context)
    }
}

class SnoozeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.scheduleSnooze(context,
            intent.getLongExtra("taskId", 1L),
            intent.getStringExtra("title") ?: "Deine Aufgabe",
            intent.getIntExtra("minutes", 10))
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.scheduleAll(context)
    }
}
