package com.filipmihajlov.faceoverlay

import android.graphics.Bitmap

interface HeadDetector {
    suspend fun detectHeads(bitmap: Bitmap): List<DetectedHead>
}
