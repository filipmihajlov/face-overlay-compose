package com.filipmihajlov.faceoverlay

data class HeadOverlayPlacement(
    val id: String,
    val overlayIndex: Int,
    val centerX: Float,
    val centerY: Float,
    val width: Float,
    val height: Float,
    val rotationDegrees: Float = 0f,
) {
    val left: Float get() = centerX - width / 2f
    val top: Float get() = centerY - height / 2f

    fun movedBy(deltaX: Float, deltaY: Float): HeadOverlayPlacement =
        copy(
            centerX = centerX + deltaX,
            centerY = centerY + deltaY,
        )
}
