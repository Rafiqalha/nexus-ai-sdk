package id.nexusai.demo.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nexusai.demo.ui.theme.*
import id.nexusai.sdk.LivenessResult
import id.nexusai.sdk.NexusStatus

/**
 * ResultScreen — Full-screen result with 5-Gate Pipeline Timeline,
 * score analysis, and contextual messaging per scenario.
 */
@Composable
fun ResultScreen(
    result: LivenessResult,
    scenario: String,
    onScanAgain: () -> Unit,
    onGoHome: () -> Unit
) {
    val isSuccess = result.statusCode == 200
    val isHardware = result.status == NexusStatus.HARDWARE_COMPROMISED
    val isDeepfake = result.status == NexusStatus.DEEPFAKE_DETECTED

    val accentColor = when {
        isSuccess  -> NexusSuccess
        isHardware -> NexusWarning
        isDeepfake -> NexusError
        else       -> NexusSecondary
    }

    val gradientColors = when {
        isSuccess  -> listOf(Color(0xFF064E3B), NexusDarkBg)
        isHardware -> listOf(Color(0xFF78350F), NexusDarkBg)
        isDeepfake -> listOf(Color(0xFF7F1D1D), NexusDarkBg)
        else       -> listOf(Color(0xFF4A1D96), NexusDarkBg)
    }

    val statusIcon = when {
        isSuccess  -> Icons.Outlined.VerifiedUser
        isHardware -> Icons.Outlined.Videocam
        isDeepfake -> Icons.Outlined.Warning
        else       -> Icons.Outlined.Lock
    }

    val statusTitle = when {
        isSuccess  -> "Identitas Terverifikasi"
        isHardware -> "Kamera Virtual Terdeteksi"
        isDeepfake -> "Anomali Visual Terdeteksi"
        else       -> "Lisensi Tidak Valid"
    }

    val statusSubtitle = when {
        isSuccess  -> "Semua 5 gate berhasil dilalui"
        isHardware -> "Serangan diblokir di Gate 1 — HAL Interceptor"
        isDeepfake -> "Pola anomali terdeteksi di Cognitive Gate"
        else       -> "API Key tidak valid atau expired"
    }

    // Entry animation
    val animAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(500),
        label = "entryAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(gradientColors))
            .alpha(animAlpha)
    ) {
        // Background glow
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-50).dp)
                .alpha(0.2f)
                .blur(100.dp)
                .clip(CircleShape)
                .background(accentColor)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // ── Status Icon ──
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f))
                    .border(2.dp, accentColor.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Status Title ──
            Text(
                text = statusTitle,
                fontFamily = PlayfairDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = NexusTextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Status ${result.statusCode} • ${result.status.name}",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = statusSubtitle,
                fontSize = 13.sp,
                color = NexusTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── 5-Gate Pipeline Timeline ──
            GatePipelineTimeline(result = result)

            Spacer(modifier = Modifier.height(20.dp))

            // ── Timing Summary ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NexusSurface.copy(alpha = 0.7f))
                    .border(1.dp, NexusBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MetricChip(
                    icon = Icons.Outlined.Timer,
                    label = "Latency",
                    value = "${result.inferenceTimeMs}ms",
                    color = NexusTextPrimary
                )
                MetricChip(
                    icon = Icons.Outlined.Speed,
                    label = "Target",
                    value = if (result.inferenceTimeMs <= 10) "≤10ms" else ">10ms",
                    color = if (result.inferenceTimeMs <= 10) NexusSuccess else NexusWarning
                )
                MetricChip(
                    icon = Icons.Outlined.Code,
                    label = "Status",
                    value = "${result.statusCode}",
                    color = accentColor
                )
            }

            // ── Score Bars ──
            if (result.pFakeScore >= 0 || result.cvScore >= 0) {
                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NexusSurface.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NexusBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Analytics,
                                contentDescription = null,
                                tint = NexusTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SCORE ANALYSIS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NexusTextSecondary,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (result.pFakeScore >= 0) {
                            ScoreBar(
                                label = "P(Fake) — AI Classifier",
                                value = result.pFakeScore,
                                threshold = 0.15f,
                                goodColor = NexusSuccess,
                                badColor = NexusError
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (result.cvScore >= 0) {
                            ScoreBar(
                                label = "Moiré Score — DFT Analyzer",
                                value = result.cvScore,
                                threshold = 0.45f,
                                goodColor = NexusSuccess,
                                badColor = NexusWarning
                            )
                        }
                    }
                }
            }

            // ── Contextual Message for Scenario B ──
            if (isHardware) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NexusWarning.copy(alpha = 0.1f))
                        .border(1.dp, NexusWarning.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bolt,
                        contentDescription = null,
                        tint = NexusWarning,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Model AI tidak perlu dijalankan — serangan diblokir di level hardware (HAL) sebelum frame video apapun mencapai pipeline AI.",
                        fontSize = 12.sp,
                        color = NexusWarning.copy(alpha = 0.9f),
                        lineHeight = 17.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ── Encrypted Log ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(NexusDarkBg.copy(alpha = 0.5f))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = NexusTextSecondary.copy(alpha = 0.5f),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = result.encryptedLog,
                    fontSize = 9.sp,
                    color = NexusTextSecondary.copy(alpha = 0.5f),
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Action Buttons ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onScanAgain,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NexusBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NexusTextPrimary)
                ) {
                    Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Scan Ulang", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = onGoHome,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Icon(Icons.Outlined.Home, null, modifier = Modifier.size(18.dp), tint = NexusDarkBg)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Menu Utama", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NexusDarkBg)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ─── 5-Gate Pipeline Timeline ───

