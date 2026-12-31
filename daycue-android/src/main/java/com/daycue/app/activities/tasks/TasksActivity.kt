package com.daycue.app.activities.tasks

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.CalendarView
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.daycue.app.HabitsApplication
import com.daycue.app.R
import com.daycue.app.activities.AndroidThemeSwitcher
import com.daycue.app.activities.common.views.RingView
import com.daycue.app.activities.habits.edit.showWheelTimePicker
import com.daycue.app.activities.popup
import com.daycue.app.activities.px
import com.daycue.app.activities.settings.SettingsActivity
import com.daycue.app.core.models.PaletteColor
import com.daycue.app.utils.InterfaceUtils
import com.daycue.app.utils.StyledResources
import com.daycue.app.utils.addAtTop
import com.daycue.app.utils.addBelow
import com.daycue.app.utils.applyRootViewInsets
import com.daycue.platform.gui.toInt
import com.daycue.app.utils.buildToolbar
import com.daycue.app.utils.currentTheme
import com.daycue.app.utils.setupToolbar
import androidx.preference.PreferenceManager
import com.daycue.app.activities.glassBar
import com.daycue.app.activities.smooth
import com.daycue.app.activities.showColorGrid
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val LISTS = listOf("Workout", "Class", "Extra", "Study")
private val PRIORITIES = listOf("Normal", "Low", "Medium", "High")
private val REPEATS = listOf("No repeat", "Daily", "Weekly", "Monthly", "Yearly")

