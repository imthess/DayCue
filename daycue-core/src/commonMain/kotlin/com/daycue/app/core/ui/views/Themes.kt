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

package com.daycue.app.core.ui.views

import com.daycue.platform.gui.Color
import com.daycue.app.core.models.PaletteColor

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

private val DAYCUE_GRID = intArrayOf(0xFFFFFF,0xEBEBEB,0xD6D6D6,0xC2C2C2,0xADADAD,0x999999,0x858585,0x707070,0x5C5C5C,0x474747,0x333333,0x000000,0x00374C,0x001D57,0x13043B,0x2E053D,0x3D061B,0x600500,0x581C02,0x5A3200,0x543E02,0x656100,0x515407,0x273C11,0x024C65,0x012F7C,0x180B50,0x450C59,0x541029,0x841001,0x7B2901,0x7A4A00,0x7A5801,0x8D8602,0x70760C,0x38571B,0x026F8E,0x0241AA,0x2E0879,0x60187E,0x7C183C,0xB41A00,0xAB3F00,0xA96800,0xA77A03,0xC4BC02,0x9BA510,0x4D7A25,0x028BB5,0x0155D9,0x391994,0x7A229D,0x992450,0xE42304,0xDA5100,0xD48202,0xD29D03,0xF6EC00,0xC5D01A,0x669D35,0x01A2D8,0x0062FE,0x4D21B2,0x982BBC,0xBA2C5C,0xFE3F15,0xFE6A00,0xFFAB02,0xFCC602,0xFFFB40,0xD9EC38,0x76BA3F,0x02C7FC,0x3788FD,0x5E2FED,0xBE37F5,0xE73A7C,0xFF6253,0xFF8645,0xFFB53C,0xFFCB39,0xFEF76B,0xE4EE67,0x97D361,0x51D7FC,0x74A7FF,0x884EFB,0xD257FF,0xF0719E,0xFF8B82,0xFEA57D,0xFEC777,0xFDD978,0xFEF993,0xECF08F,0xB1DC8A,0x93E3FC,0xA7C6FD,0xAF8DFE,0xE192FF,0xF4A4C1,0xFEB5AE,0xFEC5A8,0xFDD9A7,0xFDE5A9,0xFFFCB9,0xF2F7B5,0xCDE8B5,0xCBF0FF,0xD3E1FE,0xD8CAFF,0xEFCAFE,0xF9D3E0,0xFEDBD9,0xFEE2D6,0xFEECD4,0xFFF1D6,0xFEFADD,0xF5FADC,0xDEEED4)
