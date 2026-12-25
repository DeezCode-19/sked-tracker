package com.upnext.app.data

import android.content.Context
import android.net.Uri
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.common.MlKitException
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

    private const val MODULE_PREPARING_MESSAGE =
        "Google Play Services is preparing the offline text scanner for first use. Connect briefly to Wi-Fi and try again in a few seconds."

    suspend fun scanImage(context: Context, uri: Uri): Result<OcrScanResult> = withContext(Dispatchers.IO) {
        runCatching {
            val image = InputImage.fromFilePath(context, uri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            try {
                runCatching {
                    val installClient = ModuleInstall.getClient(context)
                    val availability = installClient.areModulesAvailable(recognizer).await()
                    if (!availability.areModulesAvailable()) {
                        val request = ModuleInstallRequest.newBuilder()
                            .addApi(recognizer)
                            .build()
                        installClient.installModules(request).await()
                    }
                }

                val visionText = try {
                    recognizer.process(image).await()
                } catch (e: MlKitException) {
                    val msg = e.message.orEmpty()
                    val isModuleUnavailable = e.errorCode == MlKitException.UNAVAILABLE ||
                        msg.contains("module", ignoreCase = true) ||
                        msg.contains("download", ignoreCase = true) ||
                        msg.contains("unavailable", ignoreCase = true)
                    if (isModuleUnavailable) {
                        throw IllegalStateException(MODULE_PREPARING_MESSAGE, e)
                    }
                    throw e
                }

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
