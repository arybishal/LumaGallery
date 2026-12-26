# Changelog — Luma Gallery

All notable changes. APKs are published on GitHub Releases as
`LumaGallery-vX.Y.Z.apk`; the in-app updater reads the latest release.

## v0.5.1 — 2026-12-26 (phone video fixes)
- No more ghost/double headers: near-opaque chrome scrims behind the glass top bar on every tab/screen (Photos, Albums, More, Search status strip, album detail, All albums, Trash, Settings, Collage, Free up) and behind the floating bottom nav; viewer bars more opaque. Content no longer reads through the translucent glass while scrolling or during back gestures
- Album/Favorites detail grid has its own column count (default 3, own pinch + Settings slider): pinching Photos to 12 columns no longer makes Favorites/albums microscopic; Trash and the Collage picker use the album count too
- Viewer photos that never loaded (grey placeholder forever) fixed with a full decode chain: thumbnail preview, ImageDecoder (HEIF/AVIF/WebP/DNG preview), BitmapFactory sampled decode via stream then file descriptor, EXIF orientation, smaller-size and large-thumbnail fallbacks, auto-retry, loading spinner, and a clear "Couldn't load this photo — tap to retry" state
- Grid thumbnails: photos now fall back to decoding the file sampled when MediaStore thumbnails fail; videos probe retriever frames at many timestamps via uri and file descriptor; failures auto-retry and are never cached (tap a failed thumb to retry); loading shows a subtle spinner; cache key includes uri + modified time
- Album covers try the first 12 items until one loads a real photo/frame (OnePiece/Dark-style video albums no longer blank/clapper when an older item loads)
- Bottom padding audited on Albums/Photos/Search/Trash/More/Settings/All albums/Collage/Free up: nav height + margin + 16dp gap + navigation inset everywhere (168dp clearance token + inset), album names clear the nav at scroll end

## v0.5.0 — 2026-12-26 (Pro Mode removed)
- Pro Mode removed completely per Bishal: Simple|Pro toggle, Develop/Grade/Effects/Presets/Mask tabs, curves/HSL/color wheels/split toning, .cube LUT import, scopes, presets, history panel, XMP sidecar, batch sync, mask brush and the More → Creativity Pro Mode picker are gone
- LibRaw RAW develop and its native library removed (smaller APK); RAW files keep the RAW badge and open on the embedded preview in the viewer/editor — Save writes a copy, the original RAW is never overwritten; a RAW file with no readable preview shows a clear message
- Editor is back to the single 6-tab editor (Crop / AI Edit / Adjust / Filter / Watermark / Markup); pinch zoom v0.4.1 fix and liquid glass unchanged

## v0.4.1 — 2026-12-26 (pinch zoom root-cause fix)
- Pinch zoom reworked: removed the whole-grid graphicsLayer scale that shrank the photo grid to a tiny centre cluster when pinching in (and cropped when pinching out). The continuous pinch value now drives fractional column cell sizes, so cells grow/shrink smoothly, the grid always fills the full width with a partial column sliding in at the edge (Samsung/Google Photos style), headers/grouping/thumbnail size stay frozen mid-pinch, and scroll re-anchors to the same photo on release. Applies to Photos, Search, Album detail and Trash (one shared grid component); Albums tab cards unchanged. Pinch math unit-tested standalone (exact full width at every integer 2-12, partial last column, continuity).

## v0.4.0 — 2026-12-26 (Pro polish + RAW Phase 2 + Phase 3, all phases complete)
- Polish from Bishal's screenshot: Pro sliders yellow theme (not blue), Exposure value one line, last slider row never covered by tab bar, larger preview photo; same checks on Grade/Effects/Presets/Mask
- RAW develop (LibRaw, CDDL-1.0, NOTICE + Settings > About): DNG + CR2/CR3/NEF/ARW/RAF/ORF/RW2/PEF/SRW as LibRaw supports; RAW badge in grid/viewer/picker; opens in Pro Develop with true White Balance Temp Kelvin/Tint + As Shot/Daylight/Cloudy/Shade/Tungsten, exposure EV + highlight recovery in decode, demosaic Fast/Quality, half-size cached preview, full-res export JPEG/PNG/TIFF; embedded-preview fallback with clear message if decode fails; camera/lens/ISO/aperture/shutter/focal in Details
- Phase 3: local mask brush tab (paint/erase/invert/feather, Mask Exposure/Clarity/Saturation inside mask only), History panel (step list, tap to jump), XMP sidecar export/import (crs: fields + exact Luma restore), batch sync current settings to photos and to RAW/files (copies only)
- Deferred honestly: in-app RAW capture (Camera2 RAW_SENSOR support varies by phone; not faked — use camera app RAW, edit here)

