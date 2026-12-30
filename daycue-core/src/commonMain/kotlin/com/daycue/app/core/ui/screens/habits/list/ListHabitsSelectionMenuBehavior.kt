/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of DayCue.
 *
 * DayCue is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * DayCue is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package com.daycue.app.core.ui.screens.habits.list

import me.tatarka.inject.annotations.Inject
import com.daycue.app.core.commands.ArchiveHabitsCommand
import com.daycue.app.core.commands.ChangeHabitCategoryCommand
import com.daycue.app.core.commands.ChangeHabitColorCommand
import com.daycue.app.core.commands.CommandRunner
import com.daycue.app.core.commands.DeleteHabitsCommand
import com.daycue.app.core.commands.UnarchiveHabitsCommand
import com.daycue.app.core.models.Habit
import com.daycue.app.core.models.HabitList
import com.daycue.app.core.models.PaletteColor
import com.daycue.app.core.ui.callbacks.OnColorPickedCallback
import com.daycue.app.core.ui.callbacks.OnConfirmedCallback

@Inject
class ListHabitsSelectionMenuBehavior(
    private val habitList: HabitList,
    private val screen: Screen,
    private val adapter: Adapter,
    var commandRunner: CommandRunner
) {
    fun canArchive(): Boolean {
        for (habit in adapter.getSelected()) if (habit.isArchived) return false
        return true
    }

    fun canEdit(): Boolean {
        return adapter.getSelected().size == 1
    }

    fun canUnarchive(): Boolean {
        for (habit in adapter.getSelected()) if (!habit.isArchived) return false
        return true
    }

    fun onArchiveHabits() {
        commandRunner.run(ArchiveHabitsCommand(habitList, adapter.getSelected()))
        adapter.clearSelection()
    }

    fun onChangeCategory() {
        val selected = adapter.getSelected()
        val current = selected.firstOrNull { it.category.isNotBlank() }?.category ?: ""
        screen.showCategoryInput(current) { name ->
            commandRunner.run(ChangeHabitCategoryCommand(habitList, selected, name))
            adapter.clearSelection()
        }
    }

    fun onChangeColor() {
        val color = adapter.getSelected()[0].color
        screen.showColorPicker(color) { selectedColor: PaletteColor ->
            commandRunner.run(ChangeHabitColorCommand(habitList, adapter.getSelected(), selectedColor))
            adapter.clearSelection()
        }
    }

    fun onDeleteHabits() {
        screen.showDeleteConfirmationScreen(
            {
                val selected = adapter.getSelected()
                adapter.performRemove(selected)
                commandRunner.run(DeleteHabitsCommand(habitList, selected))
                adapter.clearSelection()
            },
            adapter.getSelected().size
        )
    }

    fun onEditHabits() {
        val selected = adapter.getSelected()
        if (selected.isNotEmpty()) screen.showEditHabitsScreen(selected)
        adapter.clearSelection()
    }

    fun onUnarchiveHabits() {
        commandRunner.run(UnarchiveHabitsCommand(habitList, adapter.getSelected()))
        adapter.clearSelection()
    }

    interface Adapter {
        fun clearSelection()
        fun getSelected(): List<Habit>
        fun performRemove(selected: List<Habit>)
    }

    interface Screen {
        fun showColorPicker(
            defaultColor: PaletteColor,
            callback: OnColorPickedCallback
        )

        fun showDeleteConfirmationScreen(
            callback: OnConfirmedCallback,
            quantity: Int
        )

        fun showEditHabitsScreen(selected: List<Habit>)

        fun showCategoryInput(current: String, onConfirmed: (String) -> Unit)
    }
}
