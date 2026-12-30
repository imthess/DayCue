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

package com.daycue.app.activities.habits.list.views

import android.content.Context
import android.view.Gravity
import android.view.View.MeasureSpec.EXACTLY
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.LinearLayout
import android.widget.TextView
import com.daycue.app.R
import com.daycue.app.utils.dim
import com.daycue.app.utils.dp
import com.daycue.app.utils.sres
import com.daycue.app.utils.toMeasureSpec

data class CategoryViewState(val text: String)

class CategoryView(context: Context) : LinearLayout(context) {

    private var state = CategoryViewState("")
    private val label: TextView

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        val padding = dp(3f).toInt()
        setPadding(padding, 0, padding, 0)
        label = TextView(context).apply {
            setTextColor(sres.getColor(R.attr.contrast80))
            layoutParams = LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply {
                leftMargin = dp(8f).toInt()
            }
        }
        addView(label)
    }

    fun setState(newState: CategoryViewState) {
        state = newState
        label.text = newState.text
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val height = dim(R.dimen.checkmarkHeight).toInt()
        super.onMeasure(widthMeasureSpec, height.toMeasureSpec(EXACTLY))
    }
}
