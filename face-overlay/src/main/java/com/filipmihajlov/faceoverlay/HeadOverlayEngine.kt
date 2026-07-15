package com.filipmihajlov.faceoverlay

object HeadOverlayEngine {
    fun createInitialPlacements(
        heads: List<DetectedHead>,
        overlayCount: Int,
        faceScale: Float = 1.35f,
        widthScale: Float = faceScale,
        heightScale: Float = faceScale,
        verticalOffsetFraction: Float = 0f,
    ): List<HeadOverlayPlacement> {
        return heads
            .sortedBy { it.centerX }
            .take(overlayCount)
            .mapIndexed { index, head ->
                val baseSize = maxOf(head.width, head.height)
                HeadOverlayPlacement(
                    id = head.id,
                    overlayIndex = index,
                    centerX = head.centerX,
                    centerY = head.centerY + (baseSize * verticalOffsetFraction),
                    width = baseSize * widthScale,
                    height = baseSize * heightScale,
                    rotationDegrees = head.rotationZDegrees,
                )
            }
    }

    fun swapOverlayAssignments(
        placements: List<HeadOverlayPlacement>,
    ): List<HeadOverlayPlacement> {
        if (placements.size < 2) return placements
        val firstOverlay = placements.first().overlayIndex
        val secondOverlay = placements[1].overlayIndex
        return placements.mapIndexed { index, placement ->
            when (index) {
                0 -> placement.copy(overlayIndex = secondOverlay)
                1 -> placement.copy(overlayIndex = firstOverlay)
                else -> placement
            }
        }
    }
}
