package com.bishalaryal.lumagallery.ui.screens

import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.AutoFixOff
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.Path as ComposePath
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.CropRotate
import androidx.compose.material.icons.filled.Details
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Highlight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vignette
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bishalaryal.lumagallery.data.AiModules
import com.bishalaryal.lumagallery.data.MediaItem
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.bishalaryal.lumagallery.data.MediaRepository
import com.bishalaryal.lumagallery.data.Prefs
import com.bishalaryal.lumagallery.data.RawEngine
import com.bishalaryal.lumagallery.data.RawInfo
import com.bishalaryal.lumagallery.data.formatSize
import com.bishalaryal.lumagallery.ui.elements.BarIconButton
import com.bishalaryal.lumagallery.ui.elements.LumaSlider
import com.bishalaryal.lumagallery.ui.theme.DesignTokens
import com.bishalaryal.lumagallery.ui.theme.LocalLumaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pro editor (Bishal's Xiaomi/iOS-style references, 26 Dec 2026).
 * One preview surface. Tabs: Crop / Adjust / Filter / Watermark / Markup.
 * Every tool is composited into the saved copy; original never overwritten.
 * Undo/redo snapshot the whole EditState (slider commits on release).
 */

private data class MarkupStroke(
    val points: List<Pair<Float, Float>>, // normalized to final cropped image
    val color: Int,
    val width: Float, // fraction of image width
    val kind: String = "pen", // pen | mosaic
)

/** Shape / text / sticker / signature object, normalized coords. */
private data class MarkupObject(
    val kind: String, // rect|circle|arrow|line|text|sticker|signature
    val x: Float, val y: Float, val x2: Float = x, val y2: Float = y,
    val color: Int = 0xFFFF3B30.toInt(),
    val width: Float = 0.008f,
    val text: String = "",
    val size: Float = 0.16f, // fraction of image width (text/sticker/signature)
    val points: List<Pair<Float, Float>> = emptyList(), // signature, pad-normalized
)

private data class EditState(
    val cropL: Float = 0f, val cropT: Float = 0f,
    val cropR: Float = 1f, val cropB: Float = 1f,
    val aspect: String = "Free",
    val rotation90: Int = 0,
    val flipH: Boolean = false,
    val flipV: Boolean = false,
    val straighten: Float = 0f, // -30..30 degrees
    val adjust: Map<String, Float> = emptyMap(), // tool -> -100..100
    val filter: String = "None",
    val filterIntensity: Float = 1f,
    val watermarkText: String = "",
    val watermarkPos: String = "Bottom right",
    val watermarkSize: Float = 0.05f, // fraction of width
    val watermarkOpacity: Float = 0.85f,
    val watermarkColor: String = "White", // White | Black
    val frame: String = "None", // None | 1:1 | 3:4 | 4:3 | 16:9 | 9:16 | 3:2 | 2:3
    val frameColor: String = "White", // White | Black | Accent
    val frameBorder: Float = 0.04f, // fraction of canvas width
    val frameAccent: Int = 0xFF0A84FF.toInt(), // set from app accent when chosen
    val strokes: List<MarkupStroke> = emptyList(),
    val objects: List<MarkupObject> = emptyList(),
    val aiMode: String = "None", // None|Blur|Remove|Replace|Selective|Sticker|IdPhoto|TapBlur|TapRemove|TapColor
    val aiIntensity: Float = 0.7f,
    val faceBrighten: Float = 0f, // 0..1
    val bgColor: Int = 0xFFFFFFFF.toInt(), // background replace / ID photo color
    val bgPhoto: Boolean = false, // replace background with a picked photo
    val hairColor: Int = 0xFF7B3F00.toInt(),
    val hairAmount: Float = 0f, // 0..1, 0 = off
    // Baked whole-image AI (recomputed in pipeline at preview/save resolution):
    val aiKind: String = "None", // None|Eraser|Upscale|Art|LowLight|Document
    val aiParam: Float = 0.8f, // blend/strength 0..1
    val aiStyle: String = "Painting",
    val eraserStrokes: List<MarkupStroke> = emptyList(),
    val idSize: String = "35x45", // ID photo preset mm
) {
    fun adj(tool: String): Float = adjust[tool] ?: 0f
    fun withAdj(tool: String, v: Float): EditState = copy(adjust = adjust + (tool to v))
}

private data class FilterDef(
    val name: String, val sat: Float = 1f, val contrast: Float = 1f,
    val bright: Float = 0f, val warm: Float = 0f, val tint: Float = 0f,
    val fade: Float = 0f, val grain: Float = 0f, val vignette: Float = 0f,
    val sepia: Float = 0f,
)

private val FilterCategories: Map<String, List<FilterDef>> = mapOf(
    "Popular" to listOf(
        FilterDef("Bright", sat = 1.05f, bright = 22f, contrast = 0.96f),
        FilterDef("Vivid", sat = 1.5f, contrast = 1.12f),
        FilterDef("Blue Dream", sat = 1.1f, warm = -26f, tint = 6f, bright = 6f),
        FilterDef("Pine", sat = 1.15f, tint = -14f, contrast = 1.06f, warm = -6f),
        FilterDef("Wild", sat = 1.65f, contrast = 1.22f, warm = 10f),
        FilterDef("Warm", warm = 30f, sat = 1.1f),
        FilterDef("Cool", warm = -30f, sat = 1.05f),
        FilterDef("Mono", sat = 0f, contrast = 1.08f),
    ),
    "Film" to listOf(
        FilterDef("Retro", sat = 0.82f, fade = 0.28f, warm = 14f, grain = 0.35f),
        FilterDef("Faded", sat = 0.75f, fade = 0.45f, bright = 10f),
        FilterDef("Grain Film", sat = 0.9f, contrast = 1.05f, grain = 0.8f, vignette = 0.3f),
        FilterDef("Cinema", sat = 0.92f, contrast = 1.18f, warm = -10f, vignette = 0.45f),
    ),
    "Classic" to listOf(
        FilterDef("Sepia", sepia = 1f, contrast = 1.02f),
        FilterDef("Black & White", sat = 0f, contrast = 1.22f),
        FilterDef("Vintage", sepia = 0.55f, fade = 0.3f, vignette = 0.35f),
        FilterDef("Soft", sat = 0.92f, bright = 16f, contrast = 0.9f, fade = 0.18f),
        FilterDef("Dramatic", sat = 1.2f, contrast = 1.35f, vignette = 0.55f),
    ),
)

private fun filterDef(name: String): FilterDef? =
    FilterCategories.values.flatten().firstOrNull { it.name == name }

private fun identityMatrix() = floatArrayOf(
    1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f,
    0f, 0f, 1f, 0f, 0f, 0f, 0f, 1f, 0f, 0f,
)

private fun lerpMatrix(a: FloatArray, b: FloatArray, t: Float): FloatArray =
    FloatArray(20) { a[it] + (b[it] - a[it]) * t }

/** Color matrix for adjust tools + filter (intensity-interpolated). */
private fun colorMatrix(state: EditState): ColorMatrix {
    val m = ColorMatrix()
    // saturation (adjust + filter)
    val f = filterDef(state.filter)
    val fi = if (f == null) 0f else state.filterIntensity
    val sat = (1f + state.adj("Saturation") / 100f) * (1f + ((f?.sat ?: 1f) - 1f) * fi)
    m.postConcat(ColorMatrix().apply { setSaturation(sat.coerceAtLeast(0f)) })
    // exposure (scale) + brightness (offset) + contrast + lightness handled per-pixel
    val exposure = 2.0.pow((state.adj("Exposure") / 100.0)).toFloat()
    val contrast = (1f + state.adj("Contrast") / 200f) * (1f + ((f?.contrast ?: 1f) - 1f) * fi)
    val scale = exposure * contrast
    val bright = state.adj("Brightness") * 0.7f + (f?.bright ?: 0f) * fi
    val offset = (-0.5f * contrast + 0.5f) * 255f * exposure + bright
    m.postConcat(ColorMatrix(floatArrayOf(
        scale, 0f, 0f, 0f, offset,
        0f, scale, 0f, 0f, offset,
        0f, 0f, scale, 0f, offset,
        0f, 0f, 0f, 1f, 0f,
    )))
    // warmth (temperature) + tint (green/magenta)
    val warm = state.adj("Warmth") * 0.5f + (f?.warm ?: 0f) * fi
    val tint = state.adj("Tint") * 0.4f + (f?.tint ?: 0f) * fi
    m.postConcat(ColorMatrix(floatArrayOf(
        1f, 0f, 0f, 0f, warm,
        0f, 1f, 0f, 0f, tint,
        0f, 0f, 1f, 0f, -warm,
        0f, 0f, 0f, 1f, 0f,
    )))
    // fade (filter)
    val fade = (f?.fade ?: 0f) * fi
    if (fade > 0f) {
        val s = 1f - fade * 0.35f
        m.postConcat(ColorMatrix(floatArrayOf(
            s, 0f, 0f, 0f, fade * 42f,
            0f, s, 0f, 0f, fade * 42f,
            0f, 0f, s, 0f, fade * 42f,
            0f, 0f, 0f, 1f, 0f,
        )))
    }
    // sepia (filter), intensity-interpolated
    val sepiaAmt = (f?.sepia ?: 0f) * fi
    if (sepiaAmt > 0f) {
        val sepia = floatArrayOf(
            0.393f, 0.769f, 0.189f, 0f, 0f,
            0.349f, 0.686f, 0.168f, 0f, 0f,
            0.272f, 0.534f, 0.131f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f,
        )
        m.postConcat(ColorMatrix(lerpMatrix(identityMatrix(), sepia, sepiaAmt)))
    }
    return m
}

/** Per-pixel pass: highlights, shadows, lightness, vibrance, grain, vignette. */
private fun pixelPass(bmp: Bitmap, state: EditState): Bitmap {
    val f = filterDef(state.filter)
    val fi = if (f == null) 0f else state.filterIntensity
    val highlights = state.adj("Highlights") / 100f
    val shadows = state.adj("Shadows") / 100f
    val lightness = state.adj("Lightness") / 100f
    val vibrance = state.adj("Vibrance") / 100f
    val grain = max(state.adj("Grain") / 100f, (f?.grain ?: 0f) * fi)
    val vignette = max(state.adj("Vignette") / 100f, (f?.vignette ?: 0f) * fi)
    if (highlights == 0f && shadows == 0f && lightness == 0f &&
        vibrance == 0f && grain == 0f && vignette == 0f
    ) return bmp
    val w = bmp.width; val h = bmp.height
    val pixels = IntArray(w * h)
    bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    val cx = w / 2f; val cy = h / 2f
    val maxDist = kotlin.math.sqrt(cx * cx + cy * cy)
    var seed = 1234567
    fun rand(): Float { // deterministic grain
        seed = seed * 1103515245 + 12345
        return ((seed ushr 16) and 0x7fff) / 32767f - 0.5f
    }
    for (y in 0 until h) {
        for (x in 0 until w) {
            val i = y * w + x
            val p = pixels[i]
            var r = (p shr 16) and 0xff
            var g = (p shr 8) and 0xff
            var b = p and 0xff
            val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
            var factor = 1f
            if (highlights != 0f && lum > 0.5f) factor += highlights * (lum - 0.5f) * 1.2f
            if (shadows != 0f && lum < 0.5f) factor += shadows * (0.5f - lum) * 1.2f
            if (vignette > 0f) {
                val d = kotlin.math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy)) / maxDist
                factor *= 1f - vignette * 0.75f * d * d
            }
            r = (r * factor).roundToInt(); g = (g * factor).roundToInt(); b = (b * factor).roundToInt()
            if (lightness != 0f) {
                val gamma = 1f - lightness * 0.55f
                r = (255.0 * (r / 255.0).pow(gamma.toDouble())).roundToInt()
                g = (255.0 * (g / 255.0).pow(gamma.toDouble())).roundToInt()
                b = (255.0 * (b / 255.0).pow(gamma.toDouble())).roundToInt()
            }
            if (vibrance != 0f) {
                val mx = max(r, max(g, b)); val mn = min(r, min(g, b))
                val satNow = if (mx == 0) 0f else (mx - mn).toFloat() / mx
                val amt = vibrance * (1f - satNow)
                val avg = (r + g + b) / 3f
                r = (avg + (r - avg) * (1f + amt)).roundToInt()
                g = (avg + (g - avg) * (1f + amt)).roundToInt()
                b = (avg + (b - avg) * (1f + amt)).roundToInt()
            }
            if (grain > 0f) {
                val n = (rand() * grain * 90f).roundToInt()
                r += n; g += n; b += n
            }
            pixels[i] = (p and -0x1000000) or
                (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
        }
    }
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

/** 3x3 convolution for Sharpness / Clarity (unsharp-style) / blur when negative. */
private fun convolution(bmp: Bitmap, amount: Float): Bitmap {
    if (amount == 0f) return bmp
    val w = bmp.width; val h = bmp.height
    val src = IntArray(w * h); bmp.getPixels(src, 0, w, 0, 0, w, h)
    val out = IntArray(w * h)
    val a = amount.coerceIn(-1f, 1.6f)
    for (y in 0 until h) {
        for (x in 0 until w) {
            var r = 0f; var g = 0f; var b = 0f; var wsum = 0f
            for (dy in -1..1) for (dx in -1..1) {
                val xx = (x + dx).coerceIn(0, w - 1); val yy = (y + dy).coerceIn(0, h - 1)
                val p = src[yy * w + xx]
                val weight = if (dx == 0 && dy == 0) 1f + 4f * a else -a
                r += ((p shr 16) and 0xff) * weight
                g += ((p shr 8) and 0xff) * weight
                b += (p and 0xff) * weight
                wsum += weight
            }
            val norm = if (a < 0f) wsum else 1f
            out[y * w + x] = (src[y * w + x] and -0x1000000) or
                ((r / norm).roundToInt().coerceIn(0, 255) shl 16) or
                ((g / norm).roundToInt().coerceIn(0, 255) shl 8) or
                (b / norm).roundToInt().coerceIn(0, 255)
        }
    }
    val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    result.setPixels(out, 0, w, 0, 0, w, h)
    return result
}


/** Pixelate blocks along mosaic strokes (privacy mosaic). */
private fun applyMosaic(source: Bitmap, strokes: List<MarkupStroke>): Bitmap {
    val bmp = source.copy(Bitmap.Config.ARGB_8888, true)
    val w = bmp.width; val h = bmp.height
    val pixels = IntArray(w * h)
    bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    val original = pixels.copyOf()
    for (stroke in strokes) {
        val radius = (stroke.width * w / 2f).coerceAtLeast(6f)
        val block = max(8, (radius / 2.5f).roundToInt())
        val touched = HashSet<Int>()
        for (pt in stroke.points) {
            val cx = pt.first * w; val cy = pt.second * h
            val x0 = ((cx - radius) / block).toInt(); val x1 = ((cx + radius) / block).toInt()
            val y0 = ((cy - radius) / block).toInt(); val y1 = ((cy + radius) / block).toInt()
            for (by in y0..y1) for (bx in x0..x1) {
                val key = by * 100000 + bx
                if (!touched.add(key)) continue
                val px0 = (bx * block).coerceIn(0, w - 1); val py0 = (by * block).coerceIn(0, h - 1)
                val px1 = min(w, px0 + block); val py1 = min(h, py0 + block)
                var r = 0L; var g = 0L; var b = 0L; var n = 0
                for (yy in py0 until py1 step 2) for (xx in px0 until px1 step 2) {
                    val p = original[yy * w + xx]
                    r += (p shr 16) and 0xff; g += (p shr 8) and 0xff; b += p and 0xff; n++
                }
                if (n == 0) continue
                val avg = (0xff shl 24) or ((r / n).toInt() shl 16) or
                    ((g / n).toInt() shl 8) or (b / n).toInt()
                for (yy in py0 until py1) for (xx in px0 until px1) pixels[yy * w + xx] = avg
            }
        }
    }
    bmp.setPixels(pixels, 0, w, 0, 0, w, h)
    return bmp
}

private fun drawMarkupObject(canvas: Canvas, bmp: Bitmap, obj: MarkupObject) {
    val w = bmp.width.toFloat(); val h = bmp.height.toFloat()
    val paint = Paint().apply {
        color = obj.color; isAntiAlias = true
        style = Paint.Style.STROKE
        strokeWidth = obj.width * w
        strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    when (obj.kind) {
        "rect" -> canvas.drawRect(
            min(obj.x, obj.x2) * w, min(obj.y, obj.y2) * h,
            max(obj.x, obj.x2) * w, max(obj.y, obj.y2) * h, paint)
        "circle" -> canvas.drawOval(
            min(obj.x, obj.x2) * w, min(obj.y, obj.y2) * h,
            max(obj.x, obj.x2) * w, max(obj.y, obj.y2) * h, paint)
        "line" -> canvas.drawLine(obj.x * w, obj.y * h, obj.x2 * w, obj.y2 * h, paint)
        "arrow" -> {
            canvas.drawLine(obj.x * w, obj.y * h, obj.x2 * w, obj.y2 * h, paint)
            val angle = kotlin.math.atan2((obj.y2 - obj.y) * h, (obj.x2 - obj.x) * w)
            val head = obj.size * w * 0.35f
            for (da in listOf(2.6f, -2.6f)) {
                canvas.drawLine(obj.x2 * w, obj.y2 * h,
                    obj.x2 * w + head * cos(angle + da).toFloat(),
                    obj.y2 * h + head * sin(angle + da).toFloat(), paint)
            }
        }
        "text" -> {
            val tp = Paint().apply {
                color = obj.color; isAntiAlias = true
                textSize = obj.size * w
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                setShadowLayer(textSize * 0.06f, 0f, textSize * 0.03f,
                    android.graphics.Color.argb(120, 0, 0, 0))
            }
            canvas.drawText(obj.text, obj.x * w, obj.y * h, tp)
        }
        "signature" -> {
            if (obj.points.size >= 2) {
                val sw = obj.size * w * 2.2f; val sh = sw * 0.45f
                val path = Path()
                path.moveTo(obj.x * w + obj.points[0].first * sw,
                    obj.y * h + obj.points[0].second * sh)
                for (pt in obj.points.drop(1)) {
                    path.lineTo(obj.x * w + pt.first * sw, obj.y * h + pt.second * sh)
                }
                canvas.drawPath(path, paint)
            }
        }
        else -> { // sticker:<name>
            val name = obj.kind.removePrefix("sticker:")
            val s = obj.size * w
            val cx = obj.x * w; val cy = obj.y * h
            val fill = Paint().apply { color = obj.color; isAntiAlias = true; style = Paint.Style.FILL }
            when (name) {
                "heart" -> {
                    val path = Path().apply {
                        moveTo(cx, cy + s * 0.38f)
                        cubicTo(cx - s * 0.62f, cy - s * 0.05f, cx - s * 0.34f, cy - s * 0.52f, cx, cy - s * 0.18f)
                        cubicTo(cx + s * 0.34f, cy - s * 0.52f, cx + s * 0.62f, cy - s * 0.05f, cx, cy + s * 0.38f)
                        close()
                    }
                    canvas.drawPath(path, fill)
                }
                "check" -> {
                    canvas.drawCircle(cx, cy, s * 0.5f, fill)
                    val cp = Paint().apply {
                        color = android.graphics.Color.WHITE; isAntiAlias = true
                        style = Paint.Style.STROKE; strokeWidth = s * 0.11f
                        strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
                    }
                    val path = Path().apply {
                        moveTo(cx - s * 0.26f, cy)
                        lineTo(cx - s * 0.07f, cy + s * 0.2f)
                        lineTo(cx + s * 0.3f, cy - s * 0.22f)
                    }
                    canvas.drawPath(path, cp)
                }
                "arrow" -> {
                    val path = Path().apply {
                        moveTo(cx - s * 0.42f, cy - s * 0.16f)
                        lineTo(cx + s * 0.08f, cy - s * 0.16f)
                        lineTo(cx + s * 0.08f, cy - s * 0.42f)
                        lineTo(cx + s * 0.46f, cy)
                        lineTo(cx + s * 0.08f, cy + s * 0.42f)
                        lineTo(cx + s * 0.08f, cy + s * 0.16f)
                        lineTo(cx - s * 0.42f, cy + s * 0.16f)
                        close()
                    }
                    canvas.drawPath(path, fill)
                }
                else -> { // star
                    val path = Path()
                    for (i in 0 until 10) {
                        val r = if (i % 2 == 0) s * 0.5f else s * 0.21f
                        val a = -Math.PI / 2 + i * Math.PI / 5
                        val px = cx + (r * cos(a)).toFloat(); val py = cy + (r * sin(a)).toFloat()
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    canvas.drawPath(path, fill)
                }
            }
        }
    }
}


private fun maskAt(mask: SubjectMask, nx: Float, ny: Float): Float {
    val x = (nx * (mask.width - 1)).roundToInt().coerceIn(0, mask.width - 1)
    val y = (ny * (mask.height - 1)).roundToInt().coerceIn(0, mask.height - 1)
    return mask.values[y * mask.width + x]
}

private fun applySubjectAi(bmp: Bitmap, mask: SubjectMask, mode: String, intensity: Float, bgColor: Int = 0xFFFFFFFF.toInt(), bgBitmap: Bitmap? = null): Bitmap {
    val w = bmp.width; val h = bmp.height
    val pixels = IntArray(w * h); bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    if (mode == "Remove" || mode == "Sticker" || mode == "TapRemove") {
        for (y in 0 until h) for (x in 0 until w) {
            val conf = maskAt(mask, x.toFloat() / w, y.toFloat() / h)
            val alpha = (conf.coerceIn(0f, 1f) * 255).roundToInt()
            val i = y * w + x
            pixels[i] = (alpha shl 24) or (pixels[i] and 0x00ffffff)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }
    if (mode == "Replace" || mode == "IdPhoto" || mode == "Selective" || mode == "TapColor") {
        val bgScaled = bgBitmap?.let { Bitmap.createScaledBitmap(it, w, h, true) }
        val bgPixels = bgScaled?.let { val a = IntArray(w * h); it.getPixels(a, 0, w, 0, 0, w, h); a }
        for (y in 0 until h) for (x in 0 until w) {
            val conf = maskAt(mask, x.toFloat() / w, y.toFloat() / h)
            val fg = ((conf - 0.35f) / 0.3f).coerceIn(0f, 1f)
            val i = y * w + x
            val fgP = pixels[i]
            val bgP = when {
                mode == "Selective" || mode == "TapColor" -> {
                    val r = (fgP shr 16) and 0xff; val g = (fgP shr 8) and 0xff; val b = fgP and 0xff
                    val lum = (0.299f * r + 0.587f * g + 0.114f * b).roundToInt()
                    (0xff shl 24) or (lum shl 16) or (lum shl 8) or lum
                }
                bgPixels != null -> bgPixels[i]
                else -> bgColor
            }
            fun mix(shift: Int): Int {
                val a = (fgP shr shift) and 0xff; val b = (bgP shr shift) and 0xff
                return (b + (a - b) * fg).roundToInt().coerceIn(0, 255)
            }
            pixels[i] = (0xff shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }
    // Blur: strong downscale/upscale blur, composited outside the subject.
    val factor = (4 + intensity * 20).roundToInt().coerceAtLeast(2)
    val small = Bitmap.createScaledBitmap(bmp,
        max(1, w / factor), max(1, h / factor), true)
    val blurred = Bitmap.createScaledBitmap(small, w, h, true)
    val blurPixels = IntArray(w * h); blurred.getPixels(blurPixels, 0, w, 0, 0, w, h)
    for (y in 0 until h) for (x in 0 until w) {
        val conf = maskAt(mask, x.toFloat() / w, y.toFloat() / h)
        // feathered edge
        val fg = ((conf - 0.35f) / 0.3f).coerceIn(0f, 1f)
        val i = y * w + x
        val fgP = pixels[i]; val bgP = blurPixels[i]
        fun mix(shift: Int): Int {
            val a = (fgP shr shift) and 0xff; val b = (bgP shr shift) and 0xff
            return (b + (a - b) * fg).roundToInt().coerceIn(0, 255)
        }
        pixels[i] = (0xff shl 24) or (mix(16) shl 16) or (mix(8) shl 8) or mix(0)
    }
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

/** Recolor hair mask area toward target color, keeping luminance detail. */
private fun applyHairColor(bmp: Bitmap, mask: SubjectMask, color: Int, amount: Float): Bitmap {
    val w = bmp.width; val h = bmp.height
    val pixels = IntArray(w * h); bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    val tr = (color shr 16) and 0xff; val tg = (color shr 8) and 0xff; val tb = color and 0xff
    for (y in 0 until h) for (x in 0 until w) {
        val conf = maskAt(mask, x.toFloat() / w, y.toFloat() / h)
        val a = ((conf - 0.3f) / 0.4f).coerceIn(0f, 1f) * amount
        if (a <= 0f) continue
        val i = y * w + x; val p = pixels[i]
        val r = (p shr 16) and 0xff; val g = (p shr 8) and 0xff; val b = p and 0xff
        val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 128f
        fun mix(v: Int, t: Int): Int =
            (v + ((t * lum).coerceIn(0f, 255f) - v) * a).roundToInt().coerceIn(0, 255)
        pixels[i] = (p and -0x1000000) or (mix(r, tr) shl 16) or (mix(g, tg) shl 8) or mix(b, tb)
    }
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

/** Trim transparent borders; optional white sticker outline. */
private fun trimTransparent(bmp: Bitmap, outline: Boolean): Bitmap {
    val w = bmp.width; val h = bmp.height
    val pixels = IntArray(w * h); bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    var minX = w; var minY = h; var maxX = -1; var maxY = -1
    for (y in 0 until h) for (x in 0 until w) {
        if (((pixels[y * w + x] ushr 24) and 0xff) > 12) {
            if (x < minX) minX = x; if (x > maxX) maxX = x
            if (y < minY) minY = y; if (y > maxY) maxY = y
        }
    }
    if (maxX < 0) return bmp
    val pad = if (outline) max(6, w / 90) else 2
    minX = (minX - pad).coerceAtLeast(0); minY = (minY - pad).coerceAtLeast(0)
    maxX = (maxX + pad).coerceAtMost(w - 1); maxY = (maxY + pad).coerceAtMost(h - 1)
    val cropped = Bitmap.createBitmap(bmp, minX, minY, maxX - minX + 1, maxY - minY + 1)
    if (!outline) return cropped
    val out = Bitmap.createBitmap(cropped.width, cropped.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val whitePaint = Paint().apply {
        colorFilter = android.graphics.PorterDuffColorFilter(
            android.graphics.Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN)
    }
    val step = max(2, pad / 2)
    for (dy in -pad..pad step step) for (dx in -pad..pad step step) {
        if (dx != 0 || dy != 0) canvas.drawBitmap(cropped, dx.toFloat(), dy.toFloat(), whitePaint)
    }
    canvas.drawBitmap(cropped, 0f, 0f, null)
    return out
}

private fun applyFaceBrighten(bmp: Bitmap, faces: List<FloatArray>, amount: Float): Bitmap {
    val w = bmp.width; val h = bmp.height
    val pixels = IntArray(w * h); bmp.getPixels(pixels, 0, w, 0, 0, w, h)
    for (face in faces) {
        val cx = (face[0] + face[2]) / 2f; val cy = (face[1] + face[3]) / 2f
        val rx = max(0.02f, (face[2] - face[0]) / 2f * 1.25f)
        val ry = max(0.02f, (face[3] - face[1]) / 2f * 1.25f)
        val x0 = ((cx - rx) * w).roundToInt().coerceIn(0, w - 1)
        val x1 = ((cx + rx) * w).roundToInt().coerceIn(0, w - 1)
        val y0 = ((cy - ry) * h).roundToInt().coerceIn(0, h - 1)
        val y1 = ((cy + ry) * h).roundToInt().coerceIn(0, h - 1)
        for (y in y0..y1) for (x in x0..x1) {
            val dx = (x.toFloat() / w - cx) / rx; val dy = (y.toFloat() / h - cy) / ry
            val d = dx * dx + dy * dy
            if (d >= 1f) continue
            val feather = (1f - d) * amount * 0.55f
            val i = y * w + x; val p = pixels[i]
            fun lift(shift: Int): Int {
                val v = (p shr shift) and 0xff
                return (v + (255 - v) * feather).roundToInt().coerceIn(0, 255)
            }
            pixels[i] = (p and -0x1000000) or (lift(16) shl 16) or (lift(8) shl 8) or lift(0)
        }
    }
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

/** Auto Enhance: histogram-based exposure/contrast/saturation/sharpness. */
private fun autoEnhanceAdjustments(bmp: Bitmap): Map<String, Float> {
    val small = Bitmap.createScaledBitmap(bmp, 160, max(1, 160 * bmp.height / bmp.width), true)
    val pixels = IntArray(small.width * small.height)
    small.getPixels(pixels, 0, small.width, 0, 0, small.width, small.height)
    var sum = 0.0; var sumSq = 0.0; var satSum = 0.0
    val hist = IntArray(256)
    for (p in pixels) {
        val r = (p shr 16) and 0xff; val g = (p shr 8) and 0xff; val b = p and 0xff
        val lum = (0.299 * r + 0.587 * g + 0.114 * b)
        hist[lum.roundToInt().coerceIn(0, 255)]++
        sum += lum; sumSq += lum * lum
        val mx = max(r, max(g, b)); val mn = min(r, min(g, b))
        satSum += if (mx == 0) 0.0 else (mx - mn).toDouble() / mx
    }
    val n = pixels.size.toDouble()
    val mean = sum / n
    val std = kotlin.math.sqrt(max(0.0, sumSq / n - mean * mean))
    fun percentile(q: Double): Int {
        var acc = 0; val target = (n * q).toInt()
        for (i in 0..255) { acc += hist[i]; if (acc >= target) return i }
        return 255
    }
    val p5 = percentile(0.05); val p95 = percentile(0.95)
    val exposure = ((128 - mean) / 2.2).coerceIn(-45.0, 45.0)
    val contrast = (((p95 - p5) / 210.0 - 1.0) * -55).coerceIn(-25.0, 45.0)
    val saturation = ((0.42 - satSum / n) * 90).coerceIn(-15.0, 40.0)
    return mapOf(
        "Exposure" to exposure.toFloat(),
        "Contrast" to contrast.toFloat(),
        "Saturation" to saturation.toFloat(),
        "Sharpness" to 28f,
        "Clarity" to 18f,
    )
}

/**
 * Full pipeline. applyCrop=false gives the Crop-tab preview (full frame);
 * otherwise the final image with markup + watermark composited.
 */
private fun applyPipeline(
    source: Bitmap, state: EditState, applyCrop: Boolean,
    mask: SubjectMask? = null, faces: List<FloatArray> = emptyList(),
    bgBitmap: Bitmap? = null, hairMask: SubjectMask? = null,
    tapMask: SubjectMask? = null,
    context: android.content.Context? = null,
): Bitmap {
    // 1) flip + rotate90 + straighten
    var bmp = source
    val totalRotation = state.rotation90 * 90f + state.straighten
    if (totalRotation != 0f || state.flipH || state.flipV) {
        val matrix = Matrix().apply {
            postScale(if (state.flipH) -1f else 1f, if (state.flipV) -1f else 1f)
            postRotate(totalRotation)
        }
        bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
    }
    // 2) color matrix (adjust + filter)
    val colored = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
    Canvas(colored).drawBitmap(bmp, 0f, 0f,
        Paint().apply { colorFilter = ColorMatrixColorFilter(colorMatrix(state)) })
    bmp = colored
    // 3) per-pixel + convolution details
    bmp = pixelPass(bmp, state)
    val sharp = state.adj("Sharpness") / 100f * 0.9f + state.adj("Clarity") / 100f * 0.55f
    bmp = convolution(bmp, sharp)
    if (!applyCrop) return bmp
    // 4) crop
    val x = (state.cropL * bmp.width).roundToInt().coerceIn(0, bmp.width - 1)
    val y = (state.cropT * bmp.height).roundToInt().coerceIn(0, bmp.height - 1)
    val cw = ((state.cropR - state.cropL) * bmp.width).roundToInt().coerceIn(1, bmp.width - x)
    val ch = ((state.cropB - state.cropT) * bmp.height).roundToInt().coerceIn(1, bmp.height - y)
    bmp = Bitmap.createBitmap(bmp, x, y, cw, ch)
    // 4b) AI: subject-mask modes + hair + face brighten + baked whole-image AI
    val activeMask = if (state.aiMode.startsWith("Tap")) tapMask else mask
    if (activeMask != null && state.aiMode != "None") {
        bmp = applySubjectAi(bmp, activeMask, state.aiMode, state.aiIntensity,
            bgColor = state.bgColor,
            bgBitmap = if (state.bgPhoto) bgBitmap else null)
        if (state.aiMode == "Sticker") bmp = trimTransparent(bmp, outline = true)
    }
    if (hairMask != null && state.hairAmount > 0f) {
        bmp = applyHairColor(bmp, hairMask, state.hairColor, state.hairAmount)
    }
    if (faces.isNotEmpty() && state.faceBrighten > 0f) {
        bmp = applyFaceBrighten(bmp, faces, state.faceBrighten)
    }
    if (context != null && state.aiKind != "None") {
        bmp = AiModels.applyBaked(context, bmp, state.aiKind, state.aiParam,
            state.aiStyle, state.eraserStrokes.map { it.points to it.width })
    }
    // 5) markup: mosaic first, then pen strokes, then objects
    val mosaicStrokes = state.strokes.filter { it.kind == "mosaic" }
    if (mosaicStrokes.isNotEmpty()) {
        bmp = applyMosaic(bmp, mosaicStrokes)
    }
    val penStrokes = state.strokes.filter { it.kind != "mosaic" }
    if (penStrokes.isNotEmpty() || state.objects.isNotEmpty()) {
        val mutable = bmp.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(mutable)
        for (stroke in penStrokes) {
            if (stroke.points.size < 2) continue
            val paint = Paint().apply {
                color = stroke.color
                style = Paint.Style.STROKE
                strokeWidth = stroke.width * mutable.width
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                isAntiAlias = true
            }
            val path = Path()
            path.moveTo(stroke.points[0].first * mutable.width, stroke.points[0].second * mutable.height)
            for (pt in stroke.points.drop(1)) {
                path.lineTo(pt.first * mutable.width, pt.second * mutable.height)
            }
            canvas.drawPath(path, paint)
        }
        for (obj in state.objects) drawMarkupObject(canvas, mutable, obj)
        bmp = mutable
    }
    // 6) watermark text
    if (state.watermarkText.isNotBlank()) {
        val mutable = bmp.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(mutable)
        val paint = Paint().apply {
            color = if (state.watermarkColor == "Black") android.graphics.Color.BLACK
                else android.graphics.Color.WHITE
            alpha = (state.watermarkOpacity.coerceIn(0f, 1f) * 255).roundToInt()
            textSize = state.watermarkSize * mutable.width
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            setShadowLayer(textSize * 0.08f, 0f, textSize * 0.04f,
                android.graphics.Color.argb(140, 0, 0, 0))
        }
        val text = state.watermarkText
        val tw = paint.measureText(text)
        val pad = mutable.width * 0.035f
        val (tx, ty) = when (state.watermarkPos) {
            "Bottom left" -> pad to mutable.height - pad
            "Top right" -> mutable.width - tw - pad to pad + paint.textSize
            "Top left" -> pad to pad + paint.textSize
            "Center" -> (mutable.width - tw) / 2f to mutable.height / 2f
            "Bottom center" -> (mutable.width - tw) / 2f to mutable.height - pad
            else -> mutable.width - tw - pad to mutable.height - pad // Bottom right
        }
        canvas.drawText(text, tx, ty, paint)
        bmp = mutable
    }
    // 7) frame canvas (Watermark tab): photo fit inside ratio canvas with border
    val frameRatio = when (state.frame) {
        "1:1" -> 1f; "3:4" -> 3f / 4f; "4:3" -> 4f / 3f; "16:9" -> 16f / 9f
        "9:16" -> 9f / 16f; "3:2" -> 3f / 2f; "2:3" -> 2f / 3f; else -> null
    }
    if (frameRatio != null) {
        val borderPx = (state.frameBorder * bmp.width).roundToInt().coerceAtLeast(0)
        val innerW = bmp.width; val innerH = bmp.height
        // canvas keeps photo size, expands one dimension to reach the ratio
        var canvasW = innerW + borderPx * 2
        var canvasH = (canvasW / frameRatio).roundToInt()
        if (canvasH < innerH + borderPx * 2) {
            canvasH = innerH + borderPx * 2
            canvasW = (canvasH * frameRatio).roundToInt()
        }
        val framed = Bitmap.createBitmap(canvasW, canvasH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(framed)
        canvas.drawColor(when (state.frameColor) {
            "Black" -> android.graphics.Color.BLACK
            "Accent" -> state.frameAccent
            else -> android.graphics.Color.WHITE
        })
        // fit photo inside border box without distortion, centred
        val availW = canvasW - borderPx * 2; val availH = canvasH - borderPx * 2
        val scale = min(availW.toFloat() / innerW, availH.toFloat() / innerH)
        val dw = innerW * scale; val dh = innerH * scale
        val left = (canvasW - dw) / 2f; val top = (canvasH - dh) / 2f
        canvas.drawBitmap(bmp, null, RectF(left, top, left + dw, top + dh),
            Paint().apply { isFilterBitmap = true })
        bmp = framed
    }
    return bmp
}

// ---------------- Editor UI ----------------

private val AdjustGroups: Map<String, List<Pair<String, ImageVector>>> = mapOf(
    "Tone" to listOf(
        "Exposure" to Icons.Filled.Exposure,
        "Brightness" to Icons.Filled.WbSunny,
        "Contrast" to Icons.Filled.Contrast,
        "Lightness" to Icons.Filled.LightMode,
        "Highlights" to Icons.Filled.Highlight,
        "Shadows" to Icons.Filled.DarkMode,
    ),
    "Colors" to listOf(
        "Saturation" to Icons.Filled.Palette,
        "Warmth" to Icons.Filled.Thermostat,
        "Tint" to Icons.Filled.WaterDrop,
        "Vibrance" to Icons.Filled.Brightness6,
    ),
    "Details" to listOf(
        "Sharpness" to Icons.Filled.Details,
        "Clarity" to Icons.Filled.Tune,
        "Vignette" to Icons.Filled.Vignette,
        "Grain" to Icons.Filled.Grain,
    ),
)

private val MarkupColors = listOf(
    0xFFFF3B30.toInt(), 0xFFFF9500.toInt(), 0xFFFFCC00.toInt(), 0xFF34C759.toInt(),
    0xFF0A84FF.toInt(), 0xFFBF5AF2.toInt(), 0xFFFFFFFF.toInt(), 0xFF000000.toInt(),
)

// Xiaomi-reference editor palette (v0.2.1, Bishal's reference): flat clean
// background, small grey tool chips, amber/yellow selected chip + tab pill
// with black text/icon. Local to the editor; shared elements/tokens untouched.
private val EditorYellow = DesignTokens.Editor.SelectedYellow
private fun editorFlatBg(dark: Boolean): Color =
    if (dark) DesignTokens.Editor.FlatBgDark else DesignTokens.Editor.FlatBgLight
private fun editorChipBg(dark: Boolean): Color =
    if (dark) DesignTokens.Editor.ChipBgDark else DesignTokens.Editor.ChipBgLight

/** Editor-local chip (grey pill, yellow+black when selected). Replaces the
 *  shared glass/accent FilterChip inside the editor only. */
@Composable
private fun EditorChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalLumaColors.current
    Box(
        Modifier.heightIn(min = 40.dp)
            .clip(RoundedCornerShape(DesignTokens.Radius.Pill))
            .background(if (selected) EditorYellow else editorChipBg(colors.dark),
                RoundedCornerShape(DesignTokens.Radius.Pill))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = DesignTokens.Space.Md, vertical = DesignTokens.Space.Xs),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1,
            color = if (selected) Color.Black else colors.onSurface)
    }
}

@Composable
fun EditorScreen(item: MediaItem, prefs: Prefs, actions: Actions, onBack: () -> Unit,
    startInPro: Boolean = false) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    val scope = rememberCoroutineScope()
    // v0.2.1 Xiaomi reference: flat clean background, no glass panel/band.
    var source by remember(item.id) { mutableStateOf<Bitmap?>(null) }
    var state by remember(item.id) { mutableStateOf(EditState()) }
    var past by remember(item.id) { mutableStateOf<List<EditState>>(emptyList()) }
    var future by remember(item.id) { mutableStateOf<List<EditState>>(emptyList()) }
    var lastCommitted by remember(item.id) { mutableStateOf(EditState()) }
    var tab by remember { mutableIntStateOf(0) } // 0 crop 1 AI edit 2 adjust 3 filter 4 watermark 5 markup
    // Pro Mode Phase 1 (v0.3.0): Simple|Pro toggle; RAW opens straight in Pro.
    val rawFile = isRawFile(item.name, item.mimeType)
    var proMode by remember(item.id) { mutableStateOf(startInPro || rawFile) }
    var proTab by remember { mutableIntStateOf(0) } // 0 Develop 1 Grade 2 Effects 3 Presets
    var proSettings by remember(item.id) { mutableStateOf(ProSettings()) }
    var proPast by remember(item.id) { mutableStateOf<List<ProSettings>>(emptyList()) }
    var proFuture by remember(item.id) { mutableStateOf<List<ProSettings>>(emptyList()) }
    var proCommitted by remember(item.id) { mutableStateOf(ProSettings()) }
    var showHistogram by remember { mutableStateOf(false) }
    var showParade by remember { mutableStateOf(false) }
    var showClipping by remember { mutableStateOf(false) }
    var splitCompare by remember { mutableStateOf(false) }
    var splitFraction by remember { mutableFloatStateOf(0.5f) }
    var exportOpen by remember { mutableStateOf(false) }
    var historyOpen by remember { mutableStateOf(false) }
    var maskErase by remember { mutableStateOf(false) }
    var maskBrush by remember { mutableFloatStateOf(0.06f) }
    // RAW develop (Phase 2): LibRaw decode state
    var rawPath by remember(item.id) { mutableStateOf<String?>(null) }
    var rawInfo by remember(item.id) { mutableStateOf<RawInfo?>(null) }
    var rawFallback by remember(item.id) { mutableStateOf(false) }
    var rawDecoding by remember(item.id) { mutableStateOf(false) }
    var sourceLoaded by remember(item.id) { mutableStateOf(false) }
    var subjectMask by remember(item.id) { mutableStateOf<SubjectMask?>(null) }
    var hairMask by remember(item.id) { mutableStateOf<SubjectMask?>(null) }
    var tapMask by remember(item.id) { mutableStateOf<SubjectMask?>(null) }
    var bgBitmap by remember(item.id) { mutableStateOf<Bitmap?>(null) }
    var aiTool by remember { mutableStateOf("None") } // None|Eraser|TapSelect
    var ocrText by remember { mutableStateOf<String?>(null) }
    var moduleTick by remember { mutableIntStateOf(0) }
    var faceBoxes by remember(item.id) { mutableStateOf<List<FloatArray>>(emptyList()) }
    var aiBusy by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var comparing by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var detailsOpen by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    // One Back = one step (v0.1.3): unsaved edits ask first, then leave editor.
    val hasUnsavedEdits = state != EditState() || !proSettings.isDefault
    fun requestClose() {
        if (hasUnsavedEdits) confirmDiscard = true else onBack()
    }
    // One Back = one step: Pro -> Simple first, then discard/exit.
    BackHandler { if (proMode) proMode = false else requestClose() }
    fun proCommit() {
        if (proSettings != proCommitted) {
            proPast = proPast + proCommitted; proFuture = emptyList()
            proCommitted = proSettings
        }
    }
    fun proUpdate(new: ProSettings, commitNow: Boolean = true) {
        if (commitNow) {
            proPast = proPast + proSettings; proFuture = emptyList()
            proSettings = new; proCommitted = new
        } else proSettings = new
    }
    fun proUndo() {
        if (proPast.isEmpty()) return
        proFuture = listOf(proSettings) + proFuture
        proSettings = proPast.last(); proPast = proPast.dropLast(1)
        proCommitted = proSettings
    }
    fun proRedo() {
        if (proFuture.isEmpty()) return
        proPast = proPast + proSettings
        proSettings = proFuture.first(); proFuture = proFuture.drop(1)
        proCommitted = proSettings
    }

    fun commit() {
        if (state != lastCommitted) {
            past = past + lastCommitted
            future = emptyList()
            lastCommitted = state
        }
    }
    fun update(new: EditState, commitNow: Boolean = true) {
        if (commitNow) {
            past = past + state
            future = emptyList()
            state = new
            lastCommitted = new
        } else {
            state = new
        }
    }
    fun undo() {
        if (proMode) { proUndo(); return }
        if (past.isEmpty()) return
        future = listOf(state) + future
        state = past.last(); past = past.dropLast(1); lastCommitted = state
    }
    fun redo() {
        if (proMode) { proRedo(); return }
        if (future.isEmpty()) return
        past = past + state
        state = future.first(); future = future.drop(1); lastCommitted = state
    }
    fun resetAll() { if (proMode) proUpdate(ProSettings()) else update(EditState()) }
    fun save() {
        if (proMode) { exportOpen = true; return }
        val src = source ?: return
        if (saving) return
        saving = true
        scope.launch {
            val uri = withContext(Dispatchers.IO) {
                val out = applyPipeline(src, state, applyCrop = true,
                    mask = subjectMask, faces = faceBoxes, bgBitmap = bgBitmap,
                    hairMask = hairMask, tapMask = tapMask, context = context)
                if (state.aiMode in listOf("Remove", "Sticker", "TapRemove")) {
                    MediaRepository.saveBitmapCopyPng(context, out, "LumaEdit")
                } else {
                    MediaRepository.saveBitmapCopy(context, out, "LumaEdit")
                }
            }
            saving = false
            if (uri != null) {
                actions.toast(if (state.aiMode in listOf("Remove", "Sticker", "TapRemove")) "Saved PNG copy to Pictures/Luma Gallery" else "Saved copy to Pictures/Luma Gallery")
                actions.refresh()
                onBack()
            } else {
                actions.toast("Could not save. Check storage permission.")
            }
        }
    }


    fun proExport(format: String, quality: Int) {
        if (saving) return
        saving = true; exportOpen = false
        scope.launch {
            val uri = withContext(Dispatchers.IO) {
                // Full-res where memory allows (6000px cap), tiled grading.
                // RAW: full LibRaw decode (exposure/WB applied in decode).
                val full = (if (rawFile && rawPath != null && !rawFallback) {
                    val decoded = RawEngine.decode(rawPath!!, proSettings,
                        halfSize = false)
                    if (decoded != null &&
                        max(decoded.width, decoded.height) > 6000) {
                        val sc = 6000f / max(decoded.width, decoded.height)
                        Bitmap.createScaledBitmap(decoded,
                            (decoded.width * sc).roundToInt(),
                            (decoded.height * sc).roundToInt(), true)
                    } else decoded
                } else null)
                    ?: MediaRepository.loadBitmap(context, item.uri, 6000)
                    ?: source ?: return@withContext null
                val base = if (state == EditState()) full else applyPipeline(
                    full, state, applyCrop = true, mask = subjectMask,
                    faces = faceBoxes, bgBitmap = bgBitmap, hairMask = hairMask,
                    tapMask = tapMask, context = context)
                val graded = applyProTiled(base,
                    if (rawFile && !rawFallback) proSettings.copy(exposure = 0f)
                    else proSettings, context)
                MediaRepository.saveProExport(context, graded, format, quality, item.uri)
            }
            saving = false
            if (uri != null) {
                actions.toast("Pro $format copy saved to Pictures/Luma Gallery")
                actions.refresh(); onBack()
            } else actions.toast("Could not save. Check storage permission.")
        }
    }

    LaunchedEffect(item.id) {
        if (rawFile) {
            rawDecoding = true
            val result = withContext(Dispatchers.IO) {
                val file = RawEngine.copyToCache(context, item.uri, item.name)
                if (file == null) null else {
                    val info = RawEngine.probe(file.absolutePath)
                    val decoded = RawEngine.decode(file.absolutePath,
                        ProSettings(), halfSize = true)
                    if (decoded != null) {
                        Triple(file.absolutePath, info, decoded to false)
                    } else {
                        val embedded = RawEngine.embeddedPreview(file.absolutePath)
                            ?: MediaRepository.loadBitmap(context, item.uri, 2048)
                        if (embedded != null)
                            Triple(file.absolutePath, info, embedded to true)
                        else null
                    }
                }
            }
            if (result != null) {
                rawPath = result.first; rawInfo = result.second
                source = result.third.first; rawFallback = result.third.second
            } else {
                source = withContext(Dispatchers.IO) {
                    MediaRepository.loadBitmap(context, item.uri, 2048)
                }
                rawFallback = source != null
            }
            rawDecoding = false
        } else {
            source = withContext(Dispatchers.IO) {
                MediaRepository.loadBitmap(context, item.uri, 2048)
            }
        }
        sourceLoaded = true
    }
    // RAW re-decode when develop params change (WB / EV / demosaic), debounced.
    LaunchedEffect(rawPath, proSettings.rawTempK, proSettings.rawTint,
        proSettings.exposure, proSettings.rawQuality, proSettings.rawHighlight) {
        val path = rawPath ?: return@LaunchedEffect
        if (!rawFile || rawFallback) return@LaunchedEffect
        kotlinx.coroutines.delay(350)
        rawDecoding = true
        val decoded = withContext(Dispatchers.IO) {
            RawEngine.decode(path, proSettings, halfSize = true)
        }
        if (decoded != null) source = decoded
        rawDecoding = false
    }
    // Preview at reduced size for responsiveness; Save uses full source.
    val previewSource = remember(source) {
        source?.let {
            val maxDim = 1024
            if (max(it.width, it.height) <= maxDim) it
            else {
                val s = maxDim.toFloat() / max(it.width, it.height)
                Bitmap.createScaledBitmap(it, (it.width * s).roundToInt(),
                    (it.height * s).roundToInt(), true)
            }
        }
    }
    // ---- AI Edit helpers (v0.2.0) ----
    suspend fun aiBaseBitmap(): Bitmap? {
        val base = previewSource ?: return null
        return withContext(Dispatchers.Default) {
            applyPipeline(base, state.copy(
                aiMode = "None", faceBrighten = 0f, hairAmount = 0f, aiKind = "None"),
                applyCrop = true, context = context)
        }
    }
    fun runSubjectAi(mode: String) {
        if (previewSource == null || aiBusy) return
        aiBusy = true
        scope.launch {
            try {
                val baseBmp = aiBaseBitmap() ?: throw IllegalStateException("no photo")
                val cutoutModule = AiModules.ALL.firstOrNull { it.id == "modnet-cutout" }
                val mask = withContext(Dispatchers.Default) {
                    val modnet = if (cutoutModule != null &&
                        AiModules.isDownloaded(context, cutoutModule) &&
                        mode in listOf("Remove", "Sticker", "Replace", "IdPhoto")) {
                        AiInference.modnetMask(context, baseBmp)
                    } else null
                    modnet
                } ?: try {
                    segmentSubject(baseBmp)
                } catch (e: Exception) {
                    withContext(Dispatchers.Default) { AiInference.selfieMask(context, baseBmp) }
                        ?: throw e
                }
                subjectMask = mask
                var next = state.copy(aiMode = mode)
                if (mode == "IdPhoto") {
                    // Center-crop to ID ratio (35x45 default) around upper-center.
                    val ratio = 35f / 45f
                    val imgRatio = baseBmp.width.toFloat() / baseBmp.height
                    next = if (imgRatio > ratio) {
                        val wFrac = ratio / imgRatio
                        next.copy(cropL = (1f - wFrac) / 2f, cropR = (1f + wFrac) / 2f,
                            cropT = 0f, cropB = 1f, bgColor = 0xFFFFFFFF.toInt(), bgPhoto = false)
                    } else {
                        val hFrac = imgRatio / ratio
                        next.copy(cropL = 0f, cropR = 1f,
                            cropT = 0f, cropB = hFrac.coerceAtMost(1f),
                            bgColor = 0xFFFFFFFF.toInt(), bgPhoto = false)
                    }
                    subjectMask = null // mask was for old crop; re-segment next apply
                    // Re-segment cropped base so mask aligns with ID crop.
                    val cropped = withContext(Dispatchers.Default) {
                        applyPipeline(previewSource!!, next.copy(aiMode = "None"),
                            applyCrop = true, context = context)
                    }
                    subjectMask = try { segmentSubject(cropped) } catch (e: Exception) { mask }
                }
                update(next)
                actions.toast(when (mode) {
                    "Blur" -> "Background blur applied"
                    "Remove" -> "Background removed — Save writes a PNG"
                    "Replace" -> "Background replaced — pick a color or photo below"
                    "Selective" -> "Selective color applied"
                    "Sticker" -> "Sticker cutout ready — Save writes a PNG"
                    "IdPhoto" -> "ID photo ready — pick size/background, or save print sheet"
                    else -> "AI applied"
                })
            } catch (e: Exception) {
                actions.toast("AI could not find a subject. " +
                    "First use downloads the model — check internet and retry.")
            }
            aiBusy = false
        }
    }
    fun runHairColor(color: Int) {
        if (previewSource == null || aiBusy) return
        aiBusy = true
        scope.launch {
            try {
                if (hairMask == null) {
                    val baseBmp = aiBaseBitmap() ?: throw IllegalStateException("no photo")
                    hairMask = withContext(Dispatchers.Default) {
                        AiInference.hairMask(context, baseBmp)
                    }
                }
                if (hairMask == null) {
                    actions.toast("Hair not found in this photo")
                } else {
                    update(state.copy(hairColor = color,
                        hairAmount = if (state.hairAmount > 0f) state.hairAmount else 0.8f))
                    actions.toast("Hair color applied")
                }
            } catch (e: Exception) {
                actions.toast("Hair color failed. Try a clear portrait photo.")
            }
            aiBusy = false
        }
    }
    fun runTapSelect(nx: Float, ny: Float) {
        if (previewSource == null || aiBusy) return
        aiBusy = true
        scope.launch {
            try {
                val baseBmp = aiBaseBitmap() ?: throw IllegalStateException("no photo")
                val mask = withContext(Dispatchers.Default) {
                    AiInference.tapMask(context, baseBmp, nx, ny)
                } ?: try { segmentSubject(baseBmp) } catch (e: Exception) { null }
                if (mask == null) {
                    actions.toast("Could not select that object. Try tapping its center.")
                } else {
                    tapMask = mask
                    if (!state.aiMode.startsWith("Tap")) {
                        update(state.copy(aiMode = "TapRemove"))
                    }
                    actions.toast("Object selected — Cut out / Blur rest / Color pop below")
                }
            } catch (e: Exception) {
                actions.toast("Tap select failed. Try again.")
            }
            aiBusy = false
        }
    }
    val bgPhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                bgBitmap = withContext(Dispatchers.IO) {
                    MediaRepository.loadBitmap(context, uri, 1600)
                }
                if (bgBitmap != null) {
                    update(state.copy(aiMode = "Replace", bgPhoto = true))
                    actions.toast("Photo background applied")
                } else actions.toast("Could not load that photo")
            }
        }
    }
    val docScanLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()) { result ->
        val uris = AiExtras.parseDocScan(result.resultCode, result.data)
        if (uris.isNotEmpty()) {
            scope.launch {
                var saved = 0
                withContext(Dispatchers.IO) {
                    for (uri in uris) {
                        val bmp = MediaRepository.loadBitmap(context, uri, 3000)
                        if (bmp != null &&
                            MediaRepository.saveBitmapCopy(context, bmp, "LumaScan") != null) saved++
                    }
                }
                if (saved > 0) {
                    actions.toast("Saved $saved scanned page(s) to Pictures/Luma Gallery")
                    actions.refresh()
                } else actions.toast("Scan finished but saving failed")
            }
        }
    }
    fun runOcr() {
        if (previewSource == null || aiBusy) return
        aiBusy = true
        scope.launch {
            try {
                val baseBmp = aiBaseBitmap() ?: throw IllegalStateException("no photo")
                val text = AiExtras.ocr(context, baseBmp)
                if (text.isNullOrBlank()) {
                    actions.toast("No text found. First use downloads the text model — check internet.")
                } else ocrText = text
            } catch (e: Exception) {
                actions.toast("Text reading failed. Check internet for first model download.")
            }
            aiBusy = false
        }
    }
    fun saveIdPrintSheet() {
        val src = source ?: return
        if (saving) return
        saving = true
        scope.launch {
            val uri = withContext(Dispatchers.IO) {
                val single = applyPipeline(src, state, applyCrop = true,
                    mask = subjectMask, faces = faceBoxes, bgBitmap = bgBitmap,
                    hairMask = hairMask, tapMask = tapMask, context = context)
                // 4x6 inch sheet at 300 dpi with ID-size copies + cut guides.
                val (mmW, mmH) = when (state.idSize) {
                    "51x51" -> 51 to 51; "33x48" -> 33 to 48; else -> 35 to 45
                }
                val copyW = (mmW / 25.4f * 300).roundToInt()
                val copyH = (mmH / 25.4f * 300).roundToInt()
                val sheet = Bitmap.createBitmap(1800, 1200, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(sheet)
                canvas.drawColor(android.graphics.Color.WHITE)
                val cols = (1800 / (copyW + 24)).coerceAtLeast(1)
                val rows = (1200 / (copyH + 24)).coerceAtLeast(1)
                val guide = Paint().apply {
                    color = android.graphics.Color.LTGRAY; style = Paint.Style.STROKE
                    strokeWidth = 2f
                }
                for (r in 0 until rows) for (c in 0 until cols) {
                    val left = 24f + c * (copyW + 24)
                    val top = 24f + r * (copyH + 24)
                    canvas.drawBitmap(single, null,
                        RectF(left, top, left + copyW, top + copyH),
                        Paint().apply { isFilterBitmap = true })
                    canvas.drawRect(left, top, left + copyW, top + copyH, guide)
                }
                MediaRepository.saveBitmapCopy(context, sheet, "LumaIdSheet")
            }
            saving = false
            if (uri != null) {
                actions.toast("Print sheet saved to Pictures/Luma Gallery")
                actions.refresh()
            } else actions.toast("Could not save print sheet")
        }
    }
    fun downloadModule(id: String) {
        val module = AiModules.ALL.firstOrNull { it.id == id } ?: return
        if (aiBusy) return
        aiBusy = true
        scope.launch {
            val ok = withContext(Dispatchers.IO) { AiModules.download(context, module) { } }
            aiBusy = false; moduleTick++
            actions.toast(if (ok) "${module.title} ready — works offline now"
                else "Download failed. Check internet and retry.")
        }
    }

    // Jitter fix (v0.1.3): heavy bitmap pipeline off the main thread,
    // debounced; previous preview stays on screen while the new one renders.
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(previewSource, state, tab, subjectMask, faceBoxes, bgBitmap, hairMask, tapMask) {
        val src = previewSource ?: run { preview = null; return@LaunchedEffect }
        kotlinx.coroutines.delay(24)
        preview = withContext(Dispatchers.Default) {
            applyPipeline(src, state, applyCrop = tab != 0,
                mask = subjectMask, faces = faceBoxes, bgBitmap = bgBitmap,
                hairMask = hairMask, tapMask = tapMask, context = context)
        }
    }
    // Pro preview: grade on top of Simple result (cached base), debounced.
    var proBase by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(previewSource, state, subjectMask, faceBoxes, bgBitmap, hairMask, tapMask) {
        val src = previewSource ?: run { proBase = null; return@LaunchedEffect }
        proBase = if (state == EditState()) src else withContext(Dispatchers.Default) {
            applyPipeline(src, state, applyCrop = true, mask = subjectMask,
                faces = faceBoxes, bgBitmap = bgBitmap, hairMask = hairMask,
                tapMask = tapMask, context = context)
        }
    }
    var proPreview by remember { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(proBase, proSettings) {
        val base = proBase ?: run { proPreview = null; return@LaunchedEffect }
        kotlinx.coroutines.delay(50)
        proPreview = withContext(Dispatchers.Default) {
            val grade = if (rawFile && !rawFallback)
                proSettings.copy(exposure = 0f) else proSettings
            if (grade.isDefault) base else applyPro(base, grade, context)
        }
    }
    val clippingBmp = remember(proPreview, showClipping) {
        if (showClipping) proPreview?.let { clippingOverlay(it) } else null
    }
    val displayBitmap = when {
        comparing -> previewSource
        proMode -> proPreview
        else -> preview
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Discard edits?") },
            text = { Text("You have unsaved edits. Save a copy first, or discard them?") },
            confirmButton = {
                TextButton(onClick = { confirmDiscard = false; save() }) {
                    Text(if (proMode) "Export copy" else "Save copy") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { confirmDiscard = false }) { Text("Keep editing") }
                    TextButton(onClick = { confirmDiscard = false; onBack() }) { Text("Discard") }
                }
            },
        )
    }
    Column(
        Modifier.fillMaxSize()
            .background(editorFlatBg(colors.dark))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Top bar: X | undo redo ........ Save ⋮
        Row(
            Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.Xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BarIconButton(Icons.Filled.Close, "Close editor", onClick = { requestClose() })
            Box(Modifier.width(1.dp).height(26.dp)
                .background(colors.onSurfaceMuted.copy(alpha = 0.4f)))
            Spacer(Modifier.width(DesignTokens.Space.Xs))
            BarIconButton(Icons.AutoMirrored.Filled.Undo, "Undo",
                tint = if ((if (proMode) proPast else past).isEmpty())
                    colors.onSurfaceMuted.copy(alpha = 0.4f)
                    else colors.onSurface) { undo() }
            BarIconButton(Icons.AutoMirrored.Filled.Redo, "Redo",
                tint = if ((if (proMode) proFuture else future).isEmpty())
                    colors.onSurfaceMuted.copy(alpha = 0.4f)
                    else colors.onSurface) { redo() }
            Spacer(Modifier.weight(1f))
            // Simple | Pro pill toggle (v0.3.0)
            Row(Modifier.clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                .background(editorChipBg(colors.dark))
                .padding(3.dp)) {
                listOf(false to "Simple", true to "Pro").forEach { (isPro, label) ->
                    Text(label, fontSize = 13.sp,
                        fontWeight = if (proMode == isPro) FontWeight.SemiBold
                            else FontWeight.Normal,
                        color = if (proMode == isPro) Color.Black else colors.onSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                            .background(if (proMode == isPro) EditorYellow
                                else Color.Transparent)
                            .clickable(role = Role.Tab) { proMode = isPro }
                            .padding(horizontal = 14.dp, vertical = 6.dp))
                }
            }
            Spacer(Modifier.weight(1f))
            Text(
                if (saving) "Saving…" else "Save",
                style = MaterialTheme.typography.titleMedium, color = colors.onSurface,
                modifier = Modifier.clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                    .clickable(role = Role.Button, enabled = source != null && !saving) { save() }
                    .padding(horizontal = DesignTokens.Space.Sm, vertical = DesignTokens.Space.Sm),
            )
            Box {
                BarIconButton(Icons.Filled.MoreVert, "More options") { menuOpen = true }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(text = { Text(
                        if (proMode) "Export as…" else "Save as copy") },
                        onClick = { menuOpen = false; save() })
                    DropdownMenuItem(text = { Text("Details") },
                        onClick = { menuOpen = false; detailsOpen = true })
                    if (proMode) DropdownMenuItem(text = { Text("History") },
                        onClick = { menuOpen = false; historyOpen = true })
                    DropdownMenuItem(text = { Text("Reset all edits") },
                        onClick = { menuOpen = false; resetAll() })
                }
            }
        }

        // Preview (one surface)
        Box(
            Modifier.fillMaxWidth().weight(1f)
                .padding(horizontal = DesignTokens.Space.Xs),
            contentAlignment = Alignment.Center,
        ) {
            val bmp = displayBitmap
            if (bmp == null && sourceLoaded && source == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(DesignTokens.Space.Lg)) {
                    Text(if (rawFile) "RAW preview could not be decoded"
                        else "Photo could not be opened",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(DesignTokens.Space.Sm))
                    Text(if (rawFile)
                        "LibRaw could not decode this RAW file and it has " +
                        "no readable embedded preview, so editing is not " +
                        "available for it."
                        else "Try another photo.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceMuted, textAlign = TextAlign.Center)
                }
            } else if (bmp == null) {
                CircularProgressIndicator(color = EditorYellow)
            } else if (!proMode && tab == 0 && !comparing) {
                CropPreview(bmp, state,
                    onCropChange = { update(it, commitNow = false) },
                    onCropFinished = { commit() })
            } else if (!proMode && tab == 5 && !comparing) {
                MarkupPreview(bmp, state,
                    update = { newState, commitNow -> update(newState, commitNow) },
                    modifier = Modifier.fillMaxSize())
            } else {
                Image(bitmap = bmp.asImageBitmap(), contentDescription = "Edited photo preview",
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                if (!proMode && tab == 1 && aiTool != "None" && !comparing) {
                    AiTouchOverlay(bmp, aiTool,
                        onTap = { nx, ny -> runTapSelect(nx, ny) },
                        onEraserStroke = { points ->
                            update(state.copy(
                                aiKind = "Eraser",
                                eraserStrokes = state.eraserStrokes +
                                    MarkupStroke(points, 0, 0.09f, "eraser")))
                            actions.toast("Erasing… preview updates in a moment")
                        })
                }
                // Pro split compare + clipping overlay (fit-rect aligned)
                if (proMode && !comparing && (splitCompare || clippingBmp != null)) {
                    val original = proBase
                    Canvas(Modifier.fillMaxSize()
                        .pointerInput(splitCompare) {
                            if (splitCompare) detectDragGestures { change, _ ->
                                splitFraction = (change.position.x / size.width)
                                    .coerceIn(0.02f, 0.98f)
                            }
                        }) {
                        val rect = fitRect(size.width, size.height, bmp.width, bmp.height)
                        val left = rect[0]; val top = rect[1]
                        val dw = rect[2]; val dh = rect[3]
                        if (splitCompare && original != null) {
                            val splitX = left + dw * splitFraction
                            val srcW = (original.width * splitFraction).toInt()
                                .coerceIn(1, original.width)
                            drawImage(original.asImageBitmap(),
                                srcOffset = androidx.compose.ui.unit.IntOffset(0, 0),
                                srcSize = androidx.compose.ui.unit.IntSize(srcW, original.height),
                                dstOffset = androidx.compose.ui.unit.IntOffset(
                                    left.toInt(), top.toInt()),
                                dstSize = androidx.compose.ui.unit.IntSize(
                                    (dw * splitFraction).toInt().coerceAtLeast(1), dh.toInt()))
                            drawLine(EditorYellow, Offset(splitX, top),
                                Offset(splitX, top + dh), strokeWidth = 3f)
                            drawCircle(EditorYellow, 16f,
                                Offset(splitX, top + dh / 2f))
                        }
                        clippingBmp?.let { clip ->
                            drawImage(clip.asImageBitmap(),
                                dstOffset = androidx.compose.ui.unit.IntOffset(
                                    left.toInt(), top.toInt()),
                                dstSize = androidx.compose.ui.unit.IntSize(
                                    dw.toInt(), dh.toInt()))
                        }
                    }
                }
                // Mask brush overlay (Phase 3): paint/erase on photo
                if (proMode && proTab == 4 && !comparing) {
                    Canvas(Modifier.fillMaxSize()
                        .pointerInput(maskErase, maskBrush) {
                            detectDragGestures(
                                onDragStart = { off ->
                                    val rect = fitRect(size.width.toFloat(),
                                        size.height.toFloat(), bmp.width, bmp.height)
                                    val nx = (off.x - rect[0]) / rect[2]
                                    val ny = (off.y - rect[1]) / rect[3]
                                    if (nx in 0f..1f && ny in 0f..1f) {
                                        if (maskErase) {
                                            proUpdate(proSettings.copy(maskData =
                                                eraseMaskPoints(proSettings.maskData,
                                                    nx, ny, maskBrush * 1.6f)), true)
                                        } else {
                                            val pt = String.format(
                                                java.util.Locale.US,
                                                "%.3f,%.3f,%.3f", nx, ny, maskBrush)
                                            proUpdate(proSettings.copy(maskData =
                                                if (proSettings.maskData.isBlank()) pt
                                                else proSettings.maskData + "|" + pt),
                                                commitNow = false)
                                        }
                                    }
                                },
                                onDragEnd = { proCommit() },
                            ) { change, _ ->
                                val rect = fitRect(size.width.toFloat(),
                                    size.height.toFloat(), bmp.width, bmp.height)
                                val nx = (change.position.x - rect[0]) / rect[2]
                                val ny = (change.position.y - rect[1]) / rect[3]
                                if (nx in 0f..1f && ny in 0f..1f) {
                                    if (maskErase) {
                                        proUpdate(proSettings.copy(maskData =
                                            eraseMaskPoints(proSettings.maskData,
                                                nx, ny, maskBrush * 1.6f)),
                                            commitNow = false)
                                    } else {
                                        val pt = String.format(
                                            java.util.Locale.US,
                                            "%.3f,%.3f,%.3f", nx, ny, maskBrush)
                                        val data = proSettings.maskData
                                        proUpdate(proSettings.copy(maskData =
                                            if (data.isBlank() || data.endsWith("|"))
                                                data + pt else data + ";" + pt),
                                            commitNow = false)
                                    }
                                }
                            }
                        }) {
                        // Show painted mask as yellow tint dots
                        val rect = fitRect(size.width, size.height,
                            bmp.width, bmp.height)
                        val minDim = minOf(rect[2], rect[3])
                        for (stroke in proSettings.maskData.split('|')) {
                            if (stroke.isBlank()) continue
                            for (pt in stroke.split(';')) {
                                val parts = pt.split(',')
                                if (parts.size < 3) continue
                                val cx = rect[0] +
                                    (parts[0].toFloatOrNull() ?: continue) * rect[2]
                                val cy = rect[1] +
                                    (parts[1].toFloatOrNull() ?: continue) * rect[3]
                                val r = (parts[2].toFloatOrNull() ?: 0.06f) * minDim
                                drawCircle(EditorYellow.copy(alpha = 0.28f), r,
                                    Offset(cx, cy))
                            }
                        }
                    }
                }
            }
        }

        // Pro overlays: RAW note, scopes, clipping, split compare
        if (proMode && rawFile) {
            Text(when {
                rawDecoding -> "RAW — developing with LibRaw…"
                rawFallback -> "RAW — LibRaw decode unavailable, grading " +
                    "embedded preview only (not true RAW develop)."
                rawInfo != null -> "RAW · LibRaw develop · " + rawInfo!!.summary()
                else -> "RAW · LibRaw develop"
            },
                fontSize = 11.sp, color = colors.onSurfaceMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = DesignTokens.Space.Md, vertical = 2.dp))
        }
        if (proMode && (showHistogram || showParade || showClipping || splitCompare)) {
            // overlay row sits under preview; scopes read the graded preview
            Row(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.Md),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showHistogram) HistogramScope(proPreview,
                    Modifier.weight(1f).height(84.dp))
                if (showParade) ParadeScope(proPreview,
                    Modifier.weight(1f).height(84.dp))
            }
        }

        // Compare-original (press and hold) on Adjust/Filter/Markup
        if (proMode || tab in 1..5) {
            Row(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.Md),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically) {
                if (proMode) {
                    Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProChip("Histogram", showHistogram) { showHistogram = !showHistogram }
                        ProChip("Parade", showParade) { showParade = !showParade }
                        ProChip("Clipping", showClipping) { showClipping = !showClipping }
                        ProChip("Split", splitCompare) { splitCompare = !splitCompare }
                    }
                }
                Box(
                    Modifier.size(44.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(onPress = {
                                comparing = true
                                tryAwaitRelease()
                                comparing = false
                            })
                        }
                        .semantics { contentDescription = "Hold to compare original" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Compare, contentDescription = null,
                        tint = colors.onSurfaceMuted, modifier = Modifier.size(26.dp))
                }
            }
        }

        // Tab panels + tab bar: flat on the editor background (no glass panel)
        Column(Modifier.fillMaxWidth().padding(bottom = DesignTokens.Space.Sm)) {
        if (proMode) {
            ProPanel(tab = proTab, settings = proSettings,
                update = { new, commitNow -> proUpdate(new, commitNow) },
                commit = { proCommit() },
                toast = { actions.toast(it) },
                onBatchDone = { actions.refresh() },
                isRaw = rawFile && !rawFallback,
                rawNote = rawInfo?.summary(),
                maskErase = maskErase, onMaskErase = { maskErase = it },
                maskBrush = maskBrush, onMaskBrush = { maskBrush = it })
        } else when (tab) {
            0 -> CropPanel(state, previewSource, ::update, { commit() }, ::resetAll)
            1 -> AiPanel(
                state = state, busy = aiBusy, aiTool = aiTool,
                eraserModuleReady = remember(moduleTick) {
                    AiModules.ALL.firstOrNull { it.id == "migan-eraser" }
                        ?.let { AiModules.isDownloaded(context, it) } == true
                },
cutoutModuleReady = false,
                onAutoEnhance = {
                    previewSource?.let { bmp ->
                        update(state.copy(adjust = state.adjust + autoEnhanceAdjustments(bmp)))
                        actions.toast("Auto Enhance applied")
                    }
                },
                onSubjectAi = { mode -> runSubjectAi(mode) },
                onFaceBrighten = {
                    val base = previewSource
                    if (base != null && !aiBusy) {
                        aiBusy = true
                        scope.launch {
                            try {
                                val baseBmp = aiBaseBitmap()
                                    ?: throw IllegalStateException("no photo")
                                val faces = detectFaces(baseBmp)
                                if (faces.isEmpty()) {
                                    actions.toast("No face found in this photo")
                                } else {
                                    faceBoxes = faces
                                    update(state.copy(faceBrighten = 0.7f))
                                    actions.toast("Face brighten applied (${faces.size} face)")
                                }
                            } catch (e: Exception) {
                                actions.toast("Face detection failed. Try again.")
                            }
                            aiBusy = false
                        }
                    }
                },
                onHairColor = { color -> runHairColor(color) },
                onPickBgPhoto = {
                    bgPhotoPicker.launch(PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onOcr = { runOcr() },
                onLabels = {
                    if (previewSource != null && !aiBusy) {
                        aiBusy = true
                        scope.launch {
                            val baseBmp = aiBaseBitmap()
                            val labels = if (baseBmp == null) emptyList()
                                else AiExtras.labels(context, baseBmp)
                            aiBusy = false
                            if (labels.isEmpty()) {
                                actions.toast("No labels found. First use downloads the model.")
                            } else ocrText = "Smart labels:\n" + labels.joinToString("\n")
                        }
                    }
                },
                onDocScan = {
                    AiExtras.startDocScan(context,
                        onReady = { request -> docScanLauncher.launch(request) },
                        onError = {
                            actions.toast("Document scanner unavailable — needs Google Play services")
                        })
                },
                onIdPrintSheet = { saveIdPrintSheet() },
                onAiTool = { tool -> aiTool = tool },
                onDownloadModule = { id -> downloadModule(id) },
                update = ::update, commit = { commit() },
            )
            2 -> AdjustPanel(state, ::update, { commit() })
            3 -> FilterPanel(state, prefs, previewSource, ::update, { commit() })
            4 -> WatermarkPanel(state, colors.accent, ::update, { commit() })
            else -> MarkupPanel(state, ::update)
        }

        // Bottom tabs: all 6 always visible (equal weight, no scrolling/clipping)
        Row(
            Modifier.fillMaxWidth()
                .padding(horizontal = DesignTokens.Space.Xs, vertical = DesignTokens.Space.Sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            (if (proMode) listOf("Develop", "Grade", "Effects", "Presets", "Mask")
             else listOf("Crop", "AI Edit", "Adjust", "Filter", "Watermark", "Markup"))
                .forEachIndexed { i, label ->
                val selected = (if (proMode) proTab else tab) == i
                Text(
                    label,
                    fontSize = 11.sp, letterSpacing = (-0.3).sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) Color.Black else colors.onSurfaceMuted,
                    textAlign = TextAlign.Center, maxLines = 1, softWrap = false,
                    modifier = Modifier.weight(1f)
                        .clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                        .background(if (selected) EditorYellow else Color.Transparent)
                        .clickable(role = Role.Tab) { if (proMode) proTab = i else tab = i }
                        .padding(horizontal = 2.dp, vertical = DesignTokens.Space.Sm),
                )
            }
        }
        } // Column: tab panel + bottom tabs
    }

    if (historyOpen) {
        // History panel (Phase 3): tap a step to jump there.
        val steps = proPast + proSettings
        AlertDialog(onDismissRequest = { historyOpen = false },
            title = { Text("History") },
            text = {
                Column(Modifier.heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState())) {
                    steps.forEachIndexed { i, step ->
                        val isCurrent = i == steps.lastIndex && proFuture.isEmpty()
                        val label = when {
                            i == 0 && step.isDefault -> "Original"
                            i == 0 -> proChangeLabel(ProSettings(), step)
                            else -> proChangeLabel(steps[i - 1], step)
                        }
                        Row(Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isCurrent) EditorYellow.copy(alpha = 0.35f)
                                else Color.Transparent)
                            .clickable(role = Role.Button) {
                                proPast = steps.take(i)
                                proFuture = steps.drop(i + 1) + proFuture
                                proSettings = step; proCommitted = step
                                historyOpen = false
                            }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("${i + 1}", fontSize = 12.sp,
                                color = colors.onSurfaceMuted,
                                modifier = Modifier.width(28.dp))
                            Text(label, fontSize = 14.sp,
                                fontWeight = if (isCurrent) FontWeight.SemiBold
                                    else FontWeight.Normal,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f), maxLines = 1)
                            if (isCurrent) Text("Current", fontSize = 11.sp,
                                color = colors.onSurfaceMuted)
                        }
                    }
                    if (proFuture.isNotEmpty()) {
                        Text("Redo steps: ${proFuture.size} (use redo arrow)",
                            fontSize = 11.sp, color = colors.onSurfaceMuted,
                            modifier = Modifier.padding(top = 6.dp))
                    }
                    if (steps.size == 1) Text(
                        "No Pro edits yet. Adjustments will appear here.",
                        fontSize = 12.sp, color = colors.onSurfaceMuted)
                }
            },
            confirmButton = {
                TextButton(onClick = { historyOpen = false }) { Text("Done") }
            })
    }
    if (exportOpen) {
        var format by remember { mutableStateOf("JPEG") }
        var quality by remember { mutableFloatStateOf(95f) }
        AlertDialog(onDismissRequest = { exportOpen = false },
            title = { Text("Export Pro copy") },
            text = {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("JPEG", "PNG", "TIFF").forEach { f ->
                            ProChip(f, format == f) { format = f }
                        }
                    }
                    Spacer(Modifier.height(DesignTokens.Space.Sm))
                    if (format == "JPEG") {
                        Text("JPEG quality: ${quality.roundToInt()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface)
                        LumaSlider(quality, { quality = it },
                            Modifier.fillMaxWidth(), 40f..100f,
                            trackColor = EditorYellow)
                        Text("Camera EXIF is copied where possible.",
                            fontSize = 12.sp, color = colors.onSurfaceMuted)
                    } else if (format == "TIFF") {
                        Text("16-bit uncompressed TIFF. Large file, best for " +
                            "further editing/printing.",
                            fontSize = 12.sp, color = colors.onSurfaceMuted)
                    } else {
                        Text("Lossless PNG.",
                            fontSize = 12.sp, color = colors.onSurfaceMuted)
                    }
                    Spacer(Modifier.height(DesignTokens.Space.Xs))
                    Text("Saved as a new copy in Pictures/Luma Gallery. " +
                        "Original is never overwritten.",
                        fontSize = 12.sp, color = colors.onSurfaceMuted)
                }
            },
            confirmButton = {
                TextButton(onClick = { proExport(format, quality.roundToInt()) }) {
                    Text("Export")
                }
            },
            dismissButton = {
                TextButton(onClick = { exportOpen = false }) { Text("Cancel") }
            })
    }
    ocrText?.let { text ->
        val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
        AlertDialog(
            onDismissRequest = { ocrText = null },
            title = { Text("Text from photo") },
            text = {
                Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    Text(text, style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurface)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    clipboard.setText(androidx.compose.ui.text.AnnotatedString(text))
                    ocrText = null
                    actions.toast("Text copied")
                }) { Text("Copy") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(android.content.Intent.createChooser(intent, "Share text"))
                    }) { Text("Share") }
                    TextButton(onClick = { ocrText = null }) { Text("Close") }
                }
            },
        )
    }
    if (detailsOpen) {
        AlertDialog(
            onDismissRequest = { detailsOpen = false },
            title = { Text("Details") },
            text = {
                Text("${item.name}\n${item.width} × ${item.height} · ${formatSize(item.sizeBytes)}\n" +
                    "Album: ${item.bucketName}\nSave writes an edited copy to " +
                    "Pictures/Luma Gallery. The original is never overwritten.")
            },
            confirmButton = {
                TextButton(onClick = { detailsOpen = false }) { Text("Done") }
            },
        )
    }
}


