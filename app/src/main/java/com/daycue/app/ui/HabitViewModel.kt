package com.daycue.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.daycue.app.data.HabitStore
import com.daycue.app.reminder.Reminders
import com.daycue.app.domain.Habit
import java.time.LocalDate

class HabitViewModel(app: Application) : AndroidViewModel(app) {
    private val store = HabitStore(app)
    var habits by mutableStateOf(store.load())
        private set

    var skipDays by mutableStateOf(store.prefs.getBoolean("skip", true)); private set
    var reverse by mutableStateOf(store.prefs.getBoolean("reverse", false)); private set
    var light by mutableStateOf(store.prefs.getBoolean("light", false)); private set

    fun set(key: String, on: Boolean) {
        when (key) { "skip" -> skipDays = on; "reverse" -> reverse = on; else -> light = on }
        store.prefs.edit().putBoolean(key, on).apply()
    }

    fun backup() = store.encode(habits)
    fun csv() = "habit,date,value,note\n" + habits.joinToString("") { h ->
        (h.entries.keys + h.notes.keys).sorted().joinToString("") { d ->
            fun q(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
            "${q(h.name)},${LocalDate.ofEpochDay(d)},${h.entries[d] ?: ""},${q(h.notes[d] ?: "")}\n"
        }
    }
    fun restore(text: String): Boolean = runCatching { store.decode(text) }.onSuccess {
        habits.forEach { h -> Reminders.schedule(getApplication(), h.copy(reminder = -1)) }
        update(it)
        it.forEach { h -> Reminders.schedule(getApplication(), h) }
    }.isSuccess

    private fun update(list: List<Habit>) { habits = list; store.save(list) }

    fun upsert(h: Habit) {
        update(if (habits.any { it.id == h.id }) habits.map { if (it.id == h.id) h else it } else habits + h)
        Reminders.schedule(getApplication(), h)
    }

    fun delete(id: Long) {
        habits.find { it.id == id }?.let { Reminders.schedule(getApplication(), it.copy(reminder = -1)) }
        update(habits.filterNot { it.id == id })
    }

    fun setEntry(h: Habit, day: LocalDate, v: Float?, note: String = h.notes[day.toEpochDay()] ?: "") {
        val key = day.toEpochDay()
        upsert(h.copy(
            entries = if (v == null) h.entries - key else h.entries + (key to v),
            notes = if (note.isBlank()) h.notes - key else h.notes + (key to note),
        ))
    }
}
