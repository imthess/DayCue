package org.isoron.uhabits.activities.habits.edit

import android.content.Context
import android.text.format.DateFormat
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.Switch
import androidx.preference.PreferenceManager

fun showWheelTimePicker(base: Context, hour: Int, minute: Int, onPick: (Int, Int) -> Unit) {
    val context = org.isoron.uhabits.activities.darkContext(base)
    val prefs = PreferenceManager.getDefaultSharedPreferences(base)
    fun wheel(from: Int, to: Int) = NumberPicker(context).apply {
        minValue = from
        maxValue = to
        setFormatter { "%02d".format(it) }
    }
    val hours = wheel(0, 23)
    val minutes = wheel(0, 59).apply { value = minute }
    val amPm = wheel(0, 1).apply {
        setFormatter(null)
        displayedValues = arrayOf("AM", "PM")
    }
    val mode = Switch(context).apply {
        text = "24-hour  "
        isChecked = prefs.getBoolean("pref_24h", DateFormat.is24HourFormat(context))
    }
    var current = hour
    fun read() = if (hours.maxValue == 23) hours.value else hours.value % 12 + amPm.value * 12
    fun show(full: Boolean) {
        if (full) {
            hours.minValue = 0
            hours.maxValue = 23
            hours.value = current
        } else {
            hours.maxValue = 12
            hours.minValue = 1
            hours.value = if (current % 12 == 0) 12 else current % 12
            amPm.value = current / 12
        }
        amPm.visibility = if (full) NumberPicker.GONE else NumberPicker.VISIBLE
    }
    show(mode.isChecked)
    mode.setOnCheckedChangeListener { _, full ->
        current = read()
        prefs.edit().putBoolean("pref_24h", full).apply()
        show(full)
    }
    val row = LinearLayout(context).apply {
        gravity = Gravity.CENTER
        listOf(hours, minutes, amPm).forEach { addView(it) }
    }
    val layout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(32, 32, 32, 0)
        addView(row)
        addView(mode)
    }
    org.isoron.uhabits.activities.popup(context, "Reminder", layout, listOf(
        "Clear" to { onPick(-1, -1) },
        "Cancel" to {},
        "Done" to { onPick(read(), minutes.value) }
    ))
}
