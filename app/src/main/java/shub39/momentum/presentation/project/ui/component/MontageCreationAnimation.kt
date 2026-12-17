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
package shub39.momentum.presentation.project.ui.component

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import shub39.momentum.R
import shub39.momentum.core.data_classes.Theme
import shub39.momentum.core.enums.AppTheme
import shub39.momentum.presentation.shared.MomentumTheme
import shub39.momentum.presentation.shared.flexFontRounded

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MontageCreationAnimation(progress: Float, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "transfer")

    // Hold the animated value as a State: every read below happens inside a Layout/Draw lambda,
    // so the animation no longer recomposes this subtree on every frame.
    val travelProgress =
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 2000, easing = EaseInOut),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "travel",
        )

    // The pulse targets only change when the threshold is crossed, so these derived states
    // invalidate composition twice per cycle instead of once per frame.
    val sourcePulseTarget = remember {
        derivedStateOf { if (travelProgress.value < 0.2f) 1.15f else 1f }
    }
    val targetPulseTarget = remember {
        derivedStateOf { if (travelProgress.value > 0.8f) 1.15f else 1f }
    }

    // 🔥 Pulse triggers
    val sourcePulse by
        animateFloatAsState(
            targetValue = sourcePulseTarget.value,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "sourcePulse",
        )

    val targetPulse by
        animateFloatAsState(
            targetValue = targetPulseTarget.value,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "targetPulse",
        )

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(horizontal = 32.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            // 🚀 Moving element: the offset is resolved in the Layout phase, scale and alpha in
            // the Draw phase, so neither phase change touches Composition.
            Box(
                modifier =
                    Modifier.offset {
                            IntOffset(
                                x = lerp(-120f, 120f, travelProgress.value).dp.roundToPx(),
                                y = 0,
                            )
                        }
                        .graphicsLayer {
                            val p = travelProgress.value

                            val scale =
                                when {
                                    p < 0.2f -> lerp(0.6f, 1f, p / 0.2f)
                                    p > 0.8f -> lerp(1f, 0.6f, (p - 0.8f) / 0.2f)
                                    else -> 1f
                                }

                            val alpha =
                                when {
                                    p < 0.1f -> lerp(0f, 1f, p / 0.1f)
                                    p > 0.9f -> lerp(1f, 0f, (p - 0.9f) / 0.1f)
                                    else -> 1f
                                }

                            this.scaleX = scale
                            this.scaleY = scale
                            this.alpha = alpha
                        }
                        .size(36.dp)
                        .clip(MaterialShapes.Pill.toShape())
                        .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.image),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }

            // 🧱 Containers (Row now)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {

                // ⬅️ SOURCE
                Box(
                    modifier =
                        Modifier.graphicsLayer {
                                val s = sourcePulse
                                scaleX = s
                                scaleY = s
                            }
                            .size(100.dp)
                            .clip(MaterialShapes.Cookie12Sided.toShape())
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.photo_library),
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        contentDescription = null,
                        modifier = Modifier.size(50.dp),
                    )
                }

                // ➡️ TARGET
                Box(
                    modifier =
                        Modifier.graphicsLayer {
                                val s = targetPulse
                                scaleX = s
                                scaleY = s
                            }
                            .size(120.dp)
                            .clip(MaterialShapes.SoftBurst.toShape())
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.play),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                    )
                }
            }
        }

        LinearWavyProgressIndicator(
            progress = { progress },
            modifier = Modifier.padding(top = 32.dp).fillMaxWidth(),
        )

        Text(
            text = stringResource(R.string.processing_images),
            style = MaterialTheme.typography.titleLarge.copy(fontFamily = flexFontRounded()),
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            while (progress <= 1) {
                delay(100)
                progress += 0.01f
            }
            delay(1000)
            progress = 0f
            delay(500)
        }
    }

    MomentumTheme(theme = Theme(appTheme = AppTheme.DARK)) {
        Surface(modifier = Modifier.fillMaxSize()) { MontageCreationAnimation(progress = progress) }
    }
}
