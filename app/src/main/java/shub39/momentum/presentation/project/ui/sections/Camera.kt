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
package shub39.momentum.presentation.project.ui.sections

import android.app.Activity
import android.view.OrientationEventListener
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.SurfaceRequest
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.skydoves.landscapist.ImageOptions
import com.skydoves.landscapist.coil3.CoilImage
import shub39.momentum.R
import shub39.momentum.core.data_classes.CameraOptions
import shub39.momentum.core.data_classes.FlashMode
import shub39.momentum.presentation.MomentumPreviewWrapper

@Composable
fun Camera(
    surfaceRequest: SurfaceRequest?,
    cameraOptions: CameraOptions,
    cameraSelector: CameraSelector,
    lastImage: String?,
    onUpdateCameraOptions: (CameraOptions) -> Unit,
    onToggleCamera: () -> Unit,
    onTakePhoto: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isFrontCamera = cameraSelector == CameraSelector.DEFAULT_FRONT_CAMERA
    val rotation = rememberDeviceRotation()

    CameraContent(
        cameraOptions = cameraOptions,
        isFrontCamera = isFrontCamera,
        lastImage = lastImage,
        iconRotation = rotation,
        onUpdateCameraOptions = onUpdateCameraOptions,
        onToggleCamera = onToggleCamera,
        onTakePhoto = onTakePhoto,
        onNavigateBack = onNavigateBack,
        viewfinder = {
            surfaceRequest?.let { request ->
                CameraXViewfinder(
                    surfaceRequest = request,
                    modifier =
                        Modifier.fillMaxSize().graphicsLayer {
                            if (isFrontCamera) {
                                scaleX = -1f
                            }
                        },
                )
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun rememberDeviceRotation(): Float {
    val context = LocalContext.current
    val view = LocalView.current
    var rotation by remember { mutableFloatStateOf(0f) }

    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window ?: return@DisposableEffect onDispose {}
        val controller = WindowCompat.getInsetsController(window, view)

        controller.hide(
            WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars()
        )
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        val listener =
            object : OrientationEventListener(context) {
                override fun onOrientationChanged(orientation: Int) {
                    if (orientation == ORIENTATION_UNKNOWN) return
                    val newRotation =
                        when (orientation) {
                            !in 46..315 -> 0f
                            in 46..135 -> 270f
                            in 136..225 -> 180f
                            in 226..315 -> 90f
                            else -> 0f
                        }
                    if (rotation != newRotation) {
                        rotation = newRotation
                    }
                }
            }
        listener.enable()

        onDispose {
            controller.show(
                WindowInsetsCompat.Type.statusBars() or WindowInsetsCompat.Type.navigationBars()
            )
            listener.disable()
        }
    }

    val animatedRotation by animateFloatAsState(targetValue = rotation, label = "IconRotation")
    return animatedRotation
}

@Composable
internal fun CameraContent(
    cameraOptions: CameraOptions,
    isFrontCamera: Boolean,
    lastImage: String?,
    iconRotation: Float,
    onUpdateCameraOptions: (CameraOptions) -> Unit,
    onToggleCamera: () -> Unit,
    onTakePhoto: () -> Unit,
    onNavigateBack: () -> Unit,
    viewfinder: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) =
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(modifier = Modifier.fillMaxSize().widthIn(max = 700.dp)) {
            viewfinder()

            if (cameraOptions.showLastImage && lastImage != null) {
                CoilImage(
                    imageModel = { lastImage },
                    imageOptions = ImageOptions(contentScale = ContentScale.Crop),
                    modifier =
                        Modifier.fillMaxSize()
                            .alpha(0.4f)
                            .scale(scaleX = if (isFrontCamera) -1f else 1f, scaleY = 1f),
                )
            }

            // The guide grid is drawn by this node instead of adding a dedicated Canvas child.
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .then(if (cameraOptions.showGuides) Modifier.cameraGuides() else Modifier)
                        .systemBarsPadding()
            ) {
                CameraControlButton(
                    iconRes = R.drawable.nav_arrow_back,
                    contentDescription = "Back",
                    onClick = onNavigateBack,
                    modifier =
                        Modifier.padding(16.dp).align(Alignment.TopStart).graphicsLayer {
                            rotationZ = iconRotation
                        },
                )

                CameraBottomBar(
                    cameraOptions = cameraOptions,
                    isFrontCamera = isFrontCamera,
                    lastImage = lastImage,
                    iconRotation = iconRotation,
                    onUpdateCameraOptions = onUpdateCameraOptions,
                    onToggleCamera = onToggleCamera,
                    onTakePhoto = onTakePhoto,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }
    }

@Composable
private fun CameraBottomBar(
    cameraOptions: CameraOptions,
    isFrontCamera: Boolean,
    lastImage: String?,
    iconRotation: Float,
    onUpdateCameraOptions: (CameraOptions) -> Unit,
    onToggleCamera: () -> Unit,
    onTakePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        LastImageThumbnail(
            lastImage = lastImage,
            showLastImage = cameraOptions.showLastImage,
            onClick = {
                onUpdateCameraOptions(
                    cameraOptions.copy(showLastImage = !cameraOptions.showLastImage)
                )
            },
            modifier = Modifier.graphicsLayer { rotationZ = iconRotation },
        )

        CameraShutterButton(
            onClick = onTakePhoto,
            modifier = Modifier.graphicsLayer { rotationZ = iconRotation },
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CameraControlButton(
                iconRes = cameraOptions.flashMode.iconRes,
                contentDescription = "Toggle flash",
                onClick = {
                    onUpdateCameraOptions(
                        cameraOptions.copy(flashMode = cameraOptions.flashMode.next())
                    )
                },
                enabled = !isFrontCamera,
                highlighted = cameraOptions.flashMode != FlashMode.OFF,
                modifier = Modifier.graphicsLayer { rotationZ = iconRotation },
            )

            CameraControlButton(
                iconRes = R.drawable.rounded_grid,
                contentDescription = "Toggle grid",
                onClick = {
                    onUpdateCameraOptions(
                        cameraOptions.copy(showGuides = !cameraOptions.showGuides)
                    )
                },
                highlighted = cameraOptions.showGuides,
                modifier = Modifier.graphicsLayer { rotationZ = iconRotation },
            )

            CameraControlButton(
                iconRes = R.drawable.sync,
                contentDescription = "Switch camera",
                onClick = onToggleCamera,
                modifier = Modifier.graphicsLayer { rotationZ = iconRotation },
            )
        }
    }
}

@Composable
private fun LastImageThumbnail(
    lastImage: String?,
    showLastImage: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f))
                .border(2.dp, Color.White, CircleShape)
                .clickable(
                    enabled = lastImage != null,
                    onClickLabel = "Toggle last image overlay",
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        if (lastImage != null) {
            CoilImage(
                imageModel = { lastImage },
                imageOptions = ImageOptions(contentScale = ContentScale.Crop),
                modifier = Modifier.fillMaxSize().alpha(if (showLastImage) 1f else 0.5f),
            )
        } else {
            Icon(
                painter = painterResource(R.drawable.show_last_image),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun CameraShutterButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .size(72.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .border(3.dp, Color.White, CircleShape)
                .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White, CircleShape))
    }
}

@Composable
private fun CameraControlButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    highlighted: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(44.dp).background(Color.Black.copy(alpha = 0.35f), CircleShape),
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint =
                Color.White.copy(
                    alpha =
                        when {
                            !enabled -> 0.35f
                            highlighted -> 1f
                            else -> 0.6f
                        }
                ),
            modifier = Modifier.size(22.dp),
        )
    }
}