/** Tap-to-select / eraser brush overlay on the AI preview (normalized coords). */
@Composable
private fun AiTouchOverlay(
    bmp: Bitmap, tool: String,
    onTap: (Float, Float) -> Unit,
    onEraserStroke: (List<Pair<Float, Float>>) -> Unit,
) {
    val density = LocalDensity.current
    val colors = LocalLumaColors.current
    var strokePoints by remember { mutableStateOf<List<Pair<Float, Float>>>(emptyList()) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { maxHeight.toPx() }
        val rect = fitRect(boxW, boxH, bmp.width, bmp.height)
        fun normalize(offset: Offset): Pair<Float, Float>? {
            val nx = (offset.x - rect[0]) / rect[2]
            val ny = (offset.y - rect[1]) / rect[3]
            return if (nx in 0f..1f && ny in 0f..1f) nx to ny else null
        }
        Box(
            Modifier.fillMaxSize()
                .pointerInput(tool, bmp.width, bmp.height) {
                    if (tool == "TapSelect") {
                        detectTapGestures { offset ->
                            normalize(offset)?.let { (nx, ny) -> onTap(nx, ny) }
                        }
                    } else {
                        detectDragGestures(
                            onDragStart = { offset ->
                                strokePoints = listOfNotNull(normalize(offset))
                            },
                            onDrag = { change, _ ->
                                normalize(change.position)?.let {
                                    strokePoints = strokePoints + it
                                }
                                change.consume()
                            },
                            onDragEnd = {
                                if (strokePoints.size >= 2) onEraserStroke(strokePoints)
                                strokePoints = emptyList()
                            },
                            onDragCancel = { strokePoints = emptyList() },
                        )
                    }
                }
                .semantics {
                    contentDescription = if (tool == "TapSelect")
                        "Tap an object to select it" else "Brush over object to erase"
                },
        ) {
            if (strokePoints.size >= 2) {
                Canvas(Modifier.fillMaxSize()) {
                    val path = ComposePath()
                    val first = strokePoints.first()
                    path.moveTo(rect[0] + first.first * rect[2], rect[1] + first.second * rect[3])
                    for (pt in strokePoints.drop(1)) {
                        path.lineTo(rect[0] + pt.first * rect[2], rect[1] + pt.second * rect[3])
                    }
                    drawPath(path, EditorYellow.copy(alpha = 0.55f),
                        style = Stroke(width = rect[2] * 0.09f, cap = StrokeCap.Round,
                            join = StrokeJoin.Round))
                }
            }
        }
    }
}

