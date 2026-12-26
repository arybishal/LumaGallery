# Changelog — Luma Gallery

All notable changes. APKs are published on GitHub Releases as
`LumaGallery-vX.Y.Z.apk`; the in-app updater reads the latest release.

## v0.1.3 — 2026-12-26
- Back button fixed: one press goes back exactly one step (editor/viewer/album/settings return to where you came from; selection and search clear first; only Back on the Photos home tab exits)
- Editor asks before discarding unsaved edits when you press Back or close
- Settings redesigned minimalist: smaller lighter headings and rows, smaller icon tiles and toggles, compact tonal update button
- Crowded sections are now dropdowns: tap a section header to expand or collapse it, with a summary of the current value
- Customize pinned rows now each have their own icon (All photos, Camera, Screenshots, Videos, Favorites)
- Pinch the photo grid to zoom in and out, just like Samsung Gallery (2–12 columns, month/year headers when zoomed far out, synced with Settings)
- Smoother scrolling and opening — jitter fixes across the app (cell-size thumbnails, editor preview off the main thread, faster viewer)
- More screen Tools card no longer hides behind the floating bottom bar; Settings headers no longer collide with the status bar while scrolling

## v0.1.2 — 2026-12-26
- In-app updater: silent update check on every app open (internet permitting, never blocks offline use)
- Fixed-size translucent liquid-glass update card with swipeable feature list from the release notes
- Update now downloads the new APK inside the app with progress and opens the system installer
- Later (remind tomorrow) and Skip this version options on the update card
- Settings → App update: current version, Check for updates, check-on-open toggle, last checked result
- First public GitHub release; source, DESIGN.md and changelog published in this repo

## v0.1.1 — 2026-12-26
- Photo viewer redesigned iPhone Photos style: full date + time, five icon-only actions, Wallpaper/Details in More
- Pro editor: crop frame with grid + straighten ruler, aspect ratios, flip horizontal/vertical, undo/redo, Reset
- AI Edit tab beside Crop: Background Blur and Remove Background (ML Kit subject segmentation), Auto Enhance, Face Brighten
- Adjust tab with Tone / Colors / Details tools and press-and-hold original compare
- Filter tab: Favorites / Popular / Film / Classic categories, own-photo thumbnails, intensity slider
- Watermark tab: Frame ratios with border color/thickness, watermark text with position/size/opacity
- Markup tab: pen, mosaic, eraser, shapes, text, signature, stickers
- Fixed accent-color row clipping, broken sliders, top/bottom bar overlap, nav label contrast, staggered grid

## v0.1.0 — 2026-12-26
- First build: Photos timeline (Today/Yesterday/date), Pinned folders with separate Screenshots and Videos, device Albums, search/sort/filter
- Viewer with swipe, pinch/double-tap zoom, video playback with seek, slideshow
- Multi-select share/delete/favorite, trash with restore, hidden albums, favorites, On this day
- Editor (crop/rotate/flip/adjust/filters), collage 2–6 photos, free-up-space tools, EXIF details, set wallpaper
- iPhone-style liquid glass (Kyant0 AndroidLiquidGlass Backdrop 2.0.2) with translucent fallback; theme, accent, glass intensity and grid settings
