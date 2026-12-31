package com.daycue.app.activities.settings

import android.content.Context
import androidx.preference.PreferenceManager
import com.daycue.app.HabitsApplication
import com.daycue.app.activities.tasks.loadTasks
import com.daycue.app.activities.tasks.storeTasks
import com.daycue.app.core.models.Entry
import com.daycue.app.core.models.Frequency
import com.daycue.app.core.models.Habit
import com.daycue.app.core.models.HabitType
import com.daycue.app.core.models.NumericalHabitType
import com.daycue.app.core.models.PaletteColor
import com.daycue.app.core.models.Reminder
import com.daycue.app.core.models.WeekdayList
import com.daycue.platform.time.LocalDate
import org.json.JSONObject
import java.io.File

private val TASK_KEYS = listOf("id", "title", "list", "due", "priority", "repeat", "note", "subs", "done", "remind", "color", "doneAt")

private fun line(vararg cells: Any?) =
    cells.joinToString(",") { "\"" + (it?.toString() ?: "").replace("\"", "\"\"") + "\"" } + "\r\n"

private fun stores(context: Context) = mapOf(
    "app" to PreferenceManager.getDefaultSharedPreferences(context),
    "tasks" to context.getSharedPreferences("tasks", Context.MODE_PRIVATE)
)

fun exportCsv(context: Context): String {
    val component = (context.applicationContext as HabitsApplication).component
    val out = StringBuilder(line("DAYCUE", 1))
    component.habitList.toList().forEachIndexed { n, h ->
        out.append(
            line(
                "habit", n, h.name, h.question, h.description, h.color.paletteIndex, h.type.value, h.unit,
                h.targetType.value, h.targetValue, h.frequency.numerator, h.frequency.denominator,
                h.reminder?.hour, h.reminder?.minute, h.reminder?.days?.toInteger(), h.isArchived, h.category, h.uuid
            )
        )
        h.originalEntries.getKnown().forEach { e ->
            val day = java.time.LocalDate.of(2000, 1, 1).plusDays(e.date.daysSince2000.toLong())
            out.append(line("entry", n, h.name, day, e.date.daysSince2000, e.value, e.notes))
        }
    }
    loadTasks(context).forEach { t -> out.append(line("task", *TASK_KEYS.map { t.opt(it) }.toTypedArray())) }
    stores(context).forEach { (store, prefs) ->
        prefs.all.filterKeys { it != "data" && it != "publicBackupFolder" }.forEach { (key, value) ->
            val type = when (value) {
                is Boolean -> "b"
                is Int -> "i"
                is Long -> "l"
                is Float -> "f"
                is String -> "s"
                else -> null
            }
            if (type != null) out.append(line("setting", store, key, type, value))
        }
    }
    return out.toString()
}

private fun parse(text: String): List<List<String>> {
    val rows = mutableListOf<List<String>>()
    var row = mutableListOf<String>()
    val cell = StringBuilder()
    var quoted = false
    var i = 0
    fun endRow() {
        row.add(cell.toString())
        cell.clear()
        if (row.any { it.isNotEmpty() }) rows.add(row)
        row = mutableListOf()
    }
    while (i < text.length) {
        val c = text[i]
        if (quoted) {
            if (c != '"') {
                cell.append(c)
            } else if (text.getOrNull(i + 1) == '"') {
                cell.append('"')
                i++
            } else {
                quoted = false
            }
        } else {
            when (c) {
                '"' -> quoted = true
                ',' -> {
                    row.add(cell.toString())
                    cell.clear()
                }
                '\n' -> endRow()
                '\r' -> {}
                else -> cell.append(c)
            }
        }
        i++
    }
    require(!quoted) { "Incomplete file" }
    endRow()
    return rows
}

/** Replaces all data. The whole file is read before anything is deleted. */
fun importCsv(context: Context, text: String) {
    val component = (context.applicationContext as HabitsApplication).component
    val rows = parse(text.removePrefix("\uFEFF"))
    require(rows.firstOrNull()?.firstOrNull() == "DAYCUE") { "Not a DayCue CSV file" }
    val habits = linkedMapOf<String, Habit>()
    val entries = mutableMapOf<String, MutableList<Entry>>()
    val tasks = mutableListOf<JSONObject>()
    val settings = mutableListOf<List<String>>()
    var keepTasks = false
    var keepHabits = false
    rows.drop(1).forEach { r ->
        when (r[0]) {
            "habit" -> habits[r[1]] = component.modelFactory.buildHabit().apply {
                name = r[2]
                question = r[3]
                description = r[4]
                color = PaletteColor(r[5].toInt())
                type = HabitType.fromInt(r[6].toInt())
                unit = r[7]
                targetType = NumericalHabitType.fromInt(r[8].toInt())
                targetValue = r[9].toDouble()
                frequency = Frequency(r[10].toInt(), r[11].toInt())
                reminder = if (r[12].isEmpty()) null else Reminder(r[12].toInt(), r[13].toInt(), WeekdayList(r[14].toInt()))
                isArchived = r[15].toBoolean()
                category = r[16]
                uuid = r[17].ifEmpty { null }
            }
            "entry" -> entries.getOrPut(r[1]) { mutableListOf() }.add(Entry(LocalDate(r[4].toInt()), r[5].toInt(), r[6]))
            "task" -> {
                val t = JSONObject()
                TASK_KEYS.forEachIndexed { i, key ->
                    val v = r.getOrElse(i + 1) { "" }
                    when {
                        v.isEmpty() -> if (key == "note" || key == "subs") t.put(key, "")
                        key == "id" || key == "due" || key == "doneAt" -> t.put(key, v.toLong())
                        key == "color" -> t.put(key, v.toInt())
                        key == "done" || key == "remind" -> t.put(key, v.toBoolean())
                        else -> t.put(key, v)
                    }
                    Unit
                }
                require(listOf("title", "list", "due", "priority", "repeat").all { t.has(it) }) { "Damaged task row" }
                tasks.add(t)
            }
            "setting" -> settings.add(r)
            "keep" -> keepTasks = keepTasks || r.getOrNull(1) == "tasks"
                .also { keepHabits = keepHabits || r.getOrNull(1) == "habits" }
        }
        Unit
    }
    File(context.filesDir, "before-import.csv").writeText(exportCsv(context))
    val list = component.habitList
    if (!keepHabits) list.toList().forEach { list.remove(it) }
    habits.forEach { (key, habit) ->
        list.add(habit)
        entries[key]?.forEach { habit.originalEntries.add(it) }
        habit.recompute()
    }
    val prefs = stores(context)
    settings.forEach { r ->
        val editor = prefs[r[1]]?.edit() ?: return@forEach
        when (r[3]) {
            "b" -> editor.putBoolean(r[2], r[4].toBoolean())
            "i" -> editor.putInt(r[2], r[4].toInt())
            "l" -> editor.putLong(r[2], r[4].toLong())
            "f" -> editor.putFloat(r[2], r[4].toFloat())
            else -> editor.putString(r[2], r[4])
        }
        editor.apply()
    }
    if (!keepTasks) storeTasks(context, tasks)
    component.reminderScheduler.scheduleAll()
}
