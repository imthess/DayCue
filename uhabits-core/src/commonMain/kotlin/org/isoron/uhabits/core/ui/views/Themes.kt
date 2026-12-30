/*
 * Copyright (C) 2016-2025 Álinson Santos Xavier <git@axavier.org>
 *
 * This file is part of Loop Habit Tracker.
 *
 * Loop Habit Tracker is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by the
 * Free Software Foundation, either version 3 of the License, or (at your
 * option) any later version.
 *
 * Loop Habit Tracker is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for
 * more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <http://www.gnu.org/licenses/>.
 */

package org.isoron.uhabits.core.ui.views

import org.isoron.platform.gui.Color
import org.isoron.uhabits.core.models.PaletteColor

abstract class Theme {
    open val appBackgroundColor = Color(0xf4f4f4)
    open val cardBackgroundColor = Color(0xFAFAFA)
    open val headerBackgroundColor = Color(0xeeeeee)
    open val headerBorderColor = Color(0xcccccc)
    open val headerTextColor = Color(0x9E9E9E)
    open val highContrastTextColor = Color(0x202020)
    open val itemBackgroundColor = Color(0xffffff)
    open val lowContrastTextColor = Color(0xe0e0e0)
    open val mediumContrastTextColor = Color(0x9E9E9E)
    open val statusBarBackgroundColor = Color(0x333333)
    open val toolbarBackgroundColor = Color(0xf4f4f4)
    open val toolbarColor = Color(0xffffff)

    fun color(paletteColor: PaletteColor): Color {
        return color(paletteColor.paletteIndex)
    }

    open fun color(paletteIndex: Int): Color {
        return when (paletteIndex) {
            0 -> Color(0xD32F2F)
            1 -> Color(0xE64A19)
            2 -> Color(0xF57C00)
            3 -> Color(0xFF8F00)
            4 -> Color(0xF9A825)
            5 -> Color(0xAFB42B)
            6 -> Color(0x7CB342)
            7 -> Color(0x388E3C)
            8 -> Color(0x00897B)
            9 -> Color(0x00ACC1)
            10 -> Color(0x039BE5)
            11 -> Color(0x1976D2)
            12 -> Color(0x303F9F)
            13 -> Color(0x5E35B1)
            14 -> Color(0x8E24AA)
            15 -> Color(0xD81B60)
            16 -> Color(0x5D4037)
            17 -> Color(0x424242)
            18 -> Color(0x757575)
            19 -> Color(0x9E9E9E)
            20 -> Color(0xC62828)
            21 -> Color(0x00695C)
            22 -> Color(0x4527A0)
            23 -> Color(0xAD1457)
            24 -> Color(0x2E7D32)
            25 -> Color(0x0277BD)
            26 -> Color(0x827717)
            27 -> Color(0xBF360C)
            in 28..147 -> Color(DAYCUE_GRID[paletteIndex - 28])
            in 0x1000000..0x1FFFFFF -> Color(paletteIndex - 0x1000000)
            else -> Color(0x000000)
        }
    }

    val checkmarkButtonSize = 48.0
    val smallTextSize = 10.0
    val regularTextSize = 17.0
}

open class LightTheme : Theme()

open class DarkTheme : Theme() {
    override val appBackgroundColor = Color(0x212121)
    override val cardBackgroundColor = Color(0x303030)
    override val headerBackgroundColor = Color(0x212121)
    override val headerBorderColor = Color(0xcccccc)
    override val headerTextColor = Color(0x9E9E9E)
    override val highContrastTextColor = Color(0xF5F5F5)
    override val itemBackgroundColor = Color(0xffffff)
    override val lowContrastTextColor = Color(0x424242)
    override val mediumContrastTextColor = Color(0x9E9E9E)
    override val statusBarBackgroundColor = Color(0x333333)
    override val toolbarBackgroundColor = Color(0xf4f4f4)
    override val toolbarColor = Color(0xffffff)

    override fun color(paletteIndex: Int): Color {
        return when (paletteIndex) {
            0 -> Color(0xEF9A9A)
            1 -> Color(0xFFAB91)
            2 -> Color(0xFFCC80)
            3 -> Color(0xFFECB3)
            4 -> Color(0xFFF59D)
            5 -> Color(0xE6EE9C)
            6 -> Color(0xC5E1A5)
            7 -> Color(0x69F0AE)
            8 -> Color(0x80CBC4)
            9 -> Color(0x80DEEA)
            10 -> Color(0x81D4FA)
            11 -> Color(0x64B5F6)
            12 -> Color(0x9FA8DA)
            13 -> Color(0xB39DDB)
            14 -> Color(0xCE93D8)
            15 -> Color(0xF48FB1)
            16 -> Color(0xBCAAA4)
            17 -> Color(0xF5F5F5)
            18 -> Color(0xE0E0E0)
            19 -> Color(0x9E9E9E)
            20 -> Color(0xFF5252)
            21 -> Color(0x1DE9B6)
            22 -> Color(0x7C4DFF)
            23 -> Color(0xFF4081)
            24 -> Color(0x76FF03)
            25 -> Color(0x40C4FF)
            26 -> Color(0xEEFF41)
            27 -> Color(0xFF6E40)
            in 28..147 -> Color(DAYCUE_GRID[paletteIndex - 28])
            in 0x1000000..0x1FFFFFF -> Color(paletteIndex - 0x1000000)
            else -> Color(0xFFFFFF)
        }
    }
}

