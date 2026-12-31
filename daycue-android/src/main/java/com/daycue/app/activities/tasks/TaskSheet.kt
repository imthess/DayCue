package com.daycue.app.activities.tasks

import android.app.Activity
import android.app.Dialog
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.WindowManager
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.daycue.app.activities.ACCENT
import com.daycue.app.activities.addCross
import com.daycue.app.activities.darkContext
import com.daycue.app.activities.habits.edit.showWheelTimePicker
import com.daycue.app.activities.isDark
import com.daycue.app.activities.pill
import com.daycue.app.activities.popup
import com.daycue.app.activities.px
import com.daycue.app.activities.rounded
import com.daycue.app.activities.showColorGrid
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

val TASK_LISTS = listOf("Workout", "Class", "Extra", "Study")
val PRIORITIES = listOf("Normal", "Low", "Medium", "High")
val REPEATS = listOf("No repeat", "Daily", "Weekly", "Monthly", "Yearly")

/** Single choice popup: nothing changes until OK. */
fun chooseOne(activity: Activity, title: String, options: List<String>, current: String, pick: (String) -> Unit) {
    var selected = current
    val dark = activity.isDark()
    val list = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    val rows = options.map { option ->
        TextView(darkContext(activity)).apply {
            textSize = 18f
            setPadding(activity.px(18), activity.px(13), activity.px(18), activity.px(13))
            list.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = activity.px(4) })
        } to option
    }
    fun mark() = rows.forEach { (view, option) ->
        val on = option == selected
        view.text = if (on) "\u2713  $option" else option
        view.background = if (on) activity.rounded(if (dark) 0x331EF27A else 0x22087F3E, 18) else null
    }
    rows.forEach { (view, option) ->
        view.setOnClickListener {
            selected = option
            mark()
        }
    }
    mark()
    popup(activity, title, ScrollView(activity).apply { addView(list) }, listOf("Cancel" to {}, "OK" to { pick(selected) }))
}

