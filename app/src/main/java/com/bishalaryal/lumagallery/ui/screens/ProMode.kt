package com.bishalaryal.lumagallery.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bishalaryal.lumagallery.data.MediaRepository
import com.bishalaryal.lumagallery.ui.elements.LumaSlider
import com.bishalaryal.lumagallery.ui.theme.DesignTokens
import com.bishalaryal.lumagallery.ui.theme.LocalLumaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pro Mode (v0.3.0 Phase 1 grade, v0.4.0 Phase 2 RAW + Phase 3):
 * Develop / Grade / Effects / Presets / Mask. RAW develop via LibRaw
 * (CDDL-1.0, see NOTICE + Settings > About). Local mask brush, history,
 * XMP sidecar, batch sync. Offline. Original never overwritten.
 */

data class CurvePoint(val x: Float, val y: Float)

data class ProSettings(
    // Develop (-100..100 unless noted)
    val exposure: Float = 0f, val contrast: Float = 0f,
    val highlights: Float = 0f, val shadows: Float = 0f,
    val whites: Float = 0f, val blacks: Float = 0f,
    val temp: Float = 0f, val tint: Float = 0f, // JPEG approximation
    val texture: Float = 0f, val clarity: Float = 0f, val dehaze: Float = 0f,
    val vibrance: Float = 0f, val saturation: Float = 0f,
    val sharpness: Float = 0f, val noiseReduction: Float = 0f, // 0..100
    val vignette: Float = 0f, val grain: Float = 0f, // grain 0..100
    // Grade
    val curveRgb: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f)),
    val curveR: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f)),
    val curveG: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f)),
    val curveB: List<CurvePoint> = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f)),
    val hsl: List<Float> = List(24) { 0f }, // 8 colors x hue/sat/lum
    // wheels: lift/gamma/gain each x,y (-1..1) + luminance (-100..100)
    val liftX: Float = 0f, val liftY: Float = 0f, val liftLum: Float = 0f,
    val gammaX: Float = 0f, val gammaY: Float = 0f, val gammaLum: Float = 0f,
    val gainX: Float = 0f, val gainY: Float = 0f, val gainLum: Float = 0f,
    val splitShadowHue: Float = 220f, val splitShadowSat: Float = 0f,
    val splitHighHue: Float = 45f, val splitHighSat: Float = 0f,
    val splitBalance: Float = 0f,
    // Effects
    val lutName: String = "None", val lutIntensity: Float = 1f,
    val fade: Float = 0f, val halation: Float = 0f,
    val bwEnabled: Boolean = false,
    val bwMix: List<Float> = List(6) { 0f }, // R G B Y C M, -100..100
    // RAW develop (Phase 2, LibRaw). rawTempK 0 = as-shot white balance.
    val rawTempK: Float = 0f, val rawTint: Float = 0f, // tint -100..100
    val rawQuality: Int = 1, // 0 fast demosaic, 1 quality
    val rawHighlight: Boolean = true, // highlight recovery
    // Local mask (Phase 3): strokes "x,y,r;x,y,r|..." normalized 0..1,
    // r relative to min(image w,h). Adjustments apply inside mask only.
    val maskData: String = "",
    val maskExposure: Float = 0f, val maskClarity: Float = 0f,
    val maskSaturation: Float = 0f, val maskFeather: Float = 30f, // 0..100
    val maskInvert: Boolean = false,
) {
    val isDefault: Boolean get() = this == ProSettings()

    fun toJson(): JSONObject {
        val o = JSONObject()
        o.put("exposure", exposure.toDouble()); o.put("contrast", contrast.toDouble())
        o.put("highlights", highlights.toDouble()); o.put("shadows", shadows.toDouble())
        o.put("whites", whites.toDouble()); o.put("blacks", blacks.toDouble())
        o.put("temp", temp.toDouble()); o.put("tint", tint.toDouble())
        o.put("texture", texture.toDouble()); o.put("clarity", clarity.toDouble())
        o.put("dehaze", dehaze.toDouble()); o.put("vibrance", vibrance.toDouble())
        o.put("saturation", saturation.toDouble()); o.put("sharpness", sharpness.toDouble())
        o.put("noiseReduction", noiseReduction.toDouble())
        o.put("vignette", vignette.toDouble()); o.put("grain", grain.toDouble())
        fun curve(name: String, pts: List<CurvePoint>) {
            val a = JSONArray(); pts.forEach { a.put(JSONArray().put(it.x.toDouble()).put(it.y.toDouble())) }
            o.put(name, a)
        }
        curve("curveRgb", curveRgb); curve("curveR", curveR)
        curve("curveG", curveG); curve("curveB", curveB)
        o.put("hsl", JSONArray(hsl.map { it.toDouble() }))
        o.put("liftX", liftX.toDouble()); o.put("liftY", liftY.toDouble()); o.put("liftLum", liftLum.toDouble())
        o.put("gammaX", gammaX.toDouble()); o.put("gammaY", gammaY.toDouble()); o.put("gammaLum", gammaLum.toDouble())
        o.put("gainX", gainX.toDouble()); o.put("gainY", gainY.toDouble()); o.put("gainLum", gainLum.toDouble())
        o.put("splitShadowHue", splitShadowHue.toDouble()); o.put("splitShadowSat", splitShadowSat.toDouble())
        o.put("splitHighHue", splitHighHue.toDouble()); o.put("splitHighSat", splitHighSat.toDouble())
        o.put("splitBalance", splitBalance.toDouble())
        o.put("lutName", lutName); o.put("lutIntensity", lutIntensity.toDouble())
        o.put("fade", fade.toDouble()); o.put("halation", halation.toDouble())
        o.put("bwEnabled", bwEnabled)
        o.put("bwMix", JSONArray(bwMix.map { it.toDouble() }))
        o.put("rawTempK", rawTempK.toDouble()); o.put("rawTint", rawTint.toDouble())
        o.put("rawQuality", rawQuality); o.put("rawHighlight", rawHighlight)
        o.put("maskData", maskData)
        o.put("maskExposure", maskExposure.toDouble())
        o.put("maskClarity", maskClarity.toDouble())
        o.put("maskSaturation", maskSaturation.toDouble())
        o.put("maskFeather", maskFeather.toDouble())
        o.put("maskInvert", maskInvert)
        return o
    }

    companion object {
        fun fromJson(o: JSONObject): ProSettings {
            fun f(k: String, d: Float = 0f) = o.optDouble(k, d.toDouble()).toFloat()
            fun curve(k: String): List<CurvePoint> {
                val a = o.optJSONArray(k) ?: return listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f))
                val pts = (0 until a.length()).mapNotNull { i ->
                    val p = a.optJSONArray(i) ?: return@mapNotNull null
                    CurvePoint(p.optDouble(0).toFloat().coerceIn(0f, 1f),
                        p.optDouble(1).toFloat().coerceIn(0f, 1f))
                }.sortedBy { it.x }
                return if (pts.size >= 2) pts else listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f))
            }
            fun floats(k: String, n: Int): List<Float> {
                val a = o.optJSONArray(k) ?: return List(n) { 0f }
                return List(n) { i -> a.optDouble(i, 0.0).toFloat() }
            }
            return ProSettings(
                exposure = f("exposure"), contrast = f("contrast"),
                highlights = f("highlights"), shadows = f("shadows"),
                whites = f("whites"), blacks = f("blacks"),
                temp = f("temp"), tint = f("tint"), texture = f("texture"),
                clarity = f("clarity"), dehaze = f("dehaze"),
                vibrance = f("vibrance"), saturation = f("saturation"),
                sharpness = f("sharpness"), noiseReduction = f("noiseReduction"),
                vignette = f("vignette"), grain = f("grain"),
                curveRgb = curve("curveRgb"), curveR = curve("curveR"),
                curveG = curve("curveG"), curveB = curve("curveB"),
                hsl = floats("hsl", 24),
                liftX = f("liftX"), liftY = f("liftY"), liftLum = f("liftLum"),
                gammaX = f("gammaX"), gammaY = f("gammaY"), gammaLum = f("gammaLum"),
                gainX = f("gainX"), gainY = f("gainY"), gainLum = f("gainLum"),
                splitShadowHue = f("splitShadowHue", 220f), splitShadowSat = f("splitShadowSat"),
                splitHighHue = f("splitHighHue", 45f), splitHighSat = f("splitHighSat"),
                splitBalance = f("splitBalance"),
                lutName = o.optString("lutName", "None"), lutIntensity = f("lutIntensity", 1f),
                fade = f("fade"), halation = f("halation"),
                bwEnabled = o.optBoolean("bwEnabled", false), bwMix = floats("bwMix", 6),
                rawTempK = f("rawTempK"), rawTint = f("rawTint"),
                rawQuality = o.optInt("rawQuality", 1),
                rawHighlight = o.optBoolean("rawHighlight", true),
                maskData = o.optString("maskData", ""),
                maskExposure = f("maskExposure"), maskClarity = f("maskClarity"),
                maskSaturation = f("maskSaturation"),
                maskFeather = f("maskFeather", 30f),
                maskInvert = o.optBoolean("maskInvert", false),
            )
        }
    }
}

fun isRawFile(name: String, mimeType: String): Boolean {
    val ext = name.substringAfterLast('.', "").lowercase()
    return ext in setOf("dng", "cr2", "cr3", "nef", "arw", "raf", "rw2", "orf", "pef", "srw") ||
        mimeType.contains("x-adobe-dng", true) || mimeType.contains("raw", true)
}

// ---------------- LUT (.cube) ----------------

