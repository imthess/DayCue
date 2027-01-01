package com.daycue.app.activities

import android.app.Dialog
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.daycue.app.HabitsApplication
import com.daycue.app.core.commands.UnarchiveHabitsCommand
import com.daycue.app.utils.StyledResources

const val DEFAULT_ACCENT = 0xFF1EF27A.toInt()

/** Highlight colour chosen in Settings. */
var ACCENT = DEFAULT_ACCENT

fun loadAccent(context: Context) {
    ACCENT = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context).getInt("pref_accent", DEFAULT_ACCENT)
}

fun accent(alpha: Int) = (ACCENT and 0x00FFFFFF) or (alpha shl 24)

/** Text drawn on top of the highlight colour. */
fun onAccent(): Int = if (android.graphics.Color.luminance(ACCENT) > 0.2f) 0xFF000000.toInt() else -1

/** The highlight colour, adjusted so it stays readable as text. */
fun accentText(dark: Boolean): Int {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(ACCENT, hsv)
    val light = android.graphics.Color.luminance(ACCENT)
    if (dark && light < 0.2f) {
        hsv[1] *= 0.5f
        hsv[2] = 1f
    }
    if (!dark && light > 0.2f) hsv[2] *= 0.55f
    return android.graphics.Color.HSVToColor(hsv)
}

fun restartApp(context: Context) {
    val start = context.packageManager.getLaunchIntentForPackage(context.packageName)!!
    start.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK)
    context.startActivity(start)
}

private fun tintControls(view: View) {
    val tint = android.content.res.ColorStateList.valueOf(accentText(view.context.isDark()))
    if (view is android.widget.CompoundButton) view.buttonTintList = tint
    if (view is android.widget.CheckedTextView) view.checkMarkTintList = tint
    if (view is android.widget.EditText) view.backgroundTintList = tint
    if (view is android.view.ViewGroup) for (i in 0 until view.childCount) tintControls(view.getChildAt(i))
}

fun Context.px(v: Int) = (v * resources.displayMetrics.density).toInt()

fun Context.isDark(): Boolean {
    val a = obtainStyledAttributes(intArrayOf(android.R.attr.textColorPrimary))
    val color = a.getColor(0, -1)
    a.recycle()
    return android.graphics.Color.luminance(color) > 0.5f
}

fun Context.rounded(color: Int, radius: Int = 24) = GradientDrawable().apply {
    setColor(color)
    cornerRadius = px(radius).toFloat()
    setStroke(px(1), 0x33888888)
}

fun darkContext(context: Context) = ContextThemeWrapper(
    context,
    if (context.isDark()) android.R.style.Theme_Material else android.R.style.Theme_Material_Light
)

fun pill(context: Context, label: String, click: () -> Unit) = TextView(context).apply {
    text = label
    textSize = 17f
    gravity = Gravity.CENTER
    setTextColor(onAccent())
    background = context.rounded(ACCENT)
    setPadding(context.px(20), context.px(11), context.px(20), context.px(11))
    setOnClickListener { click() }
}

/** Adds a close cross to the top right corner of any dialog. */
fun addCross(dialog: Dialog) {
    val decor = dialog.window?.decorView as? android.view.ViewGroup ?: return
    if (decor.findViewWithTag<View>("cross") != null) return
    val context = dialog.context
    if (android.os.Build.VERSION.SDK_INT >= 31) {
        dialog.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        dialog.window?.let { w -> w.attributes = w.attributes.apply { blurBehindRadius = 48 } }
    }
    decor.post { tintControls(decor) }
    decor.addView(TextView(context).apply {
        tag = "cross"
        text = "\u2715"
        textSize = 22f
        setTextColor(if (context.isDark()) -1 else 0xFF222222.toInt())
        setPadding(context.px(18), context.px(14), context.px(18), context.px(14))
        setOnClickListener { dialog.dismiss() }
    }, android.widget.FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.END))
}

fun popup(context: Context, title: String, content: View, actions: List<Pair<String, () -> Unit>>): Dialog {
    val dark = context.isDark()
    val c = darkContext(context)
    val dialog = Dialog(c)
    val panel = LinearLayout(c).apply {
        gravity = Gravity.CENTER
        orientation = LinearLayout.VERTICAL
        background = c.rounded(if (dark) 0xFF222222.toInt() else 0xFFF1F1F1.toInt(), 20)
        setPadding(c.px(12), c.px(18), c.px(12), c.px(18))
        addView(content)
    }
    val buttons = LinearLayout(c).apply {
        gravity = Gravity.END
        actions.filter { it.first != "Close" }.forEach { (label, run) ->
            addView(pill(c, label) { run(); dialog.dismiss() }, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = c.px(8) })
        }
    }
    val card = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        background = c.rounded(if (dark) 0xEB121212.toInt() else 0xEFFFFFFF.toInt(), 32)
        setPadding(c.px(18), c.px(18), c.px(18), c.px(18))
        addView(TextView(c).apply {
            text = title
            textSize = 24f
            setTextColor(accentText(dark))
        })
        addView(panel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = c.px(16); bottomMargin = c.px(16) })
        addView(buttons)
    }
    dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
    dialog.setContentView(card)
    dialog.window?.setBackgroundDrawable(ColorDrawable(0))
    dialog.show()
    dialog.window?.setLayout((context.resources.displayMetrics.widthPixels * 0.9f).toInt(), -2)
    addCross(dialog)
    return dialog
}

