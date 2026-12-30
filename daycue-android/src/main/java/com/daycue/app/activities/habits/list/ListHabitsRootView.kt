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

package com.daycue.app.activities.habits.list

import android.content.Context
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import android.widget.RelativeLayout
import me.tatarka.inject.annotations.Inject
import nl.dionsegijn.konfetti.xml.KonfettiView
import com.daycue.app.R
import com.daycue.app.activities.common.views.ScrollableChart
import com.daycue.app.activities.common.views.TaskProgressBar
import com.daycue.app.activities.habits.list.views.EmptyListView
import com.daycue.app.activities.habits.list.views.EmptyListViewState
import com.daycue.app.activities.habits.list.views.EmptyMode
import com.daycue.app.activities.habits.list.views.HabitCardListAdapter
import com.daycue.app.activities.habits.list.views.HabitCardListView
import com.daycue.app.activities.habits.list.views.HabitCardListViewFactory
import com.daycue.app.activities.habits.list.views.HeaderState
import com.daycue.app.activities.habits.list.views.HeaderView
import com.daycue.app.activities.habits.list.views.HintView
import com.daycue.app.core.models.ModelObservable
import com.daycue.app.core.models.PaletteColor
import com.daycue.app.core.preferences.Preferences
import com.daycue.app.core.tasks.TaskRunner
import com.daycue.app.core.ui.screens.habits.list.HintPresenterFactory
import com.daycue.app.core.utils.MidnightTimer
import com.daycue.app.inject.ActivityContext
import com.daycue.app.inject.ActivityScope
import com.daycue.app.utils.addAtBottom
import com.daycue.app.utils.addAtTop
import com.daycue.app.utils.addBelow
import com.daycue.app.utils.buildToolbar
import com.daycue.app.utils.currentTheme
import com.daycue.app.utils.dim
import com.daycue.app.utils.dp
import com.daycue.app.utils.setupToolbar
import com.daycue.app.utils.sres
import android.view.MotionEvent
import android.view.ViewConfiguration
import kotlin.math.max
import android.content.Intent
import android.view.Gravity
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.preference.PreferenceManager
import java.text.SimpleDateFormat
import java.util.Date
import com.daycue.app.activities.isDark
import java.util.Locale
import com.daycue.app.activities.px
import com.daycue.app.activities.rounded
import com.daycue.app.activities.showCompletedHabits
import com.daycue.app.activities.settings.SettingsActivity
import kotlin.math.min

const val MAX_CHECKMARK_COUNT = 60

