package com.daycue.app.domain

import java.time.LocalDate

const val SKIP = -1f

data class Habit(
    val id: Long,
    val name: String,
    val question: String = "",
    val color: Int = 0,
    val measurable: Boolean = false,
    val unit: String = "",
    val target: Float = 1f,
    val atMost: Boolean = false,
    val entries: Map<Long, Float> = emptyMap(),
    val times: Int = 1,
    val days: Int = 1,
    val notes: Map<Long, String> = emptyMap(),
    val about: String = "",
    val reminder: Int = -1,
    val archived: Boolean = false,
) {
    fun value(day: LocalDate) = entries[day.toEpochDay()]

    fun isDone(day: LocalDate): Boolean {
        val v = value(day) ?: return false
        return v != SKIP && if (atMost) v <= target else v >= target
    }

    /** Frequency goal met: enough completions in the window ending on this day. */
    fun met(day: LocalDate) = (0L until days).count { isDone(day.minusDays(it)) } >= times

    /** Every run of met days as (first, last, length). Skips don't break a run. */
    fun runs(today: LocalDate = LocalDate.now()): List<Triple<LocalDate, LocalDate, Int>> {
        var day = LocalDate.ofEpochDay(entries.keys.minOrNull() ?: return emptyList())
        val out = mutableListOf<Triple<LocalDate, LocalDate, Int>>()
        var open = false
        while (day <= today) {
            if (met(day)) {
                val last = out.lastOrNull()
                if (open && last != null) out[out.lastIndex] = Triple(last.first, day, last.third + 1)
                else out += Triple(day, day, 1)
                open = true
            } else if (value(day) != SKIP && day != today) open = false
            day = day.plusDays(1)
        }
        return out
    }

    /** Consecutive completed days. Skips don't break it; an unfinished today doesn't either. */
    fun streak(today: LocalDate = LocalDate.now()): Int {
        var day = if (met(today)) today else today.minusDays(1)
        var count = 0
        while (met(day) || value(day) == SKIP) {
            if (met(day)) count++
            day = day.minusDays(1)
        }
        return count
    }

    /** Share of the last 30 days completed, ignoring skips. */
    fun score(today: LocalDate = LocalDate.now()): Float {
        val window = (0L..29L).map { today.minusDays(it) }.filter { value(it) != SKIP }
        return if (window.isEmpty()) 0f else window.count { met(it) } / window.size.toFloat()
    }
}
