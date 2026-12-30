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

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import me.tatarka.inject.annotations.Inject
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import com.daycue.platform.gui.toInt
import com.daycue.platform.io.JavaUserFile
import com.daycue.app.R
import com.daycue.app.activities.common.dialogs.CategoryDialog
import com.daycue.app.activities.common.dialogs.CheckmarkDialog
import com.daycue.app.activities.common.dialogs.ColorPickerDialogFactory
import com.daycue.app.activities.common.dialogs.ConfirmDeleteDialog
import com.daycue.app.activities.common.dialogs.NumberDialog
import com.daycue.app.activities.habits.edit.HabitTypeDialog
import com.daycue.app.activities.habits.list.views.HabitCardListAdapter
import com.daycue.app.core.commands.ArchiveHabitsCommand
import com.daycue.app.core.commands.ChangeHabitColorCommand
import com.daycue.app.core.commands.Command
import com.daycue.app.core.commands.CommandRunner
import com.daycue.app.core.commands.CreateHabitCommand
import com.daycue.app.core.commands.DeleteHabitsCommand
import com.daycue.app.core.commands.EditHabitCommand
import com.daycue.app.core.commands.UnarchiveHabitsCommand
import com.daycue.app.core.models.Habit
import com.daycue.app.core.models.HabitList
import com.daycue.app.core.models.PaletteColor
import com.daycue.app.core.preferences.Preferences
import com.daycue.app.core.tasks.TaskRunner
import com.daycue.app.core.ui.ThemeSwitcher
import com.daycue.app.core.ui.callbacks.CheckMarkDialogCallback
import com.daycue.app.core.ui.callbacks.NumberPickerCallback
import com.daycue.app.core.ui.callbacks.OnColorPickedCallback
import com.daycue.app.core.ui.callbacks.OnConfirmedCallback
import com.daycue.app.core.ui.screens.habits.list.ListHabitsBehavior
import com.daycue.app.core.ui.screens.habits.list.ListHabitsBehavior.Message.COULD_NOT_EXPORT
import com.daycue.app.core.ui.screens.habits.list.ListHabitsBehavior.Message.COULD_NOT_GENERATE_BUG_REPORT
import com.daycue.app.core.ui.screens.habits.list.ListHabitsBehavior.Message.DATABASE_REPAIRED
import com.daycue.app.core.ui.screens.habits.list.ListHabitsBehavior.Message.FILE_NOT_RECOGNIZED
import com.daycue.app.core.ui.screens.habits.list.ListHabitsBehavior.Message.IMPORT_FAILED
import com.daycue.app.core.ui.screens.habits.list.ListHabitsBehavior.Message.IMPORT_SUCCESSFUL
import com.daycue.app.core.ui.screens.habits.list.ListHabitsMenuBehavior
import com.daycue.app.core.ui.screens.habits.list.ListHabitsPresenter
import com.daycue.app.core.ui.screens.habits.list.ListHabitsSelectionMenuBehavior
import com.daycue.app.core.utils.MidnightTimer
import com.daycue.app.inject.ActivityContext
import com.daycue.app.inject.ActivityScope
import com.daycue.app.intents.IntentFactory
import com.daycue.app.tasks.ExportDBTaskFactory
import com.daycue.app.tasks.ImportDataTask
import com.daycue.app.tasks.ImportDataTaskFactory
import com.daycue.app.utils.ColorUtils
import com.daycue.app.utils.copyTo
import com.daycue.app.utils.currentTheme
import com.daycue.app.utils.dismissCurrentAndShow
import com.daycue.app.utils.restartWithFade
import com.daycue.app.utils.showMessage
import com.daycue.app.utils.showSendEmailScreen
import com.daycue.app.utils.showSendFileScreen
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

const val RESULT_IMPORT_DATA = 101
const val RESULT_EXPORT_CSV = 102
const val RESULT_EXPORT_DB = 103
const val RESULT_BUG_REPORT = 104
const val RESULT_REPAIR_DB = 105
const val REQUEST_OPEN_DOCUMENT = 106
const val REQUEST_SETTINGS = 107