/** Displayed image rect inside a box (Fit), in px. */
private fun fitRect(boxW: Float, boxH: Float, imgW: Int, imgH: Int): FloatArray {
    val scale = min(boxW / imgW, boxH / imgH)
    val w = imgW * scale; val h = imgH * scale
    return floatArrayOf((boxW - w) / 2f, (boxH - h) / 2f, w, h)
}

@Composable
private fun CropPreview(
    bmp: Bitmap, state: EditState,
    onCropChange: (EditState) -> Unit, onCropFinished: () -> Unit,
) {
    val colors = LocalLumaColors.current
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { maxHeight.toPx() }
        val rect = fitRect(boxW, boxH, bmp.width, bmp.height)
        val (ox, oy, dw, dh) = rect
        Image(bitmap = bmp.asImageBitmap(), contentDescription = "Crop preview",
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
        var dragMode by remember { mutableIntStateOf(-1) } // 0-3 corners, 4 move
        Canvas(
            Modifier.fillMaxSize()
                .pointerInput(state.aspect, bmp.width, bmp.height) {
                    detectDragGestures(
                        onDragStart = { pos ->
                            val nx = (pos.x - ox) / dw; val ny = (pos.y - oy) / dh
                            val corners = listOf(
                                state.cropL to state.cropT, state.cropR to state.cropT,
                                state.cropL to state.cropB, state.cropR to state.cropB,
                            )
                            val threshold = 0.09f
                            dragMode = corners.indexOfFirst {
                                abs(it.first - nx) < threshold && abs(it.second - ny) < threshold
                            }
                            if (dragMode < 0 && nx in state.cropL..state.cropR &&
                                ny in state.cropT..state.cropB
                            ) dragMode = 4
                        },
                        onDragEnd = { dragMode = -1; onCropFinished() },
                        onDragCancel = { dragMode = -1; onCropFinished() },
                    ) { change, drag ->
                        if (dragMode < 0) return@detectDragGestures
                        change.consume()
                        val dx = drag.x / dw; val dy = drag.y / dh
                        var l = state.cropL; var t = state.cropT
                        var r = state.cropR; var b = state.cropB
                        val minSize = 0.08f
                        when (dragMode) {
                            0 -> { l = (l + dx).coerceIn(0f, r - minSize); t = (t + dy).coerceIn(0f, b - minSize) }
                            1 -> { r = (r + dx).coerceIn(l + minSize, 1f); t = (t + dy).coerceIn(0f, b - minSize) }
                            2 -> { l = (l + dx).coerceIn(0f, r - minSize); b = (b + dy).coerceIn(t + minSize, 1f) }
                            3 -> { r = (r + dx).coerceIn(l + minSize, 1f); b = (b + dy).coerceIn(t + minSize, 1f) }
                            4 -> {
                                val wdt = r - l; val hgt = b - t
                                l = (l + dx).coerceIn(0f, 1f - wdt); r = l + wdt
                                t = (t + dy).coerceIn(0f, 1f - hgt); b = t + hgt
                            }
                        }
                        // aspect lock on corner drags
                        val ratio = aspectRatio(state.aspect, bmp)
                        if (ratio != null && dragMode in 0..3) {
                            val needH = (r - l) * bmp.width / (ratio * bmp.height)
                            if (dragMode in listOf(0, 1)) t = (b - needH).coerceAtLeast(0f)
                            else b = (t + needH).coerceAtMost(1f)
                        }
                        onCropChange(state.copy(cropL = l, cropT = t, cropR = r, cropB = b))
                    }
                },
        ) {
            val left = ox + state.cropL * dw; val top = oy + state.cropT * dh
            val right = ox + state.cropR * dw; val bottom = oy + state.cropB * dh
            // dim outside crop
            val dim = Color.Black.copy(alpha = 0.45f)
            drawRect(dim, Offset(ox, oy), Size(dw, top - oy))
            drawRect(dim, Offset(ox, bottom), Size(dw, oy + dh - bottom))
            drawRect(dim, Offset(ox, top), Size(left - ox, bottom - top))
            drawRect(dim, Offset(right, top), Size(ox + dw - right, bottom - top))
            // border + rule of thirds
            drawRect(Color.White, Offset(left, top), Size(right - left, bottom - top),
                style = Stroke(width = 2f))
            val grid = Color.White.copy(alpha = 0.55f)
            for (i in 1..2) {
                val gx = left + (right - left) * i / 3f
                val gy = top + (bottom - top) * i / 3f
                drawLine(grid, Offset(gx, top), Offset(gx, bottom), strokeWidth = 1.5f)
                drawLine(grid, Offset(left, gy), Offset(right, gy), strokeWidth = 1.5f)
            }
            // corner handles (L shapes)
            val arm = 34f; val hw = 7f; val hc = colors.onSurface
            fun corner(cx: Float, cy: Float, sx: Float, sy: Float) {
                drawLine(hc, Offset(cx, cy), Offset(cx + arm * sx, cy), strokeWidth = hw)
                drawLine(hc, Offset(cx, cy), Offset(cx, cy + arm * sy), strokeWidth = hw)
            }
            corner(left, top, 1f, 1f); corner(right, top, -1f, 1f)
            corner(left, bottom, 1f, -1f); corner(right, bottom, -1f, -1f)
        }
    }
}

