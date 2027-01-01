package com.iqbwl.scanlite.ui.scanner.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.iqbwl.scanlite.ui.theme.TealAccentLight

@Composable
fun ScanGuideOverlay(
    isScanningActive: Boolean,
    modifier: Modifier = Modifier,
    boxSize: Dp = 256.dp,
    cornerRadius: Dp = 20.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line_transition")
    val laserProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line_progress"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                compositingStrategy = CompositingStrategy.Offscreen
            }
    ) {
        val frameSizePx = boxSize.toPx().coerceAtMost(size.minDimension * 0.78f)
        val left = (size.width - frameSizePx) / 2f
        val top = (size.height - frameSizePx) / 2f
        val right = left + frameSizePx
        val bottom = top + frameSizePx
        val radiusPx = cornerRadius.toPx()

        // Lapisan gelap di luar area kotak panduan
        drawRect(color = Color.Black.copy(alpha = 0.56f))

        // Area transparan di tengah untuk jendela scan
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(left, top),
            size = Size(frameSizePx, frameSizePx),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            blendMode = BlendMode.Clear
        )

        // Garis tipis pembatas frame
        drawRoundRect(
            color = Color.White.copy(alpha = 0.3f),
            topLeft = Offset(left, top),
            size = Size(frameSizePx, frameSizePx),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Siku panduan (corner brackets) di 4 sudut kotak
        val bracketLength = 32.dp.toPx()
        val strokeStyle = Stroke(
            width = 4.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        val brackets = Path().apply {
            // Kiri atas
            moveTo(left, top + bracketLength)
            lineTo(left, top + radiusPx)
            quadraticTo(left, top, left + radiusPx, top)
            lineTo(left + bracketLength, top)

            // Kanan atas
            moveTo(right - bracketLength, top)
            lineTo(right - radiusPx, top)
            quadraticTo(right, top, right, top + radiusPx)
            lineTo(right, top + bracketLength)

            // Kiri bawah
            moveTo(left, bottom - bracketLength)
            lineTo(left, bottom - radiusPx)
            quadraticTo(left, bottom, left + radiusPx, bottom)
            lineTo(left + bracketLength, bottom)

            // Kanan bawah
            moveTo(right - bracketLength, bottom)
            lineTo(right - radiusPx, bottom)
            quadraticTo(right, bottom, right, bottom - radiusPx)
            lineTo(right, bottom - bracketLength)
        }

        drawPath(
            path = brackets,
            color = TealAccentLight,
            style = strokeStyle
        )

        // Animasi garis pemindai saat aktif
        if (isScanningActive) {
            val padding = 18.dp.toPx()
            val lineY = top + padding + (frameSizePx - padding * 2f) * laserProgress
            val lineBrush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    TealAccentLight.copy(alpha = 0.9f),
                    Color.White,
                    TealAccentLight.copy(alpha = 0.9f),
                    Color.Transparent
                ),
                startX = left + padding,
                endX = right - padding
            )

            drawLine(
                brush = lineBrush,
                start = Offset(left + padding, lineY),
                end = Offset(right - padding, lineY),
                strokeWidth = 3.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}