class PureBlackTheme : DarkTheme() {
    override val appBackgroundColor = Color(0x000000)
    override val cardBackgroundColor = Color(0x000000)
    override val lowContrastTextColor = Color(0x212121)
}

class WidgetTheme : LightTheme() {
    override val cardBackgroundColor = Color.TRANSPARENT
    override val highContrastTextColor = Color.WHITE
    override val mediumContrastTextColor = Color.WHITE.withAlpha(0.50)
    override val lowContrastTextColor = Color.WHITE.withAlpha(0.10)

    override fun color(paletteIndex: Int): Color {
        return when (paletteIndex) {
            0 -> Color(0xD32F2F)
            1 -> Color(0xE64A19)
            2 -> Color(0xF57C00)
            3 -> Color(0xFF8F00)
            4 -> Color(0xF9A825)
            5 -> Color(0xAFB42B)
            6 -> Color(0x7CB342)
            7 -> Color(0x388E3C)
            8 -> Color(0x00897B)
            9 -> Color(0x00ACC1)
            10 -> Color(0x039BE5)
            11 -> Color(0x1976D2)
            12 -> Color(0x6275f0)
            13 -> Color(0x5E35B1)
            14 -> Color(0x8E24AA)
            15 -> Color(0xD81B60)
            16 -> Color(0x5D4037)
            17 -> Color(0x757575)
            18 -> Color(0x757575)
            19 -> Color(0x9E9E9E)
            20 -> Color(0xC62828)
            21 -> Color(0x00695C)
            22 -> Color(0x4527A0)
            23 -> Color(0xAD1457)
            24 -> Color(0x2E7D32)
            25 -> Color(0x0277BD)
            26 -> Color(0x827717)
            27 -> Color(0xBF360C)
            in 28..147 -> Color(DAYCUE_GRID[paletteIndex - 28])
            in 0x1000000..0x1FFFFFF -> Color(paletteIndex - 0x1000000)
            else -> Color(0x000000)
        }
    }
}

private val DAYCUE_GRID = intArrayOf(0xFFFFFF,0xEBEBEB,0xD6D6D6,0xC2C2C2,0xADADAD,0x999999,0x858585,0x707070,0x5C5C5C,0x474747,0x333333,0x000000,0x003947,0x001A47,0x130047,0x320047,0x47001A,0x470B00,0x471A00,0x472D00,0x473700,0x474500,0x404700,0x1E4700,0x00566B,0x00276B,0x1D006B,0x4B006B,0x6B0027,0x6B1000,0x6B2700,0x6B4400,0x6B5200,0x6B6800,0x606B00,0x2D6B00,0x00728F,0x00348F,0x26008F,0x64008F,0x8F0034,0x8F1500,0x8F3400,0x8F5A00,0x8F6D00,0x8F8A00,0x818F00,0x3B8F00,0x008FB2,0x0041B2,0x3000B2,0x7D00B2,0xB20041,0xB21B00,0xB24100,0xB27100,0xB28900,0xB2AD00,0xA1B200,0x4AB200,0x00ADD9,0x004FD9,0x3A00D9,0x9800D9,0xD9004F,0xD92100,0xD94F00,0xD98900,0xD9A600,0xD9D200,0xC3D900,0x5AD900,0x00CCFF,0x005EFF,0x4400FF,0xB300FF,0xFF005E,0xFF2600,0xFF5E00,0xFFA200,0xFFC300,0xFFF700,0xE6FF00,0x6AFF00,0x40D9FF,0x4086FF,0x7340FF,0xC640FF,0xFF4086,0xFF5C40,0xFF8640,0xFFB940,0xFFD240,0xFFF940,0xECFF40,0x8FFF40,0x73E3FF,0x73A6FF,0x9873FF,0xD573FF,0xFF73A6,0xFF8873,0xFFA673,0xFFCC73,0xFFDE73,0xFFFA73,0xF1FF73,0xADFF73,0xB8F1FF,0xB8D2FF,0xCBB8FF,0xEAB8FF,0xFFB8D2,0xFFC2B8,0xFFD2B8,0xFFE5B8,0xFFEEB8,0xFFFDB8,0xF8FFB8,0xD5FFB8)
