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
package com.daycue.app.inject

import android.content.Context
import kotlinx.coroutines.Dispatchers
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import com.daycue.platform.io.AndroidFileOpener
import com.daycue.platform.io.DatabaseOpener
import com.daycue.platform.io.FileOpener
import com.daycue.app.core.AppScope
import com.daycue.app.core.commands.CommandRunner
import com.daycue.app.core.io.GenericImporter
import com.daycue.app.core.io.Logging
import com.daycue.app.core.models.HabitList
import com.daycue.app.core.models.ModelFactory
import com.daycue.app.core.models.sqlite.SQLModelFactory
import com.daycue.app.core.models.sqlite.SQLiteHabitList
import com.daycue.app.core.preferences.Preferences
import com.daycue.app.core.preferences.WidgetPreferences
import com.daycue.app.core.reminders.ReminderScheduler
import com.daycue.app.core.tasks.CoroutineTaskRunner
import com.daycue.app.core.tasks.TaskRunner
import com.daycue.app.core.ui.NotificationTray
import com.daycue.app.core.utils.MidnightTimer
import com.daycue.app.database.AndroidDatabase
import com.daycue.app.database.AndroidDatabaseOpener
import com.daycue.app.intents.IntentFactory
import com.daycue.app.intents.IntentParser
import com.daycue.app.intents.IntentScheduler
import com.daycue.app.intents.PendingIntentFactory
import com.daycue.app.io.AndroidLogging
import com.daycue.app.notifications.AndroidNotificationTray
import com.daycue.app.preferences.SharedPreferencesStorage
import com.daycue.app.receivers.ReminderController
import com.daycue.app.utils.DatabaseUtils
import com.daycue.app.widgets.WidgetUpdater
import java.io.File

@AppScope
@Component
abstract class HabitsApplicationComponent(
    @get:Provides @get:AppContext
    val appContext: Context,
    @get:Provides val dbFile: File
) {
    abstract val commandRunner: CommandRunner

    @get:AppContext
    abstract val context: Context
    abstract val genericImporter: GenericImporter
    abstract val habitList: HabitList
    abstract val intentFactory: IntentFactory
    abstract val intentParser: IntentParser
    abstract val logging: Logging
    abstract val midnightTimer: MidnightTimer
    abstract val modelFactory: ModelFactory
    abstract val notificationTray: NotificationTray
    abstract val pendingIntentFactory: PendingIntentFactory
    abstract val preferences: Preferences
    abstract val reminderScheduler: ReminderScheduler
    abstract val reminderController: ReminderController
    abstract val taskRunner: TaskRunner
    abstract val widgetPreferences: WidgetPreferences
    abstract val widgetUpdater: WidgetUpdater

    val db: AndroidDatabase
        get() = providedDb

    private val providedDb: AndroidDatabase by lazy {
        AndroidDatabase(DatabaseUtils.openDatabase())
    }

    @AppScope
    @Provides
    open fun preferences(storage: SharedPreferencesStorage): Preferences =
        Preferences(storage)

    @AppScope
    @Provides
    open fun reminderScheduler(
        sys: IntentScheduler,
        commandRunner: CommandRunner,
        habitList: HabitList,
        widgetPreferences: WidgetPreferences
    ): ReminderScheduler =
        ReminderScheduler(commandRunner, habitList, sys, widgetPreferences)

    @AppScope
    @Provides
    open fun notificationTray(
        taskRunner: TaskRunner,
        commandRunner: CommandRunner,
        preferences: Preferences,
        screen: AndroidNotificationTray
    ): NotificationTray =
        NotificationTray(taskRunner, commandRunner, preferences, screen)

    @AppScope
    @Provides
    open fun widgetPreferences(storage: SharedPreferencesStorage): WidgetPreferences =
        WidgetPreferences(storage)

    @AppScope
    @Provides
    open fun modelFactory(): ModelFactory = SQLModelFactory(providedDb)

    @AppScope
    @Provides
    open fun habitList(list: SQLiteHabitList): HabitList = list

    @AppScope
    @Provides
    open fun databaseOpener(opener: AndroidDatabaseOpener): DatabaseOpener = opener

    @AppScope
    @Provides
    open fun logging(): Logging = AndroidLogging()

    @AppScope
    @Provides
    open fun taskRunner(): TaskRunner = CoroutineTaskRunner(
        mainDispatcher = Dispatchers.Main,
        ioDispatcher = Dispatchers.IO
    )

    @AppScope
    @Provides
    open fun fileOpener(): FileOpener =
        AndroidFileOpener(appContext.assets, appContext.filesDir)
}