/** Bottom sheet for adding or editing: big title first, everything else one tap away. */
fun showTaskSheet(activity: Activity, task: JSONObject, isNew: Boolean, save: () -> Unit, extra: List<Pair<String, () -> Unit>>) {
    val context = darkContext(activity)
    val dark = activity.isDark()
    val ink = if (dark) -1 else 0xFF111111.toInt()
    val dialog = Dialog(context)
    fun px(v: Int) = activity.px(v)
    fun field(hint: String, key: String, size: Float) = EditText(context).apply {
        this.hint = hint
        textSize = size
        setText(task.optString(key))
        setTextColor(ink)
        setHintTextColor(0xFF888888.toInt())
        background = activity.rounded(if (dark) 0x14FFFFFF else 0x0D000000, 18)
        setPadding(px(16), px(12), px(16), px(12))
    }
    val body = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    fun add(view: android.view.View) = body.addView(view, LinearLayout.LayoutParams(-1, -2).apply { topMargin = px(10) })
    fun chips(heading: String): LinearLayout {
        add(TextView(context).apply {
            text = heading
            textSize = 12f
            setTextColor(0xFF888888.toInt())
        })
        val row = LinearLayout(context)
        add(HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            addView(row)
        })
        return row
    }
    fun chip(row: LinearLayout, label: String, click: () -> Unit) = TextView(context).apply {
        text = label
        textSize = 15f
        setPadding(px(16), px(9), px(16), px(9))
        setOnClickListener { click() }
        row.addView(this, LinearLayout.LayoutParams(-2, -2).apply { rightMargin = px(8) })
    }
    fun paint(view: TextView, on: Boolean) {
        view.setTextColor(if (on) 0xFF000000.toInt() else ink)
        view.background = activity.rounded(if (on) ACCENT else if (dark) 0x1FFFFFFF else 0x12000000)
    }
    fun group(heading: String, key: String, options: List<String>) {
        val row = chips(heading)
        val views = mutableListOf<TextView>()
        fun mark() = views.forEachIndexed { i, v -> paint(v, options[i] == task.optString(key)) }
        options.forEach { option ->
            views.add(chip(row, option) {
                task.put(key, option)
                mark()
            })
        }
        mark()
    }

    val title = field("What needs doing?", "title", 22f)
    val note = field("Description", "note", 15f)
    val subs = field("Sub tasks, one per line", "subs", 15f)
    add(title)
    add(note)

    val whenRow = chips("DUE")
    val days = mutableListOf<TextView>()
    fun dayFrom(offset: Int) = Calendar.getInstance().apply { add(Calendar.DATE, offset) }
    fun due() = Calendar.getInstance().apply { timeInMillis = task.getLong("due") }
    fun setDay(day: Calendar) {
        val c = due()
        c.set(day.get(Calendar.YEAR), day.get(Calendar.MONTH), day.get(Calendar.DATE))
        task.put("due", c.timeInMillis)
    }
    lateinit var date: TextView
    lateinit var time: TextView
    fun markDue() {
        val c = due()
        listOf(0, 1, 7).forEachIndexed { i, offset ->
            paint(days[i], c.get(Calendar.DAY_OF_YEAR) == dayFrom(offset).get(Calendar.DAY_OF_YEAR) && c.get(Calendar.YEAR) == dayFrom(offset).get(Calendar.YEAR))
        }
        date.text = SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(Date(c.timeInMillis))
        time.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(c.timeInMillis))
        paint(date, false)
        paint(time, false)
    }
    listOf("Today" to 0, "Tomorrow" to 1, "Next week" to 7).forEach { (label, offset) ->
        days.add(chip(whenRow, label) {
            setDay(dayFrom(offset))
            markDue()
        })
    }
    val exactRow = chips("DATE AND TIME")
    date = chip(exactRow, "") {
        val c = due()
        var picked = c.timeInMillis
        popup(
            activity,
            "Pick a date",
            monthCalendar(activity, picked, { false }) { picked = it },
            listOf<Pair<String, () -> Unit>>(
                "Cancel" to {},
                "OK" to {
                    setDay(Calendar.getInstance().apply { timeInMillis = picked })
                    markDue()
                }
            )
        )
    }
    time = chip(exactRow, "") {
        val c = due()
        showWheelTimePicker(activity, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)) { h, m ->
            c.set(Calendar.HOUR_OF_DAY, if (h < 0) 23 else h)
            c.set(Calendar.MINUTE, if (h < 0) 59 else m)
            task.put("due", c.timeInMillis)
            markDue()
        }
    }
    markDue()

    val listRow = chips("LIST")
    fun drawLists() {
        listRow.removeAllViews()
        val current = task.optString("list")
        (allLists(activity) + current).filter { it.isNotBlank() }.distinct().forEach { name ->
            paint(
                chip(listRow, name) {
                    task.put("list", name)
                    drawLists()
                },
                name == current
            )
        }
        paint(
            chip(listRow, "+ New list") {
                addList(activity) {
                    task.put("list", it)
                    drawLists()
                }
            },
            false
        )
    }
    drawLists()
    group("PRIORITY", "priority", PRIORITIES)
    group("REPEAT", "repeat", REPEATS)

    val more = chips("MORE")
    lateinit var reminder: TextView
    fun markReminder() {
        val on = task.optBoolean("remind")
        reminder.text = if (on) "\u23F0 Reminder on" else "\u23F0 Reminder off"
        paint(reminder, on)
    }
    reminder = chip(more, "") {
        task.put("remind", !task.optBoolean("remind"))
        markReminder()
        if (task.optBoolean("remind") && android.os.Build.VERSION.SDK_INT >= 33) {
            activity.requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 0)
        }
    }
    markReminder()
    paint(chip(more, "\uD83C\uDFA8 Colour") { showColorGrid(activity) { task.put("color", it) } }, false)
    add(subs)

    val buttons = LinearLayout(context).apply { gravity = Gravity.END }
    fun button(label: String, click: () -> Unit) =
        buttons.addView(pill(context, label, click), LinearLayout.LayoutParams(-2, -2).apply { leftMargin = px(8) })
    extra.forEach { (label, run) ->
        button(label) {
            run()
            dialog.dismiss()
        }
    }
    button("Cancel") { dialog.dismiss() }
    button("OK") {
        if (title.text.isBlank()) {
            title.error = "Give the task a name"
        } else {
            task.put("title", title.text.toString().trim()).put("note", note.text.toString()).put("subs", subs.text.toString())
            save()
            dialog.dismiss()
        }
    }
    val sheet = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = activity.rounded(if (dark) 0xF5121212.toInt() else 0xF7FFFFFF.toInt(), 32)
        setPadding(px(18), px(16), px(18), px(16))
        addView(TextView(context).apply {
            text = if (isNew) "New task" else "Edit task"
            textSize = 16f
            setTextColor(0xFF888888.toInt())
        })
        addView(ScrollView(context).apply { addView(body) }, LinearLayout.LayoutParams(-1, 0, 1f))
        addView(buttons, LinearLayout.LayoutParams(-1, -2).apply { topMargin = px(12) })
    }
    dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
    dialog.setContentView(sheet)
    dialog.window?.apply {
        setBackgroundDrawable(ColorDrawable(0))
        setGravity(Gravity.BOTTOM)
        setWindowAnimations(android.R.style.Animation_InputMethod)
        setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }
    dialog.show()
    dialog.window?.setLayout(-1, (activity.resources.displayMetrics.heightPixels * 0.88f).toInt())
    addCross(dialog)
}
