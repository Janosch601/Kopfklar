package de.kopfklar.app

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object ReminderScheduler {
    fun scheduleAll(context: Context) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        TaskStore.all(context).forEach { task ->
            task.times.forEachIndexed { index, value ->
                try {
                    val time = LocalTime.parse(value)
                    val now = LocalDateTime.now()
                    var date = LocalDate.now()
                    var candidate = date.atTime(time)
                    var attempts = 0
                    while ((candidate.isBefore(now) || !matchesDay(task, date)) && attempts < 8) {
                        date = date.plusDays(1)
                        candidate = date.atTime(time)
                        attempts++
                    }
                    val intent = Intent(context, ReminderReceiver::class.java).apply {
                        putExtra("taskId", task.id); putExtra("title", task.title)
                        putExtra("timeIndex", index)
                    }
                    val pi = PendingIntent.getBroadcast(context, (task.id % 100000 * 10 + index).toInt(),
                        intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                    alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
                        candidate.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), pi)
                } catch (_: Exception) { }
            }
        }
    }

    private fun matchesDay(task: PlannerTask, date: LocalDate): Boolean =
        if (task.daily) true else task.weekdays.contains(date.dayOfWeek.value)

    fun scheduleSnooze(context: Context, taskId: Long, title: String, minutes: Int) {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("taskId", taskId); putExtra("title", title); putExtra("snoozed", true)
        }
        val pi = PendingIntent.getBroadcast(context, (taskId % 100000).toInt() + 500000,
            intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + minutes * 60_000L, pi)
    }
}
