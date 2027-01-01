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

package com.daycue.app.activities

import android.app.Activity
import android.content.Context
import android.content.res.Configuration.UI_MODE_NIGHT_MASK
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.os.Build.VERSION.SDK_INT
import androidx.core.content.ContextCompat
import com.daycue.app.R
import com.daycue.app.core.preferences.Preferences
import com.daycue.app.core.ui.ThemeSwitcher
import com.daycue.app.core.ui.views.DarkTheme
import com.daycue.app.core.ui.views.LightTheme
import com.daycue.app.core.ui.views.PureBlackTheme
import com.daycue.app.core.ui.views.Theme
import com.daycue.app.inject.ActivityContext
import com.daycue.app.inject.ActivityScope

@ActivityScope
class AndroidThemeSwitcher
constructor(
    @ActivityContext val context: Context,
    preferences: Preferences
) : ThemeSwitcher(preferences) {

    override var currentTheme: Theme = LightTheme()

    override fun getSystemTheme(): Int {
        if (SDK_INT < 29) return THEME_LIGHT
        val uiMode = context.resources.configuration.uiMode
        return if ((uiMode and UI_MODE_NIGHT_MASK) == UI_MODE_NIGHT_YES) {
            THEME_DARK
        } else {
            THEME_LIGHT
        }
    }

    override fun applyDarkTheme() {
        currentTheme = DarkTheme()
        context.setTheme(R.style.AppBaseThemeDark)
        context.theme.applyStyle(R.style.DayCueDialogs, true)
        applyFont()
        (context as Activity).window.navigationBarColor =
            ContextCompat.getColor(context, R.color.grey_900)
    }

    override fun applyLightTheme() {
        currentTheme = LightTheme()
        context.setTheme(R.style.AppBaseTheme)
        context.theme.applyStyle(R.style.DayCueDialogsLight, true)
        applyFont()
    }

    override fun applyPureBlackTheme() {
        currentTheme = PureBlackTheme()
        context.setTheme(R.style.AppBaseThemeDark_PureBlack)
        context.theme.applyStyle(R.style.DayCueDialogs, true)
        applyFont()
        (context as Activity).window.navigationBarColor =
            ContextCompat.getColor(context, R.color.black)
    }

    fun applyDialog() {
        if (isNightMode) {
            context.setTheme(R.style.BaseDialogDark)
            (context as Activity).window.decorView.setBackgroundColor(
                ContextCompat.getColor(context, R.color.grey_900)
            )
        } else {
            context.setTheme(R.style.BaseDialog)
        }
    }

    private fun applyFont() {
        loadAccent(context)
        val style = when (androidx.preference.PreferenceManager.getDefaultSharedPreferences(context).getString("pref_font", "")) {
            "serif" -> R.style.Font_serif
            "mono" -> R.style.Font_mono
            "condensed" -> R.style.Font_condensed
            "rounded" -> R.style.Font_rounded
            "light" -> R.style.Font_light
            else -> return
        }
        context.theme.applyStyle(style, true)
    }
}
