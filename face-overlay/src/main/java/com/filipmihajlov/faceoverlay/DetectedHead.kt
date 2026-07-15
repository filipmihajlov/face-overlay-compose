package com.filipmihajlov.faceoverlay

data class DetectedHead(
    val id: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val rotationYDegrees: Float = 0f,
    val rotationZDegrees: Float = 0f,
) {
    val width: Float get() = right - left
    val height: Float get() = bottom - top
    val centerX: Float get() = left + width / 2f
    val centerY: Float get() = top + height / 2f
}
