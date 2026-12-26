package com.bishalaryal.lumagallery.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.result.IntentSenderRequest
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * ML Kit extras (v0.2.0): OCR Latin + Devanagari (Nepali), Document Scanner,
 * Image Labeling. All unbundled — models download via Play services once,
 * then work offline. First use before download returns empty/failure and
 * the UI says so honestly.
 */
object AiExtras {

    private suspend fun recognize(
        bmp: Bitmap,
        client: com.google.mlkit.vision.text.TextRecognizer,
    ): String? = suspendCancellableCoroutine { cont ->
        client.process(InputImage.fromBitmap(bmp, 0))
            .addOnSuccessListener { cont.resume(it.text.ifBlank { null }) }
            .addOnFailureListener { cont.resume(null) }
    }

    /** Try Devanagari (covers Nepali + Latin), fall back to Latin recognizer. */
    suspend fun ocr(context: Context, bmp: Bitmap): String? {
        val devanagari = TextRecognition.getClient(
            DevanagariTextRecognizerOptions.Builder().build())
        val latin = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        return try {
            val devText = recognize(bmp, devanagari)
            val latinText = recognize(bmp, latin)
            // Prefer the longer result (Devanagari pack also reads Latin).
            listOfNotNull(devText, latinText).maxByOrNull { it.length }
        } finally {
            devanagari.close(); latin.close()
        }
    }

    suspend fun labels(context: Context, bmp: Bitmap): List<String> =
        suspendCancellableCoroutine { cont ->
            val labeler = ImageLabeling.getClient(
                ImageLabelerOptions.Builder().setConfidenceThreshold(0.65f).build())
            labeler.process(InputImage.fromBitmap(bmp, 0))
                .addOnSuccessListener { labels ->
                    cont.resume(labels.sortedByDescending { it.confidence }
                        .map { "${it.text} ${(it.confidence * 100).toInt()}%" })
                    labeler.close()
                }
                .addOnFailureListener { cont.resume(emptyList()); labeler.close() }
        }

    fun parseDocScan(resultCode: Int, intent: Intent?): List<Uri> {
        if (resultCode != Activity.RESULT_OK) return emptyList()
        val result = GmsDocumentScanningResult.fromActivityResultIntent(intent)
        return result?.pages?.map { it.imageUri } ?: emptyList()
    }

    /** Start ML Kit document scan; onReady receives the IntentSenderRequest to launch. */
    fun startDocScan(
        context: Context,
        onReady: (IntentSenderRequest) -> Unit,
        onError: () -> Unit,
    ) {
        val activity = generateSequence(context) {
            (it as? ContextWrapper)?.baseContext
        }.filterIsInstance<Activity>().firstOrNull()
        if (activity == null) { onError(); return }
        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(10)
            .setResultFormats(
                GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()
        GmsDocumentScanning.getClient(options).getStartScanIntent(activity)
            .addOnSuccessListener { sender ->
                onReady(IntentSenderRequest.Builder(sender).build())
            }
            .addOnFailureListener { onError() }
    }
}
