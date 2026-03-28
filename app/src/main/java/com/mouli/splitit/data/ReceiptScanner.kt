package com.mouli.splitit.data

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.mouli.splitit.core.ReceiptDraft
import java.io.ByteArrayOutputStream
import kotlin.math.max

interface ReceiptScanner {
    suspend fun scanBitmap(bitmap: Bitmap): Result<Pair<ReceiptDraft, ByteArray>>
    suspend fun scanUri(uri: Uri): Result<Pair<ReceiptDraft, ByteArray>>
}

class MlKitReceiptScanner(
    private val context: Context,
) : ReceiptScanner {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override suspend fun scanBitmap(bitmap: Bitmap): Result<Pair<ReceiptDraft, ByteArray>> = runCatching {
        val text = recognizer.process(InputImage.fromBitmap(bitmap, 0)).awaitResult()
        buildDraft(text.text) to bitmap.toJpegBytes()
    }

    override suspend fun scanUri(uri: Uri): Result<Pair<ReceiptDraft, ByteArray>> = runCatching {
        val image = InputImage.fromFilePath(context, uri)
        val text = recognizer.process(image).awaitResult()
        buildDraft(text.text) to context.contentResolver.readBytes(uri)
    }

    private fun buildDraft(rawText: String): ReceiptDraft {
        val lines = rawText
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toList()

        val merchant = lines.firstOrNull()
        val detectedAmount = lines
            .flatMap { line -> currencyRegex.findAll(line).map { it.value }.toList() }
            .mapNotNull { token ->
                token.replace(",", "").replace("₹", "").toDoubleOrNull()
            }
            .fold(0.0) { current, next -> max(current, next) }
            .takeIf { it > 0.0 }

        val items = lines
            .drop(1)
            .filterNot { it.contains("total", ignoreCase = true) || currencyRegex.containsMatchIn(it) }
            .take(5)

        return ReceiptDraft(
            merchantName = merchant,
            amount = detectedAmount,
            items = items,
        )
    }

    private fun Bitmap.toJpegBytes(): ByteArray = ByteArrayOutputStream().use { output ->
        compress(Bitmap.CompressFormat.JPEG, 90, output)
        output.toByteArray()
    }

    private fun ContentResolver.readBytes(uri: Uri): ByteArray =
        openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)

    companion object {
        private val currencyRegex = Regex("""(?:₹\s*)?\d+(?:,\d{3})*(?:\.\d{1,2})?""")
    }
}

