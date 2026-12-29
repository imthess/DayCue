package com.daycue.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.daycue.app.ui.HabitViewModel
import com.daycue.app.ui.components.DayCell
import com.daycue.app.ui.theme.HabitColors
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: HabitViewModel, onAdd: () -> Unit, onOpen: (Long) -> Unit) {
    val today = LocalDate.now()
    val week = (6L downTo 0L).map { today.minusDays(it) }.let { if (vm.reverse) it.reversed() else it }
    var sort by rememberSaveable { mutableStateOf("Manual") }
    var hideDone by rememberSaveable { mutableStateOf(false) }
    var archived by rememberSaveable { mutableStateOf(false) }
    val active = vm.habits.filterNot { it.archived }
    val done = active.count { it.isDone(today) }
    val shown = vm.habits.filter { it.archived == archived && !(hideDone && it.isDone(today)) }.let { list ->
        when (sort) {
            "Name" -> list.sortedBy { it.name.lowercase() }
            "Colour" -> list.sortedBy { it.color }
            "Score" -> list.sortedByDescending { it.score() }
            "Status" -> list.sortedBy { it.isDone(today) }
            else -> list
        }
    }
    Scaffold(
        topBar = { TopAppBar(title = { Text(if (archived) "Archived" else "Today") }, actions = {
            HomeMenu(vm, sort, { sort = it }, hideDone, { hideDone = it }, archived, { archived = it })
        }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Default.Add, null) }, text = { Text("New habit") })
        },
    ) { pad ->
        LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(16.dp, 0.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                if (active.isEmpty()) Text("Add your first habit to start tracking.")
                else Column {
                    Text("$done of ${active.size} done", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator({ done / active.size.toFloat() }, Modifier.fillMaxWidth())
                }
            }
            items(shown, key = { it.id }) { habit ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.clickable { onOpen(habit.id) }.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(habit.name, Modifier.weight(1f), HabitColors[habit.color], style = MaterialTheme.typography.titleMedium)
                            Text("${habit.streak()} day streak", style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            week.forEach { DayCell(habit, it, vm, label = it.dayOfMonth.toString()) }
                        }
                    }
                }
            }
        }
    }
}
