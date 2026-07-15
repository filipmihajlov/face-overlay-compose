# Face Overlay

Android library for placing supplied head images over detected faces in a base photo.

The first version supports:

- Detecting faces in a `Bitmap` with ML Kit.
- Creating initial overlay placements from detected face bounds.
- Rendering a Compose editor with draggable overlays.
- Swapping the first two overlay assignments with a button.

## Basic Usage

```kotlin
val heads = MlKitHeadDetector().detectHeads(baseBitmap)
val placements = HeadOverlayEngine.createInitialPlacements(
    heads = heads,
    overlayCount = overlayBitmaps.size,
)
```

```kotlin
HeadOverlayEditor(
    baseImage = baseBitmap.asImageBitmap(),
    overlayImages = overlayBitmaps.map { it.asImageBitmap() },
    placements = placements,
    onPlacementsChange = { placements = it },
)
```

This is face detection, not identity recognition. The library finds face/head locations and lets the app decide which supplied overlay image belongs where.
