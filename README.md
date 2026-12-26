# Luma Gallery

An easy, professional Android gallery with iPhone-style liquid glass
(Kyant0/AndroidLiquidGlass Backdrop), built for Bishal.

- Package: `com.bishalaryal.lumagallery` (working name — not final)
- Version: 0.4.1 (versionCode 9), arm64-v8a only
- minSdk 26, targetSdk 35, compileSdk 37.2 (Backdrop 2.0.2 requires it)
- Kotlin + Jetpack Compose, MediaStore, no account / no server

**Design is locked in [DESIGN.md](DESIGN.md)** — read it before any UI
change. Tokens live in `ui/theme/DesignTokens.kt`, all elements in
`ui/elements/GlassElements.kt`.

## Install
Download `LumaGallery-vX.Y.Z.apk` from
[GitHub Releases](https://github.com/arybishal/LumaGallery/releases) and
install it. From v0.1.2 the app checks GitHub Releases for updates on
every open (Settings → App update to check manually or turn the
automatic check off) and can download + install the update in-app.
Android will ask once to allow installs from Luma Gallery.

## Features
Photos timeline grouped by day · Pinned folders (All photos, Camera,
Screenshots, Videos, Favorites — Screenshots and Videos always separate) ·
device Albums + Other albums · search (name/album/date/type) · sort &
filter · iPhone-style viewer (full date + time, swipe, pinch/double-tap
zoom, video with seek, slideshow) · multi-select share/delete/favorite ·
trash with restore · hidden albums · favorites · On this day · pro editor
(crop frame + straighten, AI Edit with Background Blur/Remove/Replace,
Selective Color, Sticker, Face Brighten, Hair Color, ID Photo Maker,
Auto Enhance, Low Light, Upscale 4x, Object Eraser, Tap Select,
Copy Text OCR English+Nepali, Doc Enhance/Scan, Smart Labels, Art Styles,
Adjust Tone/Colors/Details, Filter
categories with own-photo thumbnails, Watermark Frame + text, Markup pen /
mosaic / eraser / shapes / text / signature / stickers, undo/redo, Pro Mode: Simple|Pro toggle, Develop/Grade/Effects/Presets/Mask, RAW develop via LibRaw (DNG/CR2/CR3/NEF/ARW/RAF, true WB Kelvin, highlight recovery), curves/HSL/wheels/split toning, .cube LUT import + film looks, scopes, local mask brush, history panel, XMP sidecar, presets + batch sync, JPEG/PNG/TIFF export) ·
collage (2–6 photos) · free-up-space (large files, possible duplicates,
screenshots) · EXIF details · set as wallpaper · HEIF→JPEG on share ·
customization (theme, accent, glass on/off + intensity, grid columns,
pinned folders) — all persisted on-device.

Liquid glass: real Backdrop blur + lens on floating bars (API 31+/33+),
automatic translucent fallback below that or when disabled in Settings.
See DESIGN.md §2 for the locked topology rule.

## Privacy
Photos and videos never leave the phone. No account, no analytics, no
ads. Internet is used only for: the GitHub update check/download, Google Play
services downloading ML Kit models on first AI use, and optional AI module
downloads from this repo's Releases (Settings → AI modules). All AI runs
on-device; models: ML Kit (Google), MediaPipe segmentation (Apache-2.0),
Real-ESRGAN x4v3 (BSD-3), MI-GAN eraser module (MIT). Editing always saves a new copy to
`Pictures/Luma Gallery`; originals are never overwritten.

## Build
Requires JDK 21, Gradle 9.6, AGP 9.5.3, Kotlin 2.5.0 and Android SDK
platform 37.2 + build-tools 37.

```bash
./gradlew assembleRelease   # or assembleDebug
```

In Bishal's Muse workspace the Gradle daemon cannot reach the network
directly, so builds run through the file-mirror loop
(`~/workspace/tools/buto-build/build_loop.py` adapted per project):
dependencies are mirrored with curl into a local Maven cache and Gradle
resolves from files. Signing: release keystore lives OUTSIDE this tree at
`~/workspace/keys/luma-gallery/` (`keystore.properties` + keystore),
backed up only to the private `App-Keystores` repo;
`app/build.gradle.kts` reads it if present. Never commit keys/passwords.

See [CHANGELOG.md](CHANGELOG.md) for version history.
