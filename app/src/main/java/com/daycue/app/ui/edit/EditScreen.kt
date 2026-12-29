package com.daycue.app.ui.edit

import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.daycue.app.domain.Habit
import com.daycue.app.ui.components.number
import com.daycue.app.ui.theme.HabitColors

@Composable
fun EditScreen(habit: Habit?, onBack: () -> Unit, onSave: (Habit) -> Unit) {
    var name by rememberSaveable { mutableStateOf(habit?.name ?: "") }
    var question by rememberSaveable { mutableStateOf(habit?.question ?: "") }
    var color by rememberSaveable { mutableStateOf(habit?.color ?: 0) }
    var measurable by rememberSaveable { mutableStateOf(habit?.measurable ?: false) }
    var unit by rememberSaveable { mutableStateOf(habit?.unit ?: "") }
    var target by rememberSaveable { mutableStateOf(habit?.let { number(it.target) } ?: "") }
    var atMost by rememberSaveable { mutableStateOf(habit?.atMost ?: false) }
    var about by rememberSaveable { mutableStateOf(habit?.about ?: "") }
    var times by rememberSaveable { mutableStateOf("${habit?.times ?: 1}") }
    var days by rememberSaveable { mutableStateOf("${habit?.days ?: 1}") }
    var reminder by rememberSaveable { mutableStateOf(habit?.reminder ?: -1) }
    val context = LocalContext.current
    val goal = target.toFloatOrNull()
    val valid = name.isNotBlank() && (!measurable || (goal != null && goal >= 0))
    val full = Modifier.fillMaxWidth()

    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TextButton(onBack) { Text("Cancel") }
        Text(if (habit == null) "New habit" else "Edit habit",
            color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(name, { name = it }, full, label = { Text("Name") }, singleLine = true)
        OutlinedTextField(question, { question = it }, full, label = { Text("Question (optional)") })
        Row(full.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(10.dp)) {
            HabitColors.forEachIndexed { i, c ->
                Box(Modifier.size(40.dp).clip(CircleShape).background(c).clickable { color = i }
                    .border(if (i == color) 4.dp else 0.dp, if (i == color) MaterialTheme.colorScheme.onBackground else c, CircleShape))
            }
        }
        if (habit == null) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!measurable, { measurable = false }, { Text("Yes or no") })
            FilterChip(measurable, { measurable = true }, { Text("Measurable") })
        }
        if (measurable) {
            OutlinedTextField(unit, { unit = it }, full, label = { Text("Unit, e.g. pages") }, singleLine = true)
            OutlinedTextField(target, { target = it }, full, label = { Text("Daily target") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!atMost, { atMost = false }, { Text("At least") })
                FilterChip(atMost, { atMost = true }, { Text("At most") })
            }
        }
        Text("Frequency", color = MaterialTheme.colorScheme.onBackground)
        Row(full.horizontalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
            listOf("Daily" to (1 to 1), "3 a week" to (3 to 7), "10 a month" to (10 to 30)).forEach { (label, f) ->
                FilterChip(times == "${f.first}" && days == "${f.second}",
                    { times = "${f.first}"; days = "${f.second}" }, { Text(label) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(times, { times = it }, Modifier.weight(1f), label = { Text("Times") }, singleLine = true)
            OutlinedTextField(days, { days = it }, Modifier.weight(1f), label = { Text("In days") }, singleLine = true)
        }
        OutlinedButton({
            TimePickerDialog(context, { _, h, m -> reminder = h * 60 + m }, 8, 0, true).show()
        }, full) { Text(if (reminder < 0) "Reminder off" else "Reminder %02d:%02d".format(reminder / 60, reminder % 60)) }
        if (reminder >= 0) TextButton({ reminder = -1 }) { Text("Turn reminder off") }
        OutlinedTextField(about, { about = it }, full, label = { Text("Notes (optional)") })
        Button(
            onClick = {
                val base = habit ?: Habit(System.currentTimeMillis(), "")
                onSave(base.copy(name = name.trim(), question = question.trim(), color = color,
                    measurable = measurable, unit = unit.trim(), target = if (measurable) goal ?: 1f else 1f,
                    atMost = measurable && atMost, about = about.trim(), reminder = reminder,
                    days = (days.toIntOrNull() ?: 1).coerceIn(1, 365),
                    times = (times.toIntOrNull() ?: 1).coerceIn(1, (days.toIntOrNull() ?: 1).coerceIn(1, 365))))
            },
            modifier = full.height(52.dp), enabled = valid,
        ) { Text("Save habit") }
    }
}
