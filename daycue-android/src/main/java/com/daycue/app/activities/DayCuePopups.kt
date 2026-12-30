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

const val ACCENT = 0xFF1EF27A.toInt()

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
    setTextColor(0xFF000000.toInt())
    background = context.rounded(ACCENT)
    setPadding(context.px(20), context.px(11), context.px(20), context.px(11))
    setOnClickListener { click() }
}

/** Adds a close cross to the top right corner of any dialog. */
fun addCross(dialog: Dialog) {
    val decor = dialog.window?.decorView as? android.view.ViewGroup ?: return
    if (decor.findViewWithTag<View>("cross") != null) return
    val context = dialog.context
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
        actions.filter { it.first != "Cancel" && it.first != "Close" }.forEach { (label, run) ->
            addView(pill(c, label) { run(); dialog.dismiss() }, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = c.px(8) })
        }
    }
    val card = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        background = c.rounded(if (dark) 0xFF121212.toInt() else -1, 28)
        setPadding(c.px(18), c.px(18), c.px(18), c.px(18))
        addView(TextView(c).apply {
            text = title
            textSize = 24f
            setTextColor(if (dark) ACCENT else 0xFF087F3E.toInt())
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

fun showCompletedHabits(context: Context) {
    val component = (context.applicationContext as HabitsApplication).component
    val done = component.habitList.toList().filter { it.isArchived }
    val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    var dialog: Dialog? = null
    done.forEach { habit ->
        list.addView(pill(context, "Continue: " + habit.name) {
            component.commandRunner.run(UnarchiveHabitsCommand(component.habitList, listOf(habit)))
            dialog?.dismiss()
        }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = context.px(8) })
    }
    if (done.isEmpty()) list.addView(TextView(darkContext(context)).apply { text = "No completed habits yet"; textSize = 18f })
    dialog = popup(context, "Completed", android.widget.ScrollView(context).apply { addView(list) }, listOf("Close" to {}))
}