private fun aspectRatio(label: String, bmp: Bitmap): Float? = when (label) {
    "Original" -> bmp.width.toFloat() / bmp.height
    "1:1" -> 1f; "4:5" -> 4f / 5f; "3:4" -> 3f / 4f; "4:3" -> 4f / 3f
    "16:9" -> 16f / 9f; "9:16" -> 9f / 16f; else -> null
}

private fun cropForAspect(label: String, bmpW: Int, bmpH: Int): FloatArray {
    val ratio = when (label) {
        "Original" -> bmpW.toFloat() / bmpH
        "1:1" -> 1f; "4:5" -> 4f / 5f; "3:4" -> 3f / 4f; "4:3" -> 4f / 3f
        "16:9" -> 16f / 9f; "9:16" -> 9f / 16f; else -> return floatArrayOf(0f, 0f, 1f, 1f)
    }
    val imgRatio = bmpW.toFloat() / bmpH
    return if (imgRatio > ratio) {
        val w = ratio / imgRatio
        floatArrayOf((1f - w) / 2f, 0f, (1f + w) / 2f, 1f)
    } else {
        val h = imgRatio / ratio
        floatArrayOf(0f, (1f - h) / 2f, 1f, (1f + h) / 2f)
    }
}

// ---------------- Panels ----------------

