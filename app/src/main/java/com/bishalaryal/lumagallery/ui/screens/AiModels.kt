package com.bishalaryal.lumagallery.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import com.bishalaryal.lumagallery.data.AiModules
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Baked whole-image AI transforms (v0.2.0). Called from the editor pipeline
 * on a background thread at preview AND save resolution, so what Bishal
 * previews is what Save writes. Model-backed paths (MI-GAN eraser, MODNet,
 * Real-ESRGAN, style transfer, Zero-DCE++) live in AiInference.kt; classical
 * fallbacks here are honestly labeled in the UI, never called "AI" alone.
 */
object AiModels {

    private var cacheKey: String = ""
    private var cacheBitmap: Bitmap? = null

    fun applyBaked(
        context: Context, bmp: Bitmap, kind: String, param: Float,
        style: String, eraserStrokes: List<Pair<List<Pair<Float, Float>>, Float>>,
    ): Bitmap {
        val key = "$kind|$param|$style|${bmp.width}x${bmp.height}|" +
            eraserStrokes.hashCode() + "|" + System.identityHashCode(bmp)
        // Preview re-renders with same inputs hit cache; identity key keeps
        // correctness when the base photo changes underneath.
        if (key == cacheKey) cacheBitmap?.let { return it }
        val out = try {
            when (kind) {
                "Eraser" -> erase(context, bmp, eraserStrokes)
                "Upscale" -> AiInference.upscale(context, bmp, param)
                    ?: classicalUpscale(bmp, param)
                "Art" -> AiInference.artStyle(context, bmp, style, param)
                    ?: classicalArt(bmp, style, param)
                "LowLight" -> AiInference.lowLight(context, bmp, param)
                    ?: classicalLowLight(bmp, param)
                "Document" -> documentEnhance(bmp, param)
                else -> bmp
            }
        } catch (e: Exception) {
            bmp // never crash the editor; UI toasts happen at apply time
        }
        cacheKey = key; cacheBitmap = out
        return out
    }

    fun clearCache() { cacheKey = ""; cacheBitmap = null }

    // ---- Object eraser: MI-GAN module if downloaded, else classical fill ----
    private fun erase(
        context: Context, bmp: Bitmap,
        strokes: List<Pair<List<Pair<Float, Float>>, Float>>,
    ): Bitmap {
        if (strokes.isEmpty()) return bmp
        val module = AiModules.ALL.firstOrNull { it.id == "migan-eraser" }
        if (module != null && AiModules.isDownloaded(context, module)) {
            AiInference.miganErase(context, bmp, strokes)?.let { return it }
        }
        return classicalInpaint(bmp, strokes)
    }

