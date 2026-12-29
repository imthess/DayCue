package com.daycue.app.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.daycue.app.domain.Habit
import java.time.LocalDate

@Composable
fun Charts(habit: Habit, color: Color) {
    var period by remember { mutableStateOf("Week") }
    val today = LocalDate.now()
    val length = when (period) { "Week" -> 7L; "Month" -> 30L; "Quarter" -> 91L; else -> 365L }
    // Eight rolling periods, oldest first.
    val spans = (7L downTo 0L).map { i -> (0L until length).map { today.minusDays(i * length + it) } }
    val counts = spans.map { span -> span.count { habit.isDone(it) } }
    val scores = spans.map { span -> span.count { habit.met(it) } / span.size.toFloat() }
    val title = MaterialTheme.typography.titleMedium

    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf("Week", "Month", "Quarter", "Year").forEach { FilterChip(period == it, { period = it }, { Text(it) }) }
    }
    Text("Score", style = title)
    Canvas(Modifier.fillMaxWidth().height(100.dp).padding(6.dp)) {
        val points = scores.mapIndexed { i, s -> Offset(size.width * i / 7, size.height * (1 - s)) }
        points.zipWithNext { a, b -> drawLine(color, a, b, 3.dp.toPx()) }
        points.forEach { drawCircle(color, 4.dp.toPx(), it) }
    }
    Text("History", style = title)
    Row(Modifier.fillMaxWidth().height(130.dp), Arrangement.SpaceBetween, Alignment.Bottom) {
        val max = counts.max().coerceAtLeast(1)
        counts.forEach {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$it")
                Box(Modifier.width(18.dp).height((100 * it / max).dp).background(color))
            }
        }
    }
    Text("Best streaks", style = title)
    val best = habit.runs().sortedByDescending { it.third }.take(5)
    best.forEach { (from, to, n) ->
        Column {
            Text("$from to $to: $n days", style = MaterialTheme.typography.bodySmall)
            Box(Modifier.fillMaxWidth(n / best.first().third.toFloat()).height(10.dp).background(color))
        }
    }
    Text("Weekday frequency, last 12 months", style = title)
    val months = (11L downTo 0L).map { today.minusMonths(it) }
    val done = habit.entries.keys.map { LocalDate.ofEpochDay(it) }.filter { habit.isDone(it) }
    Canvas(Modifier.fillMaxWidth().height(160.dp)) {
        months.forEachIndexed { x, m ->
            (1..7).forEach { d ->
                val n = done.count { it.year == m.year && it.month == m.month && it.dayOfWeek.value == d }
                if (n > 0) drawCircle(color, (2 + n).dp.toPx(), Offset(size.width * (x + .5f) / 12, size.height * (d - .5f) / 7))
            }
        }
    }
    Text("Rows run Monday to Sunday; bigger dots mean more check-ins.", style = MaterialTheme.typography.bodySmall)
}
