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
import androidx.core.content.ContextCompat
import me.tatarka.inject.annotations.Inject
import com.daycue.app.inject.AppContext
import com.daycue.app.utils.FileUtils
import java.io.File

@Inject
class AndroidDirFinder(@param:AppContext private val context: Context) {
    fun getFilesDir(relativePath: String): File? {
        return FileUtils.getDir(
            ContextCompat.getExternalFilesDirs(context, null),
            relativePath
        )
    }
}
