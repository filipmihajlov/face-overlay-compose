# Face Overlay Compose

A reusable Android library that uses Google ML Kit to detect faces in a
background image and place supplied images over the detected positions. The
editor is built with Kotlin and Jetpack Compose.

<p align="center">
  <img src="assets/face-overlay-demo.gif" alt="Face Overlay Compose demo" width="360">
</p>

## Features

- Detect face locations in a `Bitmap` with Google ML Kit.
- Create initial overlay positions from the detected face bounds.
- Move overlays with responsive drag gestures.
- Swap the first two overlay assignments.
- Use no border, one shared border, or a different border for each overlay.
- Control initial overlay size, vertical offset, border size, and drag sensitivity.
- Render the edited composition to a `Bitmap` for saving or sharing.

The current version is designed for a background image containing two faces
and two supplied overlay images.

## Add The Module

Clone this repository next to your Android project, then include the library
module in `settings.gradle.kts`:

```kotlin
include(":face-overlay")
project(":face-overlay").projectDir = file("../face-overlay-compose/face-overlay")
```

Add the module to your app:

```kotlin
dependencies {
    implementation(project(":face-overlay"))
}
```

The library requires Android API 23 or newer.

## Initialize Face Detection

Load one background `Bitmap` and two overlay `Bitmap` instances, then detect
the faces and create the initial placements:

```kotlin
val detector = MlKitHeadDetector()
val heads = detector.detectHeads(baseBitmap)

var placements = HeadOverlayEngine.createInitialPlacements(
    heads = heads,
    overlayCount = overlayBitmaps.size,
    widthScale = 2.35f,
    heightScale = 2.35f,
    verticalOffsetFraction = -0.12f,
)
```

`widthScale` and `heightScale` control the initial overlay size relative to
the detected face. `verticalOffsetFraction` moves the initial position up or
down. These values provide an automatic starting point; users can then drag
each overlay into its final position.

## Editor Without Borders

Omit both frame parameters when the supplied overlay images should be shown
without borders:

```kotlin
HeadOverlayEditor(
    baseImage = baseBitmap.asImageBitmap(),
    overlayImages = overlayBitmaps.map { it.asImageBitmap() },
    placements = placements,
    onPlacementsChange = { placements = it },
    showSwapButton = true,
    dragSensitivity = 2.2f,
)
```

## One Shared Border

Pass `frameImage` when both overlays should use the same transparent PNG
border:

```kotlin
HeadOverlayEditor(
    baseImage = baseBitmap.asImageBitmap(),
    overlayImages = overlayBitmaps.map { it.asImageBitmap() },
    placements = placements,
    onPlacementsChange = { placements = it },
    frameImage = sharedFrameBitmap.asImageBitmap(),
    frameScale = 1.18f,
    framedOverlayScale = 0.82f,
    dragSensitivity = 2.2f,
)
```

`frameScale` controls the outer border size. `framedOverlayScale` controls how
much space the portrait occupies inside that border.

## A Different Border For Each Overlay

Pass `frameImages` in the same order as `overlayImages`. A frame stays paired
with its overlay when the two overlays are swapped:

```kotlin
HeadOverlayEditor(
    baseImage = baseBitmap.asImageBitmap(),
    overlayImages = overlayBitmaps.map { it.asImageBitmap() },
    placements = placements,
    onPlacementsChange = { placements = it },
    frameImages = listOf(
        firstFrameBitmap.asImageBitmap(),
        secondFrameBitmap.asImageBitmap(),
    ),
    frameScale = 1.18f,
    framedOverlayScale = 0.82f,
    dragSensitivity = 2.2f,
)
```

If both `frameImage` and `frameImages` are supplied, the matching item from
`frameImages` is used first and `frameImage` acts as the fallback.

Frame assets should normally be PNG images with a transparent center. Opaque
decorations can instead be combined with the portrait before being passed in
`overlayImages`.

## Swap Overlays

The editor can display its built-in Swap button with `showSwapButton = true`.
You can also provide your own control:

```kotlin
placements = HeadOverlayEngine.swapOverlayAssignments(placements)
```

## Export The Result

Use the same border configuration when rendering the final image:

```kotlin
val outputBitmap = HeadOverlayBitmapRenderer.render(
    baseImage = baseBitmap,
    overlayImages = overlayBitmaps,
    placements = placements,
    circularOverlays = false,
    frameImages = listOf(
        firstFrameBitmap,
        secondFrameBitmap,
    ),
    frameScale = 1.18f,
    framedOverlayScale = 0.82f,
)
```

Omit `frameImage` and `frameImages` for no borders, or pass only `frameImage`
to export both overlays with one shared border.

## Current Scope

This library performs face detection, not identity recognition. ML Kit finds
the face locations; your app decides which supplied overlay belongs at each
position. The first release supports two editable overlays, and the Swap
operation exchanges those first two assignments.

## Next Steps

- Support more than two faces and overlays.
- Add pinch-to-resize and rotation controls for each overlay.
- Improve automatic sizing and alignment using facial landmarks.

## License

Face Overlay Compose is available under the [MIT License](LICENSE).