fun showFonts(activity: android.app.Activity) {
    val prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(activity)
    val fonts = listOf(
        "Default" to ("" to "sans-serif"), "Serif" to ("serif" to "serif"), "Monospace" to ("mono" to "monospace"),
        "Condensed" to ("condensed" to "sans-serif-condensed"), "Casual" to ("rounded" to "casual"),
        "Light" to ("light" to "sans-serif-light")
    )
    val list = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
    var dialog: Dialog? = null
    fonts.forEach { (name, font) ->
        list.addView(TextView(darkContext(activity)).apply {
            text = if (prefs.getString("pref_font", "") == font.first) "\u2713  $name" else name
            textSize = 20f
            typeface = android.graphics.Typeface.create(font.second, android.graphics.Typeface.NORMAL)
            setPadding(activity.px(16), activity.px(12), activity.px(16), activity.px(12))
            setOnClickListener {
                prefs.edit().putString("pref_font", font.first).apply()
                dialog?.dismiss()
                activity.recreate()
            }
        }, LinearLayout.LayoutParams(-1, -2))
    }
    dialog = popup(activity, "Font", list, emptyList())
}

fun completedRow(context: Context, name: String, color: Int, view: () -> Unit, resume: () -> Unit) =
    LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        background = context.rounded(if (context.isDark()) 0x22FFFFFF else 0x14000000, 18)
        setPadding(context.px(14), context.px(10), context.px(10), context.px(10))
        addView(TextView(context).apply {
            text = name
            textSize = 17f
            setTextColor(color)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        addView(pill(context, "View", view))
        addView(pill(context, "Continue", resume), LinearLayout.LayoutParams(-2, -2).apply { leftMargin = context.px(6) })
    }

fun showCompletedHabits(context: Context) {
    val component = (context.applicationContext as HabitsApplication).component
    val done = component.habitList.toList().filter { it.isArchived }
    val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    val colors = StyledResources(context).getPalette()
    var dialog: Dialog? = null
    done.forEach { habit ->
        val index = habit.color.paletteIndex
        val color = if (index >= 0x1000000) index or (0xFF shl 24) else colors[index]
        list.addView(completedRow(context, habit.name, color, {
            context.startActivity(
                android.content.Intent(context, com.daycue.app.activities.habits.show.ShowHabitActivity::class.java)
                    .setData(android.net.Uri.parse("content://com.daycue.app/habit/${habit.id}"))
            )
        }) {
            component.commandRunner.run(UnarchiveHabitsCommand(component.habitList, listOf(habit)))
            dialog?.dismiss()
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = context.px(8) })
    }
    if (done.isEmpty()) list.addView(TextView(darkContext(context)).apply { text = "No completed habits yet"; textSize = 18f })
    dialog = popup(context, "Completed", android.widget.ScrollView(context).apply { addView(list) }, emptyList())
}

/** Switches screens with a short fade and zoom. */
@Suppress("DEPRECATION")
fun smooth(context: Context) {
    (context as? android.app.Activity)?.overridePendingTransition(com.daycue.app.R.anim.dc_in, com.daycue.app.R.anim.dc_out)
}

fun glassBar(context: Context, selected: Int, items: List<Triple<Int, String, () -> Unit>>) = LinearLayout(context).apply {
    val dark = context.isDark()
    val ink = if (dark) -1 else 0xFF222222.toInt()
    background = context.rounded(if (dark) 0xD91C2428.toInt() else 0xE6FFFFFF.toInt(), 36)
    elevation = context.px(12).toFloat()
    setPadding(context.px(8), context.px(8), context.px(8), context.px(8))
    items.forEachIndexed { i, (icon, label, click) ->
        addView(TextView(context).apply {
            text = label
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(ink)
            val image = context.getDrawable(icon)!!.mutate()
            image.setTint(ink)
            setCompoundDrawablesWithIntrinsicBounds(null, image, null, null)
            background = if (i == selected) context.rounded(accent(0x45), 28) else null
            setPadding(0, context.px(7), 0, context.px(5))
            setOnClickListener { click() }
        }, LinearLayout.LayoutParams(context.px(84), -1))
    }
}

fun homeHeading(context: Context): String {
    val prefs = androidx.preference.PreferenceManager.getDefaultSharedPreferences(context)
    return when (val style = prefs.getString("pref_date_style", "EEEE\nd MMMM")!!) {
        "" -> ""
        "custom" -> prefs.getString("pref_home_text", "")!!
        else -> java.text.SimpleDateFormat(style, java.util.Locale.getDefault()).format(java.util.Date())
    }
}