class Lut3d(val size: Int, val data: FloatArray) { // RGB triples, R fastest
    fun sample(r: Float, g: Float, b: Float, out: FloatArray) {
        val n = size - 1
        val x = r.coerceIn(0f, 1f) * n; val y = g.coerceIn(0f, 1f) * n; val z = b.coerceIn(0f, 1f) * n
        val x0 = x.toInt().coerceAtMost(n - 1); val y0 = y.toInt().coerceAtMost(n - 1)
        val z0 = z.toInt().coerceAtMost(n - 1)
        val fx = x - x0; val fy = y - y0; val fz = z - z0
        fun idx(xx: Int, yy: Int, zz: Int) = ((zz * size + yy) * size + xx) * 3
        for (c in 0..2) {
            val c000 = data[idx(x0, y0, z0) + c]; val c100 = data[idx(x0 + 1, y0, z0) + c]
            val c010 = data[idx(x0, y0 + 1, z0) + c]; val c110 = data[idx(x0 + 1, y0 + 1, z0) + c]
            val c001 = data[idx(x0, y0, z0 + 1) + c]; val c101 = data[idx(x0 + 1, y0, z0 + 1) + c]
            val c011 = data[idx(x0, y0 + 1, z0 + 1) + c]; val c111 = data[idx(x0 + 1, y0 + 1, z0 + 1) + c]
            out[c] = lerp(
                lerp(lerp(c000, c100, fx), lerp(c010, c110, fx), fy),
                lerp(lerp(c001, c101, fx), lerp(c011, c111, fx), fy), fz)
        }
    }
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
private fun clamp01(v: Float) = v.coerceIn(0f, 1f)

/** Parse a .cube 3D LUT. Returns null on any format problem. */
fun parseCubeLut(text: String): Lut3d? {
    var size = 0
    val values = ArrayList<Float>(64 * 64 * 64)
    for (raw in text.lineSequence()) {
        val line = raw.trim()
        if (line.isEmpty() || line.startsWith("#") || line.startsWith("TITLE") ||
            line.startsWith("DOMAIN") || line.startsWith("LUT_1D")) continue
        if (line.startsWith("LUT_3D_SIZE")) {
            size = line.substringAfterLast(' ').trim().toIntOrNull() ?: return null
            continue
        }
        val parts = line.split(Regex("\\s+"))
        if (parts.size < 3) continue
        val r = parts[0].toFloatOrNull() ?: continue
        val g = parts[1].toFloatOrNull() ?: continue
        val b = parts[2].toFloatOrNull() ?: continue
        values.add(r); values.add(g); values.add(b)
    }
    if (size !in 2..64) return null
    if (values.size < size * size * size * 3) return null
    return Lut3d(size, FloatArray(size * size * size * 3) { values[it] })
}

private fun proceduralLut(fn: (Float, Float, Float) -> FloatArray): Lut3d {
    val size = 17; val data = FloatArray(size * size * size * 3)
    var i = 0
    for (b in 0 until size) for (g in 0 until size) for (r in 0 until size) {
        val o = fn(r / (size - 1f), g / (size - 1f), b / (size - 1f))
        data[i++] = clamp01(o[0]); data[i++] = clamp01(o[1]); data[i++] = clamp01(o[2])
    }
    return Lut3d(size, data)
}

private fun satAdjust(r: Float, g: Float, b: Float, sat: Float): FloatArray {
    val l = 0.2126f * r + 0.7152f * g + 0.0722f * b
    return floatArrayOf(l + (r - l) * sat, l + (g - l) * sat, l + (b - l) * sat)
}

/** Own generated film looks — no copied LUT packs. */
val BuiltInLuts: Map<String, () -> Lut3d> = linkedMapOf(
    "Film Warm" to { proceduralLut { r, g, b ->
        var o = satAdjust(r * 1.06f + 0.02f, g * 1.0f, b * 0.88f, 1.05f)
        o = floatArrayOf(o[0] * 0.92f + 0.05f, o[1] * 0.92f + 0.04f, o[2] * 0.92f + 0.03f); o } },
    "Teal Orange" to { proceduralLut { r, g, b ->
        val l = 0.2126f * r + 0.7152f * g + 0.0722f * b
        val sh = (1f - l) * (1f - l); val hi = l * l
        satAdjust(r + hi * 0.10f - sh * 0.03f, g + sh * 0.05f, b + sh * 0.10f - hi * 0.06f, 1.12f) } },
    "Faded Matte" to { proceduralLut { r, g, b ->
        satAdjust(r * 0.82f + 0.10f, g * 0.82f + 0.10f, b * 0.82f + 0.10f, 0.8f) } },
    "Vivid Punch" to { proceduralLut { r, g, b ->
        val o = satAdjust(r, g, b, 1.35f)
        FloatArray(3) { val v = clamp01(o[it]); v * v * (3f - 2f * v) * 0.35f + v * 0.65f } } },
    "Golden Hour" to { proceduralLut { r, g, b ->
        satAdjust(r * 1.12f + 0.04f, g * 1.02f + 0.01f, b * 0.78f, 1.15f) } },
    "Cool Cinema" to { proceduralLut { r, g, b ->
        val o = satAdjust(r * 0.92f, g * 0.99f, b * 1.10f + 0.02f, 0.9f)
        FloatArray(3) { clamp01((o[it] - 0.5f) * 1.12f + 0.5f) } } },
    "Pastel Soft" to { proceduralLut { r, g, b ->
        satAdjust(r * 0.78f + 0.16f, g * 0.78f + 0.15f, b * 0.78f + 0.17f, 0.72f) } },
    "Mono Silver" to { proceduralLut { r, g, b ->
        val l = clamp01((0.30f * r + 0.59f * g + 0.11f * b - 0.5f) * 1.18f + 0.52f)
        floatArrayOf(l, l * 0.995f, l * 0.99f) } },
)

private val lutCache = HashMap<String, Lut3d?>()

fun resolveLut(context: Context?, name: String): Lut3d? {
    if (name == "None") return null
    lutCache[name]?.let { return it }
    val lut = BuiltInLuts[name]?.invoke() ?: run {
        if (context == null) null else try {
            val f = File(File(context.filesDir, "luts"), name)
            if (f.exists()) parseCubeLut(f.readText()) else null
        } catch (_: Exception) { null }
    }
    if (lut != null) lutCache[name] = lut
    return lut
}

fun importedLutNames(context: Context): List<String> = try {
    File(context.filesDir, "luts").listFiles()?.map { it.name }?.sorted() ?: emptyList()
} catch (_: Exception) { emptyList() }

// ---------------- Pipeline ----------------

private fun curveLut(points: List<CurvePoint>): FloatArray {
    val pts = points.sortedBy { it.x }
    val lut = FloatArray(256)
    for (i in 0..255) {
        val x = i / 255f
        lut[i] = when {
            x <= pts.first().x -> pts.first().y
            x >= pts.last().x -> pts.last().y
            else -> {
                var j = 0
                while (j < pts.size - 2 && pts[j + 1].x < x) j++
                val p0 = pts[max(0, j - 1)]; val p1 = pts[j]
                val p2 = pts[j + 1]; val p3 = pts[min(pts.size - 1, j + 2)]
                val t = if (p2.x - p1.x < 1e-6f) 0f else (x - p1.x) / (p2.x - p1.x)
                // Catmull-Rom on y (x spacing approx uniform) for smooth curve
                val t2 = t * t; val t3 = t2 * t
                clamp01(0.5f * ((2f * p1.y) + (-p0.y + p2.y) * t +
                    (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * t2 +
                    (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * t3))
            }
        }
    }
    return lut
}

private fun boxBlur(src: IntArray, w: Int, h: Int, radius: Int): IntArray {
    if (radius < 1) return src.copyOf()
    val tmp = IntArray(src.size); val out = IntArray(src.size)
    val div = radius * 2 + 1
    for (y in 0 until h) {
        var sr = 0; var sg = 0; var sb = 0
        val row = y * w
        for (x in -radius..radius) {
            val p = src[row + x.coerceIn(0, w - 1)]
            sr += (p shr 16) and 0xFF; sg += (p shr 8) and 0xFF; sb += p and 0xFF
        }
        for (x in 0 until w) {
            tmp[row + x] = ((sr / div) shl 16) or ((sg / div) shl 8) or (sb / div)
            val pOut = src[row + (x - radius).coerceIn(0, w - 1)]
            val pIn = src[row + (x + radius + 1).coerceIn(0, w - 1)]
            sr += ((pIn shr 16) and 0xFF) - ((pOut shr 16) and 0xFF)
            sg += ((pIn shr 8) and 0xFF) - ((pOut shr 8) and 0xFF)
            sb += (pIn and 0xFF) - (pOut and 0xFF)
        }
    }
    for (x in 0 until w) {
        var sr = 0; var sg = 0; var sb = 0
        for (y in -radius..radius) {
            val p = tmp[y.coerceIn(0, h - 1) * w + x]
            sr += (p shr 16) and 0xFF; sg += (p shr 8) and 0xFF; sb += p and 0xFF
        }
        for (y in 0 until h) {
            out[y * w + x] = ((sr / div) shl 16) or ((sg / div) shl 8) or (sb / div)
            val pOut = tmp[(y - radius).coerceIn(0, h - 1) * w + x]
            val pIn = tmp[(y + radius + 1).coerceIn(0, h - 1) * w + x]
            sr += ((pIn shr 16) and 0xFF) - ((pOut shr 16) and 0xFF)
            sg += ((pIn shr 8) and 0xFF) - ((pOut shr 8) and 0xFF)
            sb += (pIn and 0xFF) - (pOut and 0xFF)
        }
    }
    return out
}

private fun rgbToHsl(r: Float, g: Float, b: Float, out: FloatArray) {
    val mx = max(r, max(g, b)); val mn = min(r, min(g, b)); val l = (mx + mn) / 2f
    if (mx - mn < 1e-6f) { out[0] = 0f; out[1] = 0f; out[2] = l; return }
    val d = mx - mn
    val s = if (l > 0.5f) d / (2f - mx - mn) else d / (mx + mn)
    var hue = when (mx) {
        r -> (g - b) / d + if (g < b) 6f else 0f
        g -> (b - r) / d + 2f
        else -> (r - g) / d + 4f
    } * 60f
    if (hue < 0f) hue += 360f
    out[0] = hue; out[1] = s; out[2] = l
}

private fun hslToRgb(h: Float, s: Float, l: Float, out: FloatArray) {
    val hue = ((h % 360f) + 360f) % 360f
    val c = (1f - abs(2f * l - 1f)) * s
    val x = c * (1f - abs((hue / 60f) % 2f - 1f))
    val m = l - c / 2f
    val (r, g, b) = when {
        hue < 60f -> Triple(c, x, 0f); hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x); hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c); else -> Triple(c, 0f, x)
    }
    out[0] = r + m; out[1] = g + m; out[2] = b + m
}

private val HslCenters = floatArrayOf(0f, 30f, 60f, 120f, 180f, 240f, 280f, 320f)
val HslNames = listOf("Red", "Orange", "Yellow", "Green", "Aqua", "Blue", "Purple", "Magenta")
val HslColors = listOf(
    Color(0xFFE53935), Color(0xFFFB8C00), Color(0xFFFDD835), Color(0xFF43A047),
    Color(0xFF00ACC1), Color(0xFF1E88E5), Color(0xFF8E24AA), Color(0xFFD81B60))

private fun wheelColor(x: Float, y: Float): FloatArray {
    // Puck position -> RGB offset (hue from angle, strength from radius)
    val mag = min(1f, hypot(x, y))
    if (mag < 0.01f) return floatArrayOf(0f, 0f, 0f)
    val hue = (Math.toDegrees(atan2(-y.toDouble(), x.toDouble())).toFloat() + 360f) % 360f
    val rgb = FloatArray(3); hslToRgb(hue, 1f, 0.5f, rgb)
    return FloatArray(3) { (rgb[it] - 0.5f) * 2f * mag }
}

private fun hueRgb(hue: Float): FloatArray {
    val rgb = FloatArray(3); hslToRgb(hue, 1f, 0.5f, rgb); return rgb
}

/**
 * Apply Pro settings. yOffset/totalH keep vignette+grain global when tiled.
 * Preview callers pass a downscaled bitmap; export uses applyProTiled.
 */
fun applyPro(
    source: Bitmap, s: ProSettings, context: Context? = null,
    yOffset: Int = 0, totalH: Int = source.height,
): Bitmap {
    val w = source.width; val h = source.height
    if (w == 0 || h == 0) return source
    var pixels = IntArray(w * h)
    source.getPixels(pixels, 0, w, 0, 0, w, h)
    val scale = max(w, h) / 1024f // spatial radii scale with resolution

    // --- spatial: noise reduction (edge-aware blend toward blur) ---
    if (s.noiseReduction > 0f) {
        val radius = max(1, (scale * (1f + s.noiseReduction / 50f)).roundToInt())
        val blurred = boxBlur(pixels, w, h, radius)
        val strength = s.noiseReduction / 100f
        for (i in pixels.indices) {
            val p = pixels[i]; val q = blurred[i]
            val diff = (abs(((p shr 16) and 0xFF) - ((q shr 16) and 0xFF)) +
                abs(((p shr 8) and 0xFF) - ((q shr 8) and 0xFF)) +
                abs((p and 0xFF) - (q and 0xFF))) / 765f
            val t = strength * exp(-diff * 14f) // keep edges, smooth flat areas
            val r = lerp(((p shr 16) and 0xFF).toFloat(), ((q shr 16) and 0xFF).toFloat(), t)
            val g = lerp(((p shr 8) and 0xFF).toFloat(), ((q shr 8) and 0xFF).toFloat(), t)
            val b = lerp((p and 0xFF).toFloat(), (q and 0xFF).toFloat(), t)
            pixels[i] = (0xFF shl 24) or (r.roundToInt() shl 16) or
                (g.roundToInt() shl 8) or b.roundToInt()
        }
    }
    // --- spatial: texture / clarity / sharpness unsharp masks ---
    fun unsharp(amount: Float, radiusPx: Float) {
        if (amount == 0f) return
        val blurred = boxBlur(pixels, w, h, max(1, (radiusPx * scale).roundToInt()))
        for (i in pixels.indices) {
            val p = pixels[i]; val q = blurred[i]
            fun ch(shift: Int): Int {
                val v = ((p shr shift) and 0xFF) +
                    (((p shr shift) and 0xFF) - ((q shr shift) and 0xFF)) * amount
                return v.roundToInt().coerceIn(0, 255)
            }
            pixels[i] = (0xFF shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
        }
    }
    unsharp(s.texture / 100f * 0.9f, 2f)
    unsharp(s.clarity / 100f * 0.85f, 14f)
    unsharp(s.sharpness / 100f * 1.4f, 1.2f)

    // halation glow source (bright warm areas, blurred)
    val glow: IntArray? = if (s.halation > 0f) {
        val bright = IntArray(pixels.size)
        for (i in pixels.indices) {
            val p = pixels[i]
            val r = (p shr 16) and 0xFF; val g = (p shr 8) and 0xFF; val b = p and 0xFF
            val l = (0.2126f * r + 0.7152f * g + 0.0722f * b) / 255f
            val t = clamp01((l - 0.72f) / 0.28f)
            bright[i] = ((r * t).roundToInt() shl 16) or
                ((g * 0.45f * t).roundToInt() shl 8) or (b * 0.18f * t).roundToInt()
        }
        boxBlur(bright, w, h, max(2, (10f * scale).roundToInt()))
    } else null

    val lutRgb = curveLut(s.curveRgb); val lutR = curveLut(s.curveR)
    val lutG = curveLut(s.curveG); val lutB = curveLut(s.curveB)
    val lut3d = resolveLut(context, s.lutName)
    val lift = wheelColor(s.liftX, s.liftY)
    val gamma = wheelColor(s.gammaX, s.gammaY)
    val gain = wheelColor(s.gainX, s.gainY)
    val splitSh = hueRgb(s.splitShadowHue); val splitHi = hueRgb(s.splitHighHue)
    val hslActive = s.hsl.any { it != 0f }
    val exposureGain = 2f.pow(s.exposure / 50f) // +-100 -> +-2 EV
    val tempR = 1f + s.temp / 100f * 0.28f; val tempB = 1f - s.temp / 100f * 0.28f
    val tintG = 1f - s.tint / 100f * 0.18f
    val hslTmp = FloatArray(3); val rgbTmp = FloatArray(3); val lutTmp = FloatArray(3)
    val cx = w / 2f; val cy = totalH / 2f
    val maxDist = hypot(cx, cy).coerceAtLeast(1f)

    for (y in 0 until h) {
        val gy = y + yOffset
        for (x in 0 until w) {
            val i = y * w + x
            val p = pixels[i]
            var r = ((p shr 16) and 0xFF) / 255f
            var g = ((p shr 8) and 0xFF) / 255f
            var b = (p and 0xFF) / 255f
            // white balance (JPEG approximation) + exposure
            r *= tempR * exposureGain; g *= tintG * exposureGain; b *= tempB * exposureGain
            // tone zones by luminance
            var lum = 0.2126f * r + 0.7152f * g + 0.0722f * b
            val shMask = (1f - clamp01(lum * 2f)).pow(2f)
            val hiMask = clamp01((lum - 0.5f) * 2f).pow(2f)
            val toneAdd = s.shadows / 100f * 0.32f * shMask +
                s.highlights / 100f * 0.32f * hiMask +
                s.blacks / 100f * 0.22f * (1f - clamp01(lum * 3.5f)).pow(2f) +
                s.whites / 100f * 0.22f * clamp01((lum - 0.72f) * 3.5f).pow(2f)
            r += toneAdd; g += toneAdd; b += toneAdd
            // dehaze approx: deepen blacks + saturation + contrast in mids
            if (s.dehaze != 0f) {
                val d = s.dehaze / 100f
                val k = 1f + d * 0.35f
                r = (r - 0.08f * d) * k; g = (g - 0.08f * d) * k; b = (b - 0.08f * d) * k
            }
            // contrast
            if (s.contrast != 0f) {
                val k = 1f + s.contrast / 100f * 0.65f
                r = (r - 0.5f) * k + 0.5f; g = (g - 0.5f) * k + 0.5f; b = (b - 0.5f) * k + 0.5f
            }
            r = clamp01(r); g = clamp01(g); b = clamp01(b)
            // saturation / vibrance
            if (s.saturation != 0f || s.vibrance != 0f || s.dehaze != 0f) {
                rgbToHsl(r, g, b, hslTmp)
                val vib = s.vibrance / 100f * (1f - hslTmp[1]) * 0.9f
                hslTmp[1] = clamp01(hslTmp[1] * (1f + s.saturation / 100f + vib +
                    s.dehaze / 100f * 0.18f))
                hslToRgb(hslTmp[0], hslTmp[1], hslTmp[2], rgbTmp)
                r = rgbTmp[0]; g = rgbTmp[1]; b = rgbTmp[2]
            }
            // HSL selective (8 colors, smooth hue falloff)
            if (hslActive) {
                rgbToHsl(r, g, b, hslTmp)
                if (hslTmp[1] > 0.02f) {
                    var dHue = 0f; var dSat = 0f; var dLum = 0f; var wSum = 0f
                    for (c in 0..7) {
                        var dh = abs(hslTmp[0] - HslCenters[c]); if (dh > 180f) dh = 360f - dh
                        val weight = max(0f, 1f - dh / 55f).pow(2f)
                        if (weight <= 0f) continue
                        dHue += s.hsl[c * 3] * weight
                        dSat += s.hsl[c * 3 + 1] * weight
                        dLum += s.hsl[c * 3 + 2] * weight
                        wSum += weight
                    }
                    if (wSum > 0f) {
                        hslTmp[0] += dHue / wSum * 0.45f
                        hslTmp[1] = clamp01(hslTmp[1] * (1f + dSat / wSum / 100f))
                        hslTmp[2] = clamp01(hslTmp[2] + dLum / wSum / 100f * 0.28f)
                        hslToRgb(hslTmp[0], hslTmp[1], hslTmp[2], rgbTmp)
                        r = rgbTmp[0]; g = rgbTmp[1]; b = rgbTmp[2]
                    }
                }
            }
            // color wheels lift/gamma/gain + luminance
            lum = 0.2126f * r + 0.7152f * g + 0.0722f * b
            val liftW = (1f - lum).pow(2f); val gainW = lum.pow(2f)
            val gammaW = 1f - abs(lum - 0.5f) * 2f
            r += lift[0] * 0.16f * liftW + gamma[0] * 0.13f * gammaW + gain[0] * 0.16f * gainW
            g += lift[1] * 0.16f * liftW + gamma[1] * 0.13f * gammaW + gain[1] * 0.16f * gainW
            b += lift[2] * 0.16f * liftW + gamma[2] * 0.13f * gammaW + gain[2] * 0.16f * gainW
            val wheelLum = (s.liftLum * liftW + s.gammaLum * gammaW + s.gainLum * gainW) / 100f * 0.22f
            r += wheelLum; g += wheelLum; b += wheelLum
            // split toning
            if (s.splitShadowSat > 0f || s.splitHighSat > 0f) {
                val bal = 0.5f + s.splitBalance / 200f
                val shW = clamp01((bal - lum) * 2.2f) * s.splitShadowSat / 100f * 0.42f
                val hiW = clamp01((lum - bal) * 2.2f + 0.2f) * s.splitHighSat / 100f * 0.42f
                r = lerp(r, splitSh[0] * (0.25f + lum), shW)
                g = lerp(g, splitSh[1] * (0.25f + lum), shW)
                b = lerp(b, splitSh[2] * (0.25f + lum), shW)
                r = lerp(r, splitHi[0] * (0.35f + lum * 0.75f), hiW)
                g = lerp(g, splitHi[1] * (0.35f + lum * 0.75f), hiW)
                b = lerp(b, splitHi[2] * (0.35f + lum * 0.75f), hiW)
            }
            r = clamp01(r); g = clamp01(g); b = clamp01(b)
            // curves: master then per-channel
            r = lutR[(lutRgb[(r * 255f).roundToInt().coerceIn(0, 255)] * 255f).roundToInt().coerceIn(0, 255)]
            g = lutG[(lutRgb[(g * 255f).roundToInt().coerceIn(0, 255)] * 255f).roundToInt().coerceIn(0, 255)]
            b = lutB[(lutRgb[(b * 255f).roundToInt().coerceIn(0, 255)] * 255f).roundToInt().coerceIn(0, 255)]
            // 3D LUT
            if (lut3d != null && s.lutIntensity > 0f) {
                lut3d.sample(r, g, b, lutTmp)
                val t = s.lutIntensity.coerceIn(0f, 1f)
                r = lerp(r, clamp01(lutTmp[0]), t)
                g = lerp(g, clamp01(lutTmp[1]), t)
                b = lerp(b, clamp01(lutTmp[2]), t)
            }
            // B&W mixer (R G B Y C M weights)
            if (s.bwEnabled) {
                val m = s.bwMix
                val wr = 0.30f + m[0] / 100f * 0.45f - m[3] / 100f * 0.1f - m[5] / 100f * 0.1f
                val wg = 0.59f + m[1] / 100f * 0.45f + m[3] / 100f * 0.18f + m[4] / 100f * 0.18f
                val wb = 0.11f + m[2] / 100f * 0.45f + m[4] / 100f * 0.12f + m[5] / 100f * 0.18f
                val gray = clamp01(r * wr + g * wg + b * wb)
                r = gray; g = gray; b = gray
            }
            // fade (lifted blacks)
            if (s.fade != 0f) {
                val f = s.fade / 100f * 0.22f
                r = r * (1f - f) + f; g = g * (1f - f) + f; b = b * (1f - f) + f
            }
            // halation glow (screen blend)
            if (glow != null) {
                val t = s.halation / 100f
                val gp = glow[i]
                r = 1f - (1f - r) * (1f - ((gp shr 16) and 0xFF) / 255f * t)
                g = 1f - (1f - g) * (1f - ((gp shr 8) and 0xFF) / 255f * t)
                b = 1f - (1f - b) * (1f - (gp and 0xFF) / 255f * t)
            }
            // vignette
            if (s.vignette != 0f) {
                val d = hypot(x - cx, gy - cy) / maxDist
                val v = 1f + s.vignette / 100f * 0.75f * (d * d - 0.35f)
                r *= v; g *= v; b *= v
            }
            // grain (deterministic per global coordinate)
            if (s.grain > 0f) {
                var seed = (x * 374761393 + gy * 668265263) xor (x shl 13)
                seed = seed xor (seed ushr 13); seed *= 1274126177
                val noise = ((seed ushr 8) and 0xFFFF) / 65535f - 0.5f
                val amt = noise * s.grain / 100f * 0.24f
                r += amt; g += amt; b += amt
            }
            pixels[i] = (0xFF shl 24) or
                ((clamp01(r) * 255f).roundToInt() shl 16) or
                ((clamp01(g) * 255f).roundToInt() shl 8) or
                (clamp01(b) * 255f).roundToInt()
        }
    }
    // --- local mask (Phase 3): exposure/clarity/saturation inside brush ---
    if (s.maskData.isNotBlank() &&
        (s.maskExposure != 0f || s.maskClarity != 0f || s.maskSaturation != 0f)) {
        val maskPx = IntArray(w * h)
        val minDim = min(w, totalH).toFloat()
        for (stroke in s.maskData.split('|')) {
            if (stroke.isBlank()) continue
            for (pt in stroke.split(';')) {
                val parts = pt.split(',')
                if (parts.size < 3) continue
                val cx = (parts[0].toFloatOrNull() ?: continue) * w
                val cy = (parts[1].toFloatOrNull() ?: continue) * totalH - yOffset
                val r = ((parts[2].toFloatOrNull() ?: 0.06f) * minDim).coerceAtLeast(2f)
                val x0 = max(0, (cx - r).toInt()); val x1 = min(w - 1, (cx + r).toInt())
                val y0 = max(0, (cy - r).toInt()); val y1 = min(h - 1, (cy + r).toInt())
                for (yy in y0..y1) for (xx in x0..x1) {
                    val d = hypot(xx - cx, yy - cy) / r
                    if (d < 1f) {
                        val a = ((1f - d * d) * 255f).roundToInt()
                        val idx = yy * w + xx
                        if (a > (maskPx[idx] and 0xFF)) maskPx[idx] = a
                    }
                }
            }
        }
        val featherR = max(1, (s.maskFeather / 100f * 24f * scale).roundToInt())
        val blurredMask = boxBlur(
            IntArray(maskPx.size) { val a = maskPx[it] and 0xFF; (a shl 16) or (a shl 8) or a },
            w, h, featherR)
        val blurredImg = if (s.maskClarity != 0f)
            boxBlur(pixels, w, h, max(1, (10f * scale).roundToInt())) else null
        val gain = 2.0.pow((s.maskExposure / 50f).toDouble()).toFloat()
        val satF = 1f + s.maskSaturation / 100f
        for (i in pixels.indices) {
            var a = (blurredMask[i] and 0xFF) / 255f
            if (s.maskInvert) a = 1f - a
            if (a <= 0.003f) continue
            val p = pixels[i]
            var r = ((p shr 16) and 0xFF).toFloat()
            var g = ((p shr 8) and 0xFF).toFloat()
            var b = (p and 0xFF).toFloat()
            if (blurredImg != null) {
                val q = blurredImg[i]; val amt = s.maskClarity / 100f * 0.9f
                r += (r - ((q shr 16) and 0xFF)) * amt
                g += (g - ((q shr 8) and 0xFF)) * amt
                b += (b - (q and 0xFF)) * amt
            }
            r *= gain; g *= gain; b *= gain
            val l = 0.2126f * r + 0.7152f * g + 0.0722f * b
            r = l + (r - l) * satF; g = l + (g - l) * satF; b = l + (b - l) * satF
            fun mix(orig: Int, adj: Float) =
                (orig + (adj.coerceIn(0f, 255f) - orig) * a).roundToInt()
            pixels[i] = (0xFF shl 24) or (mix((p shr 16) and 0xFF, r) shl 16) or
                (mix((p shr 8) and 0xFF, g) shl 8) or mix(p and 0xFF, b)
        }
    }
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

/** Full-res export in horizontal strips with halo, so big photos don't OOM. */
fun applyProTiled(source: Bitmap, s: ProSettings, context: Context?): Bitmap {
    val w = source.width; val h = source.height
    if (h <= 900) return applyPro(source, s, context)
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(out)
    val strip = 512; val halo = 48
    var y = 0
    while (y < h) {
        val top = max(0, y - halo)
        val bottom = min(h, y + strip + halo)
        val slice = Bitmap.createBitmap(source, 0, top, w, bottom - top)
        val graded = applyPro(slice, s, context, yOffset = top, totalH = h)
        val srcRect = android.graphics.Rect(0, y - top, w, y - top + min(strip, h - y))
        val dstRect = android.graphics.Rect(0, y, w, y + min(strip, h - y))
        canvas.drawBitmap(graded, srcRect, dstRect, null)
        if (slice != source) slice.recycle()
        graded.recycle()
        y += strip
    }
    return out
}

/** Red/blue clipping overlay bitmap (transparent elsewhere). */
fun clippingOverlay(source: Bitmap): Bitmap {
    val w = source.width; val h = source.height
    val pixels = IntArray(w * h)
    source.getPixels(pixels, 0, w, 0, 0, w, h)
    for (i in pixels.indices) {
        val p = pixels[i]
        val r = (p shr 16) and 0xFF; val g = (p shr 8) and 0xFF; val b = p and 0xFF
        pixels[i] = when {
            r >= 250 && g >= 250 && b >= 250 -> 0xCCFF1744.toInt()
            r <= 5 && g <= 5 && b <= 5 -> 0xCC2979FF.toInt()
            else -> 0
        }
    }
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

// ---------------- Presets ----------------

data class ProPreset(val name: String, val settings: ProSettings, val builtIn: Boolean = false)

val BuiltInPresets: List<ProPreset> = listOf(
    ProPreset("Clean Punch", ProSettings(contrast = 18f, vibrance = 22f, clarity = 14f,
        shadows = 12f, highlights = -14f, sharpness = 18f), true),
    ProPreset("Film 400", ProSettings(lutName = "Film Warm", lutIntensity = 0.9f,
        fade = 18f, grain = 32f, vignette = -22f, contrast = 6f), true),
    ProPreset("Cinema Teal", ProSettings(lutName = "Teal Orange", lutIntensity = 0.85f,
        contrast = 16f, saturation = -8f, vignette = -30f, clarity = 10f), true),
    ProPreset("Golden Portrait", ProSettings(temp = 24f, tint = 6f, vibrance = 16f,
        highlights = -18f, shadows = 16f, clarity = -8f, texture = -14f,
        splitHighHue = 42f, splitHighSat = 14f), true),
    ProPreset("Mono Drama", ProSettings(bwEnabled = true, contrast = 34f, clarity = 26f,
        blacks = -24f, whites = 18f, grain = 22f, vignette = -36f), true),
    ProPreset("Soft Pastel", ProSettings(lutName = "Pastel Soft", lutIntensity = 0.9f,
        exposure = 8f, contrast = -14f, fade = 22f), true),
    ProPreset("Landscape HDR", ProSettings(dehaze = 34f, clarity = 24f, texture = 20f,
        vibrance = 30f, highlights = -38f, shadows = 34f, whites = 12f,
        blacks = -14f, saturation = 10f, sharpness = 22f), true),
    ProPreset("Night City", ProSettings(exposure = 14f, shadows = 28f, highlights = -30f,
        temp = -16f, vibrance = 20f, noiseReduction = 38f, clarity = 16f,
        splitShadowHue = 225f, splitShadowSat = 18f), true),
)

object ProPresetStore {
    private fun file(context: Context) = File(context.filesDir, "pro_presets.json")
    fun load(context: Context): List<ProPreset> = try {
        val f = file(context)
        if (!f.exists()) emptyList() else {
            val arr = JSONArray(f.readText())
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                ProPreset(o.optString("name", "Preset"),
                    ProSettings.fromJson(o.optJSONObject("settings") ?: JSONObject()))
            }
        }
    } catch (_: Exception) { emptyList() }

    fun save(context: Context, presets: List<ProPreset>) {
        try {
            val arr = JSONArray()
            presets.filter { !it.builtIn }.forEach {
                arr.put(JSONObject().put("name", it.name).put("settings", it.settings.toJson()))
            }
            file(context).writeText(arr.toString())
        } catch (_: Exception) { }
    }

    fun exportJson(presets: List<ProPreset>): String {
        val arr = JSONArray()
        presets.forEach {
            arr.put(JSONObject().put("name", it.name).put("settings", it.settings.toJson()))
        }
        return JSONObject().put("app", "Luma Gallery Pro Presets").put("version", 1)
            .put("presets", arr).toString(2)
    }

    fun importJson(text: String): List<ProPreset> = try {
        val root = JSONObject(text)
        val arr = root.optJSONArray("presets") ?: JSONArray(text)
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            ProPreset(o.optString("name", "Imported"),
                ProSettings.fromJson(o.optJSONObject("settings") ?: JSONObject()))
        }
    } catch (_: Exception) {
        try { // single preset object
            val o = JSONObject(text)
            listOf(ProPreset(o.optString("name", "Imported"),
                ProSettings.fromJson(o.optJSONObject("settings") ?: o)))
        } catch (_: Exception) { emptyList() }
    }
}

// ---------------- Scopes ----------------

@Composable
fun HistogramScope(bitmap: Bitmap?, modifier: Modifier = Modifier) {
    val colors = LocalLumaColors.current
    val hist = remember(bitmap) {
        if (bitmap == null) null else {
            val small = Bitmap.createScaledBitmap(bitmap, 160,
                max(1, 160 * bitmap.height / max(1, bitmap.width)), true)
            val px = IntArray(small.width * small.height)
            small.getPixels(px, 0, small.width, 0, 0, small.width, small.height)
            val bins = Array(3) { FloatArray(64) }
            for (p in px) {
                bins[0][((p shr 16) and 0xFF) / 4]++
                bins[1][((p shr 8) and 0xFF) / 4]++
                bins[2][(p and 0xFF) / 4]++
            }
            val mx = bins.maxOf { it.max() }.coerceAtLeast(1f)
            Array(3) { c -> FloatArray(64) { kotlin.math.sqrt(bins[c][it] / mx) } }
        }
    }
    Box(modifier.clip(RoundedCornerShape(8.dp))
        .background(Color.Black.copy(alpha = 0.55f))) {
        Canvas(Modifier.fillMaxSize().padding(4.dp)) {
            val cols = listOf(Color(0xFFFF5252), Color(0xFF69F0AE), Color(0xFF40C4FF))
            hist?.forEachIndexed { c, bins ->
                val path = Path()
                path.moveTo(0f, size.height)
                bins.forEachIndexed { i, v ->
                    path.lineTo(i / 63f * size.width, size.height * (1f - v))
                }
                path.lineTo(size.width, size.height); path.close()
                drawPath(path, cols[c].copy(alpha = 0.45f))
            }
        }
        Text("Histogram", fontSize = 9.sp, color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(start = 6.dp, top = 2.dp))
    }
}

@Composable
fun ParadeScope(bitmap: Bitmap?, modifier: Modifier = Modifier) {
    val parade = remember(bitmap) {
        if (bitmap == null) null else {
            val cols = 96; val rows = 48
            val small = Bitmap.createScaledBitmap(bitmap, cols,
                max(1, cols * bitmap.height / max(1, bitmap.width)), true)
            val px = IntArray(small.width * small.height)
            small.getPixels(px, 0, small.width, 0, 0, small.width, small.height)
            // per channel: [x][valueRow] intensity
            val data = Array(3) { FloatArray(cols * rows) }
            for (y in 0 until small.height) for (x in 0 until cols) {
                val p = px[y * small.width + x]
                val vals = intArrayOf((p shr 16) and 0xFF, (p shr 8) and 0xFF, p and 0xFF)
                for (c in 0..2) {
                    val row = (255 - vals[c]) * (rows - 1) / 255
                    data[c][row * cols + x] =
                        min(1f, data[c][row * cols + x] + 0.35f)
                }
            }
            data
        }
    }
    Box(modifier.clip(RoundedCornerShape(8.dp))
        .background(Color.Black.copy(alpha = 0.55f))) {
        Canvas(Modifier.fillMaxSize().padding(4.dp)) {
            val data = parade ?: return@Canvas
            val cols = 96; val rows = 48
            val cellW = size.width / (cols * 3); val cellH = size.height / rows
            val colsRgb = listOf(Color(0xFFFF5252), Color(0xFF69F0AE), Color(0xFF40C4FF))
            for (c in 0..2) for (row in 0 until rows) for (x in 0 until cols) {
                val v = data[c][row * cols + x]
                if (v > 0.03f) drawRect(colsRgb[c].copy(alpha = v),
                    Offset((c * cols + x) * cellW, row * cellH),
                    Size(cellW + 0.6f, cellH + 0.6f))
            }
        }
        Text("RGB Parade", fontSize = 9.sp, color = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.padding(start = 6.dp, top = 2.dp))
    }
}

// ---------------- Pro UI pieces (reference style) ----------------

private val ProYellow = DesignTokens.Editor.SelectedYellow
private fun proChipBg(dark: Boolean): Color =
    if (dark) DesignTokens.Editor.ChipBgDark else DesignTokens.Editor.ChipBgLight

@Composable
fun ProChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = LocalLumaColors.current
    Box(
        Modifier.heightIn(min = 38.dp)
            .clip(RoundedCornerShape(DesignTokens.Radius.Pill))
            .background(if (selected) ProYellow else proChipBg(colors.dark))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, fontSize = 13.sp, maxLines = 1,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) Color.Black else colors.onSurface)
    }
}

