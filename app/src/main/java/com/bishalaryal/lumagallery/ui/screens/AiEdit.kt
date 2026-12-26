package com.bishalaryal.lumagallery.ui.screens

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * On-device AI for AI Edit tab. Subject segmentation is ML Kit's unbundled
 * model (downloaded by Google Play services; manifest declares
 * subject_segment for auto-download after install). Face detection is the
 * bundled ML Kit model. No server, no account, zero budget.
 */

data class SubjectMask(val values: FloatArray, val width: Int, val height: Int)

suspend fun segmentSubject(bitmap: Bitmap): SubjectMask =
    suspendCancellableCoroutine { cont ->
        val options = SubjectSegmenterOptions.Builder()
            .enableForegroundConfidenceMask()
            .build()
        val segmenter = SubjectSegmentation.getClient(options)
        segmenter.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { result ->
                val mask = result.foregroundConfidenceMask
                if (mask == null) {
                    cont.resumeWithException(IllegalStateException("No subject found"))
                } else {
                    val values = FloatArray(mask.remaining())
                    mask.get(values)
                    cont.resume(SubjectMask(values, bitmap.width, bitmap.height))
                }
                segmenter.close()
            }
            .addOnFailureListener { e ->
                segmenter.close()
                cont.resumeWithException(e)
            }
    }

/** Face boxes normalized 0..1 (left, top, right, bottom). */
suspend fun detectFaces(bitmap: Bitmap): List<FloatArray> =
    suspendCancellableCoroutine { cont ->
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .build()
        val detector = FaceDetection.getClient(options)
        detector.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { faces ->
                cont.resume(faces.map { face ->
                    val b = face.boundingBox
                    floatArrayOf(
                        b.left.toFloat() / bitmap.width, b.top.toFloat() / bitmap.height,
                        b.right.toFloat() / bitmap.width, b.bottom.toFloat() / bitmap.height,
                    )
                })
                detector.close()
            }
            .addOnFailureListener { e ->
                detector.close()
                cont.resumeWithException(e)
            }
    }
