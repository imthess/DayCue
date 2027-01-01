package com.daycue.app.activities.tasks

import android.app.Activity
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import com.daycue.app.HabitsApplication
import com.daycue.app.activities.ACCENT
import com.daycue.app.activities.accent
import com.daycue.app.activities.onAccent
import com.daycue.app.activities.darkContext
import com.daycue.app.activities.isDark
import com.daycue.app.activities.popup
import com.daycue.app.activities.px
import com.daycue.app.activities.rounded
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Month grid with round day cells; a dot marks days that have something due. */
fun monthCalendar(activity: Activity, selected: Long, marked: (Calendar) -> Boolean, pick: (Long) -> Unit): View {
    val dark = activity.isDark()
    val ink = if (dark) -1 else 0xFF111111.toInt()
    var chosen = selected
    val shown = Calendar.getInstance().apply {
        timeInMillis = selected
        set(Calendar.DAY_OF_MONTH, 1)
    }
    val first = (activity.application as HabitsApplication).component.preferences.firstWeekdayInt
    val root = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        background = activity.rounded(if (dark) 0x14FFFFFF else 0x0A000000, 24)
        setPadding(activity.px(8), activity.px(8), activity.px(8), activity.px(8))
    }
    fun cell(value: String, size: Float = 15f) = TextView(activity).apply {
        text = value
        textSize = size
        gravity = Gravity.CENTER
        setTextColor(ink)
    }
    fun draw() {
        root.removeAllViews()
        val header = LinearLayout(activity)
        fun arrow(label: String, step: Int) = cell(label, 26f).apply {
            setOnClickListener {
                shown.add(Calendar.MONTH, step)
                draw()
            }
        }
        header.addView(arrow("\u2039", -1), LinearLayout.LayoutParams(activity.px(48), activity.px(44)))
        header.addView(
            cell(SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(shown.time), 18f),
            LinearLayout.LayoutParams(0, activity.px(44), 1f)
        )
        header.addView(arrow("\u203a", 1), LinearLayout.LayoutParams(activity.px(48), activity.px(44)))
        root.addView(header)
        val names = LinearLayout(activity)
        val label = Calendar.getInstance()
        repeat(7) { i ->
            label.set(Calendar.DAY_OF_WEEK, (first - 1 + i) % 7 + 1)
            val name = SimpleDateFormat("EEE", Locale.getDefault()).format(label.time)
            names.addView(cell(name, 12f).apply { alpha = 0.55f }, LinearLayout.LayoutParams(0, activity.px(28), 1f))
        }
        root.addView(names)
        val day = shown.clone() as Calendar
        day.add(Calendar.DATE, -((day.get(Calendar.DAY_OF_WEEK) - first + 7) % 7))
        val picked = Calendar.getInstance().apply { timeInMillis = chosen }
        val today = Calendar.getInstance()
        fun same(a: Calendar, b: Calendar) =
            a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
        repeat(6) {
            val week = LinearLayout(activity)
            repeat(7) {
                val date = day.clone() as Calendar
                val on = same(date, picked)
                val view = cell(date.get(Calendar.DAY_OF_MONTH).toString(), 14f)
                if (date.get(Calendar.MONTH) != shown.get(Calendar.MONTH)) view.alpha = 0.3f
                if (on) view.setTextColor(onAccent())
                view.background = android.graphics.drawable.GradientDrawable().apply {
                    shape = android.graphics.drawable.GradientDrawable.OVAL
                    if (on) {
                        setColor(ACCENT)
                    } else {
                        if (same(date, today)) setColor(accent(0x38))
                        if (marked(date)) setStroke(activity.px(2), ACCENT)
                    }
                }
                view.setOnClickListener {
                    chosen = date.timeInMillis
                    draw()
                    pick(chosen)
                }
                val holder = android.widget.FrameLayout(activity)
                holder.addView(view, android.widget.FrameLayout.LayoutParams(activity.px(38), activity.px(38), Gravity.CENTER))
                week.addView(holder, LinearLayout.LayoutParams(0, activity.px(44), 1f))
                day.add(Calendar.DATE, 1)
            }
            root.addView(week)
        }
    }
    draw()
    return root
}

private fun taskPrefs(activity: Activity) = activity.getSharedPreferences("tasks", Activity.MODE_PRIVATE)

private fun names(activity: Activity, key: String) =
    taskPrefs(activity).getString(key, "")!!.split("\n").filter { it.isNotBlank() }

private fun putNames(activity: Activity, key: String, values: List<String>) {
    taskPrefs(activity).edit().putString(key, values.distinct().joinToString("\n")).apply()
}

/** Deleted lists stay hidden; tasks keep their tag. */
fun allLists(activity: Activity): List<String> = (
    TASK_LISTS + names(activity, "lists") + loadTasks(activity).map { it.optString("list") }
    ).filter { it.isNotBlank() && it !in names(activity, "hidden") }.distinct()

fun editList(activity: Activity, name: String, changed: (String?) -> Unit) {
    val input = EditText(darkContext(activity)).apply {
        setText(name)
        maxLines = 1
        minWidth = activity.px(240)
    }
    popup(
        activity,
        "Edit list",
        input,
        listOf<Pair<String, () -> Unit>>(
            "Delete" to {
                putNames(activity, "lists", names(activity, "lists") - name)
                putNames(activity, "hidden", names(activity, "hidden") + name)
                changed(null)
            },
            "Cancel" to {},
            "Save" to {
                val new = input.text.toString().replace("\n", " ").trim()
                if (new.isNotEmpty() && new != name) {
                    val color = listColor(activity, name).paletteIndex
                    val tasks = loadTasks(activity)
                    tasks.filter { it.optString("list") == name }.forEach { it.put("list", new) }
                    storeTasks(activity, tasks)
                    putNames(activity, "lists", names(activity, "lists") - name + new)
                    putNames(activity, "hidden", names(activity, "hidden") - new + name)
                    taskPrefs(activity).edit().putInt("color_$new", color).apply()
                    changed(new)
                }
            }
        )
    )
}

fun addList(activity: Activity, added: (String) -> Unit) {
    val input = EditText(darkContext(activity)).apply {
        hint = "List name"
        maxLines = 1
        minWidth = activity.px(240)
    }
    popup(
        activity,
        "New list",
        input,
        listOf<Pair<String, () -> Unit>>(
            "Cancel" to {},
            "Add" to {
                val name = input.text.toString().replace("\n", " ").trim()
                if (name.isNotEmpty()) {
                    val saved = taskPrefs(activity).getString("lists", "")!!
                    taskPrefs(activity).edit().putString("lists", "$saved\n$name").apply()
                    putNames(activity, "hidden", names(activity, "hidden") - name)
                    added(name)
                }
            }
        )
    )
}