@Inject
@ActivityScope
class ListHabitsRootView(
    @ActivityContext context: Context,
    hintPresenterFactory: HintPresenterFactory,
    preferences: Preferences,
    midnightTimer: MidnightTimer,
    runner: TaskRunner,
    private val listAdapter: HabitCardListAdapter,
    habitCardListViewFactory: HabitCardListViewFactory
) : FrameLayout(context), ModelObservable.Listener {

    val listView: HabitCardListView = habitCardListViewFactory.create()
    val llEmpty = EmptyListView(context)
    val tbar = buildToolbar()
    val konfettiView = KonfettiView(context).apply {
        translationZ = 10f
    }
    val progressBar = TaskProgressBar(context, runner)
    val hintView: HintView
    val header = HeaderView(context, preferences, midnightTimer)

    private var downX = 0f
    private var downY = 0f
    private var down: MotionEvent? = null

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
            downX = ev.x
            downY = ev.y
            down?.recycle()
            down = MotionEvent.obtain(ev)
            return false
        }
        val daysLeft = width - listView.checkmarkCount * dim(R.dimen.checkmarkWidth)
        val dx = kotlin.math.abs(ev.x - downX)
        val swipe = ev.actionMasked == MotionEvent.ACTION_MOVE && downX >= daysLeft && downY > header.top &&
            dx > ViewConfiguration.get(context).scaledTouchSlop && dx > kotlin.math.abs(ev.y - downY)
        if (swipe) down?.let { header.onTouchEvent(it) }
        return swipe
    }

    override fun onTouchEvent(event: MotionEvent): Boolean = header.onTouchEvent(event)

    private val dateLabel = TextView(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        textSize = 15f
    }

    private fun showDate() {
        val format = PreferenceManager.getDefaultSharedPreferences(context).getString("pref_date_style", "EEEE\nd MMMM")!!
        dateLabel.text = if (format.isEmpty()) "" else SimpleDateFormat(format, Locale.getDefault()).format(Date())
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (hasWindowFocus) showDate()
    }

    private fun bottomBar() = LinearLayout(context).apply {
        background = context.rounded(if (context.isDark()) 0xEE1C2428.toInt() else 0xF2FFFFFF.toInt(), 32)
        elevation = context.px(8).toFloat()
        setPadding(context.px(8), context.px(8), context.px(8), context.px(8))
        fun item(icon: Int, label: String, click: () -> Unit) = addView(ImageButton(context).apply {
            setImageResource(icon)
            setColorFilter(if (context.isDark()) -1 else 0xFF333333.toInt())
            contentDescription = label
            background = null
            setOnClickListener { click() }
        }, LinearLayout.LayoutParams(context.px(68), -1))
        item(R.drawable.nav_done, "Habits") {
            header.reset()
            listView.smoothScrollToPosition(0)
        }
        item(R.drawable.nav_calendar, "Tasks") { context.startActivity(Intent(context, com.daycue.app.activities.tasks.TasksActivity::class.java)) }
        item(R.drawable.nav_settings, "Settings") { context.startActivity(Intent(context, SettingsActivity::class.java)) }
    }

    init {
        header.tag = "daysHeader"
        val hints = resources.getStringArray(R.array.hints)
        hintView = HintView(context, hintPresenterFactory.create(hints))

        val rootView = RelativeLayout(context).apply {
            background = sres.getDrawable(R.attr.windowBackgroundColor)
            addAtTop(konfettiView)
            addAtTop(tbar)
            addBelow(header, tbar)
            addBelow(listView, header, height = MATCH_PARENT)
            addBelow(llEmpty, header, height = MATCH_PARENT)
            addBelow(progressBar, header) {
                it.topMargin = dp(-6.0f).toInt()
            }
            addAtBottom(hintView)
        }
        rootView.setupToolbar(
            toolbar = tbar,
            title = resources.getString(R.string.main_activity_title),
            color = PaletteColor(17),
            displayHomeAsUpEnabled = false,
            theme = currentTheme()
        )
        rootView.addView(dateLabel, RelativeLayout.LayoutParams(-2, 0).apply {
            addRule(RelativeLayout.ALIGN_TOP, header.id)
            addRule(RelativeLayout.ALIGN_BOTTOM, header.id)
            leftMargin = context.px(16)
        })
        dateLabel.elevation = context.px(6).toFloat()
        addView(rootView, MATCH_PARENT, MATCH_PARENT)
        listView.clipToPadding = false
        listView.setPadding(0, 0, 0, context.px(88))
        addView(bottomBar(), LayoutParams(-2, context.px(64), Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply {
            bottomMargin = context.px(16)
        })
        listAdapter.setListView(listView)
    }

    override fun onModelChange() {
        updateEmptyView()
    }

    private fun setupControllers() {
        header.setScrollController(
            object : ScrollableChart.ScrollController {
                override fun onDataOffsetChanged(newDataOffset: Int) {
                    listView.setDataOffset(newDataOffset)
                }
            }
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        setupControllers()
        listAdapter.observable.addListener(this)
    }

    override fun onDetachedFromWindow() {
        listAdapter.observable.removeListener(this)
        super.onDetachedFromWindow()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val count = getCheckmarkCount()
        header.setState(HeaderState(count, max(MAX_CHECKMARK_COUNT - count, 0)))
        listView.checkmarkCount = count
        super.onSizeChanged(w, h, oldw, oldh)
    }

    private fun getCheckmarkCount(): Int {
        val nameWidth = dim(R.dimen.habitNameWidth)
        val buttonWidth = dim(R.dimen.checkmarkWidth)
        val labelWidth = max((measuredWidth / 3).toFloat(), nameWidth)
        val buttonCount = ((measuredWidth - labelWidth) / buttonWidth).toInt()
        return min(MAX_CHECKMARK_COUNT, max(0, buttonCount))
    }

    private fun updateEmptyView() {
        val mode = if (listAdapter.itemCount == 0) {
            if (listAdapter.hasNoHabit()) {
                EmptyMode.EMPTY
            } else {
                EmptyMode.DONE
            }
        } else {
            EmptyMode.HIDDEN
        }
        llEmpty.setState(EmptyListViewState(mode))
    }
}
