package com.daycue.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.daycue.app.ui.detail.DetailScreen
import com.daycue.app.ui.edit.EditScreen
import com.daycue.app.ui.home.HomeScreen
import com.daycue.app.ui.theme.DayCueTheme

@Composable
fun DayCueApp(vm: HabitViewModel = viewModel()) = DayCueTheme(vm.light) {
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var editing by rememberSaveable { mutableStateOf(false) }
    val habit = vm.habits.find { it.id == selected }

    BackHandler(editing || habit != null) { if (editing) editing = false else selected = null }

    when {
        editing -> EditScreen(habit, onBack = { editing = false }) { vm.upsert(it); editing = false }
        habit != null -> DetailScreen(
            habit, vm, onBack = { selected = null }, onEdit = { editing = true },
        )
        else -> HomeScreen(vm, onAdd = { selected = null; editing = true }, onOpen = { selected = it })
    }
}
