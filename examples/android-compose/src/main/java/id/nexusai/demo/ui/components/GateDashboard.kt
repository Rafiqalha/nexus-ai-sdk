package id.nexusai.demo.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nexusai.sdk.GateResult
import id.nexusai.demo.ui.theme.*
import kotlinx.coroutines.delay

/**
 * 5-Gate Defense Dashboard — the visual centerpiece of the demo.
 *
 * Each gate appears sequentially with an animation, turning green when passed.
 * This is what investors and CTOs will remember after the pitch.
 */
@Composable
fun GateDashboard(
    gates: List<GateResult>,
    modifier: Modifier = Modifier,
    animateSequentially: Boolean = true
) {
    var visibleGates by remember { mutableIntStateOf(if (animateSequentially) 0 else gates.size) }

    LaunchedEffect(gates) {
        if (animateSequentially && gates.isNotEmpty()) {
            visibleGates = 0
            for (i in gates.indices) {
                delay(300L)
                visibleGates = i + 1
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = NexusPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "DEFENSE PIPELINE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NexusPrimary,
                letterSpacing = 2.sp
            )
        }

        gates.forEachIndexed { index, gate ->
            val isVisible = index < visibleGates
            val isLast = index == gates.lastIndex

            GateNode(
                gate = gate,
                isVisible = isVisible,
                showConnector = !isLast,
                icon = getGateIcon(index)
            )
        }
    }
}

@Composable
private fun GateNode(
    gate: GateResult,
    isVisible: Boolean,
    showConnector: Boolean,
    icon: ImageVector
) {
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(400, easing = FastOutSlowInEasing),
        label = "nodeAlpha"
    )
    val scale by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0.8f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "nodeScale"
    )

    val statusColor = if (gate.passed) NexusSuccess else NexusError

    Column(
        modifier = Modifier
            .alpha(alpha)
            .scale(scale)
    ) {
        // Gate Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            statusColor.copy(alpha = 0.08f),
                            NexusSurface.copy(alpha = 0.6f)
                        )
                    )
                )
                .border(1.dp, statusColor.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status indicator
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(statusColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (gate.passed) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            // Gate info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gate ${gate.index}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor.copy(alpha = 0.7f),
                    letterSpacing = 1.sp
                )
                Text(
                    text = gate.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NexusTextPrimary
                )
                Text(
                    text = gate.description,
                    fontSize = 11.sp,
                    color = NexusTextSecondary
                )
            }

            // Latency badge
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (gate.passed) "✓ Passed" else "✗ Failed",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
                Text(
                    text = String.format("%.1f ms", gate.latencyMs),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = NexusTextSecondary,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Connector line between gates
        if (showConnector) {
            Box(
                modifier = Modifier
                    .padding(start = 34.dp)
                    .width(2.dp)
                    .height(6.dp)
                    .background(
                        if (isVisible) statusColor.copy(alpha = 0.3f)
                        else NexusBorder.copy(alpha = 0.2f)
                    )
            )
        }
    }
}

@Composable
fun DecisionBanner(
    decision: String,
    riskScore: Float,
    totalLatency: Long,
    modifier: Modifier = Modifier
) {
    val isAccept = decision == "ACCEPT"
    val bannerColor = if (isAccept) NexusSuccess else NexusError

    // Pulse animation for the decision
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        bannerColor.copy(alpha = 0.15f),
                        bannerColor.copy(alpha = 0.05f)
                    )
                )
            )
            .border(1.5.dp, bannerColor.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Risk Score
        Text(
            text = "RISK SCORE",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = NexusTextSecondary,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = String.format("%.1f%%", riskScore * 100),
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = bannerColor,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.alpha(pulseAlpha)
        )

        Spacer(Modifier.height(12.dp))

        // Decision label
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(bannerColor.copy(alpha = 0.15f))
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            Text(
                text = decision,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = bannerColor,
                letterSpacing = 4.sp
            )
        }

        Spacer(Modifier.height(12.dp))

        // Latency
        Text(
            text = "Total Latency: ${totalLatency}ms",
            fontSize = 12.sp,
            color = NexusTextSecondary,
            fontFamily = FontFamily.Monospace
        )
    }
}

private fun getGateIcon(index: Int): ImageVector = when (index) {
    0 -> Icons.Outlined.Key
    1 -> Icons.Outlined.PhonelinkLock
    2 -> Icons.Outlined.ImageSearch
    3 -> Icons.Outlined.Psychology
    4 -> Icons.Outlined.DeleteSweep
    else -> Icons.Outlined.Security
}
