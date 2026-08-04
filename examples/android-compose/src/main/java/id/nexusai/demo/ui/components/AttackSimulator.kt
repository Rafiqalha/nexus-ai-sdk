package id.nexusai.demo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nexusai.demo.ui.theme.*

/**
 * Attack Simulator — toggle panel for demo Skenario B (virtual camera)
 * and Skenario C (deepfake replay).
 *
 * Glassmorphism card styling with animated toggles.
 */
@Composable
fun AttackSimulator(
    isVirtualCamera: Boolean,
    onVirtualCameraToggle: (Boolean) -> Unit,
    isDeepfake: Boolean,
    onDeepfakeToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, NexusBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = NexusCardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "⚡",
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Attack Simulator",
                    style = MaterialTheme.typography.titleMedium,
                    color = NexusTextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            Text(
                text = "Simulasikan serangan untuk demo juri",
                style = MaterialTheme.typography.bodySmall,
                color = NexusTextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Skenario B: Virtual Camera Injection
            AttackToggleRow(
                icon = "🎥",
                title = "Virtual Camera (OBS)",
                description = "Simulasi injection via kamera virtual",
                isChecked = isVirtualCamera,
                accentColor = NexusWarning,
                onToggle = {
                    onVirtualCameraToggle(it)
                    if (it) onDeepfakeToggle(false)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Skenario C: Deepfake / Screen Replay
            AttackToggleRow(
                icon = "👤",
                title = "Play Deepfake (Layar)",
                description = "Simulasi replay deepfake dari layar",
                isChecked = isDeepfake,
                accentColor = NexusError,
                onToggle = {
                    onDeepfakeToggle(it)
                    if (it) onVirtualCameraToggle(false)
                }
            )
        }
    }
}

@Composable
private fun AttackToggleRow(
    icon: String,
    title: String,
    description: String,
    isChecked: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    onToggle: (Boolean) -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (isChecked) accentColor.copy(alpha = 0.1f) else NexusSurfaceVariant.copy(alpha = 0.5f),
        animationSpec = tween(300),
        label = "toggleBg"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(text = icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    color = NexusTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = description,
                    color = NexusTextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        Switch(
            checked = isChecked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedTrackColor = accentColor,
                checkedThumbColor = NexusTextPrimary,
                uncheckedTrackColor = NexusSurfaceVariant,
                uncheckedThumbColor = NexusTextSecondary,
                uncheckedBorderColor = NexusBorder
            )
        )
    }
}
