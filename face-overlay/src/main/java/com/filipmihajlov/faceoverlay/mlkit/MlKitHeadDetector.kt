package com.filipmihajlov.faceoverlay.mlkit

import android.graphics.Bitmap
import com.filipmihajlov.faceoverlay.DetectedHead
import com.filipmihajlov.faceoverlay.HeadDetector
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class MlKitHeadDetector(
    accurate: Boolean = true,
    private val minFaceSize: Float = 0.08f,
) : HeadDetector {
    private val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(
            if (accurate) {
                FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE
            } else {
                FaceDetectorOptions.PERFORMANCE_MODE_FAST
            },
        )
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
        .setMinFaceSize(minFaceSize)
        .build()

    override suspend fun detectHeads(bitmap: Bitmap): List<DetectedHead> {
        val image = InputImage.fromBitmap(bitmap, 0)
        return FaceDetection.getClient(options)
            .process(image)
            .await()
            .mapIndexed { index, face -> face.toDetectedHead(index) }
    }
}

private fun Face.toDetectedHead(index: Int): DetectedHead {
    return DetectedHead(
        id = trackingId?.toString() ?: "head-$index",
        left = boundingBox.left.toFloat(),
        top = boundingBox.top.toFloat(),
        right = boundingBox.right.toFloat(),
        bottom = boundingBox.bottom.toFloat(),
        rotationYDegrees = headEulerAngleY,
        rotationZDegrees = headEulerAngleZ,
    )
}

private suspend fun <T> Task<T>.await(): T {
    return suspendCoroutine { continuation ->
        addOnSuccessListener { result ->
            continuation.resume(result)
        }
        addOnFailureListener { error ->
            continuation.resumeWithException(error)
        }
        addOnCanceledListener {
            continuation.resumeWithException(CancellationException("ML Kit task was canceled."))
        }
    }
}

private class CancellationException(message: String) : RuntimeException(message)
