package com.bishalaryal.lumagallery.ui.screens

import android.content.Context
import android.graphics.Bitmap
import com.bishalaryal.lumagallery.data.AiModules
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.ByteBufferExtractor
import com.google.mediapipe.tasks.components.containers.NormalizedKeypoint
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.imagesegmenter.ImageSegmenter
import com.google.mediapipe.tasks.vision.interactivesegmenterlegacy.InteractiveSegmenterLegacy
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import org.tensorflow.lite.Interpreter

/**
 * Model-backed inference (v0.2.0), all on-device/offline:
 * - MediaPipe selfie/hair/magic_touch segmentation (bundled assets, Apache-2.0)
 * - Real-ESRGAN x4v3 LiteRT upscale (bundled 3.5 MB, BSD-3)
 * - MI-GAN eraser LiteRT (16.3 MB downloadable module, MIT)
 * MODNet/Magenta ONNX were evaluated and omitted: ONNX Runtime adds ~36 MB
 * arm64 native lib. Zero-DCE++ weights are CC BY-NC — excluded on license;
 * low-light uses the classical path in AiModels, honestly labeled.
 * Every function returns null on failure so callers fall back honestly.
 */
object AiInference {

    // ---------- MediaPipe segmentation ----------
    private fun mediaPipeMask(context: Context, bmp: Bitmap, asset: String): SubjectMask? {
        return try {
            val segmenter = ImageSegmenter.createFromOptions(
                context,
                ImageSegmenter.ImageSegmenterOptions.builder()
                    .setBaseOptions(
                        BaseOptions.builder().setModelAssetPath(asset).build())
                    .setRunningMode(RunningMode.IMAGE)
                    .setOutputCategoryMask(false)
                    .setOutputConfidenceMasks(true)
                    .build(),
            )
            val result = segmenter.segment(BitmapImageBuilder(bmp).build())
            val masks = result.confidenceMasks().orElse(null)
            segmenter.close()
            if (masks.isNullOrEmpty()) return null
            // Class 1 = person/hair for selfie & hair models.
            val maskImage = masks[min(1, masks.size - 1)]
            val floats = ByteBufferExtractor.extract(maskImage).asFloatBuffer()
            val values = FloatArray(floats.remaining())
            floats.get(values)
            SubjectMask(values, maskImage.width, maskImage.height)
        } catch (e: Exception) {
            null
        }
    }

    fun selfieMask(context: Context, bmp: Bitmap): SubjectMask? =
        mediaPipeMask(context, bmp, "selfie_segmenter.tflite")

    fun hairMask(context: Context, bmp: Bitmap): SubjectMask? =
        mediaPipeMask(context, bmp, "hair_segmenter.tflite")

    fun tapMask(context: Context, bmp: Bitmap, nx: Float, ny: Float): SubjectMask? {
        return try {
            val segmenter = InteractiveSegmenterLegacy.createFromOptions(
                context,
                InteractiveSegmenterLegacy.InteractiveSegmenterLegacyOptions.builder()
                    .setBaseOptions(
                        BaseOptions.builder().setModelAssetPath("magic_touch.tflite").build())
                    .setOutputCategoryMask(false)
                    .setOutputConfidenceMasks(true)
                    .build(),
            )
            val roi = InteractiveSegmenterLegacy.RegionOfInterest.create(
                NormalizedKeypoint.create(nx.coerceIn(0f, 1f), ny.coerceIn(0f, 1f)))
            val result = segmenter.segment(BitmapImageBuilder(bmp).build(), roi, null)
            val masks = result.confidenceMasks().orElse(null)
            segmenter.close()
            if (masks.isNullOrEmpty()) return null
            val maskImage = masks[0]
            val floats = ByteBufferExtractor.extract(maskImage).asFloatBuffer()
            val values = FloatArray(floats.remaining())
            floats.get(values)
            SubjectMask(values, maskImage.width, maskImage.height)
        } catch (e: Exception) {
            null
        }
    }

    fun modnetMask(context: Context, bmp: Bitmap): SubjectMask? = null // see header

