package com.daycue.app.data

import android.content.Context
import com.daycue.app.domain.Habit
import org.json.JSONArray
import org.json.JSONObject

/** All persistence lives here. Swap for Room later without touching the UI. */
class HabitStore(context: Context) {
    val prefs = context.getSharedPreferences("habits", Context.MODE_PRIVATE)

    fun load() = decode(prefs.getString("data", "[]")!!)
    fun save(habits: List<Habit>) = prefs.edit().putString("data", encode(habits)).apply()

    fun decode(text: String): List<Habit> {
        val array = JSONArray(text)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            val e = o.getJSONObject("entries")
            val n = o.optJSONObject("notes") ?: JSONObject()
            Habit(
                o.getLong("id"), o.getString("name"), o.getString("question"), o.getInt("color"),
                o.getBoolean("measurable"), o.getString("unit"), o.getDouble("target").toFloat(),
                o.getBoolean("atMost"),
                e.keys().asSequence().associate { it.toLong() to e.getDouble(it).toFloat() },
                o.optInt("times", 1), o.optInt("days", 1),
                n.keys().asSequence().associate { it.toLong() to n.getString(it) },
                o.optString("about"), o.optInt("reminder", -1), o.optBoolean("archived"),
            )
        }
    }

    fun encode(habits: List<Habit>): String {
        val array = JSONArray()
        habits.forEach { h ->
            val entries = JSONObject()
            h.entries.forEach { (day, v) -> entries.put(day.toString(), v.toDouble()) }
            val notes = JSONObject()
            h.notes.forEach { (day, t) -> notes.put(day.toString(), t) }
            array.put(
                JSONObject().put("id", h.id).put("name", h.name).put("question", h.question)
                    .put("color", h.color).put("measurable", h.measurable).put("unit", h.unit)
                    .put("target", h.target.toDouble()).put("atMost", h.atMost).put("entries", entries)
                    .put("times", h.times).put("days", h.days).put("notes", notes)
                    .put("about", h.about).put("reminder", h.reminder).put("archived", h.archived)
            )
        }
        return array.toString()
    }
}