@Composable
private fun ToolCard(
    icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit,
) {
    val colors = LocalLumaColors.current
    Box(
        Modifier.width(96.dp).height(74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) EditorYellow else editorChipBg(colors.dark))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(DesignTokens.Space.Sm),
    ) {
        Icon(icon, contentDescription = label,
            tint = if (selected) Color.Black else colors.onSurface,
            modifier = Modifier.align(Alignment.TopEnd).size(26.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, softWrap = false,
            color = if (selected) Color.Black else colors.onSurface,
            modifier = Modifier.align(Alignment.BottomStart), maxLines = 1)
    }
}

@Composable
private fun CropPanel(
    state: EditState, previewSource: Bitmap?,
    update: (EditState, Boolean) -> Unit, commit: () -> Unit, resetAll: () -> Unit,
) {
    val colors = LocalLumaColors.current
    var aspectOpen by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.Md)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            BarIconButton(Icons.Filled.Flip, "Flip horizontal") {
                update(state.copy(flipH = !state.flipH), true)
            }
            Spacer(Modifier.weight(1f))
            Text("Reset", style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceMuted,
                modifier = Modifier.clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                    .clickable(role = Role.Button) { resetAll() }
                    .padding(horizontal = DesignTokens.Space.Sm, vertical = DesignTokens.Space.Xs))
            Spacer(Modifier.weight(1f))
            BarIconButton(Icons.Filled.CropRotate, "Rotate 90 degrees") {
                update(state.copy(rotation90 = (state.rotation90 + 1) % 4), true)
            }
        }
        // Straighten ruler (no label row, per reference)
        StraightenRuler(state.straighten,
            onChange = { update(state.copy(straighten = it), false) },
            onFinished = commit)
        if (aspectOpen) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs)) {
                items(listOf("Free", "Original", "1:1", "4:5", "3:4", "4:3", "16:9", "9:16")) { label ->
                    EditorChip(label, state.aspect == label, {
                        val bmp = previewSource
                        val rect = if (bmp != null) cropForAspect(label, bmp.width, bmp.height)
                            else floatArrayOf(0f, 0f, 1f, 1f)
                        update(state.copy(aspect = label, cropL = rect[0], cropT = rect[1],
                            cropR = rect[2], cropB = rect[3]), true)
                    })
                }
            }
            Spacer(Modifier.height(DesignTokens.Space.Sm))
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
            item {
                ToolCard(Icons.Filled.Crop, "Aspect ratio", aspectOpen) { aspectOpen = !aspectOpen }
            }
            item {
                ToolCard(Icons.AutoMirrored.Filled.RotateRight, "Rotate", false) {
                    update(state.copy(rotation90 = (state.rotation90 + 1) % 4), true)
                }
            }
            item {
                ToolCard(Icons.Filled.Flip, "Horizontal", state.flipH) {
                    update(state.copy(flipH = !state.flipH), true)
                }
            }
            item {
                // Vertical flip: same glyph rotated via label clarity in DESIGN.md
                ToolCard(Icons.Filled.SwapVert, "Vertical", state.flipV) {
                    update(state.copy(flipV = !state.flipV), true)
                }
            }
            item {
                ToolCard(Icons.Filled.AutoAwesome, "Auto", false) {
                    previewSource?.let { bmp ->
                        update(state.copy(
                            adjust = state.adjust + autoEnhanceAdjustments(bmp)), true)
                    }
                }
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))
    }
}

