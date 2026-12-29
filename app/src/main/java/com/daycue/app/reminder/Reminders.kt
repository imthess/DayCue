package com.daycue.app.reminder

import android.app.*
import android.content.*
import com.daycue.app.MainActivity
import com.daycue.app.R
import com.daycue.app.data.HabitStore
import com.daycue.app.domain.Habit
import java.time.*

object Reminders {
    fun schedule(context: Context, h: Habit) {
        val pending = PendingIntent.getBroadcast(context, h.id.toInt(),
            Intent(context, ReminderReceiver::class.java).putExtra("id", h.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarms = context.getSystemService(AlarmManager::class.java)
        alarms.cancel(pending)
        if (h.reminder < 0 || h.archived) return
        var at = LocalDate.now().atTime(h.reminder / 60, h.reminder % 60)
        if (!at.isAfter(LocalDateTime.now())) at = at.plusDays(1)
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,
            at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(), pending)
    }
}

/** Shows a due reminder, and re-arms all alarms after a reboot. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val habits = HabitStore(context).load()
        val h = habits.find { it.id == intent.getLongExtra("id", -1) }
        if (h == null) return habits.forEach { Reminders.schedule(context, it) }
        Reminders.schedule(context, h)
        if (h.isDone(LocalDate.now())) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("habits", "Reminders", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        manager.notify(h.id.toInt(), Notification.Builder(context, "habits").setSmallIcon(R.drawable.ic_app)
            .setContentTitle(h.name).setContentText(h.question).setContentIntent(open).setAutoCancel(true).build())
    }
}
