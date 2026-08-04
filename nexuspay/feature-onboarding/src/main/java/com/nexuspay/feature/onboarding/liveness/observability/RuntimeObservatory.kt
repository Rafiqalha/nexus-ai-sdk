package com.nexuspay.feature.onboarding.liveness.observability

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nexusai.sdk.observability.EventSeverity
import id.nexusai.sdk.observability.RuntimeEvent
import id.nexusai.sdk.observability.RuntimeState
import id.nexusai.sdk.observability.RuntimeTelemetry

private val ObsBackground = Color(0xFF1E1E1E)
private val ObsSurface = Color(0xFF252526)
private val ObsBorder = Color(0xFF333333)
private val ObsTextPrimary = Color(0xFFD4D4D4)
private val ObsTextSecondary = Color(0xFF858585)
private val ObsHighlight = Color(0xFF0E639C)
private val ObsSuccess = Color(0xFF4CAF50)
private val ObsWarning = Color(0xFFFFC107)

@Composable
fun RuntimeObservatory(modifier: Modifier = Modifier) {
    val state by RuntimeTelemetry.state.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsBackground)
            .padding(12.dp)
    ) {
        Text(
            text = "RUNTIME OBSERVATORY",
            color = ObsTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { RuntimeSnapshotPanel(state) }
            item { CapabilityPipelinePanel(state.capabilities) }
            item { LiveTimelinePanel(state.timeline) }
            item { SessionInspectorPanel(state) }
            item { RuntimeIdentityPanel(state) }
            item { ExecutionBudgetPanel(state) }
            item { EngineArchitecturePanel() }
            item { EventStreamPanel(state.events) }
        }
    }
}

@Composable
fun ObsPanel(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(ObsSurface)
            .border(1.dp, ObsBorder, RoundedCornerShape(6.dp))
            .padding(12.dp)
    ) {
        Text(
            text = title.uppercase(),
            color = ObsTextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        content()
    }
}

@Composable
fun ObsRow(label: String, value: String, valueColor: Color = ObsTextPrimary) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = ObsTextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        Text(text = value, color = valueColor, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun ObsProgressBar(label: String, valueText: String, progress: Float) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = ObsTextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
            Text(text = valueText, color = ObsTextPrimary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(ObsBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .background(if (progress > 0.8f) ObsWarning else ObsSuccess)
            )
        }
    }
}

@Composable
fun RuntimeSnapshotPanel(state: RuntimeState) {
    ObsPanel(title = "Runtime Snapshot") {
        ObsRow("Status", if (state.sessionActive) "Running" else "Idle", if (state.sessionActive) ObsSuccess else ObsTextSecondary)
        ObsRow("Session", state.activeSessionId ?: "None")
        ObsRow("Capability", state.activeCapability ?: "None")
        ObsRow("Stage", state.capabilityState ?: "None")
        ObsRow("Frames", state.metrics.processedFrames.toString())
        ObsRow("Decision", "Pending")
    }
}

@Composable
fun RuntimeIdentityPanel(state: RuntimeState) {
    ObsPanel(title = "Runtime Identity") {
        ObsRow("Engine", state.identity.engine)
        ObsRow("Version", state.identity.version)
        ObsRow("Build", "Release")
        ObsRow("ABI", state.identity.abi)
        ObsRow("Compiler", state.identity.compiler)
        ObsRow("Allocator", state.identity.allocator)
        ObsRow("Crypto", state.identity.crypto)
        ObsRow("Platform", "Android")
    }
}

@Composable
fun SessionInspectorPanel(state: RuntimeState) {
    ObsPanel(title = "Session Inspector") {
        ObsRow("Session ID", state.activeSessionId ?: "-")
        ObsRow("Current Capability", state.activeCapability ?: "-")
        ObsRow("Current State", if (state.sessionActive) "Running" else "Finished")
        ObsRow("Frame Index", state.metrics.processedFrames.toString())
    }
}