@Composable
private fun StraightenRuler(angle: Float, onChange: (Float) -> Unit, onFinished: () -> Unit) {
    val colors = LocalLumaColors.current
    Canvas(
        Modifier.fillMaxWidth().height(48.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = onFinished, onDragCancel = onFinished,
                ) { change, drag ->
                    change.consume()
                    // full width drag = 60 degrees
                    onChange((angle + drag.x / size.width * 60f).coerceIn(-30f, 30f))
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onChange(((offset.x / size.width) * 60f - 30f).coerceIn(-30f, 30f))
                    onFinished()
                }
            },
    ) {
        val midY = size.height / 2f
        for (deg in -30..30 step 2) {
            val x = size.width * (deg + 30) / 60f
            val isCenter = deg == 0
            val len = if (isCenter) 30f else if (deg % 10 == 0) 22f else 13f
            drawLine(
                color = if (isCenter) EditorYellow else colors.onSurfaceMuted.copy(alpha = 0.55f),
                start = Offset(x, midY - len / 2f), end = Offset(x, midY + len / 2f),
                strokeWidth = if (isCenter) 5f else 3f,
            )
        }
        // current angle marker (at 0 the yellow centre tick is the marker)
        if (abs(angle) > 0.5f) {
            val mx = size.width * (angle + 30f) / 60f
            drawLine(colors.onSurface, Offset(mx, midY - 20f), Offset(mx, midY + 20f), strokeWidth = 6f)
        }
    }
}

private val BgColors = listOf(
    0xFFFFFFFF.toInt(), 0xFF2E6FF2.toInt(), 0xFF7EC8F7.toInt(), 0xFF111114.toInt(),
    0xFFF6E7D8.toInt(), 0xFFBFE3C8.toInt(), 0xFFF7C8D8.toInt(), 0xFFD9D2F7.toInt(),
)
private val HairColors = listOf(
    0xFF2B1B12.toInt(), 0xFF7B3F00.toInt(), 0xFFB5651D.toInt(), 0xFFE8C476.toInt(),
    0xFFC0C0C0.toInt(), 0xFF8E2DE2.toInt(), 0xFF2E6FF2.toInt(), 0xFFFF3B7A.toInt(),
)

@Composable
private fun AiGroup(
    title: String, expanded: Boolean, onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    val colors = LocalLumaColors.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                .background(if (expanded) EditorYellow else editorChipBg(colors.dark),
                    RoundedCornerShape(DesignTokens.Radius.Pill))
                .clickable(role = Role.Button) { onToggle() }
                .semantics { contentDescription = "$title AI group" }
                .padding(horizontal = DesignTokens.Space.Md, vertical = DesignTokens.Space.Xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (expanded) Color.Black else colors.onSurface,
                modifier = Modifier.weight(1f))
            Text(if (expanded) "▾" else "▸",
                color = if (expanded) Color.Black else colors.onSurfaceMuted,
                style = MaterialTheme.typography.bodyMedium)
        }
        if (expanded) {
            Spacer(Modifier.height(DesignTokens.Space.Xs))
            content()
        }
        Spacer(Modifier.height(DesignTokens.Space.Xs))
    }
}

