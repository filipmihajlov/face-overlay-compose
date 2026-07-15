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
    ): Bitmap {
        val output = baseImage.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        placements.forEach { placement ->
            val overlay = overlayImages.getOrNull(placement.overlayIndex) ?: return@forEach
            val destination = RectF(
                placement.left,
                placement.top,
                placement.left + placement.width,
                placement.top + placement.height,
            )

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
        }

        return output
    }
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
