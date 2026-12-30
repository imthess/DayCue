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
package com.daycue.app.activities.about

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.daycue.app.BuildConfig
import com.daycue.app.R
import com.daycue.app.core.models.PaletteColor
import com.daycue.app.databinding.AboutBinding
import com.daycue.app.utils.applyBottomInset
import com.daycue.app.utils.applyRootViewInsets
import com.daycue.app.utils.currentTheme
import com.daycue.app.utils.setupToolbar

@SuppressLint("ViewConstructor")
class AboutView(
    context: Context,
    private val screen: AboutScreen
) : FrameLayout(context) {

    private var binding = AboutBinding.inflate(LayoutInflater.from(context))

    init {
        addView(binding.root)
        fun clean(v: android.view.View) {
            if (v is android.widget.TextView) {
                val t = v.text.toString()
                if (t == resources.getString(R.string.links) || t == resources.getString(R.string.developers)) {
                    (v.parent as android.view.View).visibility = android.view.View.GONE
                } else if (t == resources.getString(R.string.app_name)) {
                    v.text = "$t\n\u00a9 \u00c1linson S. Xavier and contributors \u00b7 GPL-3.0, no warranty"
                }
            } else if (v is android.view.ViewGroup) {
                for (i in 0 until v.childCount) clean(v.getChildAt(i))
            }
        }
        clean(binding.root)
        setupToolbar(
            toolbar = binding.toolbar,
            color = PaletteColor(11),
            title = resources.getString(R.string.about),
            theme = currentTheme()
        )
        val version = resources.getString(R.string.version_n)
        binding.tvContributors.setOnClickListener { screen.showCodeContributorsWebsite() }
        binding.tvFeedback.setOnClickListener { screen.showSendFeedbackScreen() }
        binding.tvPrivacy.setOnClickListener { screen.showPrivacyPolicyWebsite() }
        binding.tvRate.setOnClickListener { screen.showRateAppWebsite() }
        binding.tvSource.setOnClickListener { screen.showSourceCodeWebsite() }
        binding.tvTranslate.setOnClickListener { screen.showTranslationWebsite() }
        binding.tvVersion.setOnClickListener { screen.onPressDeveloperCountdown() }
        binding.tvVersion.text = String.format(version, BuildConfig.VERSION_NAME)
        binding.outerLinearLayout.applyBottomInset()
        applyRootViewInsets()
    }
}
