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
package com.daycue.app.core.tasks

import com.daycue.platform.io.UserFile
import com.daycue.platform.time.getToday
import com.daycue.app.core.io.HabitsCSVExporter
import com.daycue.app.core.models.Habit
import com.daycue.app.core.models.HabitList

class ExportCSVTask(
    private val habitList: HabitList,
    private val selectedHabits: List<Habit>,
    private val outputDir: UserFile,
    private val listener: ExportCSVListener
) : Task {
    private var archiveFilename: String? = null
    override suspend fun doInBackground() {
        try {
            val exporter = HabitsCSVExporter(habitList, selectedHabits)
            val bytes = exporter.writeArchive()
            val date = getToday().toCSVString()
            val zipFile = outputDir.resolve("DayCue CSV $date.zip")
            zipFile.writeBytes(bytes)
            archiveFilename = zipFile.pathString
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onPostExecute() {
        listener.onExportCSVFinished(archiveFilename)
    }
}