@Composable
private fun AiSliderRow(
    label: String, value: Float, range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit, commit: () -> Unit,
) {
    val colors = LocalLumaColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface, modifier = Modifier.width(110.dp))
        LumaSlider(value, onChange, Modifier.weight(1f), range,
            onValueChangeFinished = commit)
        Text("${(value * 100).roundToInt()}%",
            color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ColorSwatches(colorsList: List<Int>, selected: Int, onPick: (Int) -> Unit) {
    val colors = LocalLumaColors.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
        items(colorsList) { c ->
            Box(
                Modifier.size(40.dp).clip(CircleShape)
                    .background(Color(c), CircleShape)
                    .border(if (c == selected) 3.dp else 1.dp,
                        if (c == selected) EditorYellow else colors.onSurfaceMuted.copy(alpha = 0.4f), CircleShape)
                    .clickable(role = Role.Button) { onPick(c) }
                    .semantics { contentDescription = "Pick color" },
            )
        }
    }
}

@Composable
private fun AiPanel(
    state: EditState, busy: Boolean, aiTool: String,
    eraserModuleReady: Boolean, cutoutModuleReady: Boolean,
    onAutoEnhance: () -> Unit, onSubjectAi: (String) -> Unit,
    onFaceBrighten: () -> Unit, onHairColor: (Int) -> Unit,
    onPickBgPhoto: () -> Unit, onOcr: () -> Unit, onDocScan: () -> Unit, onLabels: () -> Unit,
    onIdPrintSheet: () -> Unit, onAiTool: (String) -> Unit,
    onDownloadModule: (String) -> Unit,
    update: (EditState, Boolean) -> Unit, commit: () -> Unit,
) {
    val colors = LocalLumaColors.current
    var group by remember { mutableStateOf("Background") }
    fun toggle(name: String) { group = if (group == name) "" else name }
    fun subjectCard(icon: ImageVector, label: String, mode: String) =
        Triple(icon, label, mode)
    Column(
        Modifier.fillMaxWidth()
            .heightIn(max = 300.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DesignTokens.Space.Md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("AI Edit — on-device", style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface)
            if (busy) {
                Spacer(Modifier.width(DesignTokens.Space.Sm))
                CircularProgressIndicator(color = EditorYellow, modifier = Modifier.size(20.dp))
            }
        }
        Text(
            "All AI runs on this phone, offline after one-time model downloads. " +
                "Big models: Settings → AI modules.",
            style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted,
        )
        Spacer(Modifier.height(DesignTokens.Space.Sm))

        AiGroup("Background", group == "Background", { toggle("Background") }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                val cards = listOf(
                    subjectCard(Icons.Filled.BlurOn, "BG Blur", "Blur"),
                    subjectCard(Icons.Filled.ContentCut, "Remove BG", "Remove"),
                    subjectCard(Icons.Filled.Palette, "Replace BG", "Replace"),
                    subjectCard(Icons.Filled.Brightness6, "Selective", "Selective"),
                    subjectCard(Icons.Filled.Star, "Sticker", "Sticker"),
                )
                items(cards) { (icon, label, mode) ->
                    ToolCard(icon, label, state.aiMode == mode) {
                        if (state.aiMode == mode) update(state.copy(aiMode = "None"), true)
                        else onSubjectAi(mode)
                    }
                }
            }
            if (state.aiMode == "Blur") {
                AiSliderRow("Blur strength", state.aiIntensity, 0.1f..1f,
                    { update(state.copy(aiIntensity = it), false) }, commit)
            }
            if (state.aiMode == "Replace" || state.aiMode == "IdPhoto") {
                Spacer(Modifier.height(DesignTokens.Space.Xs))
                ColorSwatches(BgColors, state.bgColor) {
                    update(state.copy(bgColor = it, bgPhoto = false), true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                    EditorChip("Color background", !state.bgPhoto,
                        { update(state.copy(bgPhoto = false), true) })
                    EditorChip("Photo background", state.bgPhoto, { onPickBgPhoto() })
                }
            }
        }

        AiGroup("Portrait", group == "Portrait", { toggle("Portrait") }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                item {
                    ToolCard(Icons.Filled.Face, "Face Brighten", state.faceBrighten > 0f) {
                        if (state.faceBrighten > 0f) update(state.copy(faceBrighten = 0f), true)
                        else onFaceBrighten()
                    }
                }
                item {
                    ToolCard(Icons.Filled.Palette, "Hair Color", state.hairAmount > 0f) {
                        if (state.hairAmount > 0f) update(state.copy(hairAmount = 0f), true)
                        else onHairColor(state.hairColor)
                    }
                }
                item {
                    ToolCard(Icons.Filled.Photo, "ID Photo", state.aiMode == "IdPhoto") {
                        if (state.aiMode == "IdPhoto") update(state.copy(aiMode = "None"), true)
                        else onSubjectAi("IdPhoto")
                    }
                }
            }
            if (state.faceBrighten > 0f) {
                AiSliderRow("Face brighten", state.faceBrighten, 0f..1f,
                    { update(state.copy(faceBrighten = it), false) }, commit)
            }
            if (state.hairAmount > 0f) {
                Spacer(Modifier.height(DesignTokens.Space.Xs))
                ColorSwatches(HairColors, state.hairColor) { onHairColor(it) }
                AiSliderRow("Hair amount", state.hairAmount, 0f..1f,
                    { update(state.copy(hairAmount = it), false) }, commit)
            }
            if (state.aiMode == "IdPhoto") {
                Spacer(Modifier.height(DesignTokens.Space.Xs))
                Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                    listOf("35x45", "51x51", "33x48").forEach { size ->
                        EditorChip("$size mm", state.idSize == size,
                            { update(state.copy(idSize = size), true) })
                    }
                }
                Spacer(Modifier.height(DesignTokens.Space.Xs))
                ColorSwatches(listOf(0xFFFFFFFF.toInt(), 0xFF2E6FF2.toInt(), 0xFF7EC8F7.toInt()),
                    state.bgColor) { update(state.copy(bgColor = it, bgPhoto = false), true) }
                EditorChip("Save print sheet (4×6)", false, { onIdPrintSheet() })
            }
        }

        AiGroup("Enhance", group == "Enhance", { toggle("Enhance") }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                item {
                    ToolCard(Icons.Filled.AutoAwesome, "Auto Enhance", false) { onAutoEnhance() }
                }
                item {
                    ToolCard(Icons.Filled.DarkMode, "Low Light", state.aiKind == "LowLight") {
                        update(state.copy(
                            aiKind = if (state.aiKind == "LowLight") "None" else "LowLight"), true)
                    }
                }
                item {
                    ToolCard(Icons.Filled.Details, "Upscale 4x", state.aiKind == "Upscale") {
                        update(state.copy(
                            aiKind = if (state.aiKind == "Upscale") "None" else "Upscale"), true)
                    }
                }
            }
            if (state.aiKind == "LowLight" || state.aiKind == "Upscale") {
                AiSliderRow("Strength", state.aiParam, 0f..1f,
                    { update(state.copy(aiParam = it), false) }, commit)
                Text(
                    if (state.aiKind == "Upscale")
                        "Save writes up to 4× larger photo. Faces can look painted — lower strength blends."
                    else "Lifts dark photos. Lower strength if colors wash out.",
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
            }
        }

        AiGroup("Erase & Select", group == "Erase & Select", { toggle("Erase & Select") }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                item {
                    ToolCard(Icons.Filled.Gesture, "Object Eraser", aiTool == "Eraser") {
                        onAiTool(if (aiTool == "Eraser") "None" else "Eraser")
                    }
                }
                item {
                    ToolCard(Icons.Filled.ContentCut, "Tap Select", aiTool == "TapSelect") {
                        onAiTool(if (aiTool == "TapSelect") "None" else "TapSelect")
                    }
                }
            }
            Text(
                when (aiTool) {
                    "Eraser" -> "Brush over the object on the photo, then lift your finger. " +
                        if (eraserModuleReady) "MI-GAN model ready."
                        else "Basic fill now — download Object Eraser module for better results."
                    "TapSelect" -> "Tap an object on the photo to select it, then choose below."
                    else -> "Erase small objects/text, or tap-select any object to cut, blur or recolor."
                },
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
            if (aiTool == "TapSelect") {
                Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                    EditorChip("Cut out", state.aiMode == "TapRemove",
                        { update(state.copy(aiMode = "TapRemove"), true) })
                    EditorChip("Blur rest", state.aiMode == "TapBlur",
                        { update(state.copy(aiMode = "TapBlur"), true) })
                    EditorChip("Color pop", state.aiMode == "TapColor",
                        { update(state.copy(aiMode = "TapColor"), true) })
                }
            }
            if (state.aiKind == "Eraser" && state.eraserStrokes.isNotEmpty()) {
                EditorChip("Clear eraser strokes", false,
                    { update(state.copy(aiKind = "None", eraserStrokes = emptyList()), true) })
            }
            if (!eraserModuleReady) {
                EditorChip("Download Object Eraser model", false,
                    { onDownloadModule("migan-eraser") })
            }
        }

        AiGroup("Document & Text", group == "Document & Text", { toggle("Document & Text") }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                item {
                    ToolCard(Icons.Filled.TextFields, "Copy Text", false) { onOcr() }
                }
                item {
                    ToolCard(Icons.Filled.Details, "Doc Enhance", state.aiKind == "Document") {
                        update(state.copy(
                            aiKind = if (state.aiKind == "Document") "None" else "Document"), true)
                    }
                }
                item {
                    ToolCard(Icons.Filled.Crop, "Scan Doc", false) { onDocScan() }
                }
                item {
                    ToolCard(Icons.Filled.Star, "Smart Labels", false) { onLabels() }
                }
            }
            Text("Copy Text reads English + Nepali (Devanagari). Doc Enhance whitens paper and sharpens text.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
            if (state.aiKind == "Document") {
                AiSliderRow("Strength", state.aiParam, 0f..1f,
                    { update(state.copy(aiParam = it), false) }, commit)
            }
        }

        AiGroup("Creative", group == "Creative", { toggle("Creative") }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                items(listOf("Painting", "Sketch", "Pop", "Mosaic Art")) { style ->
                    ToolCard(Icons.Filled.Palette, style,
                        state.aiKind == "Art" && state.aiStyle == style) {
                        if (state.aiKind == "Art" && state.aiStyle == style) {
                            update(state.copy(aiKind = "None"), true)
                        } else {
                            update(state.copy(aiKind = "Art", aiStyle = style), true)
                        }
                    }
                }
            }
            if (state.aiKind == "Art") {
                AiSliderRow("Art amount", state.aiParam, 0f..1f,
                    { update(state.copy(aiParam = it), false) }, commit)
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))
    }
}


@Composable
private fun AdjustPanel(
    state: EditState, update: (EditState, Boolean) -> Unit, commit: () -> Unit,
) {
    val colors = LocalLumaColors.current
    var group by remember { mutableStateOf("Tone") }
    var tool by remember { mutableStateOf("Exposure") }
    Column(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.Md)) {
        Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs)) {
            AdjustGroups.keys.forEach { name ->
                Text(name, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (group == name) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (group == name) Color.Black else colors.onSurface,
                    modifier = Modifier.clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                        .background(if (group == name) EditorYellow
                            else editorChipBg(colors.dark))
                        .clickable(role = Role.Tab) {
                            group = name
                            tool = AdjustGroups[name]!!.first().first
                        }
                        .padding(horizontal = DesignTokens.Space.Md, vertical = DesignTokens.Space.Xs))
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tool, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface,
                modifier = Modifier.width(96.dp))
            LumaSlider(state.adj(tool),
                { update(state.withAdj(tool, it), false) },
                Modifier.weight(1f), -100f..100f, onValueChangeFinished = commit)
            Text("${state.adj(tool).roundToInt()}",
                color = colors.onSurface, style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.width(36.dp))
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
            items(AdjustGroups[group]!!) { (name, icon) ->
                ToolCard(icon, name, tool == name) { tool = name }
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))
    }
}

@Composable
private fun FilterPanel(
    state: EditState, prefs: Prefs, previewSource: Bitmap?,
    update: (EditState, Boolean) -> Unit, commit: () -> Unit,
) {
    val colors = LocalLumaColors.current
    var category by remember { mutableStateOf("Popular") }
    var expanded by remember { mutableStateOf(false) }
    val thumbBase = remember(previewSource) {
        previewSource?.let {
            val s = 240f / max(it.width, it.height)
            Bitmap.createScaledBitmap(it, (it.width * s).roundToInt().coerceAtLeast(1),
                (it.height * s).roundToInt().coerceAtLeast(1), true)
        }
    }
    val filters = when (category) {
        "Favorites" -> FilterCategories.values.flatten()
            .filter { it.name in prefs.filterFavorites }
        else -> FilterCategories[category] ?: emptyList()
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.Md)) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Md),
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp))
                    .background(editorChipBg(colors.dark))
                    .clickable(role = Role.Button) { expanded = !expanded }
                    .semantics { contentDescription = "Expand filter categories" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.KeyboardArrowUp, contentDescription = null,
                    tint = colors.onSurfaceMuted)
            }
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (state.filter == "None") EditorYellow
                        else editorChipBg(colors.dark))
                    .clickable(role = Role.Button) {
                        update(state.copy(filter = "None"), true)
                    }
                    .semantics { contentDescription = "No filter (original)" },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Block, contentDescription = null,
                    tint = if (state.filter == "None") Color.Black else colors.onSurfaceMuted,
                    modifier = Modifier.size(28.dp))
            }
            listOf("Favorites", "Popular", "Film", "Classic").forEach { name ->
                Text(name, style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (category == name) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (category == name) Color.Black else colors.onSurface,
                    modifier = Modifier.clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                        .background(if (category == name) EditorYellow
                            else editorChipBg(colors.dark))
                        .clickable(role = Role.Tab) { category = name }
                        .padding(horizontal = DesignTokens.Space.Md, vertical = DesignTokens.Space.Xs))
            }
        }
        if (expanded) {
            Text("Categories: Favorites · Popular · Film · Classic — tap a name above. " +
                "Tap the heart on a filter to favorite it.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
        }
        if (state.filter != "None") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Intensity", style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface, modifier = Modifier.width(80.dp))
                LumaSlider(state.filterIntensity,
                    { update(state.copy(filterIntensity = it), false) },
                    Modifier.weight(1f), 0f..1f, onValueChangeFinished = commit)
                Text("${(state.filterIntensity * 100).roundToInt()}%",
                    color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (filters.isEmpty()) {
            Text("No favorite filters yet. Tap the heart on any filter to add it here.",
                style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceMuted,
                modifier = Modifier.padding(vertical = DesignTokens.Space.Md))
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                items(filters) { def ->
                    val thumb = remember(thumbBase, def.name) {
                        thumbBase?.let {
                            applyPipeline(it, EditState(filter = def.name), applyCrop = true)
                        }
                    }
                    Box(
                        Modifier.size(88.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                if (state.filter == def.name) 3.dp else 0.dp,
                                if (state.filter == def.name) EditorYellow else Color.Transparent,
                                RoundedCornerShape(14.dp),
                            )
                            .clickable(role = Role.Button) {
                                update(state.copy(filter = def.name), true)
                            },
                    ) {
                        if (thumb != null) {
                            Image(bitmap = thumb.asImageBitmap(),
                                contentDescription = "Filter ${def.name}",
                                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                        Text(def.name, style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.align(Alignment.BottomStart)
                                .padding(DesignTokens.Space.Xs))
                        Box(
                            Modifier.align(Alignment.TopEnd).size(36.dp)
                                .clickable(role = Role.Button) {
                                    prefs.toggleFilterFavorite(def.name)
                                }
                                .semantics { contentDescription = "Favorite filter ${def.name}" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                if (def.name in prefs.filterFavorites) Icons.Filled.Favorite
                                else Icons.Filled.FavoriteBorder,
                                contentDescription = null,
                                tint = if (def.name in prefs.filterFavorites) EditorYellow
                                    else Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))
    }
}

@Composable
private fun WatermarkPanel(
    state: EditState, accent: Color,
    update: (EditState, Boolean) -> Unit, commit: () -> Unit,
) {
    val colors = LocalLumaColors.current
    Column(
        Modifier.fillMaxWidth().heightIn(max = 340.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = DesignTokens.Space.Md),
    ) {
        Text("Frame", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
        Spacer(Modifier.height(DesignTokens.Space.Sm))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
            items(listOf("None", "1:1", "3:4", "4:3", "16:9", "9:16", "3:2", "2:3")) { ratio ->
                Box(
                    Modifier.size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (state.frame == ratio) EditorYellow
                            else editorChipBg(colors.dark))
                        .clickable(role = Role.Button) {
                            update(state.copy(frame = ratio), true)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    if (ratio == "None") {
                        Icon(Icons.Filled.Block, contentDescription = "No frame",
                            tint = if (state.frame == ratio) Color.Black
                                else colors.onSurfaceMuted,
                            modifier = Modifier.size(30.dp))
                    } else {
                        Text(ratio, style = MaterialTheme.typography.titleMedium,
                            color = if (state.frame == ratio) Color.Black
                                else colors.onSurface)
                    }
                }
            }
        }
        if (state.frame != "None") {
            Spacer(Modifier.height(DesignTokens.Space.Sm))
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
                Text("Border", style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface)
                listOf("White" to Color.White, "Black" to Color.Black, "Accent" to accent)
                    .forEach { (name, c) ->
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(c)
                                .border(
                                    if (state.frameColor == name) 3.dp else 1.dp,
                                    if (state.frameColor == name) EditorYellow
                                        else colors.onSurfaceMuted.copy(alpha = 0.4f),
                                    CircleShape,
                                )
                                .clickable(role = Role.Button) {
                                    update(state.copy(
                                        frameColor = name,
                                        frameAccent = accent.toArgb()), true)
                                }
                                .semantics { contentDescription = "Frame border $name" },
                        )
                    }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Thickness", style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface, modifier = Modifier.width(90.dp))
                LumaSlider(state.frameBorder,
                    { update(state.copy(frameBorder = it), false) },
                    Modifier.weight(1f), 0.01f..0.18f, onValueChangeFinished = commit)
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Md))
        Text("Watermark text", style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface)
        Spacer(Modifier.height(DesignTokens.Space.Sm))
        OutlinedTextField(
            value = state.watermarkText,
            onValueChange = { update(state.copy(watermarkText = it), false) },
            placeholder = { Text("Your name or text") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { commit() }),
        )
        Spacer(Modifier.height(DesignTokens.Space.Sm))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs),
        ) {
            listOf("Bottom right", "Bottom left", "Bottom center", "Center",
                "Top right", "Top left").forEach { pos ->
                EditorChip(pos, state.watermarkPos == pos, {
                    update(state.copy(watermarkPos = pos), true)
                })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Size", style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface, modifier = Modifier.width(90.dp))
            LumaSlider(state.watermarkSize,
                { update(state.copy(watermarkSize = it), false) },
                Modifier.weight(1f), 0.02f..0.12f, onValueChangeFinished = commit)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Opacity", style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface, modifier = Modifier.width(90.dp))
            LumaSlider(state.watermarkOpacity,
                { update(state.copy(watermarkOpacity = it), false) },
                Modifier.weight(1f), 0.1f..1f, onValueChangeFinished = commit)
            Text("${(state.watermarkOpacity * 100).roundToInt()}%",
                color = colors.onSurface, style = MaterialTheme.typography.bodyMedium)
        }
        Row(verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm)) {
            Text("Text color", style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface)
            listOf("White" to Color.White, "Black" to Color.Black).forEach { (name, c) ->
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(c)
                        .border(
                            if (state.watermarkColor == name) 3.dp else 1.dp,
                            if (state.watermarkColor == name) EditorYellow
                                else colors.onSurfaceMuted.copy(alpha = 0.4f),
                            CircleShape,
                        )
                        .clickable(role = Role.Button) {
                            update(state.copy(watermarkColor = name), true)
                        }
                        .semantics { contentDescription = "Watermark color $name" },
                )
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))
    }
}

