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

import android.content.Context
import dev.mokkery.mock
import me.tatarka.inject.annotations.Component
import me.tatarka.inject.annotations.Provides
import com.daycue.app.activities.AndroidThemeSwitcher
import com.daycue.app.activities.HabitsDirFinder
import com.daycue.app.activities.habits.list.ListHabitsModule
import com.daycue.app.activities.habits.list.ListHabitsScreen
import com.daycue.app.activities.habits.list.views.CheckmarkButtonViewFactory
import com.daycue.app.activities.habits.list.views.CheckmarkPanelViewFactory
import com.daycue.app.activities.habits.list.views.HabitCardListAdapter
import com.daycue.app.activities.habits.list.views.HabitCardViewFactory
import com.daycue.app.activities.habits.list.views.NumberButtonViewFactory
import com.daycue.app.activities.habits.list.views.NumberPanelViewFactory
import com.daycue.app.core.preferences.Preferences
import com.daycue.app.core.ui.ThemeSwitcher
import com.daycue.app.core.ui.screens.habits.list.ListHabitsBehavior
import com.daycue.app.core.ui.screens.habits.list.ListHabitsMenuBehavior
import com.daycue.app.core.ui.screens.habits.list.ListHabitsSelectionMenuBehavior
import com.daycue.app.inject.ActivityContext
import com.daycue.app.inject.ActivityScope
import com.daycue.app.inject.HabitsApplicationComponent

@ActivityScope
@Component
abstract class HabitsActivityTestComponent(
    @Component val parent: HabitsApplicationComponent,
    @get:Provides @get:ActivityContext
    val activityContext: Context
) {
    abstract fun getCheckmarkPanelViewFactory(): CheckmarkPanelViewFactory
    abstract fun getHabitCardViewFactory(): HabitCardViewFactory
    abstract fun getEntryButtonViewFactory(): CheckmarkButtonViewFactory
    abstract fun getNumberButtonViewFactory(): NumberButtonViewFactory
    abstract fun getNumberPanelViewFactory(): NumberPanelViewFactory

    @Provides
    open fun listHabitsBehavior(): ListHabitsBehavior = mock()

    @ActivityScope
    @Provides
    open fun themeSwitcher(
        @ActivityContext context: Context,
        prefs: Preferences
    ): ThemeSwitcher = AndroidThemeSwitcher(context, prefs)

    open val HabitCardListAdapter.bindAdapter: ListHabitsMenuBehavior.Adapter
        @Provides get() = this

    open val ListHabitsModule.bindBugReporter: ListHabitsBehavior.BugReporter
        @Provides get() = this

    open val ListHabitsScreen.bindMenuScreen: ListHabitsMenuBehavior.Screen
        @Provides get() = this

    open val ListHabitsScreen.bindScreen: ListHabitsBehavior.Screen
        @Provides get() = this

    open val HabitCardListAdapter.bindSelMenuAdapter: ListHabitsSelectionMenuBehavior.Adapter
        @Provides get() = this

    open val ListHabitsScreen.bindSelMenuScreen: ListHabitsSelectionMenuBehavior.Screen
        @Provides get() = this

    open val HabitsDirFinder.bindDirFinder: ListHabitsBehavior.DirFinder
        @Provides get() = this
}