@Composable
private fun ProGroup(title: String, expanded: Boolean, onToggle: () -> Unit,
                     content: @Composable () -> Unit) {
    val colors = LocalLumaColors.current
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(proChipBg(colors.dark))
            .clickable(role = Role.Button, onClick = onToggle)
            .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                color = colors.onSurface, modifier = Modifier.weight(1f))
            Icon(if (expanded) Icons.Filled.KeyboardArrowUp
                else Icons.Filled.KeyboardArrowDown, null,
                tint = colors.onSurfaceMuted, modifier = Modifier.size(20.dp))
        }
        if (expanded) Column(Modifier.padding(top = 6.dp)) { content() }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ProSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>,
                      format: (Float) -> String = { it.roundToInt().toString() },
                      onChange: (Float) -> Unit, onFinished: () -> Unit) {
    val colors = LocalLumaColors.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.sp, color = colors.onSurface,
            modifier = Modifier.width(104.dp), maxLines = 1, softWrap = false)
        LumaSlider(value, onChange, Modifier.weight(1f), range, onFinished,
            trackColor = ProYellow)
        Text(format(value), fontSize = 13.sp, color = colors.onSurfaceMuted,
            textAlign = TextAlign.End, maxLines = 1, softWrap = false,
            modifier = Modifier.width(60.dp))
    }
}

