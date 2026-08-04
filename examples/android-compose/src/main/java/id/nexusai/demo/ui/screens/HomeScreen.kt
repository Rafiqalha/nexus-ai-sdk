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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nexusai.demo.ui.theme.*

/**
 * HomeScreen — Premium welcome screen with 3 scenario cards
 * matching Lampiran A of the WRECK-IT 7.0 proposal.
 */
@Composable
fun HomeScreen(
    onScenarioSelected: (String) -> Unit,
    onInspectorClick: () -> Unit = {}
) {
    // Glow pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "glowAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NexusDarkBg, NexusDarkBg2, Color(0xFF0D1117))
                )
            )
    ) {
        // Subtle cyan glow orb behind logo
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.TopCenter)
                .offset(y = 40.dp)
                .alpha(glowAlpha * 0.3f)
                .blur(80.dp)
                .clip(CircleShape)
                .background(NexusPrimary)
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

            // ── Logo Section ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Spacer(modifier = Modifier.width(48.dp)) // Balance
                
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = "NexusAI Logo",
                    tint = NexusPrimary,
                    modifier = Modifier.size(56.dp)
                )

                IconButton(onClick = onInspectorClick) {
                    Icon(
                        imageVector = Icons.Outlined.Analytics,
                        contentDescription = "SDK Inspector",
                        tint = NexusTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "NEXUS",
                fontFamily = PlayfairDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = NexusTextPrimary,
                letterSpacing = 8.sp
            )

            Text(
                text = "Cognitive Defense Engine",
                fontFamily = PlayfairDisplay,
                fontSize = 14.sp,
                color = NexusPrimary,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "On-Device e-KYC Security SDK v1.0",
                fontSize = 12.sp,
                color = NexusTextSecondary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Section Header ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(NexusBorder)
                )
                Text(
                    text = "  DEMO SKENARIO  ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexusTextSecondary,
                    letterSpacing = 2.sp
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(NexusBorder)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Scenario A — Happy Path ──
            ScenarioCard(
                icon = Icons.Outlined.VerifiedUser,
                title = "Verifikasi Wajah Asli",
                subtitle = "SKENARIO A — HAPPY PATH",
                description = "Kamera fisik menangkap wajah developer secara langsung. Semua 5 gate dilalui.",
                expectedResult = "Status 200 • pFake < 0.10",
                accentColor = ScenarioAColor,
                gradientStart = Color(0xFF064E3B),
                onClick = { onScenarioSelected("A") }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // ── Scenario B — Injection Attack ──
            ScenarioCard(
                icon = Icons.Outlined.Videocam,
                title = "Injection Attack",
                subtitle = "SKENARIO B — PALING IMPRESIF",
                description = "Virtual camera dideteksi di level hardware. Model AI tidak perlu dijalankan.",
                expectedResult = "Status 403 • Blocked < 4ms",
                accentColor = ScenarioBColor,
                gradientStart = NexusWarningDim,
                isFeatured = true,
                onClick = { onScenarioSelected("B") }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // ── Scenario C — Deepfake Replay ──
            ScenarioCard(
                icon = Icons.Outlined.ScreenSearchDesktop,
                title = "Deepfake Screen Replay",
                subtitle = "SKENARIO C — COGNITIVE GATE",
                description = "Video deepfake diputar dari layar. Moiré DFT mendeteksi pola frekuensi anomali.",
                expectedResult = "Status 406 • moireScore > 0.60",
                accentColor = ScenarioCColor,
                gradientStart = NexusErrorDim,
                onClick = { onScenarioSelected("C") }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Engine Status ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(NexusSurface.copy(alpha = 0.6f))
                    .border(1.dp, NexusBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(NexusSuccess)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Engine Ready",
                        fontSize = 13.sp,
                        color = NexusSuccess,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = "5-Gate Defense • C++17",
                    fontSize = 11.sp,
                    color = NexusTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Branding Footer ──
            Text(
                text = "WRECK-IT 7.0 • Nexus Team",
                fontSize = 11.sp,
                color = NexusTextSecondary.copy(alpha = 0.5f),
                letterSpacing = 1.sp
            )
            Text(
                text = "UIN Maulana Malik Ibrahim Malang",
                fontSize = 10.sp,
                color = NexusTextSecondary.copy(alpha = 0.4f)
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ScenarioCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    description: String,
    expectedResult: String,
    accentColor: Color,
    gradientStart: Color,
    isFeatured: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = if (isFeatured) 1.5.dp else 1.dp,
                color = if (isFeatured) accentColor.copy(alpha = 0.5f) else NexusBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        shape = RoundedCornerShape(18.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(gradientStart.copy(alpha = 0.5f), NexusSurface)
                    )
                )
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = title,
                                fontFamily = PlayfairDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = NexusTextPrimary
                            )
                            Text(
                                text = subtitle,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = "Go",
                        tint = NexusTextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = NexusTextSecondary,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NexusDarkBg.copy(alpha = 0.6f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Terminal,
                        contentDescription = null,
                        tint = accentColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = expectedResult,
                        fontSize = 12.sp,
                        color = accentColor,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Featured badge
                if (isFeatured) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Star,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Direkomendasikan untuk demo juri",
                            fontSize = 10.sp,
                            color = accentColor,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
