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

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

/**
 * Whether the progressive blurs of the app chrome and of the calendar photos are enabled before the
 * user has touched the preference.
 *
 * The effect stays off on Android 16 (API 36) and lower, where it is expensive to render on
 * anything but a flagship, and is enabled from Android 17 onwards.
 */
@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.CINNAMON_BUN)
fun defaultProgressiveBlurEnabled(): Boolean =
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN
