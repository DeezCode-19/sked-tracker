package com.upnext.app.data

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.upnext.app.domain.OcrLine
import com.upnext.app.domain.ParsedScheduleItem
import com.upnext.app.domain.ScheduleOcrParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class OcrScanResult(
    val items: List<ParsedScheduleItem>,
    val rawText: String,
)

/**
 * 100% on-device OCR wrapper using Google ML Kit Latin Text Recognition.
 * Runs completely offline with zero API keys and zero backend costs.
 */
object ScheduleOcrScanner {

    suspend fun scanImage(context: Context, uri: Uri): Result<OcrScanResult> = withContext(Dispatchers.IO) {
        runCatching {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            try {
                val visionText = recognizer.process(image).await()
                val ocrLines = mutableListOf<OcrLine>()
                for (block in visionText.textBlocks) {
                    for (line in block.lines) {
                        val box = line.boundingBox
                        ocrLines += OcrLine(
                            text = line.text,
                            left = box?.left?.toFloat() ?: 0f,
                            top = box?.top?.toFloat() ?: 0f,
                            bottom = box?.bottom?.toFloat() ?: 0f,
                        )
                    }
                }
                val items = ScheduleOcrParser.parseLines(ocrLines)
                OcrScanResult(
                    items = items,
                    rawText = visionText.text.trim(),
                )
            } finally {
                recognizer.close()
            }
        }
    }
}
