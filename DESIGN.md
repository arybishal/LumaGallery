# Luma Gallery — DESIGN.md (Locked Design Source of Truth)

> **ANTI-DRIFT RULE (Bishal's order, 26 Dec 2026):** This file is the single
> locked source of truth for the design AND every UI element of Luma Gallery.
> Before ANY future design work: read this file first, reuse the existing
> tokens and elements, and never invent a new color, size, radius or glass
> value in a screen. A token or element may only change when Bishal
> explicitly approves it. Every approved change updates this file AND the
> code tokens in the same change, with a dated entry in the Changelog below.

Canonical code files (must always match this document):
- Tokens: `app/src/main/java/com/bishalaryal/lumagallery/ui/theme/DesignTokens.kt`
- Elements: `app/src/main/java/com/bishalaryal/lumagallery/ui/elements/GlassElements.kt`
- Update card: `app/src/main/java/com/bishalaryal/lumagallery/ui/elements/UpdateCard.kt`
- Updater logic: `app/src/main/java/com/bishalaryal/lumagallery/data/Updater.kt`
- Thumbnails: `app/src/main/java/com/bishalaryal/lumagallery/ui/elements/Thumbnails.kt`
- Screens consume tokens/elements only — no hard-coded colors or sizes.

---

## 1. Design concept

- iPhone Photos / iOS 26 liquid-glass feel on Android: content (photos) is
  the hero; chrome floats above it as translucent glass pills and sheets.
- Structure follows Bishal's reference screenshots (Samsung-style Gallery):
  Photos timeline (Today / Yesterday / date groups), Pinned, Albums,
  Creativity (Collage), More (Recently deleted, Selfies, Customize),
  Settings. Screenshots and Videos are always separate first-class folders.
- Proper English UI. Material icons only, never emoji as icons.
- Light + dark themes; accent color user-customizable.

## 2. Liquid glass implementation (locked)

- Library: Kyant0/AndroidLiquidGlass, Maven `io.github.kyant0:backdrop:2.0.2`
  (Apache-2.0). Effects only — all components are ours (GlassElements.kt).
- Topology (NEVER break): each screen records ONLY its content layer with
  `Modifier.layerBackdrop(backdrop)`, created via
  `rememberLayerBackdrop { drawRect(background); drawContent() }`.
  Glass surfaces are siblings ABOVE that layer and call
  `drawBackdrop(backdrop, shape, effects = { vibrancy(); blur(...); lens(...) },
  onDrawSurface = { drawRect(glassSurface.copy(alpha = 0.42f)) })`.
- A glass element must NEVER be inside the layer it records
  (self-referential recording killed the process natively in a previous app
  on Bishal's Xiaomi, Android 16 — no Java crash). Therefore:
  - Real `drawBackdrop`: floating bottom bar, top bars, viewer/editor bars,
    floating glass buttons/icon buttons (all outside recorded content).
  - Translucent glass-look (no backdrop): in-content cards (GlassCard),
    chips, sheets and dialogs (separate windows), badges.
- Effects: `vibrancy()` always first, then `blur`, then `lens`
  (refractionHeight, refractionAmount). Blur needs API 31+, lens API 33+;
  below that the element automatically uses the plain translucent fallback.
- Settings: Glass on/off + intensity (0.4×–1.6×, default 1.0×). Off removes
  every `drawBackdrop` call (single switch in `Modifier.glassSurface`).
- Keep simultaneous real-glass surfaces modest: bottom bar + top bar +
  one action bar per screen. Never per-thumbnail glass.

### Glass values (DesignTokens.Glass)
| Token | Value |
|---|---|
| SurfaceAlpha (onDrawSurface) | 0.42 |
| PanelAlpha (editor panels/tab bar) | 0.72 |
| ChipAlpha (chips, collapsible headers) | 0.58 |
| DialogAlpha (dialogs/sheets/menus) | 0.90 |
| CardAlpha (in-content cards) | 0.66 |
| BarShadow / CardShadow | 12dp / 3dp |
| FallbackAlpha (plain translucent) | 0.78 |
| CardAlpha (in-content cards) | 0.66 |
| BorderAlphaLight / Dark | 0.55 / 0.22 (1dp border) |
| BlurRadius (bars) | 10dp × intensity |
| LensHeight / LensAmount (bars) | 20dp / 28dp × intensity |
| ButtonBlurRadius | 4dp × intensity |
| ButtonLensHeight / Amount | 12dp / 24dp × intensity |
| MinBlurApi / MinLensApi | 31 / 33 |

## 3. Color tokens

### Light
| Token | Hex |
|---|---|
| Background | #F2F2F7 (iOS grouped) |
| Surface | #FFFFFF |
| OnSurface | #111114 |
| OnSurfaceMuted | #6E6E76 |
| Outline | #1F000000 |
| GlassSurface | #FAFAFA (alpha per §2) |
| GlassBorder | #FFFFFF alpha 0.55 |
| Danger | #FF3B30 |
| TabUnselected | #3A3A3C (v0.1.1: readable over dark photos under glass) |

### Dark
| Token | Hex |
|---|---|
| Background | #000000 |
| Surface | #1C1C1E |
| OnSurface | #FFFFFF |
| OnSurfaceMuted | #98989F |
| Outline | #29FFFFFF |
| GlassSurface | #121212 (alpha per §2) |
| GlassBorder | #FFFFFF alpha 0.22 |
| Danger | #FF453A |
| TabUnselected | #D1D1D6 |

### Accent options (user picks one, persisted; default iOS Blue)
iOS Blue #0A84FF · Teal #0FB5A8 · Violet #7D5CFF · Rose #FF4D7E ·
Amber #FF9F0A · Green #30C453. Accent is used for: selected tab, primary
buttons, switches, sliders, selected chips/badges, row icons, links.

Editor background is pure black #000000 in both themes. Viewer background:
ViewerBackground token — white #FFFFFF light, black #000000 dark (v0.1.1,
Bishal's iPhone Photos reference).

## 4. Typography (MaterialTheme, DesignTokens)
| Style | Size / weight |
|---|---|
| displaySmall | 34sp Bold, -0.5 tracking |
| headlineMedium | 26sp Bold, -0.3 tracking |
| titleLarge | 20sp SemiBold (bar titles, section headers) |
| titleMedium | 16sp SemiBold (card titles, date headers) |
| bodyLarge | 16sp |
| bodyMedium | 14sp |
| bodySmall | 12sp (subtitles, counts) |
| labelMedium | 12sp Medium (chips) |
| labelSmall | 11sp Medium (tab labels, badges) |

## 5. Spacing, radius, sizes, motion

Spacing (4dp rhythm): Xxs 4 · Xs 8 · Sm 12 · Md 16 · Lg 20 · Xl 24 · Xxl 32.
ScreenPadding 16dp · GridGap 3dp · BottomBarClearance 128dp (content bottom
padding under floating bar: nav 64 + margin 14 + gesture inset + gap;
v0.1.1 raised from 104dp after phone test showed Tools card under the nav) ·
TopBarClearance 76dp, ALWAYS added on top of the real status-bar inset
(`statusBarsPadding()` / `WindowInsets.statusBars`), never a fixed guess —
v0.1.1 fix: a fixed +28dp was less than the phone's status inset and the
Photos filter chips hid under the top pill.

Radius: Xs 10 · Sm 14 · Md 20 · Lg 26 · Card 22 · Sheet 28 · Pill 999 ·
Thumb 4 (timeline thumbnails, near-square) · AlbumCover 20. All dp.

Sizes: BottomBarHeight 64 · BottomBarMarginH 20 · BottomBarMarginBottom 14 ·
TopBarHeight 56 (min) · IconButton 48 (min touch target everywhere) ·
GlassIconButton 48 · TabIcon 24 · RowIcon 24 · SettingRowMinHeight 56 ·
PinnedCardHeight 76 · SelectionBadge 26 · DurationBadgeHeight 20 (min) ·
UpdateCardWidth 340 · UpdateCardHeight 480 (fixed) · UpdatePagerHeight 176.

Motion: Fast 160ms · Standard 260ms · Slow 380ms. Chrome fades, never pops.
Respect system animation settings; no decorative looping animation.

Icons: Material Icons (filled), one family, 24dp in bars/rows, 20dp in
buttons/chips, always with a content description on icon-only controls.

## 6. Element catalogue

Every element below lives in GlassElements.kt (thumbnails in
Thumbnails.kt). States: default / pressed (ripple or scale) / selected /
disabled (40% alpha, no click) apply unless noted.

### 6.1 GlassBottomBar
Floating pill, height 64dp, horizontal margin 20dp, bottom margin 14dp,
Pill radius, real glass (blur 10dp, lens 20/28dp, surface alpha 0.42,
1dp glass border). Tabs: Photos, Albums, Search, More. Each tab: 24dp icon
+ 11sp label, min height 52dp, weight 1. Selected: accent icon/label
SemiBold on accent alpha-0.16 pill. Unselected: TabUnselected token,
Medium weight (v0.1.1 contrast fix; OnSurfaceMuted washed out over dark
photos under the glass).
Used on: main tabs scaffold only.

### 6.2 GlassTopBar
Floating pill, min height 56dp, margin 16dp horizontal / 8dp vertical,
Pill radius, real glass (same values as bottom bar), inner padding 12dp
horizontal. Title titleLarge 1 line ellipsis; optional subtitle bodySmall
muted. Optional navigation icon left, actions right (BarIconButtons).
Used on: every screen (tabs, album, viewer, editor, collage, free-up,
settings, trash, all-albums) and as the multi-select bar.

### 6.3 SelectionBar (multi-select)
GlassTopBar variant: close icon, "N selected" title, actions share /
favorite / delete (+ select-all where a list context exists).
Used on: Photos, Search, Album detail. Trash uses restore/delete-forever.

### 6.4 GlassIconButton
48dp circle, real glass with button values (blur 4dp, lens 12/24dp),
24dp icon, OnSurface tint (accent when selected). Used floating over
content (e.g. video play). Inside bars use BarIconButton instead.

### 6.5 BarIconButton
48dp circle touch target, no surface, 24dp icon OnSurface. Used inside
glass bars and cards.

### 6.6 GlassButton
Min height 52dp, Pill radius, padding 20dp horizontal / 12dp vertical,
real glass button values when a backdrop is passed, else glass-look.
Optional 20dp icon + titleMedium label, 8dp gap. Primary: accent fill
alpha 0.85 over glass, white label/icon. Disabled: accent alpha 0.35.
Used on: permission, save actions, customize, free-up, dialogs.

### 6.7 GlassCard (in-content)
Card radius 22dp, Surface alpha 0.66, 1dp Outline border, optional click.
Never drawBackdrop (inside recorded content). Used for: Pinned cards,
settings groups, free-up rows, on-this-day, limited-access banner.

### 6.8 SectionHeader
Title titleLarge left, optional accent action label right (40dp+ target),
padding 16dp horizontal, 20dp top, 12dp bottom. Used on Albums/More/Settings.

### 6.9 SettingRow
Min height 56dp, padding 16/12dp. 36dp icon tile (Xs radius, accent alpha
0.14, 20dp accent icon), 12dp gap, title bodyLarge + optional subtitle
bodySmall muted, trailing control (switch / chevron / value).
Used on: Settings, More, Creativity, library rows.

### 6.10 LumaSwitch
Material Switch: checked track accent, thumb white; unchecked track
OnSurfaceMuted alpha 0.4, no border. Always with content description.

### 6.11 LumaSlider
Custom iOS-style slider (v0.1.1 — Material3 Slider replaced: its expressive
thumb rendered as an invisible white gap on light cards on Bishal's phone).
48dp touch target, continuous 6dp pill track (inactive OnSurfaceMuted
alpha 0.35), accent fill up to the thumb centre, 26dp white thumb with
1dp Outline border + 3dp shadow centred exactly on the value. Tap and
horizontal drag across the full width; progress semantics for accessibility.
Used on: editor adjustments, glass intensity, grid columns, video seek,
collage gap.

### 6.12 FilterChip
Min height 40dp, Pill, padding 16/8dp, labelMedium. Selected: accent fill,
white label. Unselected: Surface alpha 0.66 + Outline border, OnSurface
label. Used on: filter rows, search types, editor tabs/filters/crop,
theme, slideshow interval, free-up sections.

### 6.13 Search field
OutlinedTextField, Pill shape, leading search icon, clear (×) trailing
when non-empty, placeholder "Search name, album, date…". Search tab only.

### 6.14 PinnedCard
GlassCard height 76dp, padding 12dp: 56dp cover (Sm radius) or accent-tile
icon when empty, 12dp gap, name titleMedium 1 line, count row (16dp icon +
bodySmall muted). Two per row, 12dp gaps. Pinned set: All photos, Camera,
Screenshots, Videos, Favorites (user-customizable in Settings).

### 6.15 AlbumCard
Square cover (AlbumCover radius 20dp, center-crop thumbnail), 4dp gap,
name bodyMedium Medium max 2 lines, count bodySmall muted. Whole card
tappable. Three per row on Albums tab (first 9), then "Other albums" card.

### 6.16 Timeline grid + date headers
LazyVerticalGrid, columns user setting 2–6 (default 3), GridGap 3dp,
bottom padding BottomBarClearance on tabs. Day headers (Today / Yesterday /
"EEEE, d MMMM" / "d MMMM yyyy") titleMedium, padding 16dp start, 16dp top,
8dp bottom, full-span. Grouping only for newest/oldest sort.

### 6.17 MediaCell (thumbnail)
Uniform square (fillMaxWidth + aspectRatio 1:1 — v0.1.1: aspectRatio alone
let thumbnail intrinsic size stagger row heights), Thumb radius 4dp,
center-crop MediaStore thumbnail (512px,
LruCache). Video: bottom-start play icon 16dp white + DurationBadge.
Favorite: bottom-end 18dp white heart (hidden in selection mode).
Selected: black alpha-0.25 overlay + SelectionBadge top-end.
Long-press enters multi-select; tap toggles in selection mode, else viewer.

### 6.18 Badges
DurationBadge: black alpha-0.55 pill, min height 20dp, padding 7/2dp,
labelSmall white (e.g. "0:10"). SelectionBadge: 26dp circle, 2dp white
border; selected accent fill + white ✓; unselected black alpha-0.35.

### 6.19 Viewer chrome
iPhone Photos layout (Bishal's reference + approval, 26 Dec 2026 — replaces
the v0.1.0 black background + grey pill bars). Background ViewerBackground
token: white #FFFFFF light / black #000000 dark; photo full-width centred
(Fit). Clean full-width liquid-glass bars (real backdrop blur/lens, square
corners, no pill, no heavy grey): top bar = back arrow left, title full
date "December 7, 2026" (MMMM d, yyyy, titleLarge, OnSurface), subtitle
time "0:12" (H:mm, bodyMedium, OnSurfaceMuted — readable on the light
glass), top-right slideshow play/pause icon (only when >1 item). Bottom
bar = 5 icon-only actions, equal weight, 26dp icons, 48dp targets, NO
labels: Share (IosShare), Edit (EditNote; video shows "Editing is for
photos" toast), Favorite (heart outline, filled accent when favorited),
Delete (DeleteOutline), More (… inside 30dp OnSurface circle). More sheet:
counter "N of M · Album" (counter lives here + Details Position row, never
in the top bar), Set as wallpaper (photos), Details, Play/Pause slideshow
— nothing removed, only moved. Pager swipe; photo pinch zoom 1–6× +
double-tap 2.5×; tap toggles chrome (fade 160–260ms). Video page: same
chrome, VideoView, center glass play button 72dp when paused, seek panel
(black alpha-0.45, Lg radius, white text) above the bottom bar with
play/pause, times, LumaSlider.

### 6.20 Editor controls (Xiaomi-style pro editor, Bishal's references 2026-12-26)
Clean viewer-background (white light / black dark), one preview surface.
Top bar: X close, divider, Undo/Redo (greyed when unavailable), right
"Save" text button (accent) + overflow (Save as copy / Details / Reset
all edits). Save ALWAYS writes an edited copy to Pictures/Luma Gallery;
original never overwritten. Remove Background saves a transparent PNG.
Press-and-hold compare icon below preview shows original (all tabs except
Crop). Undo/redo = EditState history snapshots (slider/crop/markup commit
on release); Reset returns to original.
Bottom tabs (horizontal scroll, selected = dark pill): Crop | AI Edit |
Adjust | Filter | Watermark | Markup. No dead tabs/cards.
- Crop: crop frame with corner handles + rule-of-thirds grid, drag
  corners/frame; flip icon left, Reset center, rotate-90 right;
  straighten tick ruler -30..30° (center tick accent); tool cards
  Aspect ratio (Free/Original/1:1/4:5/3:4/4:3/16:9/9:16), Rotate,
  Horizontal (= flip horizontal), Vertical (= flip vertical), Auto
  (= Auto Enhance). No Distortion card (not implemented).
- AI Edit (on-device only, zero budget, no server; v0.2.0 Phase 1+2):
  dropdown groups (Bishal's rule) Background / Portrait / Enhance /
  Erase & Select / Document & Text / Creative, one open at a time,
  panel scrolls (max 300dp) inside the glass editor panel.
  Background: Blur / Remove / Replace (solid color swatches or picked
  photo) / Selective Color / Sticker (trim + white outline, PNG save)
  via ML Kit Subject Segmentation (unbundled) with MediaPipe
  SelfieSegmenter fallback (bundled 0.25 MB). Portrait: Face Brighten
  (ML Kit Face Detection, unbundled since v0.2.0), Hair Color
  (MediaPipe HairSegmenter 0.78 MB, 8 colors + amount), ID Photo
  (35×45/51×51/33×48 mm center crop, white/blue bg, 4×6 print sheet
  save). Enhance: Auto Enhance (classical histogram), Low Light
  (classical gamma/shadow lift — Zero-DCE++ weights are CC BY-NC,
  excluded on license, never mislabeled), Upscale 4x (Real-ESRGAN
  general-x4v3 LiteRT bundled 3.5 MB BSD-3, 128px tiles, blend slider,
  output cap 8192). Erase & Select: Object Eraser brush overlay
  (classical diffusion fill built in; MI-GAN LiteRT 16.3 MB MIT as
  downloadable module, Settings → AI modules, SHA-256 verified,
  offline after), Tap Select (MediaPipe magic_touch 6.2 MB legacy
  interactive segmenter; cut/blur-rest/color-pop). Document & Text:
  Copy Text OCR Latin + Devanagari/Nepali (ML Kit unbundled, copy/share
  dialog), Doc Enhance (classical paper-whiten + sharpen), Scan Doc
  (ML Kit Document Scanner, saves JPEG pages), Smart Labels (ML Kit
  Image Labeling unbundled). Creative: Painting/Sketch/Pop/Mosaic Art
  (classical posterize/saturation — Magenta ONNX omitted because ONNX
  Runtime adds ~36 MB arm64; MODNet omitted for same reason).
  Every feature: preview, compare-hold, undo/redo via EditState,
  Save composites a copy, honest limit line + error toast, background
  thread. Baked transforms (eraser/upscale/art/low-light/document)
  recompute in the pipeline at preview and save resolution.
  arm64-v8a only from v0.2.0 (native AI libs). AI modules section in
  Settings (§6.24 pattern): download progress, delete, offline-ready
  state. Future cloud AI with user's own API key is a later phase.
- Adjust: sub-tabs Tone (Exposure, Brightness, Contrast, Lightness,
  Highlights, Shadows) | Colors (Saturation, Warmth, Tint, Vibrance) |
  Details (Sharpness, Clarity, Vignette, Grain). Tool cards horizontal;
  selected tool shows LumaSlider -100..100 with value above cards.
- Filter: category row (expand chevron, None=Original, Favorites,
  Popular, Film, Classic); thumbnail cards render the user's own photo
  with the filter + name; intensity slider 0-100%; heart favorites
  persisted. Popular: Bright, Vivid, Blue Dream, Pine, Wild, Warm,
  Cool, Mono. Film: Retro, Faded, Grain Film, Cinema. Classic: Sepia,
  Black & White, Vintage, Soft, Dramatic.
- Watermark: Frame section cards None/1:1/3:4/4:3/16:9/9:16/3:2/2:3 —
  photo fit on ratio canvas, no distortion, border white/black/accent +
  thickness slider. Watermark text section (scrollable): text field,
  position bottom-right/left/center, center, top-right/left, size +
  opacity sliders, white/black color. Empty text = no watermark.
- Markup: floating rounded toolbar in reference order Pen, Mosaic,
  Eraser, Shapes, Text, Signature, Sticker. Pen: color palette + brush
  size. Mosaic: pixelates dragged area. Eraser: removes markup touched.
  Shapes: rectangle/circle/arrow/line drag-place, color + width. Text:
  type, tap to place, drag to move, color. Signature: draw once on
  photo, becomes a placed object. Sticker: vector Star/Heart/Check/
  Arrow badges (no emoji), tap place, drag move, size slider, delete.
  All markup coordinates normalized to the cropped image and composited
  at full resolution on Save.

### 6.20b Glass everywhere (v0.2.0, Bishal's order; v0.2.1 corrections)
Real backdrop blur (sibling topology §2 only): floating bottom bar,
top bars, selection bar, viewer chrome. Consistent translucent tint
(separate windows / inside recorded content, where drawBackdrop would
self-record): GlassCard (CardAlpha 0.82 + glass border, NO shadow),
filter chips + collapsible headers (ChipAlpha 0.74 pill), search field
container, dialogs/sheets/menus (DialogAlpha 0.95 via color scheme
surface containers incl. surfaceContainerLow), update card (frosted
UpdateCardAlpha 0.96, 548dp fixed, 3 feature bullets/page, pager
weight(1f) so dots/size/buttons never overlap), glass toast pill.
v0.2.1 WHITE-BAND RULE: never Modifier.shadow under a translucent
surface — the shadow silhouette renders through it as a grey frame +
white rectangle band (Bishal's Albums/More/Settings screenshots).
Depth = 1dp glass border + alpha only. FallbackAlpha 0.90,
PanelAlpha 0.86. Editor is EXEMPT from glass (v0.2.1 reference):
flat clean background, small grey rounded tool chips (icon top-right,
label bottom-left), selected chip/tab pill Editor.SelectedYellow
#FFB300 with black text, ruler centre tick yellow, all 6 tabs
(Crop/AI Edit/Adjust/Filter/Watermark/Markup) equal-weight visible,
no glass panel, no white band — all editor tabs. Pinch grid (v0.4.1 root-cause fix, Bishal video): NO whole-grid
transform/scale ever (that shrank the grid to a centre cluster).
Continuous pinch value drives fractional-column cell sizes
(FractionalColumns): cells resize smoothly, grid always full width,
partial column slides in at edge, headers/grouping/thumb size frozen
mid-pinch, regroup + scroll re-anchor once on settle, snap to nearest
2-12, Settings sync. Shared by Photos/Search/Album/Trash. Albums: pinned name full (wraps),
counts fully visible, video covers show extracted first frame,
clean placeholder thumbnails, scroll-edge scrim, last row clears
floating nav (nav inset + BottomBarClearance). Search: one search
field only, no duplicate title bar. One token set in
DesignTokens.Glass/Editor; glass off removes backdrop blur and
raises tint alpha to near-opaque; intensity scales blur/lens.
Performance: at most two real-blur surfaces per screen, never
per-thumbnail. Fallback <API31 plain translucent, lens <API33 off.

### 6.21 Collage
Pick grid (MediaCells, selection badges, max 6), live preview (white
background, gap slider 0–32dp, columns 2/3 chips, square cells Xs radius),
Save collage primary button in top bar. Saves to Pictures/Luma Gallery.

### 6.22 Sheets & dialogs
ModalBottomSheet (Material3 default shape; content padding 20dp,
navigation-bars padding): Sort & grid, photo Details. Sheets use plain
surface (separate window — never drawBackdrop). Dropdown menus for
overflow (Free up space / Recently deleted / Collage / Settings) and
album options (Hide/Unhide, Select all). System dialogs only for
MediaStore trash/delete consent.

### 6.23 Empty / error / permission states
EmptyState: 84dp circle (Surface alpha-0.66, Outline border, 38dp muted
icon), titleLarge title, bodyMedium muted message centered, optional
primary GlassButton action. Padding 24dp. Used for: no photos, no search
results, empty album/trash/free-up, load error (Try again), permission
screen (Allow access + App settings). Loading: accent progress indicator
+ "Loading your library…".

### 6.24 Settings rows & groups (v0.1.3 minimalist — Bishal's phone feedback)
Dropdown sections: every Settings group (Appearance, Liquid glass,
Customize pinned, Library, Sharing & slideshow, App update, About) and
More → Library is a CollapsibleSection — tap header (bodyMedium SemiBold
15sp, summary of current value on the right when closed, 20dp chevron
rotating 180°) to expand/collapse, state remembered in-session
(rememberSaveable); Appearance + App update start expanded, the rest
closed. Bishal's rule: a section whose options occupy too much space goes
in a dropdown. Minimalist scale: SectionHeader is a small muted label
(labelMedium SemiBold, muted), SettingRow min height 50dp, 30dp icon tile
(accent alpha 0.10, 17dp icon), row title bodyMedium 15sp, subtitle
bodySmall, switch scaled 0.82, GlassButton min height 44dp bodyMedium
Medium with softer primary alpha 0.72. Typography lightened: titleLarge
18sp SemiBold, titleMedium 15sp Medium, bodyLarge 15sp. Customize pinned
rows use distinct icons (Photo/CameraAlt/Screenshot/VideoLibrary/Favorite),
never one repeated pin. Settings top chrome sits on a background-alpha-0.72
scrim so scrolled headers never collide with the status bar.
BottomBarClearance 168dp (+ navigation-bar inset on tab lists) so the
More Tools card fully clears the floating nav at scroll end.
GlassCard group (16dp horizontal margin). Rows per §6.9.
Accent picker: 6 equal-weight slots across the card, each a full circle
min(48dp, slot width) centred in its slot (v0.1.1 overflow fix — fixed
48dp circles + 12dp gaps needed 348dp and squeezed the 6th circle into an
oval), selected 3dp OnSurface border + white check, 48dp slot touch target.
Theme/filter chips per §6.12. In-card label rows (Theme, Accent color,
Grid columns, Slideshow, About) use the same 30dp icon tile as SettingRow
§6.9 so icons align (v0.1.1 audit).

### 6.25 UpdateCard (in-app updater, v0.1.2 — Bishal's standing app-release rule)
Fixed-size 340×480dp centred dialog (shrinks only to fit a smaller screen),
Sheet radius 28dp, padding 20dp. A dialog is a separate window, so per §2 it
uses the translucent glass-look (`glassSurface` with no backdrop,
FallbackAlpha 0.78, 1dp glass border) and NEVER drawBackdrop — this is also
the fallback when glass is off / on old APIs. Layout never resizes between
states: 36dp accent icon tile (§6.9) + "Update available" titleLarge +
"Luma Gallery X is ready (you have Y)" bodyMedium muted; "What's new"
titleMedium; HorizontalPager height 176dp paging the release-notes feature
bullets 4 per page (check icon 20dp accent + bodyMedium, max 3 lines each),
page dots row 20dp (selected 8dp accent, others 6dp muted alpha 0.4, hidden
for one page); fixed 64dp status area (download size / LinearProgressIndicator
accent on muted-alpha-0.35 track + "Downloading… N% (x MB of y MB)" /
honest error in Danger / install-permission explanation); primary GlassButton
full width ("Update now" → "Downloading…" disabled → "Retry" on error →
"Open settings" → "Install update" when install permission is missing);
secondary row GlassButtons "Later" (error state: "Close") + "Skip this
version", disabled while downloading. Behaviour: silent GitHub Releases
check on every app open (Settings toggle, default on; offline/failure silent,
never blocks); Later reminds after 24h, Skip hides that version; manual
Settings check always reports up-to-date / card / error. Download goes to
cacheDir/updates/, size-verified against the release asset, then the system
installer opens via FileProvider. No APK asset in the release = honest
message on the card, Update now disabled. Settings gains an "App update"
section (§6.24 pattern): current version, last checked + result, check-on-open
switch, primary "Check for updates" GlassButton ("Checking…" while running).

## 7. Screen map
Photos (timeline + filter chips + sort sheet) · Albums (Pinned, On this
day, Albums, Creativity, More, Customize) · Search · More (Creativity,
Library, Tools) · Album detail · All albums (hide/unhide) · Viewer ·
Editor · Collage · Free up space · Recently deleted · Settings.
UpdateCard dialog overlays any screen when a newer GitHub release is found.
Navigation: floating GlassBottomBar (4 tabs) + full-screen routes above it.
Back stack (v0.1.3, Bishal's rule — one Back = exactly one step): explicit
route stack, Tabs at root, navigation pushes, Back pops one entry (viewer
returns to its album/grid, editor returns to viewer). Priority: dialogs/
sheets/menus dismiss first (system), editor unsaved-edits confirm, then
clear multi-selection / active search, then pop route, then non-Photos tab
→ Photos, only root Photos Back exits the app.

## 8. Accessibility & quality rules
- Touch targets ≥48dp (chips ≥40dp with spacing), icon-only controls have
  content descriptions, text contrast ≥4.5:1 on surfaces, glass surface
  alpha chosen for readability over photos.
- Lazy grids with stable keys; thumbnails cached; no per-frame
  recomposition; glass surfaces kept few (§2).
- No fake/dead buttons: anything not implemented is omitted or clearly
  labeled. No account, no server, offline-first. Only network use: the
  optional GitHub update check/download (v0.1.2, toggleable) and the
  one-time ML Kit model download; photos never leave the phone.


## Pro Mode (v0.3.0 Phase 1 grade; v0.4.0 Phase 2 RAW + Phase 3 — Bishal approved 26 Dec 2026)
- Placement: editor top **Simple | Pro** pill toggle (grey chip bg,
  selected EditorYellow + black text). Simple = existing 6-tab reference
  editor unchanged. Pro swaps bottom tabs to **Develop | Grade | Effects |
  Presets | Mask** (5 tabs, roomy, yellow selected pill). More → Creativity →
  Pro Mode opens a photo-picker grid into Pro (RAW badge on RAW files).
- RAW (DNG/CR2/CR3/NEF/ARW/RAF/ORF/RW2/PEF/SRW) opens straight in Pro
  Develop, decoded by LibRaw (CDDL-1.0 election, NOTICE + Settings >
  About; native/lumaraw_jni.cpp + build script in repo, .so arm64).
  True WB Temp Kelvin/Tint + presets, exposure EV + highlight recovery
  in decode, demosaic Fast/Quality chips; banner shows camera/EXIF
  summary or honest embedded-preview fallback note. Undecodable RAW
  shows a clear message, never a fake editor. RAW badge (yellow) on
  grid thumbnails, picker and Details. Preview half-size + cached,
  export full decode (6000px cap) tiled grading.
- Phase 3: Mask tab brush (paint/erase/invert/feather/brush size,
  Mask Exposure/Clarity/Saturation, yellow tint overlay while painting);
  History in editor ⋮ menu (numbered steps, tap to jump, Current marked);
  XMP sidecar export/import + Sync to photos / Sync to RAW-files in
  Presets tab. In-app RAW capture deferred honestly (Camera2 RAW_SENSOR
  varies by phone) — not faked.
- Polish (Bishal screenshot 26 Dec): Pro sliders EditorYellow track
  (LumaSlider trackColor), value column 60dp one-line (+0.0EV), panel
  bottom clearance 30dp so last row clears tab bar, preview padding Xs
  for larger photo.
- Pro panels: flat editor background (no glass panel inside editor),
  dropdown groups (White Balance/Tone/Presence/Detail/Lens; Curves/HSL/
  Wheels/Split; LUT/B&W/Film), grey chips, yellow selected, minimalist
  sliders with value right. Curves card with grid/diagonal/points; wheels
  are hue discs with puck; HSL color dots with yellow ring.
- Scopes row chips (Histogram/Parade/Clipping/Split) above panel;
  histogram+parade render under preview in dark translucent cards;
  clipping paints red/blue on preview; split drag handle yellow.
- Export dialog: JPEG quality slider (+EXIF copy note) / PNG / TIFF 16-bit
  chips; Save in Pro opens Export. Back: Pro → Simple is one step, then
  discard-confirm/exit. Undo/redo act on the active mode.
- Pipeline (own code, offline): spatial NR/texture/clarity/sharpness,
  per-pixel tone/WB/HSL/wheels/split/curves/LUT/B&W/fade/halation/
  vignette/grain; preview downscaled+debounced, export tiled strips.

## Changelog
- 2026-12-26 — v0.4.0 Pro polish + RAW Phase 2 (LibRaw) + Phase 3
  (mask brush/history/XMP/batch sync), Bishal: all remaining phases
  complete before publish. RAW capture deferred honestly.
- 2026-12-26 — v0.3.0 Pro Mode Phase 1 (Bishal approved): Simple|Pro
  toggle, Develop/Grade/Effects/Presets, curves/HSL/wheels/split/LUT
  import+looks/scopes/presets+batch/JPEG-PNG-TIFF export, More picker,
  RAW honest Phase 2 note. Pro Mode section above.
- 2026-12-26 — v0.4.1 pinch root-cause fix: whole-grid scale removed,
  fractional-column cell-size pinch (full width always). §6.20b updated.
- 2026-12-26 — v0.2.1 (Bishal's phone problems, all fixed together):
  update card frosted/readable, feature lines never clip; pinch grid
  continuous-scale smooth, stable headers; Albums pinned/counts/video
  covers/placeholders/top-bar scrim; Search single field; white-band
  root cause removed app-wide (no shadow under translucent glass,
  alphas raised); editor all tabs Xiaomi-reference flat style with
  yellow selected chips/tabs, all 6 tabs visible. §6.20b updated.
- 2026-12-26 — v0.2.0 mega release (Bishal: all features, one release):
  AI Edit Phase 1+2 (§6.20 dropdown groups, models/licenses/sizes and
  honest omissions documented there), Settings AI modules, glass
  everywhere (§6.20b tokens Panel/Chip/DialogAlpha + shadows, editor
  panel real blur, glass toast, dialog tint), arm64-only, face
  detection unbundled. Includes v0.1.3 base below.
- 2026-12-26 — v0.1.3 also: pinch-zoom Photos grid (Samsung reference
  video): two-finger pinch 2–12 columns, snap+haptic per level, headers
  day → month (≥6 cols) → year (≥8 cols), synced/persisted with Settings
  Grid columns (slider range now 2–12); smoothness pass: cell-size
  thumbnail decode (640/384/256/192px by columns), index map instead of
  per-cell indexOf, animateItem placement, editor preview pipeline on
  Dispatchers.Default with 24ms debounce (previous preview retained),
  viewer bitmap 2560→1920.
- 2026-12-26 — v0.1.3 (Bishal's phone feedback + standing UX rules): back
  stack fixed (one Back = one step, editor discard confirm, selection/search
  clear first, root-only exit); Settings minimalist redesign + dropdown
  CollapsibleSections (§6.24); distinct pinned icons; BottomBarClearance
  128→168dp (More Tools behind nav); Settings top scrim vs status-bar
  collision; typography lightened (titleLarge 18, titleMedium 15 Medium,
  bodyLarge 15), SettingRowMinHeight 56→50.
- 2026-12-26 — v0.1.2 in-app updater (Bishal's standing app-release rule):
  UpdateCard element §6.25 (fixed 340×480dp translucent glass dialog,
  swipeable feature pages from release-notes bullets, in-app download with
  progress + size verification, system installer via FileProvider,
  install-permission settings route, Later 24h / Skip version), Settings
  "App update" section, silent check-on-open (default on, toggleable,
  offline-safe), About/privacy text corrected for the update-check network
  use. New size tokens UpdateCardWidth/Height, UpdatePagerHeight.
- 2026-12-26 — v0.1.1 phone-test bug fixes (Bishal's screenshots): accent
  row equal-weight slots (no squeezed 6th circle); LumaSlider rebuilt as
  custom iOS slider (visible thumb, continuous track); BottomBarClearance
  104→128dp so last content clears floating nav; top content padding uses
  real status-bar inset + TopBarClearance on every screen (chips no longer
  under top pill); TabUnselected token for nav contrast over dark photos;
  timeline cells uniform square; Settings in-card icons use SettingRow tile.
  Viewer redesigned to Bishal's iPhone Photos reference (clean white/dark
  background, date+time top bar, 5 icon-only bottom actions, More sheet
  with Wallpaper/Details/Slideshow/counter) — his explicit approval
  overrides the v0.1.0 viewer spec. Editor rebuilt to Bishal's Xiaomi
  references: Crop/AI Edit/Adjust/Filter/Watermark/Markup tabs, straighten
  ruler, Adjust Tone/Colors/Details, Filter categories with own-photo
  thumbnails, Frame+watermark text, 7-tool Markup, AI Edit beside Crop
  (Background Blur + Remove Background first, ML Kit on-device).
- 2026-12-26 — v0.1.0 initial locked design (Bishal's direct-build order;
  reference screenshots + Kyant Backdrop 2.0.2 liquid glass). Working name
  Luma Gallery, package com.bishalaryal.lumagallery.
