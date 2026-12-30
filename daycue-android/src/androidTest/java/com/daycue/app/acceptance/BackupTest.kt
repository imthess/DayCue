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

package com.daycue.app.acceptance

import androidx.test.filters.LargeTest
import com.daycue.app.BaseUserInterfaceTest
import com.daycue.app.acceptance.steps.CommonSteps.clickText
import com.daycue.app.acceptance.steps.CommonSteps.launchApp
import com.daycue.app.acceptance.steps.CommonSteps.longClickText
import com.daycue.app.acceptance.steps.CommonSteps.verifyDisplaysText
import com.daycue.app.acceptance.steps.CommonSteps.verifyDoesNotDisplayText
import com.daycue.app.acceptance.steps.ListHabitsSteps.MenuItem.DELETE
import com.daycue.app.acceptance.steps.ListHabitsSteps.clickMenu
import com.daycue.app.acceptance.steps.clearBackupFolder
import com.daycue.app.acceptance.steps.clearDownloadFolder
import com.daycue.app.acceptance.steps.clearPublicBackupFolderSelection
import com.daycue.app.acceptance.steps.copyBackupToDownloadFolder
import com.daycue.app.acceptance.steps.exportFullBackup
import com.daycue.app.acceptance.steps.importBackupFromDownloadFolder
import com.daycue.app.acceptance.steps.selectPublicBackupFolder
import com.daycue.app.acceptance.steps.verifyBackupInDownloadFolder
import org.junit.Test

@LargeTest
class BackupTest : BaseUserInterfaceTest() {
    @Test
    fun shouldExportAndImportBackup() {
        launchApp()
        clearDownloadFolder()
        clearBackupFolder()
        exportFullBackup()
        copyBackupToDownloadFolder()
        longClickText("Wake up early")
        clickMenu(DELETE)
        clickText("Yes")
        verifyDoesNotDisplayText("Wake up early")
        importBackupFromDownloadFolder()
        verifyDisplaysText("Wake up early")
    }

    @Test
    fun shouldExportBackupToPublicFolder() {
        launchApp()
        clearDownloadFolder()
        clearBackupFolder()
        selectPublicBackupFolder()
        exportFullBackup()
        verifyBackupInDownloadFolder()
        clearPublicBackupFolderSelection()
    }
}
