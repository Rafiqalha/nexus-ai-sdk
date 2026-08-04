package id.nexusai.demo.ui.screens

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

/**
 * SDK Inspector — shows SDK metadata to prove it's a real, professional SDK.
 *
 * First 5 seconds of seeing this screen, people believe this is enterprise-grade.
 */
@Composable
fun InspectorScreen(
    onBack: () -> Unit
) {
    val sdkInfo = remember { NexusKYC.getSDKInfo() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NexusDarkBg, NexusDarkBg2, Color(0xFF0D1117))
                )
            )
    ) {
        // Subtle glow
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-30).dp)
                .alpha(0.1f)
                .blur(80.dp)
                .clip(CircleShape)
                .background(NexusPrimary)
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = NexusTextSecondary
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "SDK INSPECTOR",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = NexusPrimary,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "NexusAI Runtime Status",
                        fontSize = 11.sp,
                        color = NexusTextSecondary
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // SDK Identity Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                NexusPrimary.copy(alpha = 0.08f),
                                NexusSurface.copy(alpha = 0.6f)
                            )
                        )
                    )
                    .border(1.dp, NexusPrimary.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = NexusPrimary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "NEXUS",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexusTextPrimary,
                    letterSpacing = 6.sp
                )
                Text(
                    text = "Cognitive Defense Engine",
                    fontSize = 12.sp,
                    color = NexusPrimary,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(4.dp))

                // Status indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NexusSuccess.copy(alpha = 0.1f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NexusSuccess)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "All Systems Operational",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = NexusSuccess
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Info Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NexusSurface.copy(alpha = 0.5f))
                    .border(1.dp, NexusBorder, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "RUNTIME CONFIGURATION",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexusPrimary.copy(alpha = 0.7f),
                    letterSpacing = 2.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                sdkInfo.forEach { (key, value) ->
                    InspectorRow(
                        label = key,
                        value = value,
                        isConnected = value == "Connected" || value == "Ready" || value.startsWith("Release")
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Architecture note
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NexusSurface.copy(alpha = 0.3f))
                    .border(1.dp, NexusBorder.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "ARCHITECTURE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = NexusPrimary.copy(alpha = 0.7f),
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(8.dp))

                ArchRow("Core Language", "C++17 Native")
                ArchRow("AI Runtime", "ONNX / TorchScript")
                ArchRow("Crypto", "Ed25519 (Libsodium)")
                ArchRow("CV Engine", "OpenCV DFT")
                ArchRow("Memory", "Zero-Retention Wipe")
                ArchRow("Data Transmission", "None (on-device)")
                ArchRow("Compliance", "UU PDP, POJK 21/2023")
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun InspectorRow(label: String, value: String, isConnected: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = NexusTextSecondary
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isConnected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(NexusSuccess)
                )
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = if (isConnected) NexusSuccess else NexusTextPrimary,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun ArchRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = NexusTextSecondary)
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = NexusTextPrimary,
            fontFamily = FontFamily.Monospace
        )
    }
}