@Composable
private fun CurveEditor(points: List<CurvePoint>, lineColor: Color,
                        onChange: (List<CurvePoint>) -> Unit, onFinished: () -> Unit) {
    val colors = LocalLumaColors.current
    var dragIndex by remember { mutableIntStateOf(-1) }
    Box(Modifier.fillMaxWidth().height(190.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(if (colors.dark) Color(0xFF1C1C1E) else Color(0xFFECECEC))) {
        Canvas(Modifier.fillMaxSize()
            .pointerInput(points) {
                detectTapGestures(
                    onTap = { off ->
                        val nx = (off.x / size.width).coerceIn(0.02f, 0.98f)
                        val ny = (1f - off.y / size.height).coerceIn(0f, 1f)
                        val near = points.indexOfFirst {
                            hypot(it.x - nx, it.y - ny) < 0.09f }
                        if (near < 0 && points.size < 12) {
                            onChange((points + CurvePoint(nx, ny)).sortedBy { it.x })
                            onFinished()
                        }
                    },
                    onLongPress = { off ->
                        val nx = off.x / size.width; val ny = 1f - off.y / size.height
                        val near = points.indices
                            .filter { it != 0 && it != points.lastIndex }
                            .minByOrNull { hypot(points[it].x - nx, points[it].y - ny) }
                        if (near != null &&
                            hypot(points[near].x - nx, points[near].y - ny) < 0.12f) {
                            onChange(points.filterIndexed { i, _ -> i != near })
                            onFinished()
                        }
                    })
            }
            .pointerInput(points) {
                detectDragGestures(
                    onDragStart = { off ->
                        val nx = off.x / size.width; val ny = 1f - off.y / size.height
                        dragIndex = points.indices.minByOrNull {
                            hypot(points[it].x - nx, points[it].y - ny) } ?: -1
                        if (dragIndex >= 0 &&
                            hypot(points[dragIndex].x - nx, points[dragIndex].y - ny) > 0.16f) {
                            dragIndex = -1
                        }
                    },
                    onDragEnd = { dragIndex = -1; onFinished() },
                    onDragCancel = { dragIndex = -1 },
                ) { change, _ ->
                    if (dragIndex in points.indices) {
                        val nx = (change.position.x / size.width).coerceIn(0f, 1f)
                        val ny = (1f - change.position.y / size.height).coerceIn(0f, 1f)
                        val sorted = points.sortedBy { it.x }
                        val idx = dragIndex.coerceIn(0, sorted.lastIndex)
                        val lo = if (idx == 0) 0f else sorted[idx - 1].x + 0.02f
                        val hi = if (idx == sorted.lastIndex) 1f else sorted[idx + 1].x - 0.02f
                        val fixedX = when (idx) {
                            0 -> 0f; sorted.lastIndex -> 1f
                            else -> nx.coerceIn(lo, max(lo, hi))
                        }
                        onChange(sorted.mapIndexed { i, p ->
                            if (i == idx) CurvePoint(fixedX, ny) else p })
                    }
                }
            }) {
            // grid + diagonal
            for (i in 1..3) {
                drawLine(Color.Gray.copy(alpha = 0.3f),
                    Offset(size.width * i / 4f, 0f), Offset(size.width * i / 4f, size.height))
                drawLine(Color.Gray.copy(alpha = 0.3f),
                    Offset(0f, size.height * i / 4f), Offset(size.width, size.height * i / 4f))
            }
            drawLine(Color.Gray.copy(alpha = 0.5f),
                Offset(0f, size.height), Offset(size.width, 0f))
            val lut = curveLut(points)
            val path = Path()
            for (i in 0..64) {
                val x = i / 64f
                val y = lut[(x * 255f).roundToInt().coerceIn(0, 255)]
                val px = x * size.width; val py = (1f - y) * size.height
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            drawPath(path, lineColor, style = Stroke(width = 3f))
            points.forEach { p ->
                drawCircle(Color.White, 11f,
                    Offset(p.x * size.width, (1f - p.y) * size.height))
                drawCircle(lineColor, 8f,
                    Offset(p.x * size.width, (1f - p.y) * size.height))
            }
        }
    }
    Text("Tap to add point · drag to move · long-press point to delete",
        fontSize = 11.sp, color = colors.onSurfaceMuted,
        modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun ColorWheel(label: String, x: Float, y: Float, selected: Boolean,
                       onSelect: () -> Unit,
                       onChange: (Float, Float) -> Unit, onFinished: () -> Unit) {
    val colors = LocalLumaColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(92.dp).clip(CircleShape)
            .border(if (selected) 3.dp else 1.dp,
                if (selected) ProYellow else colors.onSurfaceMuted.copy(alpha = 0.4f),
                CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { onSelect() },
                    onDragEnd = { onFinished() },
                ) { change, _ ->
                    val nx = (change.position.x / size.width) * 2f - 1f
                    val ny = (change.position.y / size.height) * 2f - 1f
                    val mag = hypot(nx, ny)
                    val k = if (mag > 1f) 1f / mag else 1f
                    onChange(nx * k, ny * k)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onTap = { off ->
                    onSelect()
                    val nx = (off.x / size.width) * 2f - 1f
                    val ny = (off.y / size.height) * 2f - 1f
                    if (hypot(nx, ny) < 0.14f) { onChange(0f, 0f); onFinished() }
                })
            }) {
            Canvas(Modifier.fillMaxSize()) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f
                for (deg in 0 until 360 step 6) {
                    val rad = Math.toRadians(deg.toDouble())
                    val rgb = hueRgb(deg.toFloat())
                    drawLine(Color(rgb[0], rgb[1], rgb[2]).copy(alpha = 0.75f), c,
                        Offset(c.x + (cos(rad) * radius).toFloat(),
                            c.y - (sin(rad) * radius).toFloat()), strokeWidth = 7f)
                }
                drawCircle(Color.White.copy(alpha = 0.55f), radius * 0.45f, c)
                drawCircle(Color.White.copy(alpha = 0.35f), radius * 0.22f, c)
                val puck = Offset(c.x + x * radius * 0.92f, c.y + y * radius * 0.92f)
                drawCircle(Color.Black, 13f, puck)
                drawCircle(Color.White, 10f, puck)
            }
        }
        Text(label, fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = colors.onSurface, modifier = Modifier.padding(top = 4.dp))
    }
}

