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

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.skydoves.landscapist.ImageOptions
import com.skydoves.landscapist.coil3.CoilImage
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.toAndroidUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import shub39.momentum.R
import shub39.momentum.core.data_classes.Day
import shub39.momentum.core.data_classes.FaceData
import shub39.momentum.core.data_classes.isValid

@Composable
internal fun DayInfoImage(
    day: Day?,
    imageFile: PlatformFile,
    highlightFace: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val zoomProgress by
        animateFloatAsState(
            targetValue = if (highlightFace && day?.faceData.isValid()) 1f else 0f,
            animationSpec = tween(durationMillis = 500),
            label = "faceZoom",
        )

    val showFaceOverlay by remember { computedStateOf { zoomProgress > 0.01f } }

    val originalBitmapState =
        produceState<Bitmap?>(initialValue = null, imageFile) {
            value =
                withContext(Dispatchers.IO) {
                    runCatching {
                            val uri = imageFile.toAndroidUri()
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                BitmapFactory.decodeStream(stream)
                            }
                        }
                        .getOrNull()
                }
        }
    val originalBitmap = originalBitmapState.value

    val croppedFaceBitmapState =
        produceState<Bitmap?>(initialValue = null, originalBitmap, day?.faceData) {
            val source = originalBitmap
            val faceData = day?.faceData

            if (source == null || faceData == null || !faceData.isValid()) {
                value = null
                return@produceState
            }

            value =
                withContext(Dispatchers.Default) {
                    val faceWidth = faceData.right - faceData.left
                    val faceHeight = faceData.bottom - faceData.top
                    val padding = (maxOf(faceWidth, faceHeight) * 0.5f).toInt()

                    val cropLeft = (faceData.left - padding).coerceAtLeast(0)
                    val cropTop = (faceData.top - padding).coerceAtLeast(0)
                    val cropRight = (faceData.right + padding).coerceAtMost(source.width)
                    val cropBottom = (faceData.bottom + padding).coerceAtMost(source.height)

                    val cropWidth = cropRight - cropLeft
                    val cropHeight = cropBottom - cropTop

                    Bitmap.createBitmap(source, cropLeft, cropTop, cropWidth, cropHeight)
                }
        }
    val croppedFaceBitmap = croppedFaceBitmapState.value

    val croppedFaceImage = remember(croppedFaceBitmap) { croppedFaceBitmap?.asImageBitmap() }

    CoilImage(
        imageModel = { imageFile.toAndroidUri() },
        loading = { LoadingIndicator() },
        success = { _, painter ->
            Box(
                modifier = modifier.fillMaxWidth().clip(MaterialTheme.shapes.large),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painter,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = 1f - zoomProgress },
                    contentScale = ContentScale.Fit,
                )

                if (
                    croppedFaceBitmap != null && croppedFaceImage != null && day?.faceData.isValid()
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            bitmap = croppedFaceImage,
                            contentDescription = null,
                            modifier =
                                Modifier.fillMaxWidth().graphicsLayer { alpha = zoomProgress },
                            contentScale = ContentScale.Fit,
                        )

                        if (showFaceOverlay) {
                            FaceBoundingBox(
                                faceData = day?.faceData!!,
                                croppedFaceBitmap = croppedFaceBitmap,
                                zoomProgress = zoomProgress,
                            )
                        }
                    }
                }
            }
        },
        failure = {
            Column(
                modifier = Modifier.size(300.dp).padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painter = painterResource(R.drawable.warning),
                    contentDescription = "Placeholder",
                    modifier = Modifier.size(100.dp),
                )

                Text(
                    text = stringResource(R.string.select_another_image),
                    textAlign = TextAlign.Center,
                )
            }
        },
        previewPlaceholder = painterResource(R.drawable.ic_launcher_foreground),
        modifier = Modifier.fillMaxWidth(),
        imageOptions = ImageOptions(contentScale = ContentScale.Fit),
    )
}

@Composable
private fun BoxScope.FaceBoundingBox(
    faceData: FaceData,
    croppedFaceBitmap: Bitmap,
    zoomProgress: Float,
) {
    Canvas(modifier = Modifier.matchParentSize()) {
        val faceWidth = faceData.right - faceData.left
        val faceHeight = faceData.bottom - faceData.top
        val padding = (maxOf(faceWidth, faceHeight) * 0.5f).toInt()

        val cropLeft = (faceData.left - padding).coerceAtLeast(0)
        val cropTop = (faceData.top - padding).coerceAtLeast(0)

        val faceLeftInCrop = faceData.left - cropLeft
        val faceTopInCrop = faceData.top - cropTop
        val faceRightInCrop = faceData.right - cropLeft
        val faceBottomInCrop = faceData.bottom - cropTop

        val bitmapWidth = croppedFaceBitmap.width.toFloat()
        val bitmapHeight = croppedFaceBitmap.height.toFloat()

        val scale = minOf(size.width / bitmapWidth, size.height / bitmapHeight)

        val offsetX = (size.width - bitmapWidth * scale) / 2f
        val offsetY = (size.height - bitmapHeight * scale) / 2f

        val canvasFaceLeft = faceLeftInCrop * scale + offsetX
        val canvasFaceTop = faceTopInCrop * scale + offsetY
        val boxWidth = (faceRightInCrop - faceLeftInCrop) * scale
        val boxHeight = (faceBottomInCrop - faceTopInCrop) * scale

        val centerX = canvasFaceLeft + boxWidth / 2f
        val centerY = canvasFaceTop + boxHeight / 2f

        rotate(degrees = faceData.headAngle, pivot = Offset(centerX, centerY)) {
            drawRect(
                color = Color.Green.copy(alpha = zoomProgress),
                topLeft = Offset(canvasFaceLeft, canvasFaceTop),
                size = Size(boxWidth, boxHeight),
                style = Stroke(width = 4.dp.toPx()),
            )
        }
    }
}
