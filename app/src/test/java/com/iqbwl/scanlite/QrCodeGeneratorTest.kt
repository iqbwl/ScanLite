package com.iqbwl.scanlite

import com.iqbwl.scanlite.qr.QrCodeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeGeneratorTest {

    @Test
    fun `encodeBitMatrix produces square matrix with active modules`() {
        val matrix = QrCodeGenerator.encodeBitMatrix("https://github.com/iqbwl/ScanLite", sizePx = 256)
        assertEquals(256, matrix.width)
        assertEquals(256, matrix.height)

        var blackPixels = 0
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix.get(x, y)) blackPixels++
            }
        }
        assertTrue("Expected QR matrix to contain encoded modules", blackPixels > 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `encodeBitMatrix rejects blank content`() {
        QrCodeGenerator.encodeBitMatrix("   ", sizePx = 256)
    }
}