// Markup tool UI state shared between preview and panel (one editor at a time).
private object MarkupUi {
    var tool by mutableStateOf("Pen")
    var color by mutableIntStateOf(0xFFFF3B30.toInt())
    var brush by mutableFloatStateOf(0.012f)
    var shape by mutableStateOf("Rect")
    var textDraft by mutableStateOf("")
    var sticker by mutableStateOf("Star")
    var selectedObject by mutableIntStateOf(-1)
    var signatureMode by mutableStateOf(false)
}


@Composable
private fun ColorRow(selected: Int, onPick: (Int) -> Unit) {
    val colors = LocalLumaColors.current
    Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Sm),
        verticalAlignment = Alignment.CenterVertically) {
        MarkupColors.forEach { c ->
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(Color(c))
                    .border(
                        if (selected == c) 3.dp else 1.dp,
                        if (selected == c) EditorYellow
                            else colors.onSurfaceMuted.copy(alpha = 0.4f),
                        CircleShape,
                    )
                    .clickable(role = Role.Button) { onPick(c) }
                    .semantics { contentDescription = "Markup color" },
            )
        }
    }
}

@Composable
private fun MarkupPreview(
    bmp: Bitmap, state: EditState, update: (EditState, Boolean) -> Unit,
    modifier: Modifier,
) {
    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var signaturePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    Box(modifier, contentAlignment = Alignment.Center) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val fit = fitRect(maxWidth.value, maxHeight.value, bmp.width, bmp.height)
            Image(bitmap = bmp.asImageBitmap(), contentDescription = "Edit preview",
                modifier = Modifier.offset(fit[0].dp, fit[1].dp)
                    .width(fit[2].dp).height(fit[3].dp),
                contentScale = ContentScale.FillBounds)
            Canvas(
                Modifier.offset(fit[0].dp, fit[1].dp)
                    .width(fit[2].dp).height(fit[3].dp)
                    .pointerInput(MarkupUi.tool, state) {
                        fun norm(o: Offset) = Offset(
                            (o.x / size.width).coerceIn(0f, 1f),
                            (o.y / size.height).coerceIn(0f, 1f))
                        detectDragGestures(
                            onDragStart = { o ->
                                val n = norm(o)
                                dragStart = n
                                currentStroke = listOf(n)
                                if (MarkupUi.signatureMode) signaturePoints = listOf(n)
                                if (MarkupUi.tool == "Eraser") {
                                    eraseAt(state, n, update)
                                }
                            },
                            onDragEnd = {
                                val start = dragStart
                                when {
                                    MarkupUi.signatureMode -> {
                                        if (signaturePoints.size > 1) {
                                            val xs = signaturePoints.map { it.x }
                                            val ys = signaturePoints.map { it.y }
                                            val obj = MarkupObject(
                                                kind = "signature",
                                                x = xs.min(), y = ys.min(),
                                                x2 = xs.max(), y2 = ys.max(),
                                                color = MarkupUi.color, width = 0.006f,
                                                points = signaturePoints.map { pt ->
                                                    val bw = max(0.001f, xs.max() - xs.min())
                                                    val bh = max(0.001f, ys.max() - ys.min())
                                                    ((pt.x - xs.min()) / bw) to ((pt.y - ys.min()) / bh)
                                                },
                                                size = max(0.02f, (xs.max() - xs.min()) / 2.2f),
                                            )
                                            update(state.copy(
                                                objects = state.objects + obj), true)
                                        }
                                        MarkupUi.signatureMode = false
                                        signaturePoints = emptyList()
                                    }
                                    MarkupUi.tool == "Pen" || MarkupUi.tool == "Mosaic" -> {
                                        if (currentStroke.isNotEmpty()) {
                                            update(state.copy(strokes = state.strokes + MarkupStroke(
                                                points = currentStroke.map { it.x to it.y },
                                                color = MarkupUi.color,
                                                width = MarkupUi.brush,
                                                kind = if (MarkupUi.tool == "Pen") "pen" else "mosaic",
                                            )), true)
                                        }
                                    }
                                    MarkupUi.tool == "Shapes" && start != null &&
                                        currentStroke.isNotEmpty() -> {
                                        val end = currentStroke.last()
                                        update(state.copy(objects = state.objects + MarkupObject(
                                            kind = MarkupUi.shape.lowercase(),
                                            x = start.x, y = start.y, x2 = end.x, y2 = end.y,
                                            color = MarkupUi.color, width = MarkupUi.brush,
                                        )), true)
                                    }
                                    MarkupUi.tool == "Text" && start != null -> {
                                        // drag moves the selected/last text object
                                        val idx = state.objects.indexOfLast { it.kind == "text" }
                                        if (idx >= 0 && currentStroke.isNotEmpty()) {
                                            val end = currentStroke.last()
                                            val objs = state.objects.toMutableList()
                                            objs[idx] = objs[idx].copy(x = end.x, y = end.y)
                                            update(state.copy(objects = objs), true)
                                        }
                                    }
                                    MarkupUi.tool == "Sticker" && start != null -> {
                                        val idx = MarkupUi.selectedObject
                                        if (idx in state.objects.indices &&
                                            currentStroke.isNotEmpty()) {
                                            val end = currentStroke.last()
                                            val objs = state.objects.toMutableList()
                                            val o = objs[idx]
                                            objs[idx] = o.copy(x = end.x, y = end.y)
                                            update(state.copy(objects = objs), true)
                                        }
                                    }
                                }
                                dragStart = null
                                currentStroke = emptyList()
                            },
                            onDragCancel = { dragStart = null; currentStroke = emptyList() },
                        ) { change, _ ->
                            change.consume()
                            val n = norm(change.position)
                            currentStroke = currentStroke + n
                            if (MarkupUi.signatureMode) signaturePoints += n
                            if (MarkupUi.tool == "Eraser") eraseAt(state, n, update)
                        }
                    }
                    .pointerInput(MarkupUi.tool, MarkupUi.sticker, MarkupUi.textDraft, state) {
                        detectTapGestures { o ->
                            val n = Offset((o.x / size.width).coerceIn(0f, 1f),
                                (o.y / size.height).coerceIn(0f, 1f))
                            when (MarkupUi.tool) {
                                "Sticker" -> {
                                    val obj = MarkupObject(
                                        kind = "sticker:" + MarkupUi.sticker.lowercase(), x = n.x, y = n.y,
                                        color = MarkupUi.color, width = 0.012f,
                                        text = MarkupUi.sticker, size = 0.14f)
                                    MarkupUi.selectedObject = state.objects.size
                                    update(state.copy(objects = state.objects + obj), true)
                                }
                                "Text" -> {
                                    if (MarkupUi.textDraft.isNotBlank()) {
                                        val obj = MarkupObject(
                                            kind = "text", x = n.x, y = n.y,
                                            color = MarkupUi.color, width = 0.01f,
                                            text = MarkupUi.textDraft, size = 0.06f)
                                        update(state.copy(objects = state.objects + obj), true)
                                    }
                                }
                                "Eraser" -> eraseAt(state, n, update)
                            }
                        }
                    },
            ) {
                // live stroke preview
                if (currentStroke.size > 1 &&
                    (MarkupUi.tool == "Pen" || MarkupUi.signatureMode)) {
                    val path = ComposePath()
                    currentStroke.forEachIndexed { i, p ->
                        val px = p.x * size.width; val py = p.y * size.height
                        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    drawPath(path, Color(MarkupUi.color),
                        style = Stroke(width = MarkupUi.brush * size.width,
                            cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

private fun eraseAt(state: EditState, n: Offset, update: (EditState, Boolean) -> Unit) {
    val r = max(0.03f, MarkupUi.brush * 2f)
    val strokes = state.strokes.filter { s ->
        s.points.none { p -> kotlin.math.hypot(p.first - n.x, p.second - n.y) < r }
    }
    val objects = state.objects.filter { o ->
        val cx = (o.x + if (o.x2 > 0f) o.x2 else o.x) / 2f
        val cy = (o.y + if (o.y2 > 0f) o.y2 else o.y) / 2f
        kotlin.math.hypot(cx - n.x, cy - n.y) > r + 0.04f &&
            kotlin.math.hypot(o.x - n.x, o.y - n.y) > r + 0.02f
    }
    if (strokes.size != state.strokes.size || objects.size != state.objects.size) {
        update(state.copy(strokes = strokes, objects = objects), true)
    }
}

@Composable
private fun MarkupPanel(state: EditState, update: (EditState, Boolean) -> Unit) {
    val colors = LocalLumaColors.current
    Column(Modifier.fillMaxWidth().padding(horizontal = DesignTokens.Space.Md)) {
        when (MarkupUi.tool) {
            "Pen", "Shapes", "Text", "Signature" -> {
                ColorRow(MarkupUi.color) { MarkupUi.color = it }
            }
        }
        if (MarkupUi.tool in listOf("Pen", "Mosaic", "Eraser", "Shapes")) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Brush size", style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface, modifier = Modifier.width(90.dp))
                LumaSlider(MarkupUi.brush, { MarkupUi.brush = it },
                    Modifier.weight(1f), 0.004f..0.06f)
            }
        }
        when (MarkupUi.tool) {
            "Shapes" -> Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs)) {
                listOf("Rect", "Circle", "Arrow", "Line").forEach { s ->
                    EditorChip(s, MarkupUi.shape == s, { MarkupUi.shape = s })
                }
            }
            "Text" -> {
                OutlinedTextField(
                    value = MarkupUi.textDraft,
                    onValueChange = { MarkupUi.textDraft = it },
                    placeholder = { Text("Type text, then tap photo to place") },
                    singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                Text("Tap photo to place. Drag on photo to move last text.",
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
            }
            "Signature" -> Text(
                if (MarkupUi.signatureMode) "Draw your signature on the photo now."
                else "Tap Signature tool, then draw on photo. It becomes a movable object.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
            "Sticker" -> {
                Row(horizontalArrangement = Arrangement.spacedBy(DesignTokens.Space.Xs)) {
                    listOf("Star", "Heart", "Check", "Arrow").forEach { s ->
                        EditorChip(s, MarkupUi.sticker == s, { MarkupUi.sticker = s })
                    }
                }
                Text("Tap photo to place. Drag sticker to move.",
                    style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
                val idx = MarkupUi.selectedObject
                if (idx in state.objects.indices) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Size", style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurface, modifier = Modifier.width(60.dp))
                        LumaSlider(state.objects[idx].size, { v ->
                            val objs = state.objects.toMutableList()
                            objs[idx] = objs[idx].copy(size = v)
                            update(state.copy(objects = objs), false)
                        }, Modifier.weight(1f), 0.05f..0.35f)
                        Text("Delete", style = MaterialTheme.typography.bodyMedium,
                            color = colors.danger,
                            modifier = Modifier.clip(RoundedCornerShape(DesignTokens.Radius.Pill))
                                .clickable(role = Role.Button) {
                                    update(state.copy(objects =
                                        state.objects.filterIndexed { i, _ -> i != idx }), true)
                                    MarkupUi.selectedObject = -1
                                }
                                .padding(DesignTokens.Space.Sm))
                    }
                }
            }
            "Mosaic" -> Text("Drag over the area to pixelate it.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
            "Eraser" -> Text("Drag over markup to remove it.",
                style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceMuted)
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))
        // Floating rounded toolbar, reference order
        Row(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(editorChipBg(colors.dark))
                .padding(vertical = DesignTokens.Space.Sm),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            val tools = listOf(
                "Pen" to Icons.Filled.Edit,
                "Mosaic" to Icons.Filled.GridOn,
                "Eraser" to Icons.Filled.AutoFixOff,
                "Shapes" to Icons.Filled.CropSquare,
                "Text" to Icons.Filled.TextFields,
                "Signature" to Icons.Filled.Gesture,
                "Sticker" to Icons.Filled.Star,
            )
            tools.forEach { (name, icon) ->
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                        .background(if (MarkupUi.tool == name) EditorYellow else Color.Transparent)
                        .clickable(role = Role.Button) {
                            MarkupUi.tool = name
                            MarkupUi.signatureMode = name == "Signature"
                        }
                        .semantics { contentDescription = "Markup $name" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null,
                        tint = if (MarkupUi.tool == name) Color.Black else colors.onSurface,
                        modifier = Modifier.size(26.dp))
                }
            }
        }
        Spacer(Modifier.height(DesignTokens.Space.Sm))
    }
}
