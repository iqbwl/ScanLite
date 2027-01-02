package com.iqbwl.scanlite.qr

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.iqbwl.scanlite.R
import kotlin.math.roundToInt

object QrCodeGenerator {

    private const val CENTER_LOGO_RATIO = 0.21f

    /**
     * Pure JVM QR BitMatrix encoder using High (30%) error correction so
     * a centered monochrome logo remains reliably scannable across QR readers.
     */
    fun encodeBitMatrix(
        content: String,
        sizePx: Int = 512,
        margin: Int = 2,
        errorCorrectionLevel: ErrorCorrectionLevel = ErrorCorrectionLevel.H
    ): BitMatrix {
        require(content.isNotBlank()) { "QR content must not be blank" }
        require(sizePx > 0) { "QR sizePx must be positive" }

        val hints = mapOf(
            EncodeHintType.CHARACTER_SET to Charsets.UTF_8.name(),
            EncodeHintType.ERROR_CORRECTION to errorCorrectionLevel,
            EncodeHintType.MARGIN to margin
        )
        return QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
    }

    /**
     * Generates a crisp ARGB_8888 QR code Bitmap with a flush monochrome
     * ScanLite icon centered inside (zero outer white border gap).
     */
    fun generateBitmap(
        context: Context,
        content: String,
        sizePx: Int = 768,
        foregroundColor: Int = Color.BLACK,
        backgroundColor: Int = Color.WHITE
    ): Bitmap {
        val matrix = encodeBitMatrix(content = content, sizePx = sizePx)
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)

        for (y in 0 until height) {
            val rowOffset = y * width
            for (x in 0 until width) {
                pixels[rowOffset + x] = if (matrix.get(x, y)) foregroundColor else backgroundColor
            }
        }

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }

        val logoDrawable = ContextCompat.getDrawable(context, R.drawable.ic_qr_logo)
        if (logoDrawable != null) {
            drawCenterLogo(bitmap = bitmap, logoDrawable = logoDrawable)
        }

        return bitmap
    }

    private fun drawCenterLogo(
        bitmap: Bitmap,
        logoDrawable: Drawable
    ) {
        val canvas = Canvas(bitmap)
        val minDimension = minOf(bitmap.width, bitmap.height).toFloat()
        val logoSize = (minDimension * CENTER_LOGO_RATIO).roundToInt()

        val left = ((bitmap.width - logoSize) / 2f).roundToInt()
        val top = ((bitmap.height - logoSize) / 2f).roundToInt()
        logoDrawable.setBounds(left, top, left + logoSize, top + logoSize)
        logoDrawable.draw(canvas)
    }
}
