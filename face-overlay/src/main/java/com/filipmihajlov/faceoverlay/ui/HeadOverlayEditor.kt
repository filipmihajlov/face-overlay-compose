package com.filipmihajlov.faceoverlay.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.filipmihajlov.faceoverlay.HeadOverlayEngine
import com.filipmihajlov.faceoverlay.HeadOverlayPlacement
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun HeadOverlayEditor(
    baseImage: ImageBitmap,
    overlayImages: List<ImageBitmap>,
    placements: List<HeadOverlayPlacement>,
    onPlacementsChange: (List<HeadOverlayPlacement>) -> Unit,
    modifier: Modifier = Modifier,
    overlayShape: Shape = CircleShape,
    frameImage: ImageBitmap? = null,
    frameScale: Float = 1.2f,
    framedOverlayScale: Float = 1f,
    showSwapButton: Boolean = true,
    dragSensitivity: Float = 1f,
    frameImages: List<ImageBitmap> = emptyList(),
) {
    BoxWithConstraints(
        modifier = modifier.background(MaterialTheme.colorScheme.surface),
    ) {
        val density = LocalDensity.current
        val previewSize = Size(
            width = constraints.maxWidth.toFloat(),
            height = constraints.maxHeight.toFloat(),
        )
        val imageSize = Size(
            width = baseImage.width.toFloat(),
            height = baseImage.height.toFloat(),
        )
        val scale = min(
            previewSize.width / imageSize.width,
            previewSize.height / imageSize.height,
        )
        val displayedWidth = imageSize.width * scale
        val displayedHeight = imageSize.height * scale
        val imageLeft = (previewSize.width - displayedWidth) / 2f
        val imageTop = (previewSize.height - displayedHeight) / 2f

        Image(
            bitmap = baseImage,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(),
        )

        placements.forEach { placement ->
            val overlayImage = overlayImages.getOrNull(placement.overlayIndex) ?: return@forEach
            val resolvedFrameImage =
                frameImages.getOrNull(placement.overlayIndex) ?: frameImage
            val overlayWidth = placement.width * scale
            val overlayHeight = placement.height * scale
            val frameWidth = overlayWidth * frameScale
            val frameHeight = overlayHeight * frameScale
            val frameLeft = imageLeft + (placement.centerX * scale) - frameWidth / 2f
            val frameTop = imageTop + (placement.centerY * scale) - frameHeight / 2f
            val framedOverlayWidth = frameWidth * framedOverlayScale
            val framedOverlayHeight = frameHeight * framedOverlayScale
            val contentWidth =
                if (resolvedFrameImage == null) overlayWidth else framedOverlayWidth
            val contentHeight =
                if (resolvedFrameImage == null) overlayHeight else framedOverlayHeight
            val contentLeft = imageLeft + (placement.centerX * scale) - contentWidth / 2f
            val contentTop = imageTop + (placement.centerY * scale) - contentHeight / 2f

            Image(
                bitmap = overlayImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offsetPx(contentLeft, contentTop)
                    .size(
                        width = with(density) { contentWidth.toDp() },
                        height = with(density) { contentHeight.toDp() },
                    )
                    .graphicsLayer(rotationZ = placement.rotationDegrees)
                    .clip(overlayShape)
                    .pointerInput(placement.id, placements, scale) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onPlacementsChange(
                                placements.map { item ->
                                    if (item.id == placement.id) {
                                        item.movedBy(
                                            deltaX = (dragAmount.x / scale) * dragSensitivity,
                                            deltaY = (dragAmount.y / scale) * dragSensitivity,
                                        )
                                    } else {
                                        item
                                    }
                                },
                            )
                        }
                    },
            )

            if (resolvedFrameImage != null) {
                Image(
                    bitmap = resolvedFrameImage,
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier
                        .offsetPx(frameLeft, frameTop)
                        .size(
                            width = with(density) { frameWidth.toDp() },
                            height = with(density) { frameHeight.toDp() },
                        )
                        .graphicsLayer(rotationZ = placement.rotationDegrees)
                        .pointerInput(placement.id, placements, scale) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                onPlacementsChange(
                                    placements.map { item ->
                                        if (item.id == placement.id) {
                                            item.movedBy(
                                                deltaX = (dragAmount.x / scale) * dragSensitivity,
                                                deltaY = (dragAmount.y / scale) * dragSensitivity,
                                            )
                                        } else {
                                            item
                                        }
                                    },
                                )
                            }
                        },
                )
            }
        }

        if (showSwapButton && placements.size >= 2) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
            ) {
                Button(
                    onClick = {
                        onPlacementsChange(
                            HeadOverlayEngine.swapOverlayAssignments(placements),
                        )
                    },
                ) {
                    Text(text = "Swap")
                }
            }
        }
    }
}

private fun Modifier.offsetPx(
    x: Float,
    y: Float,
): Modifier = this.then(
    Modifier.graphicsLayer {
        translationX = x.roundToInt().toFloat()
        translationY = y.roundToInt().toFloat()
    },
)