    /** Diffusion (Telea-style) fill: masked pixels take iterative neighbor average. */
    fun classicalInpaint(
        bmp: Bitmap, strokes: List<Pair<List<Pair<Float, Float>>, Float>>,
    ): Bitmap {
        val w = bmp.width; val h = bmp.height
        // Work at capped resolution for speed, composite back.
        val scale = min(1f, 900f / max(w, h))
        val sw = max(1, (w * scale).roundToInt()); val sh = max(1, (h * scale).roundToInt())
        val small = Bitmap.createScaledBitmap(bmp, sw, sh, true)
        val pixels = IntArray(sw * sh); small.getPixels(pixels, 0, sw, 0, 0, sw, sh)
        val mask = BooleanArray(sw * sh)
        for ((points, widthFrac) in strokes) {
            val radius = max(3f, widthFrac * sw / 2f)
            for (pt in points) {
                val cx = pt.first * sw; val cy = pt.second * sh
                val x0 = (cx - radius).roundToInt().coerceIn(0, sw - 1)
                val x1 = (cx + radius).roundToInt().coerceIn(0, sw - 1)
                val y0 = (cy - radius).roundToInt().coerceIn(0, sh - 1)
                val y1 = (cy + radius).roundToInt().coerceIn(0, sh - 1)
                for (y in y0..y1) for (x in x0..x1) {
                    val dx = x - cx; val dy = y - cy
                    if (dx * dx + dy * dy <= radius * radius) mask[y * sw + x] = true
                }
            }
        }
        // Multi-pass diffusion from mask border inward.
        val filled = BooleanArray(sw * sh) { !mask[it] }
        var remaining = mask.count { it }
        var guard = 0
        while (remaining > 0 && guard < 400) {
            guard++
            val newly = ArrayList<Int>()
            for (y in 0 until sh) for (x in 0 until sw) {
                val i = y * sw + x
                if (filled[i]) continue
                var r = 0; var g = 0; var b = 0; var n = 0
                for ((dx, dy) in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1, 1 to 1, -1 to -1, 1 to -1, -1 to 1)) {
                    val xx = x + dx; val yy = y + dy
                    if (xx in 0 until sw && yy in 0 until sh && filled[yy * sw + xx]) {
                        val p = pixels[yy * sw + xx]
                        r += (p shr 16) and 0xff; g += (p shr 8) and 0xff; b += p and 0xff; n++
                    }
                }
                if (n > 0) {
                    pixels[i] = (0xff shl 24) or ((r / n) shl 16) or ((g / n) shl 8) or (b / n)
                    newly.add(i)
                }
            }
            if (newly.isEmpty()) break
            for (i in newly) { filled[i] = true; remaining-- }
        }
        val filledBmp = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888)
        filledBmp.setPixels(pixels, 0, sw, 0, 0, sw, sh)
        if (scale >= 1f) return filledBmp
        val up = Bitmap.createScaledBitmap(filledBmp, w, h, true)
        // Composite only masked area at full res to keep rest pixel-perfect.
        val out = bmp.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(out)
        val maskBmp = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888)
        val mp = IntArray(sw * sh) { if (mask[it]) 0xffffffff.toInt() else 0 }
        maskBmp.setPixels(mp, 0, sw, 0, 0, sw, sh)
        val maskUp = Bitmap.createScaledBitmap(maskBmp, w, h, true)
        val layer = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val lc = Canvas(layer)
        lc.drawBitmap(up, 0f, 0f, null)
        lc.drawBitmap(maskUp, 0f, 0f, Paint().apply {
            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_IN)
        })
        canvas.drawBitmap(layer, 0f, 0f, null)
        return out
    }

    // ---- Classical fallbacks (honestly labeled in UI) ----
    private fun classicalUpscale(bmp: Bitmap, blend: Float): Bitmap {
        val targetW = min(bmp.width * 4, 8192)
        val targetH = (bmp.height.toFloat() * targetW / bmp.width).roundToInt().coerceAtMost(8192)
        if (targetW <= bmp.width) return bmp
        val up = Bitmap.createScaledBitmap(bmp, targetW, targetH, true)
        // Gentle sharpening pass at capped size, blended by strength.
        return blendBitmaps(up, sharpen(up, 0.35f), blend)
    }

    private fun classicalArt(bmp: Bitmap, style: String, amount: Float): Bitmap {
        val sat = when (style) { "Painting" -> 1.35f; "Sketch" -> 0f; "Pop" -> 1.8f; else -> 1.2f }
        val m = ColorMatrix().apply { setSaturation(sat) }
        val colored = Bitmap.createBitmap(bmp.width, bmp.height, Bitmap.Config.ARGB_8888)
        Canvas(colored).drawBitmap(bmp, 0f, 0f,
            Paint().apply { colorFilter = ColorMatrixColorFilter(m) })
        val poster = posterize(colored, if (style == "Sketch") 6 else 9)
        return blendBitmaps(bmp, poster, amount)
    }

    private fun posterize(bmp: Bitmap, levels: Int): Bitmap {
        val w = bmp.width; val h = bmp.height
        val pixels = IntArray(w * h); bmp.getPixels(pixels, 0, w, 0, 0, w, h)
        val step = 255f / (levels - 1)
        for (i in pixels.indices) {
            val p = pixels[i]
            fun q(v: Int) = ((v / step).roundToInt() * step).roundToInt().coerceIn(0, 255)
            pixels[i] = (p and -0x1000000) or
                (q((p shr 16) and 0xff) shl 16) or (q((p shr 8) and 0xff) shl 8) or q(p and 0xff)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    private fun classicalLowLight(bmp: Bitmap, amount: Float): Bitmap {
        val w = bmp.width; val h = bmp.height
        val pixels = IntArray(w * h); bmp.getPixels(pixels, 0, w, 0, 0, w, h)
        val gamma = 1f - amount * 0.55f
        val lift = amount * 28f
        for (i in pixels.indices) {
            val p = pixels[i]
            fun f(v: Int): Int {
                val g = 255.0 * (v / 255.0).pow(gamma.toDouble())
                val shadowLift = lift * (1f - v / 255f)
                return (g + shadowLift).roundToInt().coerceIn(0, 255)
            }
            pixels[i] = (p and -0x1000000) or
                (f((p shr 16) and 0xff) shl 16) or (f((p shr 8) and 0xff) shl 8) or f(p and 0xff)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return blendBitmaps(bmp, out, amount.coerceIn(0f, 1f))
    }

    /** Document enhance: whiten background, boost text contrast, sharpen. */
    fun documentEnhance(bmp: Bitmap, amount: Float): Bitmap {
        val w = bmp.width; val h = bmp.height
        val pixels = IntArray(w * h); bmp.getPixels(pixels, 0, w, 0, 0, w, h)
        // Estimate paper white from 92nd percentile luminance (sampled).
        val lums = ArrayList<Int>()
        var i = 0
        while (i < pixels.size) {
            val p = pixels[i]
            lums.add((0.299f * ((p shr 16) and 0xff) + 0.587f * ((p shr 8) and 0xff) +
                0.114f * (p and 0xff)).roundToInt())
            i += 37
        }
        lums.sort()
        val paper = max(140, lums[(lums.size * 0.92f).toInt().coerceIn(0, lums.size - 1)])
        val scale = 255f / paper
        for (j in pixels.indices) {
            val p = pixels[j]
            fun f(v: Int): Int {
                var x = v * scale
                // S-curve around mid for text bite
                x += (x - 150f) * 0.35f * amount
                return x.roundToInt().coerceIn(0, 255)
            }
            // Desaturate partly: documents look cleaner near-mono
            val r = f((p shr 16) and 0xff); val g = f((p shr 8) and 0xff); val b = f(p and 0xff)
            val lum = (0.299f * r + 0.587f * g + 0.114f * b).roundToInt()
            val mixAmt = 0.55f * amount
            fun mix(v: Int) = (v + (lum - v) * mixAmt).roundToInt().coerceIn(0, 255)
            pixels[j] = (p and -0x1000000) or (mix(r) shl 16) or (mix(g) shl 8) or mix(b)
        }
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return blendBitmaps(bmp, sharpen(out, 0.4f), amount.coerceIn(0f, 1f))
    }

    fun sharpen(bmp: Bitmap, amount: Float): Bitmap {
        val scale = min(1f, 1600f / max(bmp.width, bmp.height))
        val work = if (scale < 1f) Bitmap.createScaledBitmap(
            bmp, (bmp.width * scale).roundToInt(), (bmp.height * scale).roundToInt(), true) else bmp
        val w = work.width; val h = work.height
        val src = IntArray(w * h); work.getPixels(src, 0, w, 0, 0, w, h)
        val out = IntArray(w * h)
        val a = amount.coerceIn(0f, 1f)
        for (y in 0 until h) for (x in 0 until w) {
            var r = 0f; var g = 0f; var b = 0f
            for (dy in -1..1) for (dx in -1..1) {
                val xx = (x + dx).coerceIn(0, w - 1); val yy = (y + dy).coerceIn(0, h - 1)
                val p = src[yy * w + xx]
                val weight = if (dx == 0 && dy == 0) 1f + 4f * a else -a
                r += ((p shr 16) and 0xff) * weight
                g += ((p shr 8) and 0xff) * weight
                b += (p and 0xff) * weight
            }
            out[y * w + x] = (src[y * w + x] and -0x1000000) or
                (r.roundToInt().coerceIn(0, 255) shl 16) or
                (g.roundToInt().coerceIn(0, 255) shl 8) or b.roundToInt().coerceIn(0, 255)
        }
        val result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        result.setPixels(out, 0, w, 0, 0, w, h)
        return if (scale < 1f) Bitmap.createScaledBitmap(result, bmp.width, bmp.height, true)
        else result
    }

    fun blendBitmaps(base: Bitmap, overlay: Bitmap, amount: Float): Bitmap {
        if (amount >= 0.999f && base.width == overlay.width && base.height == overlay.height) {
            return overlay
        }
        val out = base.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(out)
        val paint = Paint().apply {
            alpha = (amount.coerceIn(0f, 1f) * 255).roundToInt()
            isFilterBitmap = true
        }
        canvas.drawBitmap(overlay, null,
            android.graphics.Rect(0, 0, base.width, base.height), paint)
        return out
    }
}
