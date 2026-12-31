package com.daycue.app.activities.tasks

import android.app.AlarmManager
import android.app.Dialog
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.daycue.app.R
import com.daycue.app.activities.completedRow
import com.daycue.app.activities.darkContext
import com.daycue.app.activities.popup
import com.daycue.app.activities.px
import com.daycue.app.activities.showColorGrid
import com.daycue.app.core.models.PaletteColor
import org.json.JSONArray
import org.json.JSONObject

private fun prefs(context: Context) = context.getSharedPreferences("tasks", Context.MODE_PRIVATE)

fun loadTasks(context: Context): MutableList<JSONObject> {
    val saved = JSONArray(prefs(context).getString("data", "[]"))
    return MutableList(saved.length()) { saved.getJSONObject(it) }
}

fun storeTasks(context: Context, tasks: List<JSONObject>) {
    prefs(context).edit().putString("data", JSONArray(tasks).toString()).apply()
    scheduleTasks(context)
}

fun listColor(context: Context, list: String): PaletteColor {
    val fallback = mapOf("Workout" to 2, "Class" to 7, "Extra" to 14, "Study" to 10)[list]
        ?: ((list.hashCode() and 0x7FFFFFFF) % 19)
    return PaletteColor(prefs(context).getInt("color_$list", fallback))
}

private fun alarm(context: Context, id: Long) = PendingIntent.getBroadcast(
    context,
    id.toInt(),
    Intent(context, TaskReminderReceiver::class.java).putExtra("id", id),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

fun scheduleTasks(context: Context) {
    val manager = context.getSystemService(AlarmManager::class.java)
    loadTasks(context).forEach { t ->
        val pending = alarm(context, t.optLong("id"))
        manager.cancel(pending)
        if (t.optBoolean("remind") && !t.optBoolean("done") && t.getLong("due") > System.currentTimeMillis()) {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.getLong("due"), pending)
        }
    }
}

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("id", -1)
        if (id < 0) return scheduleTasks(context)
        val t = loadTasks(context).find { it.optLong("id") == id } ?: return
        if (t.optBoolean("done") || !t.optBoolean("remind")) return
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("tasks", "Tasks", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(context, 0, Intent(context, TasksActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        manager.notify(
            id.toInt(),
            Notification.Builder(context, "tasks").setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(t.getString("title")).setContentText(t.optString("note"))
                .setContentIntent(open).setAutoCancel(true).build()
        )
    }
}

fun showTaskListColors(context: Context) {
    val lists = allLists(context as android.app.Activity).toTypedArray()
    chooseOne(context as android.app.Activity, "Which list?", lists.toList(), lists[0]) { list ->
        showColorGrid(context) { prefs(context).edit().putInt("color_$list", it).apply() }
    }
}

fun showCompletedTasks(context: Context) {
    val tasks = loadTasks(context)
    val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    var dialog: Dialog? = null
    tasks.filter { it.optBoolean("done") }.forEach { t ->
        val at = t.optLong("doneAt")
        val stamp = if (at == 0L) "" else "\nDone " + java.text.DateFormat.getDateTimeInstance().format(java.util.Date(at))
        list.addView(completedRow(context, t.getString("title") + stamp, 0xFF888888.toInt(), {
            val details = listOf("list", "priority", "repeat", "note", "subs").joinToString("\n") { t.optString(it) }
            AlertDialog.Builder(context).setTitle(t.getString("title"))
                .setMessage(details + "\nDue " + java.text.DateFormat.getDateTimeInstance().format(java.util.Date(t.getLong("due"))))
                .show()
        }) {
            t.put("done", false)
            storeTasks(context, tasks)
            dialog?.dismiss()
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = context.px(8) })
    }
    if (list.childCount == 0) list.addView(TextView(darkContext(context)).apply { text = "No completed tasks yet"; textSize = 18f })
    dialog = popup(context, "Completed tasks", ScrollView(context).apply { addView(list) }, emptyList())
}