@Inject
@ActivityScope
class ListHabitsScreen(
    @ActivityContext val context: Context,
    private val commandRunner: CommandRunner,
    private val midnightTimer: MidnightTimer,
    private val intentFactory: IntentFactory,
    private val themeSwitcher: ThemeSwitcher,
    private val adapter: HabitCardListAdapter,
    private val allHabits: HabitList,
    private val taskRunner: TaskRunner,
    private val exportDBFactory: ExportDBTaskFactory,
    private val importTaskFactory: ImportDataTaskFactory,
    private val colorPickerFactory: ColorPickerDialogFactory,
    private val behavior: Lazy<ListHabitsBehavior>,
    private val preferences: Preferences,
    private val rootView: Lazy<ListHabitsRootView>
) : CommandRunner.Listener,
    MidnightTimer.MidnightListener,
    ListHabitsBehavior.Screen,
    ListHabitsMenuBehavior.Screen,
    ListHabitsSelectionMenuBehavior.Screen {

    val activity = (context as AppCompatActivity)

    fun onAttached() {
        commandRunner.addListener(this)
        midnightTimer.addListener(this)
    }

    fun onDetached() {
        commandRunner.removeListener(this)
        midnightTimer.removeListener(this)
    }

    override fun refresh() {
        adapter.setState(
            ListHabitsPresenter.buildState(
                allHabits = allHabits,
                filter = adapter.filter,
                primaryOrder = adapter.primaryOrder,
                secondaryOrder = adapter.secondaryOrder,
                checkmarkCount = MAX_CHECKMARK_COUNT,
                theme = themeSwitcher.currentTheme!!
            )
        )
    }

    override fun atMidnight() {
        activity.runOnUiThread { refresh() }
    }

    override fun onCommandFinished(command: Command) {
        val msg = getExecuteString(command)
        if (msg != null) activity.showMessage(msg)
        refresh()
    }

    fun onResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            REQUEST_OPEN_DOCUMENT -> onOpenDocumentResult(resultCode, data)
            REQUEST_SETTINGS -> onSettingsResult(resultCode)
        }
    }

    private fun onOpenDocumentResult(resultCode: Int, data: Intent?) {
        if (data == null) return
        if (resultCode != Activity.RESULT_OK) return
        try {
            val inStream = activity.contentResolver.openInputStream(data.data!!)!!
            val cacheDir = activity.externalCacheDir
            val tempFile = File.createTempFile("import", "", cacheDir)
            inStream.copyTo(tempFile)
            onImportData(JavaUserFile(tempFile.toPath())) { tempFile.delete() }
        } catch (e: IOException) {
            activity.showMessage(activity.resources.getString(R.string.could_not_import))
            e.printStackTrace()
        }
    }

    private fun onSettingsResult(resultCode: Int) {
        when (resultCode) {
            RESULT_IMPORT_DATA -> showImportScreen()
            RESULT_EXPORT_CSV -> behavior.value.onExportCSV()
            RESULT_EXPORT_DB -> onExportDB()
            RESULT_BUG_REPORT -> behavior.value.onSendBugReport()
            RESULT_REPAIR_DB -> behavior.value.onRepairDB()
        }
    }

    override fun applyTheme() {
        themeSwitcher.apply()
        activity.restartWithFade(ListHabitsActivity::class.java)
    }

    override fun showAboutScreen() {
        val intent = intentFactory.startAboutActivity(activity)
        activity.startActivity(intent)
    }

    override fun showSelectHabitTypeDialog() {
        val dialog = HabitTypeDialog()
        dialog.show(activity.supportFragmentManager, "habitType")
    }

    override fun showDeleteConfirmationScreen(callback: OnConfirmedCallback, quantity: Int) {
        ConfirmDeleteDialog(activity, callback, quantity).dismissCurrentAndShow()
    }

    override fun showEditHabitsScreen(selected: List<Habit>) {
        val intent = intentFactory.startEditActivity(activity, selected[0])
        activity.startActivity(intent)
    }

    override fun showFAQScreen() {
        val intent = intentFactory.viewFAQ(activity)
        activity.startActivity(intent)
    }

    override fun showHabitScreen(habitId: Long) {
        val intent = intentFactory.startShowHabitActivity(activity, habitId)
        activity.startActivity(intent)
    }

    fun showImportScreen() {
        val intent = intentFactory.openDocument()
        activity.startActivityForResult(intent, REQUEST_OPEN_DOCUMENT)
    }

    override fun showIntroScreen() {
        // DayCue has no intro pages.
    }

    override fun showMessage(m: ListHabitsBehavior.Message) {
        activity.showMessage(
            activity.resources.getString(
                when (m) {
                    COULD_NOT_EXPORT -> R.string.could_not_export
                    IMPORT_SUCCESSFUL -> R.string.habits_imported
                    IMPORT_FAILED -> R.string.could_not_import
                    DATABASE_REPAIRED -> R.string.database_repaired
                    COULD_NOT_GENERATE_BUG_REPORT -> R.string.bug_report_failed
                    FILE_NOT_RECOGNIZED -> R.string.file_not_recognized
                }
            )
        )
    }

    override fun showSendBugReportToDeveloperScreen(log: String) {
        val to = R.string.bugReportTo
        val subject = R.string.bugReportSubject
        activity.showSendEmailScreen(to, subject, log)
    }

    override fun showSendFileScreen(filename: String) {
        activity.showSendFileScreen(filename)
    }

    override fun showConfetti(color: PaletteColor, x: Float, y: Float) {
        if (x == 0f && y == 0f) return
        if (preferences.isConfettiAnimationDisabled) return
        if (Settings.Global.getFloat(
                activity.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        ) {
            return
        }
        val baseColor = themeSwitcher.currentTheme!!.color(color).toInt()
        rootView.value.konfettiView.start(
            Party(
                speed = 0f,
                maxSpeed = 16f,
                damping = 0.9f,
                spread = 360,
                angle = 0,
                colors = listOf(
                    ColorUtils.changeHue(baseColor, 180f),
                    ColorUtils.changeHue(baseColor, 20f),
                    ColorUtils.changeHue(baseColor, -20f),
                    baseColor
                ),
                position = Position.Absolute(x, y),
                emitter = Emitter(duration = 25, TimeUnit.MILLISECONDS).max(25),
                timeToLive = 0
            )
        )
    }

    override fun showSettingsScreen() {
        val intent = intentFactory.startSettingsActivity(activity)
        activity.startActivityForResult(intent, REQUEST_SETTINGS)
    }

    override fun showColorPicker(defaultColor: PaletteColor, callback: OnColorPickedCallback) {
        val picker = colorPickerFactory.create(defaultColor, themeSwitcher.currentTheme!!)
        picker.setListener(callback)
        picker.dismissCurrentAndShow(activity.supportFragmentManager, "picker")
    }

    override fun showCategoryInput(current: String, onConfirmed: (String) -> Unit) {
        val fm = (context as AppCompatActivity).supportFragmentManager
        val dialog = CategoryDialog()
        dialog.arguments = Bundle().apply {
            putString("category", current)
        }
        dialog.onConfirmed = onConfirmed
        dialog.dismissCurrentAndShow(fm, "categoryDialog")
    }

    override fun showNumberPopup(
        value: Double,
        notes: String,
        callback: NumberPickerCallback
    ) {
        val fm = (context as AppCompatActivity).supportFragmentManager
        val dialog = NumberDialog()
        dialog.arguments = Bundle().apply {
            putDouble("value", value)
            putString("notes", notes)
        }
        dialog.onToggle = { v, n -> callback.onNumberPicked(v, n) }
        dialog.dismissCurrentAndShow(fm, "numberDialog")
    }

    override fun showCheckmarkPopup(
        selectedValue: Int,
        notes: String,
        color: PaletteColor,
        callback: CheckMarkDialogCallback
    ) {
        val theme = rootView.value.currentTheme()
        val fm = (context as AppCompatActivity).supportFragmentManager
        val dialog = CheckmarkDialog()
        dialog.arguments = Bundle().apply {
            putInt("color", theme.color(color).toInt())
            putInt("value", selectedValue)
            putString("notes", notes)
        }
        dialog.onToggle = { v, n -> callback.onNotesSaved(v, n) }
        dialog.dismissCurrentAndShow(fm, "checkmarkDialog")
    }

    private fun getExecuteString(command: Command): String? {
        when (command) {
            is ArchiveHabitsCommand -> {
                return activity.resources.getQuantityString(
                    R.plurals.toast_habits_archived,
                    command.selected.size
                )
            }

            is ChangeHabitColorCommand -> {
                return activity.resources.getQuantityString(
                    R.plurals.toast_habits_changed,
                    command.selected.size
                )
            }

            is CreateHabitCommand -> {
                return activity.resources.getString(R.string.toast_habit_created)
            }

            is DeleteHabitsCommand -> {
                return activity.resources.getQuantityString(
                    R.plurals.toast_habits_deleted,
                    command.selected.size
                )
            }

            is EditHabitCommand -> {
                return activity.resources.getQuantityString(R.plurals.toast_habits_changed, 1)
            }

            is UnarchiveHabitsCommand -> {
                return activity.resources.getQuantityString(
                    R.plurals.toast_habits_unarchived,
                    command.selected.size
                )
            }

            else -> return null
        }
    }

    private fun onImportData(file: com.daycue.platform.io.UserFile, onFinished: () -> Unit) {
        taskRunner.execute(
            importTaskFactory.create(file) { result ->
                when (result) {
                    ImportDataTask.SUCCESS -> {
                        refresh()
                        activity.showMessage(activity.resources.getString(R.string.habits_imported))
                    }

                    ImportDataTask.NOT_RECOGNIZED -> {
                        activity.showMessage(activity.resources.getString(R.string.file_not_recognized))
                    }

                    else -> {
                        activity.showMessage(activity.resources.getString(R.string.could_not_import))
                    }
                }
                onFinished()
            }
        )
    }

    private fun onExportDB() {
        taskRunner.execute(
            exportDBFactory.create { filename ->
                if (filename != null) {
                    activity.showSendFileScreen(filename)
                } else {
                    activity.showMessage(activity.resources.getString(R.string.could_not_export))
                }
            }
        )
    }
}
