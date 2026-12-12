/*
 * Copyright (C) 2026  Shubham Gorai
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package shub39.momentum.core.data_classes

import androidx.compose.ui.graphics.Color
import shub39.momentum.core.enums.AppTheme
import shub39.momentum.core.enums.Fonts
import shub39.momentum.core.enums.PaletteStyle

/**
 * @property appTheme light, dark or follow the system.
 * @property isAmoled pure black surfaces.
 * @property paletteStyle MaterialKolor palette generated from [seedColor].
 * @property isMaterialYou whether the wallpaper derived Material You scheme is used.
 * @property seedColor seed of the generated palette.
 * @property font the app typography.
 * @property isProgressiveBlurEnabled whether the progressive blurs of the app chrome and of the
 *   calendar photos are drawn. Defaults to the platform default.
 */
data class Theme(
    val appTheme: AppTheme = AppTheme.SYSTEM,
    val isAmoled: Boolean = false,
    val paletteStyle: PaletteStyle = PaletteStyle.EXPRESSIVE,
    val isMaterialYou: Boolean = false,
    val seedColor: Color = Color.Blue,
    val font: Fonts = Fonts.FIGTREE,
    val isProgressiveBlurEnabled: Boolean = defaultProgressiveBlurEnabled(),
)