## v0.3.0 — 2026-12-26 (Pro Mode Phase 1: professional grading)
- Editor top Simple | Pro toggle — Simple editor unchanged; Pro tabs: Develop / Grade / Effects / Presets
- Develop: exposure (±2 EV), contrast, highlights, shadows, whites, blacks, Temp/Tint (JPEG approximation, labeled), texture, clarity, dehaze, vibrance, saturation, sharpness, noise reduction, vignette, grain
- Grade: Curves editor (RGB + R/G/B, tap add / drag / long-press delete), HSL 8 colors, Lift/Gamma/Gain color wheels + luminance, split toning
- Effects: import .cube 3D LUTs (trilinear, intensity) + 8 own built-in film looks, Black & White mixer, fade, halation
- Scopes: RGB histogram, RGB parade, clipping indicators, split before/after slider + hold compare
- Presets: 8 built-in, save/rename/delete your own, import/export JSON, batch apply to up to 30 photos (copies only)
- Export: JPEG with quality slider + EXIF copied, PNG, 16-bit TIFF; original never overwritten; full-res tiled grading
- More → Creativity → Pro Mode photo picker; RAW/DNG files open in Pro with honest Phase 2 note (grading on rendered preview only — true RAW develop comes in Phase 2)

## v0.2.1 — 2026-12-26 (phone-feedback fixes)
- Update card is frosted and readable over any photo; feature lines never clip or overlap the dots
- Pinch zoom grid is butter smooth — no jumping thumbnails, flickering date headers or blank gaps
- Albums fixed: clean pinned cards, full "Screenshots" name, counts fully visible, video covers show a real frame
- Search screen has one search field only (duplicate title bar removed)
- White band behind card text removed app-wide (Albums, More, Settings, every card)
- Editor matches the reference on all tabs: flat clean background, grey tool chips, yellow selected chip and tab, all 6 tabs visible
- Bottom navigation never covers the last row on any screen

## v0.2.0 — 2026-12-26 (mega release: v0.1.3 base + AI Phase 1+2 + glass everywhere)
- AI Edit Background group: Background Blur, Remove BG, Replace BG (color or your photo), Selective Color, Sticker cutout with white outline (PNG)
- AI Edit Portrait group: Face Brighten, Hair Color (8 colors), ID Photo Maker (35×45 / 51×51 / 33×48 mm, white/blue background, 4×6 print sheet)
- AI Edit Enhance group: Auto Enhance, Low Light fix, Upscale 4x (Real-ESRGAN on-device, blend strength)
- AI Edit Erase & Select: Object Eraser brush (basic fill built in; MI-GAN model downloadable in Settings → AI modules for better results), Tap Select any object to cut out / blur rest / color pop (MediaPipe magic touch)
- AI Edit Document & Text: Copy Text OCR in English + Nepali (Devanagari), Doc Enhance (whiten + sharpen), Scan Doc (ML Kit scanner), Smart Labels
- AI Edit Creative: Painting / Sketch / Pop / Mosaic Art styles with amount slider
- Selfie segmentation fallback when Play services model is unavailable; face detection now unbundled (smaller APK)
- Settings → AI modules: download/delete big AI models once, then fully offline (SHA-256 verified)
- Liquid glass everywhere — bars, cards, dialogs and editor panels (real backdrop blur where topology allows, consistent translucent tint elsewhere; glass off/intensity still control everything)
- Includes all v0.1.3 fixes below (back one-step, pinch grid, minimalist Settings dropdowns, smoothness)
- Note: arm64 phones only from this version (native AI libraries); Zero-DCE++/MODNet/Magenta models omitted for license/runtime-size reasons — see DESIGN.md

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