/**
 * Pro panel: Develop | Grade | Effects | Presets.
 * update(new, commitNow=false) while dragging; commit() on release (undo).
 */
@Composable
fun ProPanel(
    tab: Int,
    settings: ProSettings,
    update: (ProSettings, Boolean) -> Unit,
    commit: () -> Unit,
    toast: (String) -> Unit,
    onBatchDone: () -> Unit,
    isRaw: Boolean = false,
    rawNote: String? = null,
    maskErase: Boolean = false,
    onMaskErase: (Boolean) -> Unit = {},
    maskBrush: Float = 0.06f,
    onMaskBrush: (Float) -> Unit = {},
) {
    val context = LocalContext.current
    val colors = LocalLumaColors.current
    val scope = rememberCoroutineScope()
    var openGroup by remember(tab) { mutableStateOf(
        when (tab) { 0 -> "Tone"; 1 -> "Curves"; 2 -> "LUT Looks"; else -> "" }) }
    fun toggle(name: String) { openGroup = if (openGroup == name) "" else name }
    fun set(new: ProSettings) = update(new, false)

    Column(Modifier.fillMaxWidth().heightIn(max = 302.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = DesignTokens.Space.Md)) {
        when (tab) {
            0 -> { // Develop
                if (isRaw) {
                    ProGroup("White Balance — RAW (LibRaw)", openGroup == "WB", { toggle("WB") }) {
                        if (rawNote != null) Text(rawNote, fontSize = 11.sp,
                            color = colors.onSurfaceMuted)
                        ProSlider("Temp", if (settings.rawTempK == 0f) 5500f
                            else settings.rawTempK, 2000f..10000f,
                            format = { if (settings.rawTempK == 0f) "As Shot"
                                else "${it.roundToInt()}K" },
                            onChange = { set(settings.copy(rawTempK = it)) },
                            onFinished = commit)
                        ProSlider("Tint", settings.rawTint, -100f..100f,
                            onChange = { set(settings.copy(rawTint = it)) },
                            onFinished = commit)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 4.dp)
                                .horizontalScroll(rememberScrollState())) {
                            listOf("As Shot" to 0f, "Daylight" to 5500f,
                                "Cloudy" to 6500f, "Shade" to 7500f,
                                "Tungsten" to 3200f).forEach { (label, k) ->
                                ProChip(label, settings.rawTempK == k) {
                                    update(settings.copy(rawTempK = k), true)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            ProChip("Demosaic Fast", settings.rawQuality == 0) {
                                update(settings.copy(rawQuality = 0), true) }
                            ProChip("Demosaic Quality", settings.rawQuality == 1) {
                                update(settings.copy(rawQuality = 1), true) }
                            ProChip("Highlight Recovery", settings.rawHighlight) {
                                update(settings.copy(
                                    rawHighlight = !settings.rawHighlight), true) }
                        }
                    }
                } else {
                ProGroup("White Balance (JPEG approx.)", openGroup == "WB", { toggle("WB") }) {
                    ProSlider("Temp", settings.temp, -100f..100f,
                        onChange = { set(settings.copy(temp = it)) }, onFinished = commit)
                    ProSlider("Tint", settings.tint, -100f..100f,
                        onChange = { set(settings.copy(tint = it)) }, onFinished = commit)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)) {
                        listOf("As Shot" to (0f to 0f), "Daylight" to (-6f to 2f),
                            "Cloudy" to (22f to 4f), "Shade" to (38f to 8f),
                            "Tungsten" to (-52f to -6f)).forEach { (label, v) ->
                            ProChip(label, settings.temp == v.first && settings.tint == v.second) {
                                update(settings.copy(temp = v.first, tint = v.second), true)
                            }
                        }
                    }
                }
                }
                ProGroup("Tone", openGroup == "Tone", { toggle("Tone") }) {
                    ProSlider("Exposure", settings.exposure, -100f..100f,
                        format = { String.format("%+.1fEV", it / 50f) },
                        onChange = { set(settings.copy(exposure = it)) }, onFinished = commit)
                    ProSlider("Contrast", settings.contrast, -100f..100f,
                        onChange = { set(settings.copy(contrast = it)) }, onFinished = commit)
                    ProSlider("Highlights", settings.highlights, -100f..100f,
                        onChange = { set(settings.copy(highlights = it)) }, onFinished = commit)
                    ProSlider("Shadows", settings.shadows, -100f..100f,
                        onChange = { set(settings.copy(shadows = it)) }, onFinished = commit)
                    ProSlider("Whites", settings.whites, -100f..100f,
                        onChange = { set(settings.copy(whites = it)) }, onFinished = commit)
                    ProSlider("Blacks", settings.blacks, -100f..100f,
                        onChange = { set(settings.copy(blacks = it)) }, onFinished = commit)
                }
                ProGroup("Presence", openGroup == "Presence", { toggle("Presence") }) {
                    ProSlider("Texture", settings.texture, -100f..100f,
                        onChange = { set(settings.copy(texture = it)) }, onFinished = commit)
                    ProSlider("Clarity", settings.clarity, -100f..100f,
                        onChange = { set(settings.copy(clarity = it)) }, onFinished = commit)
                    ProSlider("Dehaze", settings.dehaze, -100f..100f,
                        onChange = { set(settings.copy(dehaze = it)) }, onFinished = commit)
                    ProSlider("Vibrance", settings.vibrance, -100f..100f,
                        onChange = { set(settings.copy(vibrance = it)) }, onFinished = commit)
                    ProSlider("Saturation", settings.saturation, -100f..100f,
                        onChange = { set(settings.copy(saturation = it)) }, onFinished = commit)
                }
                ProGroup("Detail", openGroup == "Detail", { toggle("Detail") }) {
                    ProSlider("Sharpness", settings.sharpness, -100f..100f,
                        onChange = { set(settings.copy(sharpness = it)) }, onFinished = commit)
                    ProSlider("Noise Reduction", settings.noiseReduction, 0f..100f,
                        onChange = { set(settings.copy(noiseReduction = it)) }, onFinished = commit)
                }
                ProGroup("Lens & Grain", openGroup == "Lens", { toggle("Lens") }) {
                    ProSlider("Vignette", settings.vignette, -100f..100f,
                        onChange = { set(settings.copy(vignette = it)) }, onFinished = commit)
                    ProSlider("Grain", settings.grain, 0f..100f,
                        onChange = { set(settings.copy(grain = it)) }, onFinished = commit)
                }
            }
            1 -> { // Grade
                var channel by remember { mutableStateOf("RGB") }
                ProGroup("Curves", openGroup == "Curves", { toggle("Curves") }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 8.dp)) {
                        listOf("RGB", "R", "G", "B").forEach { ch ->
                            ProChip(ch, channel == ch) { channel = ch }
                        }
                        Spacer(Modifier.weight(1f))
                        ProChip("Reset", false) {
                            val identity = listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f))
                            update(when (channel) {
                                "R" -> settings.copy(curveR = identity)
                                "G" -> settings.copy(curveG = identity)
                                "B" -> settings.copy(curveB = identity)
                                else -> settings.copy(curveRgb = identity)
                            }, true)
                        }
                    }
                    val pts = when (channel) {
                        "R" -> settings.curveR; "G" -> settings.curveG
                        "B" -> settings.curveB; else -> settings.curveRgb
                    }
                    CurveEditor(pts, when (channel) {
                        "R" -> Color(0xFFE53935); "G" -> Color(0xFF43A047)
                        "B" -> Color(0xFF1E88E5)
                        else -> if (colors.dark) Color.White else Color.Black
                    }, onChange = { newPts ->
                        set(when (channel) {
                            "R" -> settings.copy(curveR = newPts)
                            "G" -> settings.copy(curveG = newPts)
                            "B" -> settings.copy(curveB = newPts)
                            else -> settings.copy(curveRgb = newPts)
                        })
                    }, onFinished = commit)
                }
                var hslColor by remember { mutableIntStateOf(0) }
                ProGroup("HSL — 8 Colors", openGroup == "HSL", { toggle("HSL") }) {
                    Row(Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HslNames.forEachIndexed { i, name ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable(role = Role.Button) { hslColor = i }) {
                                Box(Modifier.size(38.dp).clip(CircleShape)
                                    .background(HslColors[i])
                                    .border(if (hslColor == i) 3.dp else 0.dp,
                                        ProYellow, CircleShape))
                                Text(name, fontSize = 10.sp, color = colors.onSurface)
                            }
                        }
                    }
                    fun hslSet(idx: Int, v: Float) {
                        val list = settings.hsl.toMutableList()
                        list[hslColor * 3 + idx] = v
                        set(settings.copy(hsl = list))
                    }
                    ProSlider("Hue", settings.hsl[hslColor * 3], -100f..100f,
                        onChange = { hslSet(0, it) }, onFinished = commit)
                    ProSlider("Saturation", settings.hsl[hslColor * 3 + 1], -100f..100f,
                        onChange = { hslSet(1, it) }, onFinished = commit)
                    ProSlider("Luminance", settings.hsl[hslColor * 3 + 2], -100f..100f,
                        onChange = { hslSet(2, it) }, onFinished = commit)
                }
                var wheel by remember { mutableStateOf("Lift") }
                ProGroup("Color Wheels", openGroup == "Wheels", { toggle("Wheels") }) {
                    Row(Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly) {
                        ColorWheel("Lift", settings.liftX, settings.liftY,
                            wheel == "Lift", { wheel = "Lift" },
                            { x, y -> set(settings.copy(liftX = x, liftY = y)) }, commit)
                        ColorWheel("Gamma", settings.gammaX, settings.gammaY,
                            wheel == "Gamma", { wheel = "Gamma" },
                            { x, y -> set(settings.copy(gammaX = x, gammaY = y)) }, commit)
                        ColorWheel("Gain", settings.gainX, settings.gainY,
                            wheel == "Gain", { wheel = "Gain" },
                            { x, y -> set(settings.copy(gainX = x, gainY = y)) }, commit)
                    }
                    Text("Tap wheel center to reset color", fontSize = 11.sp,
                        color = colors.onSurfaceMuted)
                    when (wheel) {
                        "Lift" -> ProSlider("Lift Luminance", settings.liftLum, -100f..100f,
                            onChange = { set(settings.copy(liftLum = it)) }, onFinished = commit)
                        "Gamma" -> ProSlider("Gamma Luminance", settings.gammaLum, -100f..100f,
                            onChange = { set(settings.copy(gammaLum = it)) }, onFinished = commit)
                        else -> ProSlider("Gain Luminance", settings.gainLum, -100f..100f,
                            onChange = { set(settings.copy(gainLum = it)) }, onFinished = commit)
                    }
                }
                ProGroup("Split Toning", openGroup == "Split", { toggle("Split") }) {
                    ProSlider("Shadow Hue", settings.splitShadowHue, 0f..360f,
                        onChange = { set(settings.copy(splitShadowHue = it)) }, onFinished = commit)
                    ProSlider("Shadow Saturation", settings.splitShadowSat, 0f..100f,
                        onChange = { set(settings.copy(splitShadowSat = it)) }, onFinished = commit)
                    ProSlider("Highlight Hue", settings.splitHighHue, 0f..360f,
                        onChange = { set(settings.copy(splitHighHue = it)) }, onFinished = commit)
                    ProSlider("Highlight Saturation", settings.splitHighSat, 0f..100f,
                        onChange = { set(settings.copy(splitHighSat = it)) }, onFinished = commit)
                    ProSlider("Balance", settings.splitBalance, -100f..100f,
                        onChange = { set(settings.copy(splitBalance = it)) }, onFinished = commit)
                }
            }
            2 -> { // Effects
                var lutTick by remember { mutableIntStateOf(0) }
                val lutImporter = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            try {
                                val text = context.contentResolver.openInputStream(uri)
                                    ?.bufferedReader()?.readText() ?: return@withContext null
                                val lut = parseCubeLut(text) ?: return@withContext null
                                var name = "Imported LUT.cube"
                                context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                                    if (c.moveToFirst()) {
                                        val idx = c.getColumnIndex(
                                            android.provider.OpenableColumns.DISPLAY_NAME)
                                        if (idx >= 0) name = c.getString(idx) ?: name
                                    }
                                }
                                if (!name.endsWith(".cube", true)) name += ".cube"
                                val dir = File(context.filesDir, "luts").apply { mkdirs() }
                                File(dir, name).writeText(text)
                                lutCache.remove(name)
                                name to lut.size
                            } catch (_: Exception) { null }
                        }
                        if (result != null) {
                            lutTick++
                            update(settings.copy(lutName = result.first,
                                lutIntensity = 1f), true)
                            toast("LUT imported (${result.second}³) — applied")
                        } else toast("Could not read that .cube LUT file")
                    }
                }
                ProGroup("LUT Looks", openGroup == "LUT Looks", { toggle("LUT Looks") }) {
                    val names = remember(lutTick) {
                        listOf("None") + BuiltInLuts.keys + importedLutNames(context)
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        names.forEach { name ->
                            ProChip(name.removeSuffix(".cube"), settings.lutName == name) {
                                update(settings.copy(lutName = name), true)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProChip("Import .cube LUT", false) {
                            lutImporter.launch(arrayOf("*/*"))
                        }
                    }
                    if (settings.lutName != "None") {
                        ProSlider("LUT Intensity", settings.lutIntensity * 100f, 0f..100f,
                            onChange = { set(settings.copy(lutIntensity = it / 100f)) },
                            onFinished = commit)
                    }
                }
                ProGroup("Black & White Mixer", openGroup == "BW", { toggle("BW") }) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProChip("Color", !settings.bwEnabled) {
                            update(settings.copy(bwEnabled = false), true) }
                        ProChip("Black & White", settings.bwEnabled) {
                            update(settings.copy(bwEnabled = true), true) }
                    }
                    if (settings.bwEnabled) {
                        listOf("Red", "Green", "Blue", "Yellow", "Cyan", "Magenta")
                            .forEachIndexed { i, label ->
                                ProSlider(label, settings.bwMix[i], -100f..100f,
                                    onChange = { v ->
                                        val list = settings.bwMix.toMutableList()
                                        list[i] = v; set(settings.copy(bwMix = list))
                                    }, onFinished = commit)
                            }
                    }
                }
                ProGroup("Film Finish", openGroup == "Film", { toggle("Film") }) {
                    ProSlider("Fade", settings.fade, -100f..100f,
                        onChange = { set(settings.copy(fade = it)) }, onFinished = commit)
                    ProSlider("Halation", settings.halation, 0f..100f,
                        onChange = { set(settings.copy(halation = it)) }, onFinished = commit)
                    ProSlider("Grain", settings.grain, 0f..100f,
                        onChange = { set(settings.copy(grain = it)) }, onFinished = commit)
                    ProSlider("Vignette", settings.vignette, -100f..100f,
                        onChange = { set(settings.copy(vignette = it)) }, onFinished = commit)
                }
            }
            4 -> { // Mask (Phase 3 local adjustment)
                Text("Paint on the photo. Exposure / Clarity / Saturation " +
                    "apply only inside the painted area.",
                    fontSize = 12.sp, color = colors.onSurfaceMuted)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    ProChip("Paint", !maskErase) { onMaskErase(false) }
                    ProChip("Erase", maskErase) { onMaskErase(true) }
                    ProChip("Invert", settings.maskInvert) {
                        update(settings.copy(maskInvert = !settings.maskInvert), true) }
                    ProChip("Clear mask", false) {
                        update(settings.copy(maskData = ""), true)
                        toast("Mask cleared") }
                }
                Spacer(Modifier.height(6.dp))
                ProSlider("Brush size", maskBrush * 1000f, 20f..200f,
                    format = { it.roundToInt().toString() },
                    onChange = { onMaskBrush(it / 1000f) }, onFinished = {})
                ProSlider("Mask Exposure", settings.maskExposure, -100f..100f,
                    format = { String.format("%+.1fEV", it / 50f) },
                    onChange = { set(settings.copy(maskExposure = it)) },
                    onFinished = commit)
                ProSlider("Mask Clarity", settings.maskClarity, -100f..100f,
                    onChange = { set(settings.copy(maskClarity = it)) },
                    onFinished = commit)
                ProSlider("Mask Saturation", settings.maskSaturation, -100f..100f,
                    onChange = { set(settings.copy(maskSaturation = it)) },
                    onFinished = commit)
                ProSlider("Feather", settings.maskFeather, 0f..100f,
                    onChange = { set(settings.copy(maskFeather = it)) },
                    onFinished = commit)
                Text(if (settings.maskData.isBlank()) "No mask painted yet"
                    else "Mask painted — adjustments are live in preview",
                    fontSize = 11.sp, color = colors.onSurfaceMuted)
            }
            else -> { // Presets
                var userPresets by remember { mutableStateOf(ProPresetStore.load(context)) }
                var saveDialog by remember { mutableStateOf(false) }
                var renameTarget by remember { mutableStateOf<ProPreset?>(null) }
                var batchPreset by remember { mutableStateOf<ProPreset?>(null) }
                var batchBusy by remember { mutableStateOf(false) }

                val batchPicker = rememberLauncherForActivityResult(
                    ActivityResultContracts.PickMultipleVisualMedia(30)) { uris ->
                    val preset = batchPreset
                    if (preset != null && uris.isNotEmpty() && !batchBusy) {
                        batchBusy = true
                        scope.launch {
                            var saved = 0
                            withContext(Dispatchers.IO) {
                                for (uri in uris) {
                                    val bmp = MediaRepository.loadBitmap(context, uri, 3000)
                                        ?: continue
                                    val graded = applyProTiled(bmp, preset.settings, context)
                                    if (MediaRepository.saveBitmapCopy(
                                            context, graded, "LumaPro") != null) saved++
                                }
                            }
                            batchBusy = false
                            toast("Batch done — $saved copy saved to Pictures/Luma Gallery")
                            onBatchDone()
                        }
                    }
                }
                val exportLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/json")) { uri ->
                    if (uri != null) scope.launch {
                        val ok = withContext(Dispatchers.IO) {
                            try {
                                context.contentResolver.openOutputStream(uri)?.use {
                                    it.write(ProPresetStore.exportJson(
                                        BuiltInPresets + userPresets).toByteArray())
                                }; true
                            } catch (_: Exception) { false }
                        }
                        toast(if (ok) "Presets exported" else "Export failed")
                    }
                }
                val importLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) scope.launch {
                        val imported = withContext(Dispatchers.IO) {
                            try {
                                val text = context.contentResolver.openInputStream(uri)
                                    ?.bufferedReader()?.readText() ?: ""
                                ProPresetStore.importJson(text)
                            } catch (_: Exception) { emptyList() }
                        }
                        if (imported.isEmpty()) toast("No presets found in that file")
                        else {
                            userPresets = (userPresets + imported)
                                .distinctBy { it.name }
                            ProPresetStore.save(context, userPresets)
                            toast("Imported ${imported.size} preset(s)")
                        }
                    }
                }

                val xmpExportLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
                    if (uri != null) scope.launch {
                        val ok = withContext(Dispatchers.IO) {
                            try {
                                context.contentResolver.openOutputStream(uri)?.use {
                                    it.write(proSettingsToXmp(settings).toByteArray())
                                }; true
                            } catch (_: Exception) { false }
                        }
                        toast(if (ok) "XMP sidecar exported" else "XMP export failed")
                    }
                }
                val xmpImportLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenDocument()) { uri ->
                    if (uri != null) scope.launch {
                        val imported = withContext(Dispatchers.IO) {
                            try {
                                val text = context.contentResolver.openInputStream(uri)
                                    ?.bufferedReader()?.readText() ?: ""
                                proSettingsFromXmp(text)
                            } catch (_: Exception) { null }
                        }
                        if (imported == null) toast("No Pro settings found in that XMP")
                        else { update(imported, true); toast("XMP settings applied") }
                    }
                }
                val syncFilesLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.OpenMultipleDocuments()) { uris ->
                    if (uris.isNotEmpty() && !batchBusy) {
                        batchBusy = true
                        scope.launch {
                            var saved = 0
                            withContext(Dispatchers.IO) {
                                for (uri in uris.take(30)) {
                                    val name = try {
                                        var n = ""
                                        context.contentResolver.query(uri, null, null,
                                            null, null)?.use { c ->
                                            if (c.moveToFirst()) {
                                                val idx = c.getColumnIndex(
                                                    android.provider.OpenableColumns.DISPLAY_NAME)
                                                if (idx >= 0) n = c.getString(idx) ?: ""
                                            }
                                        }; n
                                    } catch (_: Exception) { "" }
                                    val bmp = if (isRawFile(name, ""))
                                        com.bishalaryal.lumagallery.data.RawEngine
                                            .decodeUri(context, uri, name, settings,
                                                halfSize = false)
                                            ?: MediaRepository.loadBitmap(context, uri, 3000)
                                    else MediaRepository.loadBitmap(context, uri, 3000)
                                    if (bmp == null) continue
                                    val gradeSettings = if (isRawFile(name, ""))
                                        settings.copy(exposure = 0f) else settings
                                    val graded = applyProTiled(bmp, gradeSettings, context)
                                    if (MediaRepository.saveBitmapCopy(
                                            context, graded, "LumaPro") != null) saved++
                                }
                            }
                            batchBusy = false
                            toast("Sync done — $saved copy saved")
                            onBatchDone()
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    ProChip("Save current as preset", false) { saveDialog = true }
                    ProChip("Import", false) { importLauncher.launch(arrayOf("*/*")) }
                    ProChip("Export", false) {
                        exportLauncher.launch("luma-pro-presets.json") }
                    ProChip(if (batchBusy) "Syncing…" else "Sync to photos",
                        false) {
                        if (!batchBusy) {
                            batchPreset = ProPreset("Current", settings)
                            batchPicker.launch(PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Tap to apply · long-press your preset to rename/delete",
                    fontSize = 11.sp, color = colors.onSurfaceMuted)
                Spacer(Modifier.height(6.dp))
                val all = BuiltInPresets + userPresets
                all.chunked(2).forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { preset ->
                            Box(Modifier.weight(1f).heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(proChipBg(colors.dark))
                                .pointerInput(preset.name) {
                                    detectTapGestures(
                                        onTap = {
                                            update(preset.settings, true)
                                            toast("Preset applied: ${preset.name}")
                                        },
                                        onLongPress = {
                                            if (!preset.builtIn) renameTarget = preset
                                            else toast("Built-in preset — save your own copy to edit")
                                        })
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart) {
                                Column {
                                    Text(preset.name, fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.onSurface, maxLines = 1)
                                    Text(if (preset.builtIn) "Built-in" else "My preset",
                                        fontSize = 11.sp, color = colors.onSurfaceMuted)
                                }
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProChip("Sync a preset…", false) {
                        toast("Tap a preset to apply it here, then Sync to photos")
                    }
                    ProChip("Export XMP", false) { xmpExportLauncher.launch("luma-pro.xmp") }
                    ProChip("Import XMP", false) { xmpImportLauncher.launch(arrayOf("*/*")) }
                    ProChip("Sync to RAW/files", false) {
                        if (!batchBusy) syncFilesLauncher.launch(arrayOf("*/*")) }
                    ProChip("Reset Pro", false) { update(ProSettings(), true) }
                }

                if (saveDialog) {
                    var name by remember { mutableStateOf("") }
                    AlertDialog(onDismissRequest = { saveDialog = false },
                        title = { Text("Save preset") },
                        text = {
                            OutlinedTextField(name, { name = it },
                                label = { Text("Preset name") }, singleLine = true)
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val finalName = name.trim().ifBlank { "My Preset" }
                                userPresets = userPresets.filter { it.name != finalName } +
                                    ProPreset(finalName, settings)
                                ProPresetStore.save(context, userPresets)
                                saveDialog = false
                                toast("Preset saved: $finalName")
                            }) { Text("Save") }
                        },
                        dismissButton = {
                            TextButton(onClick = { saveDialog = false }) { Text("Cancel") }
                        })
                }
                renameTarget?.let { target ->
                    var name by remember(target.name) { mutableStateOf(target.name) }
                    AlertDialog(onDismissRequest = { renameTarget = null },
                        title = { Text("Preset: ${target.name}") },
                        text = {
                            Column {
                                OutlinedTextField(name, { name = it },
                                    label = { Text("New name") }, singleLine = true)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ProChip("Batch apply this", false) {
                                        batchPreset = target; renameTarget = null
                                        batchPicker.launch(PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                val finalName = name.trim().ifBlank { target.name }
                                userPresets = userPresets.map {
                                    if (it.name == target.name) it.copy(name = finalName) else it }
                                ProPresetStore.save(context, userPresets)
                                renameTarget = null
                                toast("Preset renamed")
                            }) { Text("Rename") }
                        },
                        dismissButton = {
                            Row {
                                TextButton(onClick = {
                                    userPresets = userPresets.filter { it.name != target.name }
                                    ProPresetStore.save(context, userPresets)
                                    renameTarget = null
                                    toast("Preset deleted")
                                }) { Text("Delete") }
                                TextButton(onClick = { renameTarget = null }) {
                                    Text("Cancel") }
                            }
                        })
                }
            }
        }
        // Bottom clearance: last slider row never hides under the tab bar.
        Spacer(Modifier.height(30.dp))
    }
}

// ---------------- XMP sidecar + history labels (Phase 3) ----------------

/** XMP sidecar: standard crs: fields + full Luma settings for exact restore. */
fun proSettingsToXmp(s: ProSettings): String {
    val json = s.toJson().toString()
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;")
    fun f(v: Float) = String.format(java.util.Locale.US, "%+.2f", v)
    return """<?xpacket begin="\uFEFF" id="W5M0MpCehiHzreSzNTczkc9d"?>
<x:xmpmeta xmlns:x="adobe:ns:meta/">
 <rdf:RDF xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#">
  <rdf:Description rdf:about=""
    xmlns:crs="http://ns.adobe.com/camera-raw-settings/1.0/"
    xmlns:luma="https://github.com/arybishal/LumaGallery/pro"
    crs:Version="15.0" crs:ProcessVersion="15.4"
    crs:WhiteBalance="${if (s.rawTempK == 0f) "As Shot" else "Custom"}"
    crs:Temperature="${if (s.rawTempK == 0f) 5500 else s.rawTempK.roundToInt()}"
    crs:Tint="${s.rawTint.roundToInt()}"
    crs:Exposure2012="${f(s.exposure / 50f)}"
    crs:Contrast2012="${s.contrast.roundToInt()}"
    crs:Highlights2012="${s.highlights.roundToInt()}"
    crs:Shadows2012="${s.shadows.roundToInt()}"
    crs:Whites2012="${s.whites.roundToInt()}"
    crs:Blacks2012="${s.blacks.roundToInt()}"
    crs:Texture="${s.texture.roundToInt()}"
    crs:Clarity2012="${s.clarity.roundToInt()}"
    crs:Dehaze="${s.dehaze.roundToInt()}"
    crs:Vibrance="${s.vibrance.roundToInt()}"
    crs:Saturation="${s.saturation.roundToInt()}"
    crs:Sharpness="${s.sharpness.roundToInt()}"
    crs:LuminanceSmoothing="${s.noiseReduction.roundToInt()}"
    crs:PostCropVignetteAmount="${s.vignette.roundToInt()}"
    crs:GrainAmount="${s.grain.roundToInt()}"
    luma:ProSettingsJson="$json"/>
 </rdf:RDF>
</x:xmpmeta>
<?xpacket end="w"?>
"""
}

/** Import XMP: exact Luma JSON if present, else map common crs: fields. */
fun proSettingsFromXmp(text: String): ProSettings? {
    val jsonMatch = Regex("luma:ProSettingsJson=\"([^\"]*)\"").find(text)
    if (jsonMatch != null) {
        val unescaped = jsonMatch.groupValues[1]
            .replace("&quot;", "\"").replace("&lt;", "<")
            .replace("&gt;", ">").replace("&amp;", "&")
        return try { ProSettings.fromJson(JSONObject(unescaped)) }
        catch (_: Exception) { null }
    }
    fun attr(name: String): Float? =
        Regex("crs:$name=\"([+-]?[0-9.]+)\"").find(text)
            ?.groupValues?.get(1)?.toFloatOrNull()
    fun elem(name: String): Float? =
        Regex("<crs:$name>([+-]?[0-9.]+)</crs:$name>").find(text)
            ?.groupValues?.get(1)?.toFloatOrNull()
    fun v(name: String) = attr(name) ?: elem(name)
    if (v("Exposure2012") == null && v("Contrast2012") == null &&
        v("Temperature") == null) return null
    val tempK = v("Temperature") ?: 0f
    return ProSettings(
        exposure = ((v("Exposure2012") ?: 0f) * 50f).coerceIn(-100f, 100f),
        contrast = v("Contrast2012") ?: 0f,
        highlights = v("Highlights2012") ?: 0f,
        shadows = v("Shadows2012") ?: 0f,
        whites = v("Whites2012") ?: 0f, blacks = v("Blacks2012") ?: 0f,
        texture = v("Texture") ?: 0f, clarity = v("Clarity2012") ?: 0f,
        dehaze = v("Dehaze") ?: 0f, vibrance = v("Vibrance") ?: 0f,
        saturation = v("Saturation") ?: 0f,
        sharpness = v("Sharpness") ?: 0f,
        noiseReduction = v("LuminanceSmoothing") ?: 0f,
        vignette = v("PostCropVignetteAmount") ?: 0f,
        grain = v("GrainAmount") ?: 0f,
        rawTempK = if (tempK in 2000f..10000f &&
            !text.contains("As Shot")) tempK else 0f,
        rawTint = (v("Tint") ?: 0f).coerceIn(-100f, 100f),
    )
}

/** Short label describing what changed between two Pro states (history). */
fun proChangeLabel(before: ProSettings, after: ProSettings): String {
    if (before == after) return "No change"
    if (after.isDefault) return "Reset Pro"
    val parts = mutableListOf<String>()
    fun chk(name: String, a: Any, b: Any) { if (a != b) parts.add(name) }
    chk("Exposure", before.exposure, after.exposure)
    chk("Contrast", before.contrast, after.contrast)
    chk("Highlights", before.highlights, after.highlights)
    chk("Shadows", before.shadows, after.shadows)
    chk("White Balance", before.temp to before.rawTempK, after.temp to after.rawTempK)
    chk("Tint", before.tint to before.rawTint, after.tint to after.rawTint)
    chk("Clarity", before.clarity, after.clarity)
    chk("Dehaze", before.dehaze, after.dehaze)
    chk("Saturation", before.saturation, after.saturation)
    chk("Curves", before.curveRgb to before.curveR, after.curveRgb to after.curveR)
    chk("HSL", before.hsl, after.hsl)
    chk("Color Wheels", before.liftX to before.gammaX to before.gainX,
        after.liftX to after.gammaX to after.gainX)
    chk("Split Toning", before.splitShadowSat to before.splitHighSat,
        after.splitShadowSat to after.splitHighSat)
    chk("LUT", before.lutName, after.lutName)
    chk("Mask", before.maskData, after.maskData)
    chk("Mask Adjust", before.maskExposure to before.maskClarity,
        after.maskExposure to after.maskClarity)
    chk("Demosaic", before.rawQuality, after.rawQuality)
    return when {
        parts.isEmpty() -> "Pro adjustment"
        parts.size <= 2 -> parts.joinToString(" + ")
        else -> parts.take(2).joinToString(" + ") + " +${parts.size - 2} more"
    }
}

/** Remove mask points within [radius] (normalized) of (nx, ny). */
fun eraseMaskPoints(data: String, nx: Float, ny: Float, radius: Float): String {
    if (data.isBlank()) return data
    val strokes = data.split('|').mapNotNull { stroke ->
        val kept = stroke.split(';').filter { pt ->
            val parts = pt.split(',')
            if (parts.size < 3) false else {
                val px = parts[0].toFloatOrNull() ?: return@filter false
                val py = parts[1].toFloatOrNull() ?: return@filter false
                hypot(px - nx, py - ny) > radius
            }
        }
        if (kept.isEmpty()) null else kept.joinToString(";")
    }
    return strokes.joinToString("|")
}
