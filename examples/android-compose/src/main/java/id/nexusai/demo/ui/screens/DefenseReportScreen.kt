package id.nexusai.demo.ui.screens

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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nexusai.demo.ui.theme.*
import id.nexusai.sdk.NexusKYC
import id.nexusai.sdk.NexusResult
import id.nexusai.demo.ui.components.*

/**
 * Defense Report Screen — The 5-Gate Dashboard.
 *
 * This replaces the simple "REAL/FAKE" result with a professional
 * defense pipeline visualization that investors and CTOs will remember.
 */
@Composable
fun DefenseReportScreen(
    result: NexusResult,
    onBackToHome: () -> Unit
) {
    val isAccept = result.decision == NexusResult.Decision.ACCEPT

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NexusDarkBg, NexusDarkBg2, Color(0xFF0D1117))
                )
            )
    ) {
        // Background glow
        val glowColor = if (isAccept) NexusSuccess else NexusError
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-50).dp)
                .alpha(0.15f)
                .blur(100.dp)
                .clip(CircleShape)
                .background(glowColor)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .statusBarsPadding()
        ) {
            Spacer(Modifier.height(16.dp))

            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBackToHome) {
                    Icon(
                        Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = NexusTextSecondary
                    )
                }

                Text(
                    text = "NEXUS DEFENSE REPORT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexusPrimary,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.width(48.dp))
            }

            Spacer(Modifier.height(20.dp))

            // ── Decision Banner ──
            DecisionBanner(
                decision = result.decision.name,
                riskScore = result.riskScore,
                totalLatency = result.latencyMs
            )

            Spacer(Modifier.height(24.dp))

            // ── 5-Gate Dashboard ──
            GateDashboard(
                gates = result.gates,
                animateSequentially = true
            )

            Spacer(Modifier.height(20.dp))

            // ── Metrics Panel ──
            MetricsPanel(
                latencyMs = result.latencyMs,
                riskScore = result.riskScore,
                pFakeScore = result.pFakeScore,
                cvScore = result.cvScore
            )

            Spacer(Modifier.height(16.dp))

            // ── Evidence Card ──
            EvidenceCard(
                evidenceId = result.evidenceId,
                timestamp = result.timestamp,
                sdkVersion = result.sdkVersion
            )

            Spacer(Modifier.height(24.dp))

            // ── Action Buttons ──
            Button(
                onClick = onBackToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NexusPrimary
                )
            ) {
                Icon(
                    Icons.Outlined.Replay,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "New Verification",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}
