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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import shub39.momentum.R
import shub39.momentum.core.data_classes.PlayerAction
import shub39.momentum.core.enums.VideoAction

@Composable
fun VideoPlayer(
    exoPlayer: ExoPlayer,
    onPlayerAction: (PlayerAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isPlaying by remember { mutableStateOf(true) }
    var showControls by remember { mutableStateOf(false) }

    val sliderState = rememberSliderState(value = 0f)

    // Drive the slider straight from the polling loop. Keeping the position in Composition state
    // recomposed the whole player twice a second, and re-keying a LaunchedEffect on it cancelled
    // and relaunched a coroutine on every tick.
    LaunchedEffect(exoPlayer) {
        delay(300.milliseconds)
        onPlayerAction(PlayerAction(action = VideoAction.PLAY))
        while (isActive) {
            val total = exoPlayer.duration
            if (total > 0) {
                sliderState.value = (exoPlayer.currentPosition.toFloat() / total).coerceIn(0f, 1f)
            }
            delay(500.milliseconds)
        }
    }

    // Auto-hide controls
    LaunchedEffect(showControls) {
        if (showControls) {
            delay(3000.milliseconds)
            showControls = false
        }
    }

    Box(modifier = modifier.clickable { showControls = true }) {
        PlayerSurface(
            player = exoPlayer,
            modifier = Modifier.fillMaxSize(),
            surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
        )

        AnimatedVisibility(visible = showControls, enter = fadeIn(), exit = fadeOut()) {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))

            Row(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledIconButton(
                    onClick = {
                        if (exoPlayer.isPlaying) {
                            onPlayerAction(PlayerAction(action = VideoAction.PAUSE))
                            isPlaying = false
                        } else {
                            onPlayerAction(PlayerAction(action = VideoAction.PLAY))
                            isPlaying = true
                        }
                        showControls = true
                    }
                ) {
                    Icon(
                        painter =
                            painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = null,
                    )
                }

                Slider(
                    state = sliderState,
                    onValueChange = { sliderValue ->
                        sliderState.value = sliderValue

                        val total = exoPlayer.duration
                        if (total > 0) {
                            onPlayerAction(
                                PlayerAction(
                                    action = VideoAction.SEEK,
                                    data = (sliderValue * total).toLong(),
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