    // ---------- LiteRT helpers ----------
    private fun assetBuffer(context: Context, asset: String): ByteBuffer {
        val fd = context.assets.openFd(asset)
        val stream = FileInputStream(fd.fileDescriptor)
        val buffer = stream.channel.map(
            FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
        stream.close(); fd.close()
        return buffer
    }

    private fun fileBuffer(file: java.io.File): ByteBuffer {
        val stream = FileInputStream(file)
        val buffer = stream.channel.map(
            FileChannel.MapMode.READ_ONLY, 0, file.length())
        stream.close()
        return buffer
    }

    // ---------- Real-ESRGAN x4v3 upscale (128px tiles) ----------
    fun upscale(context: Context, bmp: Bitmap, blend: Float): Bitmap? {
        return try {
            val tile = 128
            val scaleFactor = 4
            // Cap work: downscale huge inputs so output stays <= 8192.
            val maxIn = 2048
            val src = if (max(bmp.width, bmp.height) > maxIn) {
                val s = maxIn.toFloat() / max(bmp.width, bmp.height)
                Bitmap.createScaledBitmap(bmp, (bmp.width * s).roundToInt(),
                    (bmp.height * s).roundToInt(), true)
            } else bmp
            val outW = src.width * scaleFactor
            val outH = src.height * scaleFactor
            val outPixels = IntArray(outW * outH)
            val interpreter = Interpreter(
                assetBuffer(context, "realesr_x4v3.tflite"),
                Interpreter.Options().setNumThreads(4))
            val overlap = 16
            val step = tile - overlap * 2
            var ty = 0
            while (ty < src.height) {
                var tx = 0
                while (tx < src.width) {
                    val x0 = (tx - overlap).coerceAtLeast(0)
                    val y0 = (ty - overlap).coerceAtLeast(0)
                    val tileBmp = Bitmap.createBitmap(src, x0, y0,
                        min(tile, src.width - x0), min(tile, src.height - y0))
                    val padded = if (tileBmp.width == tile && tileBmp.height == tile) tileBmp
                    else {
                        val p = Bitmap.createBitmap(tile, tile, Bitmap.Config.ARGB_8888)
                        android.graphics.Canvas(p).drawBitmap(tileBmp, 0f, 0f, null)
                        p
                    }
                    val input = Array(1) { Array(tile) { Array(tile) { FloatArray(3) } } }
                    val px = IntArray(tile * tile)
                    padded.getPixels(px, 0, tile, 0, 0, tile, tile)
                    for (y in 0 until tile) for (x in 0 until tile) {
                        val p = px[y * tile + x]
                        input[0][y][x][0] = ((p shr 16) and 0xff) / 255f
                        input[0][y][x][1] = ((p shr 8) and 0xff) / 255f
                        input[0][y][x][2] = (p and 0xff) / 255f
                    }
                    // Output [1,3,512,512] NCHW
                    val output = Array(1) { Array(3) { Array(tile * scaleFactor) {
                        FloatArray(tile * scaleFactor) } } }
                    interpreter.run(input, output)
                    // Copy the non-overlap centre region into the output.
                    val copyX0 = tx * scaleFactor
                    val copyY0 = ty * scaleFactor
                    val copyW = min(step, src.width - tx) * scaleFactor
                    val copyH = min(step, src.height - ty) * scaleFactor
                    val srcOffX = (tx - x0) * scaleFactor
                    val srcOffY = (ty - y0) * scaleFactor
                    for (y in 0 until copyH) for (x in 0 until copyW) {
                        val r = (output[0][0][srcOffY + y][srcOffX + x] * 255f)
                            .roundToInt().coerceIn(0, 255)
                        val g = (output[0][1][srcOffY + y][srcOffX + x] * 255f)
                            .roundToInt().coerceIn(0, 255)
                        val b = (output[0][2][srcOffY + y][srcOffX + x] * 255f)
                            .roundToInt().coerceIn(0, 255)
                        outPixels[(copyY0 + y) * outW + copyX0 + x] =
                            (0xff shl 24) or (r shl 16) or (g shl 8) or b
                    }
                    tx += step
                }
                ty += step
            }
            interpreter.close()
            val up = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
            up.setPixels(outPixels, 0, outW, 0, 0, outW, outH)
            if (blend >= 0.999f) up
            else {
                val base = Bitmap.createScaledBitmap(bmp, outW, outH, true)
                AiModels.blendBitmaps(base, up, blend)
            }
        } catch (e: Exception) {
            null
        }
    }

    // ---------- MI-GAN eraser (downloadable LiteRT module) ----------
    fun miganErase(
        context: Context, bmp: Bitmap,
        strokes: List<Pair<List<Pair<Float, Float>>, Float>>,
    ): Bitmap? {
        return try {
            val module = AiModules.ALL.firstOrNull { it.id == "migan-eraser" }
                ?: return null
            val file = AiModules.file(context, module)
            if (!file.exists()) return null
            val w = bmp.width; val h = bmp.height
            // Mask: 1 = keep, 0 = erase. Bounding box of strokes, expanded.
            var minX = 1f; var minY = 1f; var maxX = 0f; var maxY = 0f
            for ((points, widthFrac) in strokes) {
                val r = widthFrac / 2f
                for (pt in points) {
                    minX = min(minX, pt.first - r); maxX = max(maxX, pt.first + r)
                    minY = min(minY, pt.second - r); maxY = max(maxY, pt.second + r)
                }
            }
            if (maxX <= minX || maxY <= minY) return null
            val padX = (maxX - minX) * 0.6f + 0.05f
            val padY = (maxY - minY) * 0.6f + 0.05f
            val cx0 = ((minX - padX) * w).roundToInt().coerceIn(0, w - 1)
            val cy0 = ((minY - padY) * h).roundToInt().coerceIn(0, h - 1)
            val cx1 = ((maxX + padX) * w).roundToInt().coerceIn(cx0 + 1, w)
            val cy1 = ((maxY + padY) * h).roundToInt().coerceIn(cy0 + 1, h)
            val crop = Bitmap.createBitmap(bmp, cx0, cy0, cx1 - cx0, cy1 - cy0)
            val size = 512
            val scaled = Bitmap.createScaledBitmap(crop, size, size, true)
            val pixels = IntArray(size * size)
            scaled.getPixels(pixels, 0, size, 0, 0, size, size)
            // Build erase mask in crop-normalized space.
            val mask = FloatArray(size * size) { 1f }
            for ((points, widthFrac) in strokes) {
                val radius = max(4f, widthFrac * w / (cx1 - cx0) * size / 2f)
                for (pt in points) {
                    val cx = (pt.first * w - cx0) / (cx1 - cx0) * size
                    val cy = (pt.second * h - cy0) / (cy1 - cy0) * size
                    val x0 = (cx - radius).roundToInt().coerceIn(0, size - 1)
                    val x1 = (cx + radius).roundToInt().coerceIn(0, size - 1)
                    val y0 = (cy - radius).roundToInt().coerceIn(0, size - 1)
                    val y1 = (cy + radius).roundToInt().coerceIn(0, size - 1)
                    for (y in y0..y1) for (x in x0..x1) {
                        val dx = x - cx; val dy = y - cy
                        if (dx * dx + dy * dy <= radius * radius) mask[y * size + x] = 0f
                    }
                }
            }
            // Input [1,4,512,512] NCHW: concat(mask-0.5, rgb*mask), rgb in [-1,1]
            val input = ByteBuffer.allocateDirect(4 * size * size * 4)
                .order(ByteOrder.nativeOrder())
            for (c in 0 until 4) {
                for (i in 0 until size * size) {
                    val m = mask[i]
                    val v = if (c == 0) m - 0.5f else {
                        val p = pixels[i]
                        val channel = when (c) {
                            1 -> (p shr 16) and 0xff
                            2 -> (p shr 8) and 0xff
                            else -> p and 0xff
                        }
                        (channel / 127.5f - 1f) * m
                    }
                    input.putFloat(v)
                }
            }
            input.rewind()
            val output = ByteBuffer.allocateDirect(3 * size * size * 4)
                .order(ByteOrder.nativeOrder())
            val interpreter = Interpreter(
                fileBuffer(file), Interpreter.Options().setNumThreads(4))
            interpreter.run(input, output)
            interpreter.close()
            output.rewind()
            val outFloats = FloatArray(3 * size * size)
            output.asFloatBuffer().get(outFloats)
            val resultPixels = IntArray(size * size)
            for (i in 0 until size * size) {
                if (mask[i] > 0.5f) {
                    resultPixels[i] = pixels[i]
                } else {
                    fun ch(c: Int): Int =
                        ((outFloats[c * size * size + i] + 1f) * 127.5f)
                            .roundToInt().coerceIn(0, 255)
                    resultPixels[i] = (0xff shl 24) or (ch(0) shl 16) or (ch(1) shl 8) or ch(2)
                }
            }
            val filled = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            filled.setPixels(resultPixels, 0, size, 0, 0, size, size)
            val filledCrop = Bitmap.createScaledBitmap(
                filled, cx1 - cx0, cy1 - cy0, true)
            val out = bmp.copy(Bitmap.Config.ARGB_8888, true)
            android.graphics.Canvas(out).drawBitmap(
                filledCrop, cx0.toFloat(), cy0.toFloat(), null)
            out
        } catch (e: Exception) {
            null
        }
    }

    fun artStyle(context: Context, bmp: Bitmap, style: String, amount: Float): Bitmap? =
        null // Magenta ONNX omitted (runtime size); classical art in AiModels

    fun lowLight(context: Context, bmp: Bitmap, amount: Float): Bitmap? =
        null // Zero-DCE++ weights CC BY-NC; classical low-light in AiModels
}
