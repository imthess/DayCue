package com.daycue.app.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daycue.app.domain.Habit
import com.daycue.app.domain.SKIP
import com.daycue.app.ui.HabitViewModel
import com.daycue.app.ui.theme.HabitColors
import java.time.LocalDate

fun number(v: Float) = if (v % 1f == 0f) v.toInt().toString() else v.toString()

/** One day of one habit. Yes/no cycles: done, skip, missed, empty. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DayCell(habit: Habit, day: LocalDate, vm: HabitViewModel, modifier: Modifier = Modifier, label: String? = null) {
    val haptic = LocalHapticFeedback.current
    var asking by remember { mutableStateOf(false) }
    val value = habit.value(day)
    val done = habit.isDone(day)
    val color = HabitColors[habit.color]
    val mark = when {
        value == SKIP -> "–"
        value == null -> ""
        habit.measurable -> number(value)
        done -> "✓"
        else -> "✕"
    }
    Box(
        modifier.size(40.dp).clip(CircleShape)
            .background(if (done) color else MaterialTheme.colorScheme.surfaceVariant)
            .combinedClickable(onLongClick = { asking = true }) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                if (habit.measurable) asking = true
                else vm.setEntry(habit, day, when (value) { null -> 1f; 1f -> if (vm.skipDays) SKIP else 0f; SKIP -> 0f; else -> null })
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(mark.ifEmpty { label ?: "" }, fontSize = if (mark.isEmpty()) 12.sp else 15.sp,
            color = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (asking) {
        var text by remember { mutableStateOf(value?.takeIf { it != SKIP }?.let(::number) ?: "") }
        var note by remember { mutableStateOf(habit.notes[day.toEpochDay()] ?: "") }
        fun set(v: Float?) { vm.setEntry(habit, day, v, note.trim()); asking = false }
        AlertDialog(
            onDismissRequest = { asking = false },
            title = { Text("${habit.name}, $day") },
            text = {
                Column {
                    if (habit.measurable) OutlinedTextField(text, { text = it },
                        label = { Text(habit.unit.ifBlank { "Amount" }) }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(note, { note = it }, label = { Text("Note") })
                    Row {
                        if (!habit.measurable) {
                            TextButton({ set(1f) }) { Text("Done") }
                            TextButton({ set(0f) }) { Text("Missed") }
                        }
                        if (vm.skipDays) TextButton({ set(SKIP) }) { Text("Skip") }
                        TextButton({ set(null) }) { Text("Clear") }
                    }
                }
            },
            confirmButton = {
                TextButton({ set(if (habit.measurable) text.toFloatOrNull()?.takeIf { it >= 0 } else value) }) { Text("Save") }
            },
        )
    }
}
