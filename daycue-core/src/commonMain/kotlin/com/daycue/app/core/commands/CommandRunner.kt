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

import me.tatarka.inject.annotations.Inject
import com.daycue.app.core.AppScope
import com.daycue.app.core.tasks.Task
import com.daycue.app.core.tasks.TaskRunner

@AppScope
@Inject
open class CommandRunner(
    private val taskRunner: TaskRunner
) {
    private val listeners: MutableList<Listener> = mutableListOf()

    open fun run(command: Command) {
        taskRunner.execute(
            object : Task {
                override suspend fun doInBackground() {
                    command.run()
                }
                override fun onPostExecute() {
                    notifyListeners(command)
                }
            }
        )
    }

    open fun addListener(l: Listener) {
        listeners.add(l)
    }

    open fun notifyListeners(command: Command) {
        for (l in listeners) l.onCommandFinished(command)
    }

    open fun removeListener(l: Listener) {
        listeners.remove(l)
    }

    interface Listener {
        fun onCommandFinished(command: Command)
    }
}
