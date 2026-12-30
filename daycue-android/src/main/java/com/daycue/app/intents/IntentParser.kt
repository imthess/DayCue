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

package com.daycue.app.intents

import android.content.ContentUris.parseId
import android.content.Intent
import android.net.Uri
import me.tatarka.inject.annotations.Inject
import com.daycue.platform.time.LocalDate
import com.daycue.platform.time.getToday
import com.daycue.app.core.AppScope
import com.daycue.app.core.models.Habit
import com.daycue.app.core.models.HabitList

@Inject
@AppScope
class IntentParser(
    private val habits: HabitList
) {

    fun parseCheckmarkIntent(intent: Intent): CheckmarkIntentData {
        val uri = intent.data ?: throw IllegalArgumentException("uri is null")
        return CheckmarkIntentData(parseHabit(uri), parseDate(intent))
    }

    fun copyIntentData(source: Intent, destination: Intent) {
        destination.data = source.data
        val todayMillis = getToday().unixTime
        destination.putExtra("timestamp", source.getLongExtra("timestamp", todayMillis))
    }

    private fun parseHabit(uri: Uri): Habit {
        return habits.getById(parseId(uri))
            ?: throw IllegalArgumentException("habit not found")
    }

    private fun parseDate(intent: Intent): LocalDate {
        val todayMillis = getToday().unixTime
        var timestamp = intent.getLongExtra("timestamp", todayMillis)
        timestamp = LocalDate.fromUnixTime(timestamp).unixTime

        if (timestamp < 0 || timestamp > todayMillis) {
            throw IllegalArgumentException("timestamp is not valid")
        }

        return LocalDate.fromUnixTime(timestamp)
    }

    class CheckmarkIntentData(var habit: Habit, var date: LocalDate)
}
