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
package com.daycue.app

import kotlinx.coroutines.test.UnconfinedTestDispatcher
import com.daycue.platform.time.LocalDate
import com.daycue.platform.time.setToday
import com.daycue.app.core.commands.CommandRunner
import com.daycue.app.core.models.HabitList
import com.daycue.app.core.models.memory.MemoryModelFactory
import com.daycue.app.core.tasks.CoroutineTaskRunner
import com.daycue.app.core.tasks.TaskRunner
import com.daycue.app.core.test.HabitFixtures
import org.junit.After
import org.junit.Before
import org.junit.Test

open class BaseAndroidJVMTest {
    private lateinit var habitList: HabitList
    protected lateinit var fixtures: HabitFixtures
    private lateinit var modelFactory: MemoryModelFactory
    private lateinit var taskRunner: TaskRunner
    private lateinit var commandRunner: CommandRunner

    @Before
    open fun setUp() {
        setToday(LocalDate(2015, 1, 25))
        modelFactory = MemoryModelFactory()
        habitList = modelFactory.buildHabitList()
        fixtures = HabitFixtures(modelFactory, habitList)
        taskRunner = CoroutineTaskRunner(
            mainDispatcher = UnconfinedTestDispatcher(),
            ioDispatcher = UnconfinedTestDispatcher()
        )
        commandRunner = CommandRunner(taskRunner)
    }

    @After
    fun tearDown() {
    }

    @Test
    fun nothing() {
    }
}
