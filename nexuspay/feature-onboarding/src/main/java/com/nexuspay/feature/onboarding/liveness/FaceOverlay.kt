package com.nexuspay.feature.onboarding.liveness

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun FaceOverlay(modifier: Modifier = Modifier, color: Color = Color.Green, isProcessing: Boolean = false) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer(alpha = 0.99f)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Dim background
        drawRect(
            color = Color.Black.copy(alpha = 0.6f),
            size = size
        )

        // Face Oval Cutout
        val ovalWidth = canvasWidth * 0.7f
        val ovalHeight = ovalWidth * 1.3f
        val ovalLeft = (canvasWidth - ovalWidth) / 2
        val ovalTop = (canvasHeight - ovalHeight) / 2

        // Punch a hole in the dim background
        drawRoundRect(
            color = Color.Transparent,
            topLeft = Offset(ovalLeft, ovalTop),
            size = Size(ovalWidth, ovalHeight),
            cornerRadius = CornerRadius(ovalWidth / 2, ovalHeight / 2),
            blendMode = BlendMode.Clear
        )

        // Draw border
        drawRoundRect(
            color = if (isProcessing) Color.Yellow else color,
            topLeft = Offset(ovalLeft, ovalTop),
            size = Size(ovalWidth, ovalHeight),
            cornerRadius = CornerRadius(ovalWidth / 2, ovalHeight / 2),
            style = Stroke(width = 8f)
        )
    }
}