class TasksActivity : AppCompatActivity() {
    private var tasks = mutableListOf<JSONObject>()
    private var filter = "All"
    private var sort = "Date"
    private var month = false
    private var day = System.currentTimeMillis()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        AndroidThemeSwitcher(this, (application as HabitsApplication).component.preferences).apply()
        tasks = loadTasks(this)
        buildScreen()
        render()
    }

    private fun save() {
        storeTasks(this, tasks)
        render()
    }

    private fun text(value: String) = TextView(this).apply {
        text = value
        textSize = 16f
        setPadding(px(4), px(10), px(4), px(6))
    }

    private fun choose(options: List<String>, pick: (String) -> Unit) {
        AlertDialog.Builder(this).setItems(options.toTypedArray()) { _, i -> pick(options[i]) }.show()
    }

    private fun midnight(time: Long) = Calendar.getInstance().apply {
        timeInMillis = time
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun due(t: JSONObject) = SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(t.getLong("due")))

    private lateinit var content: LinearLayout

    private fun buildScreen() {
        val root = RelativeLayout(this)
        root.background = StyledResources(this).getDrawable(R.attr.windowBackgroundColor)
        val toolbar = root.buildToolbar()
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, 0, 0, px(96))
        }
        root.addAtTop(toolbar)
        root.addBelow(ScrollView(this).apply { addView(content) }, toolbar, height = MATCH_PARENT)
        val frame = FrameLayout(this).apply {
            addView(root, MATCH_PARENT, MATCH_PARENT)
            addView(bottomBar(), FrameLayout.LayoutParams(-2, px(64), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
                bottomMargin = px(16)
            })
        }
        root.setupToolbar(
            toolbar = toolbar,
            title = "Tasks",
            color = PaletteColor(17),
            theme = root.currentTheme(),
            displayHomeAsUpEnabled = false
        )
        frame.applyRootViewInsets()
        setContentView(frame)
    }

    private fun bottomBar() = glassBar(this, 1, listOf(
        Triple(R.drawable.nav_done, "Habits", { finish() }),
        Triple(R.drawable.nav_calendar, "Task", {
            month = false
            render()
        }),
        Triple(R.drawable.nav_settings, "Settings", {
            startActivity(Intent(this, SettingsActivity::class.java))
            smooth(this)
        })
    ))

    override fun finish() {
        super.finish()
        smooth(this)
    }

    override fun onResume() {
        super.onResume()
        tasks = loadTasks(this)
        render()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add(0, 1, 0, "New task").setIcon(R.drawable.ic_action_add_dark).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        menu.add(0, 2, 0, "Filter").setIcon(R.drawable.ic_action_filter_dark).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        menu.add(0, 3, 0, "Sort")
        menu.add(0, 4, 0, "Calendar / list")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            1 -> edit(null)
            2 -> choose(listOf("All") + LISTS) { filter = it; render() }
            3 -> choose(listOf("Date", "Priority", "List")) { sort = it; render() }
            4 -> { month = !month; render() }
            else -> return super.onOptionsItemSelected(item)
        }
        return true
    }

    private fun cell(value: String, size: Float = 12f) = TextView(this).apply {
        text = value
        textSize = size
        gravity = Gravity.CENTER
        setTextColor(StyledResources(context).getColor(R.attr.contrast60))
        layoutParams = LinearLayout.LayoutParams(px(48), px(48))
    }

    private fun section(left: String, right: List<String> = emptyList()) = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(px(16), 0, px(3), 0)
        addView(cell(left, 15f).apply {
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, px(48), 1f)
        })
        right.forEach { addView(cell(it)) }
    }

    private fun render() {
        content.removeAllViews()
        val heading = PreferenceManager.getDefaultSharedPreferences(this).getString("pref_date_style", "EEEE\nd MMMM")!!
            .let { if (it.isEmpty()) "" else SimpleDateFormat(it, Locale.getDefault()).format(Date()) }
        content.addView(section(heading, listOf("DUE", "DONE")))
        var shown = tasks.filter { !it.optBoolean("done") && (filter == "All" || it.getString("list") == filter) }
        shown = when (sort) {
            "Priority" -> shown.sortedByDescending { PRIORITIES.indexOf(it.getString("priority")) }
            "List" -> shown.sortedBy { it.getString("list") }
            else -> shown.sortedBy { it.getLong("due") }
        }
        if (month) {
            content.addView(CalendarView(this).apply {
                date = day
                firstDayOfWeek = (application as HabitsApplication).component.preferences.firstWeekdayInt
                setOnDateChangeListener { _, y, m, d ->
                    day = Calendar.getInstance().apply { set(y, m, d) }.timeInMillis
                    render()
                }
            })
            shown = shown.filter { midnight(it.getLong("due")) == midnight(day) }
            shown.forEach { content.addView(row(it)) }
        } else {
            val now = System.currentTimeMillis()
            val tomorrow = midnight(now) + 86_400_000
            val groups = shown.groupBy {
                val d = it.getLong("due")
                when {
                    it.optBoolean("done") -> "Completed"
                    d < now -> "Expired"
                    d < tomorrow -> "Today"
                    d < tomorrow + 86_400_000 -> "Tomorrow"
                    else -> "Later"
                }
            }
            listOf("Expired", "Today", "Tomorrow", "Later", "Completed").forEach { name ->
                val items = groups[name] ?: return@forEach
                content.addView(section(name))
                items.forEach { content.addView(row(it)) }
            }
        }
        if (shown.isEmpty()) content.addView(cell("You have no tasks here", 16f).apply {
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, px(160))
        })
    }

    private fun toggle(t: JSONObject) {
        val done = !t.optBoolean("done")
        val repeat = REPEATS.indexOf(t.getString("repeat"))
        if (done && repeat > 0) {
            val next = Calendar.getInstance().apply { timeInMillis = t.getLong("due") }
            val unit = intArrayOf(Calendar.DATE, Calendar.WEEK_OF_YEAR, Calendar.MONTH, Calendar.YEAR)[repeat - 1]
            next.add(unit, 1)
            tasks.add(JSONObject(t.toString()).put("due", next.timeInMillis))
            t.put("repeat", REPEATS[0])
        }
        t.put("done", done)
        save()
    }

    /** Laid out like a habit card: score ring, coloured name, then fixed columns. */
    private fun row(t: JSONObject): View {
        val done = t.optBoolean("done")
        val color = t.optInt("color").takeIf { it != 0 }?.let { content.currentTheme().color(PaletteColor(it)).toInt() }
            ?: content.currentTheme().color(listColor(this, t.getString("list"))).toInt()
        val card = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            elevation = px(1).toFloat()
            setBackgroundResource(R.drawable.ripple)
            setOnClickListener { edit(t) }
        }
        card.addView(RingView(this).apply {
            setThickness(px(3).toFloat())
            setColor(color)
            setPercentage(if (done) 1f else 0f)
        }, LinearLayout.LayoutParams(px(15), px(15)).apply { setMargins(px(8), 0, px(8), 0) })
        card.addView(TextView(this).apply {
            text = t.getString("title")
            maxLines = 2
            setTextColor(color)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(cell(SimpleDateFormat("MMM\nd", Locale.getDefault()).format(Date(t.getLong("due"))).uppercase()))
        card.addView(cell(if (done) "\uf00c" else "\uf128", 14f).apply {
            typeface = InterfaceUtils.getFontAwesome(context)
            if (done) setTextColor(color)
            contentDescription = "Done"
            setOnClickListener { toggle(t) }
        })
        if ((application as HabitsApplication).component.preferences.isCheckmarkSequenceReversed) {
            val mark = card.getChildAt(card.childCount - 1)
            card.removeView(mark)
            card.addView(mark, card.childCount - 1)
        }
        return LinearLayout(this).apply {
            setPadding(px(3), 0, px(3), px(3))
            addView(card, LinearLayout.LayoutParams(MATCH_PARENT, -2))
        }
    }

    private fun edit(old: JSONObject?) {
        val t = old?.let { JSONObject(it.toString()) } ?: JSONObject()
            .put("title", "").put("list", if (filter == "All") "Class" else filter)
            .put("due", midnight(if (month) day else System.currentTimeMillis()) + 86_399_000)
            .put("id", System.currentTimeMillis()).put("priority", "Normal").put("repeat", REPEATS[0]).put("note", "").put("subs", "")
        fun input(hint: String, key: String) = EditText(this).apply {
            this.hint = hint
            setText(t.optString(key))
        }
        val title = input("Task name", "title")
        val note = input("Description", "note")
        val subs = input("Sub tasks, one per line", "subs")
        fun option(label: () -> String, click: (TextView) -> Unit): View = text(label()).apply {
            setOnClickListener { click(this) }
        }
        val form = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        form.addView(title)
        listOf("list" to LISTS, "priority" to PRIORITIES, "repeat" to REPEATS).forEach { (key, values) ->
            val name = { "${key.replaceFirstChar { it.uppercase() }}: ${t.getString(key)}" }
            form.addView(option(name) { view -> choose(values) { t.put(key, it); view.text = name() } })
        }
        form.addView(option({ "Due: ${due(t)}" }) { view ->
            val c = Calendar.getInstance().apply { timeInMillis = t.getLong("due") }
            DatePickerDialog(this, { _, y, m, d ->
                showWheelTimePicker(this, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE)) { h, min ->
                    c.set(y, m, d, if (h < 0) 23 else h, if (h < 0) 59 else min)
                    t.put("due", c.timeInMillis)
                    view.text = "Due: ${due(t)}"
                }
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DATE)).show()
        })
        form.addView(option({ "Colour (tap to choose)" }) { view ->
            showColorGrid(this) {
                t.put("color", it)
                view.setTextColor(content.currentTheme().color(PaletteColor(it)).toInt())
            }
        })
        val reminder = { "Reminder: " + if (t.optBoolean("remind")) "at due time" else "Off" }
        form.addView(option(reminder) { view ->
            t.put("remind", !t.optBoolean("remind"))
            view.text = reminder()
            if (t.optBoolean("remind") && android.os.Build.VERSION.SDK_INT >= 33) {
                requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 0)
            }
        })
        form.addView(note)
        form.addView(subs)
        val actions = mutableListOf("Save" to {
            if (title.text.isNotBlank()) {
                t.put("title", title.text.toString().trim()).put("note", note.text.toString()).put("subs", subs.text.toString())
                if (old == null) tasks.add(t) else tasks[tasks.indexOf(old)] = t
                save()
            }
        })
        if (old != null) {
            actions.add("Share" to {
                val body = "${old.getString("title")} (${due(old)})\n${old.optString("note")}"
                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, body), "Share"))
            })
            actions.add("Delete" to { tasks.remove(old); save() })
        }
        popup(this, if (old == null) "New task" else "Edit task", ScrollView(this).apply { addView(form) }, actions)
    }
}
