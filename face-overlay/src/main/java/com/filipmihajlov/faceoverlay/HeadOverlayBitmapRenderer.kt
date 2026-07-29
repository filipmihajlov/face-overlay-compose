package com.filipmihajlov.faceoverlay

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import kotlin.math.max

object HeadOverlayBitmapRenderer {
    fun render(
        baseImage: Bitmap,
        overlayImages: List<Bitmap>,
        placements: List<HeadOverlayPlacement>,
        circularOverlays: Boolean = true,
        frameImage: Bitmap? = null,
        frameScale: Float = 1.2f,
        framedOverlayScale: Float = 1f,
        frameImages: List<Bitmap> = emptyList(),
    ): Bitmap {
        val output = baseImage.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        placements.forEach { placement ->
            val overlay = overlayImages.getOrNull(placement.overlayIndex) ?: return@forEach
            val resolvedFrameImage =
                frameImages.getOrNull(placement.overlayIndex) ?: frameImage
            val placementDestination = RectF(
                placement.left,
                placement.top,
                placement.left + placement.width,
                placement.top + placement.height,
            )
            val frameDestination = placementDestination.scaledFromCenter(frameScale)
            val destination = if (resolvedFrameImage == null) {
                placementDestination
            } else {
                frameDestination.scaledFromCenter(framedOverlayScale)
            }

            canvas.save()
            canvas.rotate(
                placement.rotationDegrees,
                destination.centerX(),
                destination.centerY(),
            )

            if (circularOverlays) {
                val path = Path().apply {
                    addOval(destination, Path.Direction.CW)
                }
                canvas.clipPath(path)
            }

            canvas.drawBitmap(
                overlay,
                overlay.centerCropSource(destination),
                destination,
                paint,
            )
            canvas.restore()

            if (resolvedFrameImage != null) {
                canvas.save()
                canvas.rotate(
                    placement.rotationDegrees,
                    frameDestination.centerX(),
                    frameDestination.centerY(),
                )
                canvas.drawBitmap(
                    resolvedFrameImage,
                    null,
                    frameDestination,
                    paint,
                )
                canvas.restore()
            }
        }

        return output
    }
}

private fun RectF.scaledFromCenter(scale: Float): RectF {
    val extraWidth = width() * (scale - 1f)
    val extraHeight = height() * (scale - 1f)
    return RectF(
        left - extraWidth / 2f,
        top - extraHeight / 2f,
        right + extraWidth / 2f,
        bottom + extraHeight / 2f,
    )
}

private fun Bitmap.centerCropSource(destination: RectF): Rect {
    val scale = max(
        destination.width() / width.toFloat(),
        destination.height() / height.toFloat(),
    )
    val sourceWidth = destination.width() / scale
    val sourceHeight = destination.height() / scale
    val left = (width - sourceWidth) / 2f
    val top = (height - sourceHeight) / 2f

    return Rect(
        left.toInt(),
        top.toInt(),
        (left + sourceWidth).toInt(),
        (top + sourceHeight).toInt(),
    )
}