@Composable
private fun GatePipelineTimeline(result: LivenessResult) {
    val isSuccess = result.statusCode == 200
    val isHardware = result.statusCode == 403
    val isDeepfake = result.statusCode == 406
    val isLicense = result.statusCode == 401

    data class GateInfo(
        val name: String,
        val fullName: String,
        val icon: ImageVector,
        val status: String,
        val color: Color
    )

    val gates = listOf(
        GateInfo(
            "G0", "DRM Validator", Icons.Outlined.Key,
            status = if (isLicense) "FAIL" else "PASS",
            color = if (isLicense) NexusError else NexusSuccess
        ),
        GateInfo(
            "G1", "HAL Interceptor", Icons.Outlined.Memory,
            status = when {
                isLicense -> "SKIP"
                isHardware -> "BLOCK"
                else -> "PASS"
            },
            color = when {
                isLicense -> NexusTextSecondary
                isHardware -> NexusWarning
                else -> NexusSuccess
            }
        ),
        GateInfo(
            "G2A", "Moiré DFT", Icons.Outlined.Waves,
            status = when {
                isLicense || isHardware -> "SKIP"
                isDeepfake && result.cvScore > 0.45f -> "ALERT"
                else -> "PASS"
            },
            color = when {
                isLicense || isHardware -> NexusTextSecondary
                isDeepfake && result.cvScore > 0.45f -> NexusWarning
                else -> NexusSuccess
            }
        ),
        GateInfo(
            "G2B", "AI Classifier", Icons.Outlined.Psychology,
            status = when {
                isLicense || isHardware -> "SKIP"
                isDeepfake && result.pFakeScore > 0.15f -> "ALERT"
                isSuccess -> "PASS"
                else -> "PASS"
            },
            color = when {
                isLicense || isHardware -> NexusTextSecondary
                isDeepfake && result.pFakeScore > 0.15f -> NexusError
                else -> NexusSuccess
            }
        ),
        GateInfo(
            "WIPE", "Secure Wipe", Icons.Outlined.DeleteSweep,
            status = "DONE",
            color = NexusSuccess
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = NexusSurface.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, NexusBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Route,
                    contentDescription = null,
                    tint = NexusTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "5-GATE DEFENSE PIPELINE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexusTextSecondary,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            gates.forEach { gate ->
                GateRow(gate.name, gate.fullName, gate.icon, gate.status, gate.color)
                if (gate.name != "WIPE") {
                    // Connector line
                    Box(
                        modifier = Modifier
                            .padding(start = 17.dp)
                            .width(2.dp)
                            .height(8.dp)
                            .background(gate.color.copy(alpha = 0.3f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = NexusBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Pipeline",
                    fontSize = 12.sp,
                    color = NexusTextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${result.inferenceTimeMs}ms",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (result.inferenceTimeMs <= 10) NexusSuccess else NexusWarning
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (result.inferenceTimeMs <= 10) "(target ≤10ms)" else "(target ≤10ms)",
                        fontSize = 10.sp,
                        color = NexusTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun GateRow(
    tag: String,
    name: String,
    icon: ImageVector,
    status: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.06f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = NexusTextPrimary
            )
            Text(
                text = "Gate $tag",
                fontSize = 10.sp,
                color = NexusTextSecondary
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(color.copy(alpha = 0.15f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = status,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun MetricChip(
    icon: ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = NexusTextSecondary
        )
    }
}

@Composable
private fun ScoreBar(
    label: String,
    value: Float,
    threshold: Float,
    goodColor: Color,
    badColor: Color
) {
    val progress = value.coerceIn(0f, 1f)
    val barColor = if (value > threshold) badColor else goodColor

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "scoreBar"
    )

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = NexusTextSecondary
            )
            Text(
                text = "%.3f / %.2f".format(value, threshold),
                fontSize = 12.sp,
                color = barColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(NexusSurfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor)
            )
            // Threshold marker
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .offset(x = (threshold * 300).dp)
                    .width(2.dp)
                    .background(NexusTextPrimary.copy(alpha = 0.5f))
            )
        }
    }
}
