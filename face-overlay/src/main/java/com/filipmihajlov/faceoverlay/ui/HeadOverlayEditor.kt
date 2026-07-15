package com.filipmihajlov.faceoverlay.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
    showSwapButton: Boolean = true,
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
            val animatedCenterX by animateFloatAsState(
                targetValue = placement.centerX,
                animationSpec = tween(durationMillis = 220),
                label = "overlayCenterX",
            )
            val animatedCenterY by animateFloatAsState(
                targetValue = placement.centerY,
                animationSpec = tween(durationMillis = 220),
                label = "overlayCenterY",
            )
            val overlayWidth = placement.width * scale
            val overlayHeight = placement.height * scale
            val left = imageLeft + (animatedCenterX * scale) - overlayWidth / 2f
            val top = imageTop + (animatedCenterY * scale) - overlayHeight / 2f

            Image(
                bitmap = overlayImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .offsetPx(left, top)
                    .size(
                        width = with(density) { overlayWidth.toDp() },
                        height = with(density) { overlayHeight.toDp() },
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
                                            deltaX = dragAmount.x / scale,
                                            deltaY = dragAmount.y / scale,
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
