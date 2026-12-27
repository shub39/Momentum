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
package shub39.momentum.presentation.shared

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import shub39.momentum.navigation.LocalWindowSizeClass
import shub39.momentum.navigation.WindowSize.Companion.isCompact

/** Standard gap between page content and the window edges. */
private val PageEdge: Dp = 16.dp

/**
 * Extra top space that keeps the first item clear of the transparent top bar on compact windows.
 */
@Composable fun appBarClearance(): Dp = if (LocalWindowSizeClass.current.isCompact()) 6.dp else 0.dp

@Composable
fun pagePadding(extraBottom: Dp = 0.dp): PaddingValues =
    PaddingValues(
        start = PageEdge,
        end = PageEdge,
        top = PageEdge + appBarClearance(),
        bottom = PageEdge + extraBottom,
    )

/** Adds [pagePadding] on top of the padding handed over by `Scaffold`. */
@Composable
fun pageContentPadding(scaffoldPadding: PaddingValues, extraBottom: Dp = 0.dp): PaddingValues {
    val direction = LocalLayoutDirection.current
    val page = pagePadding(extraBottom)

    return PaddingValues(
        start =
            scaffoldPadding.calculateStartPadding(direction) +
                page.calculateStartPadding(direction),
        end = scaffoldPadding.calculateEndPadding(direction) + page.calculateEndPadding(direction),
        top = scaffoldPadding.calculateTopPadding() + page.calculateTopPadding(),
        bottom = scaffoldPadding.calculateBottomPadding() + page.calculateBottomPadding(),
    )
}
