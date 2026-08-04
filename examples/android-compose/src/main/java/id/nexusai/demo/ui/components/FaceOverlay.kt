package id.nexusai.demo.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import id.nexusai.demo.ui.theme.NexusPrimary
import id.nexusai.demo.ui.theme.NexusSuccess
import id.nexusai.demo.ui.theme.NexusError

/**
 * Face overlay — draws an oval guide, corner brackets, and an animated scan line
 * over the camera preview.
 *
 * @param isScanning  true while runCognitiveDefense() is in progress
 * @param resultColor null = idle (cyan), Green = success, Red = rejected
 */
@Composable
fun FaceOverlay(
    isScanning: Boolean = false,
    resultColor: Color? = null,
    modifier: Modifier = Modifier
) {
    // Scan line animation: oscillates up/down
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLineY"
    )

    // Pulse animation for the oval border
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val borderColor = resultColor ?: NexusPrimary
    val effectiveAlpha = if (isScanning) pulseAlpha else 0.6f

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasW = size.width
        val canvasH = size.height

        // Oval dimensions — centered, covers ~60% of width
        val ovalW = canvasW * 0.62f
        val ovalH = ovalW * 1.35f  // Face aspect ratio
        val ovalLeft = (canvasW - ovalW) / 2f
        val ovalTop = (canvasH - ovalH) / 2f - canvasH * 0.05f

        // Create a path that covers the whole screen but has a hole in the middle
        val dimPath = Path().apply {
            addRect(androidx.compose.ui.geometry.Rect(0f, 0f, canvasW, canvasH))
            addOval(androidx.compose.ui.geometry.Rect(ovalLeft, ovalTop, ovalLeft + ovalW, ovalTop + ovalH))
            fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
        }

        // Draw the dimmed background with the hole
        drawPath(
            path = dimPath,
            color = Color(0xAA000000)
        )

        // Oval border
        drawOval(
            color = borderColor.copy(alpha = effectiveAlpha),
            topLeft = Offset(ovalLeft, ovalTop),
            size = Size(ovalW, ovalH),
            style = Stroke(width = 3f)
        )

        // Corner brackets
        val bracketLen = 28f
        val bracketStroke = Stroke(width = 4f, cap = StrokeCap.Round)
        val bracketColor = borderColor.copy(alpha = 0.9f)

        drawCornerBrackets(
            ovalLeft, ovalTop, ovalW, ovalH,
            bracketLen, bracketStroke, bracketColor
        )

        // Animated scan line (only when scanning)
        if (isScanning) {
            val lineY = ovalTop + (ovalH * scanLineProgress)
            drawLine(
                color = borderColor.copy(alpha = 0.7f),
                start = Offset(ovalLeft + 16f, lineY),
                end = Offset(ovalLeft + ovalW - 16f, lineY),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )
        }
    }
}

private fun DrawScope.drawCornerBrackets(
    left: Float, top: Float, width: Float, height: Float,
    len: Float, stroke: Stroke, color: Color
) {
    val right = left + width
    val bottom = top + height

    // Top-left
    drawLine(color, Offset(left, top + len), Offset(left, top), strokeWidth = stroke.width)
    drawLine(color, Offset(left, top), Offset(left + len, top), strokeWidth = stroke.width)

    // Top-right
    drawLine(color, Offset(right - len, top), Offset(right, top), strokeWidth = stroke.width)
    drawLine(color, Offset(right, top), Offset(right, top + len), strokeWidth = stroke.width)

    // Bottom-left
    drawLine(color, Offset(left, bottom - len), Offset(left, bottom), strokeWidth = stroke.width)
    drawLine(color, Offset(left, bottom), Offset(left + len, bottom), strokeWidth = stroke.width)

    // Bottom-right
    drawLine(color, Offset(right - len, bottom), Offset(right, bottom), strokeWidth = stroke.width)
    drawLine(color, Offset(right, bottom), Offset(right, bottom - len), strokeWidth = stroke.width)
}
