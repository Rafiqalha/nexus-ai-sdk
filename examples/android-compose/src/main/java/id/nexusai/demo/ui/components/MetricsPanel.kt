package id.nexusai.demo.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nexusai.demo.ui.theme.*

/**
 * Technical metrics panel — investors love numbers.
 */
@Composable
fun MetricsPanel(
    latencyMs: Long,
    riskScore: Float,
    pFakeScore: Float,
    cvScore: Float,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NexusSurface.copy(alpha = 0.6f))
            .border(1.dp, NexusBorder, RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "PERFORMANCE METRICS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = NexusPrimary,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MetricItem("Latency", "${latencyMs}ms")
            MetricItem("pFake", if (pFakeScore >= 0) String.format("%.4f", pFakeScore) else "N/A")
            MetricItem("Moiré", if (cvScore >= 0) String.format("%.3f", cvScore) else "N/A")
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            MetricItem("Device", "${Build.MANUFACTURER} ${Build.MODEL}")
            MetricItem("SDK", "v1.0.0")
            MetricItem("Pipeline", "5 Gates")
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = NexusTextPrimary,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = NexusTextSecondary,
            letterSpacing = 0.5.sp
        )
    }
}

/**
 * Evidence card — makes it look like enterprise audit software.
 */
@Composable
fun EvidenceCard(
    evidenceId: String,
    timestamp: String,
    sdkVersion: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NexusSurface.copy(alpha = 0.4f))
            .border(1.dp, NexusBorder.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "TECHNICAL REPORT",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = NexusPrimary.copy(alpha = 0.7f),
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(10.dp))

        EvidenceRow("Evidence ID", evidenceId)
        EvidenceRow("SDK Version", sdkVersion)
        EvidenceRow("Pipeline", "5-Gate Cognitive Defense")
        EvidenceRow("Timestamp", timestamp)
        EvidenceRow("Data Retention", "Zero (wiped)")
    }
}

@Composable
private fun EvidenceRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = NexusTextSecondary
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = NexusTextPrimary,
            fontFamily = FontFamily.Monospace
        )
    }
}
