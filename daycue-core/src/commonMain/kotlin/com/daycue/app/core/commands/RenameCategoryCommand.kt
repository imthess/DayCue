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
package com.daycue.app.core.commands

import com.daycue.app.core.models.HabitList

data class RenameCategoryCommand(
    val habitList: HabitList,
    val oldCategory: String,
    val newCategory: String
) : Command {
    override fun run() {
        val updated = habitList.filter { it.category == oldCategory }
        if (updated.isEmpty()) return
        updated.forEach { it.category = newCategory }
        habitList.update(updated)
        habitList.resort()
    }
}
