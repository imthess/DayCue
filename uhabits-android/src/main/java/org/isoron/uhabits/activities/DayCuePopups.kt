package org.isoron.uhabits.activities

import android.app.Dialog
import android.content.Context
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.text.format.DateFormat
import android.view.ContextThemeWrapper
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import org.isoron.uhabits.HabitsApplication
import org.isoron.uhabits.core.commands.UnarchiveHabitsCommand
import org.isoron.uhabits.utils.StyledResources
import java.util.Date

const val ACCENT = 0xFF1EF27A.toInt()

fun Context.px(v: Int) = (v * resources.displayMetrics.density).toInt()

fun Context.rounded(color: Int, radius: Int = 24) = GradientDrawable().apply {
    setColor(color)
    cornerRadius = px(radius).toFloat()
    setStroke(px(1), 0x33FFFFFF)
}

fun darkContext(context: Context) = ContextThemeWrapper(context, android.R.style.Theme_Material)

fun pill(context: Context, label: String, click: () -> Unit) = TextView(context).apply {
    text = label
    textSize = 15f
    setTextColor(0xFF000000.toInt())
    background = context.rounded(ACCENT)
    setPadding(context.px(18), context.px(8), context.px(18), context.px(8))
    setOnClickListener { click() }
}

/** Dark rounded card with a title, a green time tab and an inner panel. */
fun popup(context: Context, title: String, content: View, actions: List<Pair<String, () -> Unit>>): Dialog {
    val c = darkContext(context)
    val dialog = Dialog(c)
    val head = LinearLayout(c).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(TextView(c).apply {
            text = title
            textSize = 20f
            setTextColor(ACCENT)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        addView(pill(c, DateFormat.getTimeFormat(c).format(Date())) {})
    }
    val panel = LinearLayout(c).apply {
        gravity = Gravity.CENTER
        orientation = LinearLayout.VERTICAL
        background = c.rounded(0xFF222222.toInt(), 20)
        setPadding(c.px(8), c.px(12), c.px(8), c.px(12))
        addView(content)
    }
    val buttons = LinearLayout(c).apply {
        gravity = Gravity.END
        actions.forEach { (label, run) ->
            addView(pill(c, label) { run(); dialog.dismiss() }, LinearLayout.LayoutParams(-2, -2).apply { leftMargin = c.px(8) })
        }
    }
    val card = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        background = c.rounded(0xFF121212.toInt(), 28)
        setPadding(c.px(14), c.px(14), c.px(14), c.px(14))
        addView(head)
        addView(panel, LinearLayout.LayoutParams(-1, -2).apply { topMargin = c.px(12); bottomMargin = c.px(12) })
        addView(buttons)
    }
    dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE)
    dialog.setContentView(card)
    dialog.window?.setBackgroundDrawable(ColorDrawable(0))
    dialog.show()
    return dialog
}

fun showColorGrid(context: Context, onPick: (Int) -> Unit) {
    val colors = StyledResources(context).getPalette()
    val cell = minOf(context.px(26), (context.resources.displayMetrics.widthPixels - context.px(100)) / 12)
    var dialog: Dialog? = null
    val grid = GridLayout(context).apply {
        columnCount = 12
        ((28 until colors.size) + (0 until 28)).forEach { i ->
            addView(View(context).apply {
                setBackgroundColor(colors[i])
                setOnClickListener { onPick(i); dialog?.dismiss() }
            }, GridLayout.LayoutParams().apply { width = cell; height = cell })
        }
    }
    dialog = popup(context, "Colors", grid, listOf("Cancel" to {}))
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
    if (done.isEmpty()) list.addView(TextView(darkContext(context)).apply { text = "No completed habits yet" })
    dialog = popup(context, "Completed", android.widget.ScrollView(context).apply { addView(list) }, listOf("Close" to {}))
}