private val FlashMode.iconRes: Int
    get() =
        when (this) {
            FlashMode.OFF -> R.drawable.flash_off
            FlashMode.AUTO -> R.drawable.flash_auto
            FlashMode.ON -> R.drawable.flash_on
        }

private fun FlashMode.next(): FlashMode =
    when (this) {
        FlashMode.OFF -> FlashMode.AUTO
        FlashMode.AUTO -> FlashMode.ON
        FlashMode.ON -> FlashMode.OFF
    }

/** Static guidelines, drawn on an existing node and cached per size change. */
private fun Modifier.cameraGuides(): Modifier = drawWithCache {
    val color = Color.White.copy(alpha = 0.5f)
    val strokeWidth = 1.dp.toPx()

    onDrawBehind {
        val width = size.width
        val height = size.height

        drawLine(color, Offset(width / 3, 0f), Offset(width / 3, height), strokeWidth)
        drawLine(color, Offset(2 * width / 3, 0f), Offset(2 * width / 3, height), strokeWidth)

        drawLine(color, Offset(0f, height / 3), Offset(width, height / 3), strokeWidth)
        drawLine(color, Offset(0f, 2 * height / 3), Offset(width, 2 * height / 3), strokeWidth)
    }
}

@PreviewWrapper(MomentumPreviewWrapper::class)
@PreviewScreenSizes
@Composable
private fun Preview() {
    CameraContent(
        cameraOptions = CameraOptions(showGuides = true, flashMode = FlashMode.ON),
        isFrontCamera = false,
        lastImage = "",
        iconRotation = 0f,
        onUpdateCameraOptions = {},
        onToggleCamera = {},
        onTakePhoto = {},
        onNavigateBack = {},
        viewfinder = { Box(modifier = Modifier.fillMaxSize().background(Color.Black)) },
    )
}
