package id.nexusai.demo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nexusai.demo.ui.theme.*
import id.nexusai.sdk.LivenessResult
import id.nexusai.sdk.NexusStatus

/**
 * Real-time stats HUD — shows gate status indicators and timing info.
 * Displayed as a compact bottom bar.
 */
@Composable
fun StatsHUD(
    result: LivenessResult?,
    isProcessing: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(NexusCardBg)
            .border(1.dp, NexusBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Gate 0: DRM
        GateIndicator(
            label = "DRM",
            status = when {
                result == null && !isProcessing -> GateStatus.IDLE
                result?.statusCode == 401 -> GateStatus.FAIL
                else -> GateStatus.PASS
            }
        )

        // Gate 1: HAL
        GateIndicator(
            label = "HAL",
            status = when {
                result == null && !isProcessing -> GateStatus.IDLE
                result?.statusCode == 401 -> GateStatus.IDLE  // Didn't reach
                result?.statusCode == 403 -> GateStatus.FAIL
                result != null -> GateStatus.PASS
                isProcessing -> GateStatus.RUNNING
                else -> GateStatus.IDLE
            }
        )

        // Gate 2A: CV
        GateIndicator(
            label = "CV",
            status = when {
                result == null && !isProcessing -> GateStatus.IDLE
                result?.statusCode in listOf(401, 403) -> GateStatus.IDLE
                result?.statusCode == 406 && (result.cvScore ?: -1f) > 0.45f -> GateStatus.FAIL
                result?.statusCode == 200 -> GateStatus.PASS
                result?.statusCode == 406 -> GateStatus.PASS // CV passed, AI failed
                isProcessing -> GateStatus.RUNNING
                else -> GateStatus.IDLE
            }
        )

        // Gate 2B: AI
        GateIndicator(
            label = "AI",
            status = when {
                result == null && !isProcessing -> GateStatus.IDLE
                result?.statusCode in listOf(401, 403) -> GateStatus.IDLE
                result?.statusCode == 406 && (result.pFakeScore) > 0.15f -> GateStatus.FAIL
                result?.statusCode == 200 -> GateStatus.PASS
                isProcessing -> GateStatus.RUNNING
                else -> GateStatus.IDLE
            }
        )

        // Divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(32.dp)
                .background(NexusBorder)
        )

        // Timing
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (result != null) "${result.inferenceTimeMs}ms" else "--",
                color = NexusTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "latency",
                color = NexusTextSecondary,
                fontSize = 10.sp
            )
        }
    }
}

enum class GateStatus { IDLE, RUNNING, PASS, FAIL }

@Composable
private fun GateIndicator(label: String, status: GateStatus) {
    val dotColor by animateColorAsState(
        targetValue = when (status) {
            GateStatus.IDLE    -> NexusTextSecondary.copy(alpha = 0.3f)
            GateStatus.RUNNING -> NexusWarning
            GateStatus.PASS    -> NexusSuccess
            GateStatus.FAIL    -> NexusError
        },
        animationSpec = tween(300),
        label = "gateColor"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = NexusTextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
