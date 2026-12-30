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
package com.daycue.app.core.models.sqlite

import me.tatarka.inject.annotations.Inject
import com.daycue.app.core.database.EntryRepository
import com.daycue.app.core.database.HabitRepository
import com.daycue.app.core.models.EntryList
import com.daycue.app.core.models.ModelFactory
import com.daycue.app.core.models.ScoreList
import com.daycue.app.core.models.StreakList

/**
 * Factory that provides models backed by an SQLite database.
 */
@Inject
class SQLModelFactory(
    val database: com.daycue.platform.io.Database
) : ModelFactory {
    val habitRepository = HabitRepository(database)
    val entryRepository = EntryRepository(database)

    override fun buildOriginalEntries() = SQLiteEntryList(entryRepository)
    override fun buildComputedEntries() = EntryList()
    override fun buildHabitList() = SQLiteHabitList(this)
    override fun buildScoreList() = ScoreList()
    override fun buildStreakList() = StreakList()
}
