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
package com.daycue.app.core

import kotlinx.coroutines.test.UnconfinedTestDispatcher
import com.daycue.platform.io.Database
import com.daycue.platform.io.DatabaseOpener
import com.daycue.platform.io.FileOpener
import com.daycue.platform.io.TestDatabaseHelper
import com.daycue.platform.io.UserFile
import com.daycue.platform.io.createTestDatabaseOpenerSuspend
import com.daycue.platform.io.createTestFileOpener
import com.daycue.platform.time.LocalDate
import com.daycue.platform.time.setToday
import com.daycue.app.core.commands.CommandRunner
import com.daycue.app.core.models.HabitList
import com.daycue.app.core.models.ModelFactory
import com.daycue.app.core.models.memory.MemoryModelFactory
import com.daycue.app.core.tasks.CoroutineTaskRunner
import com.daycue.app.core.tasks.TaskRunner
import com.daycue.app.core.test.HabitFixtures
import kotlin.test.BeforeTest

open class BaseUnitTest {
    protected open lateinit var habitList: HabitList
    protected lateinit var fixtures: HabitFixtures
    protected lateinit var modelFactory: ModelFactory
    protected lateinit var taskRunner: TaskRunner
    protected open lateinit var commandRunner: CommandRunner
    protected val fileOpener: FileOpener = createTestFileOpener()
    private var _databaseOpener: DatabaseOpener? = null
    protected suspend fun databaseOpener(): DatabaseOpener {
        if (_databaseOpener == null) {
            _databaseOpener = createTestDatabaseOpenerSuspend()
        }
        return _databaseOpener!!
    }

    @BeforeTest
    open fun setUp() {
        setToday(LocalDate(2015, 1, 25))
        val memoryModelFactory = MemoryModelFactory()
        habitList = memoryModelFactory.buildHabitList()
        fixtures = HabitFixtures(memoryModelFactory, habitList)
        modelFactory = memoryModelFactory
        taskRunner = CoroutineTaskRunner(
            mainDispatcher = UnconfinedTestDispatcher(),
            ioDispatcher = UnconfinedTestDispatcher()
        )
        commandRunner = CommandRunner(taskRunner)
    }

    protected suspend fun createTempDir(): UserFile {
        val dir = fileOpener.openUserFile("test-temp-dir-${tempFileCounter++}")
        dir.mkdirs()
        return dir
    }

    protected suspend fun copyResourceToTempFile(resourcePath: String): UserFile {
        val cleanPath = resourcePath.removePrefix("/")
        val tempFile = fileOpener.openUserFile("test-temp-${tempFileCounter++}")
        fileOpener.openResourceFile(cleanPath).copyTo(tempFile)
        return tempFile
    }

    protected suspend fun openDatabaseResource(resourcePath: String): Database {
        val tempFile = copyResourceToTempFile(resourcePath)
        return databaseOpener().open(tempFile.pathString)
    }

    companion object {
        private var tempFileCounter = 0

        suspend fun buildMemoryDatabase(): Database {
            return TestDatabaseHelper.createEmptyDatabase()
        }
    }
}
