package com.daycue.app.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daycue.app.domain.Habit
import com.daycue.app.ui.HabitViewModel
import com.daycue.app.ui.components.DayCell
import com.daycue.app.ui.theme.HabitColors
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(habit: Habit, vm: HabitViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    val today = LocalDate.now()
    var back by remember { mutableStateOf(0L) }
    val color = HabitColors[habit.color]
    // Five full weeks ending with this one, Saturday first.
    val start = today.minusDays(((today.dayOfWeek.value + 1) % 7).toLong()).minusWeeks(4 + back)
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(habit.name) },
            navigationIcon = { IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } },
            actions = {
                IconButton(onEdit) { Icon(Icons.Default.Edit, "Edit") }
                TextButton({ vm.upsert(habit.copy(archived = !habit.archived)) }) { Text(if (habit.archived) "Restore" else "Archive") }
                IconButton({ confirm = true }) { Icon(Icons.Default.Delete, "Delete") }
            },
        )
    }) { pad ->
        Column(
            Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (habit.question.isNotBlank()) Text(habit.question)
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceEvenly) {
                Stat("${(habit.score() * 100).toInt()}%", "Last 30 days")
                Stat("${habit.streak()}", "Day streak")
                Stat("${habit.entries.keys.count { habit.isDone(LocalDate.ofEpochDay(it)) }}", "Total")
            }
            if (habit.about.isNotBlank()) Text(habit.about)
            LinearProgressIndicator({ habit.score() }, Modifier.fillMaxWidth(), color = color)
            Row {
                TextButton({ back += 5 }) { Text("Earlier") }
                if (back > 0) TextButton({ back -= 5 }) { Text("Later") }
            }
            (0L..4L).forEach { week ->
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    (0L..6L).forEach { d ->
                        val day = start.plusDays(week * 7 + d)
                        if (day > today) Spacer(Modifier.size(40.dp))
                        else key(habit.id, day) { DayCell(habit, day, vm, label = day.dayOfMonth.toString()) }
                    }
                }
            }
            Charts(habit, color)
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        title = { Text("Delete ${habit.name}?") },
        text = { Text("Its history will be removed too.") },
        confirmButton = { TextButton({ vm.delete(habit.id); onBack() }) { Text("Delete") } },
        dismissButton = { TextButton({ confirm = false }) { Text("Keep") } },
    )
}

@Composable
private fun Stat(value: String, label: String) = Column {
    Text(value, style = MaterialTheme.typography.headlineMedium)
    Text(label, style = MaterialTheme.typography.bodySmall)
}
