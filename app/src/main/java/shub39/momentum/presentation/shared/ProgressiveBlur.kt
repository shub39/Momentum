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

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import shub39.momentum.core.data_classes.defaultProgressiveBlurEnabled

/** Can this device render a spatially varying (progressive) blur? Needs Android 13 and above. */
@ChecksSdkIntAtLeast(api = Build.VERSION_CODES.TIRAMISU)
fun progressiveBlurPossible(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * Whether the progressive blurs of the app are enabled. Provided by [MomentumTheme] from the user
 * preference, so every page level scroll container and every photo picks it up without being told
 * explicitly.
 */
val LocalProgressiveBlurEnabled = staticCompositionLocalOf { defaultProgressiveBlurEnabled() }

/**
 * Vertical progressive blur that softens the bottom of a photo, transparent at the top and
 * [endRadius] strong at the bottom.
 *
 * Resolve this **once** in the parent of a lazy layout and apply the returned modifier inside the
 * items. A composable modifier factory is never skipped and re-reads [LocalProgressiveBlurEnabled]
 * at every call site, which made every blurred calendar cell pay a CompositionLocal lookup and a
 * spec allocation on each recomposition.
 *
 * Returns `null` when the user turned the blur off or the platform cannot render it.
 */
@Composable
fun rememberPhotoEdgeBlurSpec(endRadius: Dp): BlurRadiusSpec? {
    if (!progressiveBlurPossible() || !LocalProgressiveBlurEnabled.current) return null

    return remember(endRadius) {
        BlurRadiusSpec.verticalGradient(startRadius = 0.dp, endRadius = endRadius)
    }
}

/** Resolves the uniform photo blur radius once; `null` when the blur is disabled. */
@Composable
fun rememberPhotoBlurRadius(radius: Dp): Dp? =
    if (LocalProgressiveBlurEnabled.current) radius else null

/**
 * Applies a pre-resolved progressive edge blur. [Modifier.blur] already installs its own render
 * effect node, so this adds no node of its own to the layout tree.
 */
fun Modifier.photoEdgeBlur(spec: BlurRadiusSpec?): Modifier =
    if (spec == null) this else blur(blurRadiusSpec = spec)

/** Applies a pre-resolved uniform photo blur. A no-op when [radius] is `null`. */
fun Modifier.photoBlur(radius: Dp?): Modifier = if (radius == null) this else blur(radius)