@Composable
fun ExecutionBudgetPanel(state: RuntimeState) {
    ObsPanel(title = "Runtime Resources") {
        // Mocking max limits for visual progress bar representation
        val maxJavaHeap = 64L * 1024 * 1024 // 64MB
        val maxNativeHeap = 128L * 1024 * 1024 // 128MB
        
        val javaMb = state.metrics.javaHeapAllocated / (1024f * 1024f)
        val nativeMb = state.metrics.nativeHeapAllocated / (1024f * 1024f)
        
        ObsProgressBar("Heap", String.format("%.1f MB", javaMb), (state.metrics.javaHeapAllocated.toFloat() / maxJavaHeap).coerceIn(0f, 1f))
        ObsProgressBar("Native Heap", String.format("%.1f MB", nativeMb), (state.metrics.nativeHeapAllocated.toFloat() / maxNativeHeap).coerceIn(0f, 1f))
        ObsRow("Arena", "Stable", ObsSuccess)
        ObsRow("Queue", "${state.metrics.queueDepth} / 64")
    }
    
    Spacer(modifier = Modifier.height(12.dp))
    
    ObsPanel(title = "Runtime Performance") {
        ObsRow("Avg Latency", String.format("%.1f ms", state.metrics.averageLatencyMs))
        ObsRow("P95", String.format("%.1f ms", state.metrics.p95LatencyMs))
        ObsRow("P99", String.format("%.1f ms", state.metrics.p99LatencyMs))
        ObsRow("Processed Frames", state.metrics.processedFrames.toString())
        ObsRow("Dropped Frames", state.metrics.droppedFrames.toString())
    }
}

@Composable
fun EventStreamPanel(events: List<RuntimeEvent>) {
    ObsPanel(title = "Event Stream") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 100.dp, max = 250.dp)
        ) {
            events.takeLast(20).forEach { event ->
                Row(modifier = Modifier.padding(vertical = 1.dp)) {
                    Text(
                        text = event.severity.name.padEnd(5, ' '),
                        color = when(event.severity) {
                            EventSeverity.INFO -> Color(0xFF4EC9B0)
                            EventSeverity.TRACE -> ObsTextSecondary
                            EventSeverity.DEBUG -> Color(0xFF569CD6)
                            EventSeverity.WARN -> ObsWarning
                            EventSeverity.ERROR -> Color(0xFFF44336)
                        },
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = event.message,
                        color = ObsTextPrimary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun CapabilityPipelinePanel(nodes: List<id.nexusai.sdk.observability.CapabilityNode>) {
    ObsPanel(title = "Capability Pipeline") {
        Column {
            nodes.forEachIndexed { index, node ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = node.name, color = ObsTextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    
                    Box(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ObsBorder))
                    }
                    
                    Text(
                        text = node.state, 
                        color = when(node.state) {
                            "✓", "Verified", "ACCEPT" -> ObsSuccess
                            "Running...", "Signing" -> ObsWarning
                            else -> ObsTextSecondary
                        },
                        fontSize = 11.sp, 
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun LiveTimelinePanel(timeline: List<id.nexusai.sdk.observability.TimelineEvent>) {
    ObsPanel(title = "Live Timeline") {
        Column {
            timeline.forEachIndexed { index, event ->
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = String.format("%02d.%03d", event.timestampMs / 1000, event.timestampMs % 1000),
                        color = ObsTextSecondary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.width(50.dp)
                    )
                    
                    Text(
                        text = if (event.isCompleted) "✓ " else "● ",
                        color = if (event.isCompleted) ObsSuccess else ObsWarning,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    
                    Text(
                        text = event.eventName,
                        color = if (event.isCompleted) ObsTextSecondary else ObsTextPrimary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun EngineArchitecturePanel() {
    ObsPanel(title = "Engine Architecture") {
        val layers = listOf("Kotlin", "JNI", "Execution Runtime", "Capability Graph", "Evidence Pipeline", "Decision")
        Column {
            layers.forEachIndexed { index, layer ->
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = layer,
                        color = ObsTextPrimary,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    if (index < layers.size - 1) {
                        Text(
                            text = "  ↓",
                            color = ObsTextSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
