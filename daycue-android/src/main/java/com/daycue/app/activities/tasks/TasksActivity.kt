package com.daycue.app.activities.tasks

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.HorizontalScrollView
import com.daycue.app.activities.ACCENT
import com.daycue.app.activities.onAccent
import com.daycue.app.activities.rounded
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import com.daycue.app.activities.SearchGuard
import androidx.appcompat.app.AppCompatActivity
import com.daycue.app.HabitsApplication
import com.daycue.app.R
import com.daycue.app.activities.AndroidThemeSwitcher
import com.daycue.app.activities.common.views.RingView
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
import com.daycue.app.activities.homeHeading
import com.daycue.app.activities.glassBar
import com.daycue.app.activities.smooth
import com.daycue.app.activities.isDark
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class TasksActivity : AppCompatActivity() {
    private var tasks = mutableListOf<JSONObject>()
    private var filter = "All"
    private var sort = "Date"
    private var month = false
    private var completed = false
    private var searching = false
    private var query = ""
    private var day = System.currentTimeMillis()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        AndroidThemeSwitcher(this, (application as HabitsApplication).component.preferences).apply()
        tasks = loadTasks(this)
        buildScreen()
        render()
        onBackPressedDispatcher.addCallback(
            this,
            object : androidx.activity.OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (searching) SearchGuard.close() else if (completed || month) showCompleted(false) else finish()
                }
            }
        )
    }

    private fun save() {
        storeTasks(this, tasks)
        render()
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

    private fun matches(t: JSONObject) = query.isBlank() ||
        listOf("title", "note", "subs", "list").any { t.optString(it).contains(query.trim(), ignoreCase = true) }

    private fun openSearch() {
        searching = true
        month = false
        invalidateOptionsMenu()
        render()
    }

    private fun addSearchBar(menu: Menu) {
        val view = SearchView(supportActionBar!!.themedContext)
        menu.add(0, 7, 0, "Search").setActionView(view).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        view.queryHint = "Search tasks"
        view.maxWidth = Int.MAX_VALUE
        view.isIconified = false
        view.setQuery(query, false)
        view.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(text: String) = false
            override fun onQueryTextChange(newText: String): Boolean {
                query = newText
                render()
                return true
            }
        })
        view.setOnCloseListener {
            SearchGuard.close()
            true
        }
        SearchGuard.attach(this, view) {
            searching = false
            query = ""
            invalidateOptionsMenu()
            render()
        }
    }

    override fun dispatchTouchEvent(event: android.view.MotionEvent): Boolean {
        val handled = super.dispatchTouchEvent(event)
        SearchGuard.touch(event)
        return handled
    }

    override fun onPause() {
        SearchGuard.close()
        super.onPause()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        if (searching) {
            addSearchBar(menu)
            return true
        }
        menu.add(0, 6, 0, "Search")
        menu.add(0, 5, 0, "Today").setIcon(R.drawable.ic_today).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        menu.add(0, 1, 0, "New task").setIcon(R.drawable.ic_action_add_dark).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        menu.add(0, 2, 0, "Views").setIcon(R.drawable.ic_action_filter_dark).setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        menu.add(0, 3, 0, "Sort")
        menu.add(0, 4, 0, "Calendar / list")
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            1 -> edit(null)
            2 -> showDrawer()
            6 -> openSearch()
            5 -> {
                day = System.currentTimeMillis()
                filter = "All"
                if (completed) showCompleted(false) else render()
            }
            3 -> pickSort()
            4 -> { val calendar = !month; showCompleted(false); month = calendar; render() }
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
        if (completed) return renderCompleted()
        val heading = homeHeading(this)
        content.addView(section(heading, listOf("DUE", "DONE")))
        content.addView(listBar())
        var shown = tasks.filter { !it.optBoolean("done") && (filter == "All" || it.getString("list") == filter) }
        shown = sorted(shown.filter { matches(it) })
        if (month) {
            val dueDays = shown.map { midnight(it.getLong("due")) }.toSet()
            content.addView(
                monthCalendar(this, day, { midnight(it.timeInMillis) in dueDays }) {
                    day = it
                    content.post { render() }
                },
                LinearLayout.LayoutParams(MATCH_PARENT, -2).apply { setMargins(px(8), 0, px(8), px(8)) }
            )
            shown = shown.filter { midnight(it.getLong("due")) == midnight(day) }
            shown.forEach { content.addView(row(it)) }
        } else if (sort == "List") {
            shown.groupBy { it.getString("list") }.forEach { (name, items) ->
                content.addView(section("$name  (${items.size})"))
                items.forEach { content.addView(row(it)) }
            }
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

    private fun listBar(): View {
        val row = LinearLayout(this).apply { setPadding(px(8), 0, px(8), px(8)) }
        fun chip(label: String, on: Boolean, click: () -> Unit) = row.addView(
            TextView(this).apply {
                text = label
                textSize = 15f
                setPadding(px(16), px(8), px(16), px(8))
                if (on) setTextColor(onAccent())
                background = context.rounded(if (on) ACCENT else 0x22888888)
                setOnClickListener { click() }
                if (label != "All" && label != "+") {
                    setOnLongClickListener {
                        editList(this@TasksActivity, label) { renamed ->
                            tasks = loadTasks(this@TasksActivity)
                            if (filter == label) filter = renamed ?: "All"
                            render()
                        }
                        true
                    }
                }
            },
            LinearLayout.LayoutParams(-2, -2).apply { rightMargin = px(8) }
        )
        (listOf("All") + allLists(this)).forEach { name ->
            chip(name, name == filter) {
                filter = name
                render()
            }
        }
        chip("+", false) {
            addList(this) {
                filter = it
                render()
            }
        }
        return HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(row)
        }
    }

    private fun toggle(t: JSONObject) {
        val done = !t.optBoolean("done")
        val repeat = REPEATS.indexOf(t.getString("repeat"))
        if (done && repeat > 0) {
            val next = Calendar.getInstance().apply { timeInMillis = t.getLong("due") }
            val unit = intArrayOf(Calendar.DATE, Calendar.WEEK_OF_YEAR, Calendar.MONTH, Calendar.YEAR)[repeat - 1]
            next.add(unit, 1)
            tasks.add(JSONObject(t.toString()).put("due", next.timeInMillis).put("id", System.currentTimeMillis()))
            t.put("repeat", REPEATS[0])
        }
        t.put("done", done)
        if (done) {
            t.put("doneAt", System.currentTimeMillis())
            android.widget.Toast.makeText(this, "Moved to Completed tasks", android.widget.Toast.LENGTH_SHORT).show()
        } else {
            t.remove("doneAt")
        }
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
        val task = old?.let { JSONObject(it.toString()) } ?: JSONObject()
            .put("id", System.currentTimeMillis()).put("title", "").put("note", "").put("subs", "")
            .put("list", if (filter == "All") "Class" else filter)
            .put("due", midnight(if (month) day else System.currentTimeMillis()) + 86_399_000)
            .put("priority", "Normal").put("repeat", REPEATS[0])
        val extra = if (old == null) emptyList() else listOf<Pair<String, () -> Unit>>(
            "Share" to {
                val body = "${old.getString("title")} (${due(old)})\n${old.optString("note")}"
                startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, body), "Share"))
            },
            "Delete" to {
                tasks.remove(old)
                save()
            }
        )
        showTaskSheet(this, task, old == null, {
            if (old == null) tasks.add(task) else tasks[tasks.indexOf(old)] = task
            save()
        }, extra)
    }

    private fun sorted(list: List<JSONObject>): List<JSONObject> = when (sort) {
        "Name" -> list.sortedBy { it.getString("title").lowercase() }
        "Date" -> list.sortedBy { it.getLong("due") }
        "Completed date" -> list.sortedByDescending { it.optLong("doneAt") }
        "Colour" -> list.sortedBy { it.optInt("color").takeIf { c -> c != 0 } ?: listColor(this, it.getString("list")).paletteIndex }
        "Priority" -> list.sortedByDescending { PRIORITIES.indexOf(it.getString("priority")) }
        "List" -> list.sortedBy { it.getString("list") }
        else -> list
    }

    private fun pickSort() {
        val options = mutableListOf("Manual", "Name", "Date", "Colour", "Priority", "List")
        if (completed) options.add(0, "Completed date")
        chooseOne(this, "Sort by", options, sort) {
            sort = it
            render()
        }
    }

    private fun showCompleted(show: Boolean) {
        completed = show
        month = false
        sort = if (show) "Completed date" else "Date"
        title = if (show) "Completed tasks" else "Tasks"
        render()
    }

    private fun showDrawer() {
        val current = if (completed) "Completed tasks" else if (month) "Calendar" else "All tasks"
        chooseOne(this, "Go to", listOf("All tasks", "Calendar", "Completed tasks"), current) {
            showCompleted(it == "Completed tasks")
            month = it == "Calendar"
            render()
        }
    }

    private fun completedCard(t: JSONObject, color: Int, stamp: String): View {
        val muted = if (isDark()) 0xFFA0A7AE.toInt() else 0xFF606870.toInt()
        val tint = (color and 0x00FFFFFF) or 0x2E000000
        fun label(value: String, size: Float, ink: Int) = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(ink)
        }
        fun tag(value: String) = label(value, 12f, color).apply {
            background = context.rounded(tint, 12)
            setPadding(px(10), px(4), px(10), px(4))
        }
        fun button(value: String, fill: Int, ink: Int, click: () -> Unit) = label(value, 14f, ink).apply {
            background = context.rounded(fill, 18)
            setPadding(px(18), px(8), px(18), px(8))
            setOnClickListener { click() }
        }
        val body = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun add(view: View, gap: Int) =
            body.addView(view, LinearLayout.LayoutParams(-2, -2).apply { topMargin = px(gap) })
        add(
            label(t.getString("title"), 18f, if (isDark()) -1 else 0xFF111111.toInt()).apply {
                typeface = android.graphics.Typeface.create(typeface, android.graphics.Typeface.BOLD)
            },
            0
        )
        val tags = LinearLayout(this)
        tags.addView(tag(t.getString("list")))
        if (t.optString("priority") != "Normal") {
            tags.addView(tag(t.optString("priority")), LinearLayout.LayoutParams(-2, -2).apply { leftMargin = px(6) })
        }
        add(tags, 8)
        if (t.optString("note").isNotBlank()) add(label(t.optString("note"), 13f, muted).apply { maxLines = 2 }, 8)
        add(label("\u2713  Completed $stamp", 13f, muted), 10)
        val actions = LinearLayout(this).apply { gravity = Gravity.END }
        actions.addView(button("View", 0x22888888, if (isDark()) -1 else 0xFF111111.toInt()) { edit(t) })
        actions.addView(
            button("Continue", ACCENT, onAccent()) {
                t.put("done", false)
                t.remove("doneAt")
                save()
            },
            LinearLayout.LayoutParams(-2, -2).apply { leftMargin = px(8) }
        )
        body.addView(actions, LinearLayout.LayoutParams(MATCH_PARENT, -2).apply { topMargin = px(10) })
        return LinearLayout(this).apply {
            background = context.rounded(if (context.isDark()) 0xFF15191D.toInt() else 0xFFF4F5F7.toInt(), 22)
            setPadding(px(12), px(14), px(14), px(14))
            addView(View(context).apply { background = context.rounded(color, 4) }, LinearLayout.LayoutParams(px(4), -1))
            addView(body, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = px(12) })
        }
    }

    private fun renderCompleted() {
        val done = sorted(tasks.filter { it.optBoolean("done") && (filter == "All" || it.getString("list") == filter) && matches(it) })
        content.addView(section("${done.size} completed \u00b7 by ${sort.lowercase()}").apply { setOnClickListener { pickSort() } })
        val format = SimpleDateFormat("EEE, d MMM yyyy, HH:mm", Locale.getDefault())
        done.forEach { t ->
            val at = t.optLong("doneAt")
            val stamp = if (at == 0L) "time not recorded" else format.format(Date(at))
            val index = t.optInt("color").takeIf { it != 0 }?.let { PaletteColor(it) } ?: listColor(this, t.getString("list"))
            content.addView(
                completedCard(t, content.currentTheme().color(index).toInt(), stamp),
                LinearLayout.LayoutParams(MATCH_PARENT, -2).apply { setMargins(px(12), 0, px(12), px(10)) }
            )
        }
        if (done.isEmpty()) content.addView(cell("Nothing completed yet", 16f).apply {
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, px(160))
        })
    }
}
