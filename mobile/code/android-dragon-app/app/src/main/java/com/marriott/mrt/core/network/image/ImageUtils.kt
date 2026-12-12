package com.marriott.mrt.core.network.image

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.marriott.mrt.core.logging.TLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.EnumMap

/**
 * @author Steven Byle
 */
object ImageUtils {
    private val TAG: String = ImageUtils::class.java.simpleName

    /**
     * Generate QR code for the given data using zxing library
     *
     * @param data the text to be represented as QR code
     * @param width width of the QR code
     * @param height height of the QR code
     * @return Bitmap of the QR code
     */
    suspend fun generateBitmap(
        data: String?,
        width: Int,
        height: Int,
    ): Bitmap? {
        if (data.isNullOrBlank() || width <= 0 || height <= 0) {
            return null
        }

        return withContext(Dispatchers.Default) {
            runCatching {
                generateQrBitmap(data, width, height)
            }.onFailure {
                TLogger.e(TAG, "Error while encoding the text", it)
            }.getOrNull()
        }
    }

    private fun generateQrBitmap(
        data: String,
        width: Int,
        height: Int,
    ): Bitmap {
        val qrCodeWriter = QRCodeWriter()
        val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
            this[EncodeHintType.CHARACTER_SET] = "UTF-8"
            this[EncodeHintType.MARGIN] = 1
        }

        val bitMatrix = qrCodeWriter.encode(
            /* contents = */ data,
            /* format = */ BarcodeFormat.QR_CODE,
            /* width = */ width,
            /* height = */ height,
            /* hints = */ hints,
        )
        val bitmap = createBitmap(
            width = width,
            height = height,
            config = Bitmap.Config.RGB_565,
        )

        fillBitmapFromMatrix(
            bitmap = bitmap,
            bitMatrix = bitMatrix,
            width = width,
            height = height,
        )
        return bitmap
    }

    private fun fillBitmapFromMatrix(
        bitmap: Bitmap,
        bitMatrix: BitMatrix,
        width: Int,
        height: Int,
    ) {
        for (x in 0..<width) {
            for (y in 0..<height) {
                bitmap[x, y] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
    }
}
