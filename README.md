# Android Face Overlay

Standalone Android library for detecting faces in a base image and placing supplied head images over those detected positions.

This project mirrors the structure of `android-camera-cutout`: the reusable code lives in the `face-overlay` module so it can be published independently and consumed from other Android apps.

## What It Supports

- Detecting face/head locations in a `Bitmap` with ML Kit.
- Creating initial overlay placements from detected face bounds.
- Rendering a Compose editor with draggable overlays.
- Swapping the first two overlay assignments with a button.
- Rendering the final edited bitmap for saving or sharing.
- Drawing an optional frame image over each overlay in preview and export.

## Usage

```kotlin
val heads = MlKitHeadDetector().detectHeads(baseBitmap)
val placements = HeadOverlayEngine.createInitialPlacements(
    heads = heads,
    overlayCount = overlayBitmaps.size,
    widthScale = 2.35f,
    heightScale = 2.35f,
    verticalOffsetFraction = -0.12f,
)
```

```kotlin
HeadOverlayEditor(
    baseImage = baseBitmap.asImageBitmap(),
    overlayImages = overlayBitmaps.map { it.asImageBitmap() },
    placements = placements,
    onPlacementsChange = { placements = it },
    frameImage = frameBitmap.asImageBitmap(),
    framedOverlayScale = 0.62f,
)
```

```kotlin
val outputBitmap = HeadOverlayBitmapRenderer.render(
    baseImage = baseBitmap,
    overlayImages = overlayBitmaps,
    placements = placements,
    circularOverlays = false,
    frameImage = frameBitmap,
    framedOverlayScale = 0.62f,
)
```

This is face detection, not identity recognition. The library finds face/head locations and lets the app decide which supplied overlay image belongs where.
