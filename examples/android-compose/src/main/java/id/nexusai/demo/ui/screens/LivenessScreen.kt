package id.nexusai.demo.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import id.nexusai.demo.camera.NexusCameraManager
import id.nexusai.demo.ui.components.FaceOverlay
import id.nexusai.demo.ui.theme.*
import id.nexusai.sdk.NexusResult
import id.nexusai.sdk.NexusVerification
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ScanScreen — Clean full-screen camera with face overlay and gate pipeline.
 * No clutter. One action: scan. Auto-navigates to ResultScreen on completion.
 */
@Composable
fun ScanScreen(
    scenario: String,
    onBack: () -> Unit,
    onResult: (NexusResult) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var isProcessing by remember { mutableStateOf(false) }
    var currentGate by remember { mutableStateOf(-1) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> hasCameraPermission = isGranted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Scenario info
    val scenarioInfo = when (scenario) {
        "B" -> Triple("Injection Attack", ScenarioBColor, "Virtual camera injection akan terdeteksi di Gate 1 (HAL)")
        "C" -> Triple("Deepfake Replay", ScenarioCColor, "Arahkan kamera ke layar yang memutar video deepfake")
        else -> Triple("Verifikasi Wajah", ScenarioAColor, "Posisikan wajah Anda dalam area oval di kamera")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexusDarkBg)
    ) {
        if (hasCameraPermission) {
            // ── Camera Preview (full screen) ──
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).also { previewView ->
                        previewView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        NexusCameraManager.bindToLifecycle(ctx, lifecycleOwner, previewView)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // ── Face Overlay ──
            FaceOverlay(
                isScanning = isProcessing,
                resultColor = if (isProcessing) scenarioInfo.second else null
            )
        } else {
            // ── Permission Request ──
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    tint = NexusTextSecondary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Izin Kamera Diperlukan",
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = NexusTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "NexusAI membutuhkan akses kamera\nuntuk verifikasi e-KYC",
                    fontSize = 14.sp,
                    color = NexusTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = NexusPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.CameraAlt, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Berikan Izin", color = NexusDarkBg, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ── Top Bar (over camera) ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xCC06080F), Color.Transparent)
                    )
                )
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    tint = NexusTextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Skenario ${scenario}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = scenarioInfo.second,
                    letterSpacing = 1.sp
                )
                Text(
                    text = scenarioInfo.first,
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = NexusTextPrimary
                )
            }
        }

        // ── Bottom Section ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xE606080F))
                    )
                )
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // ── 5-Gate Mini Pipeline ──
            AnimatedVisibility(visible = isProcessing) {
                GateMiniPipeline(currentGate = currentGate)
            }

            if (isProcessing) {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // ── Instruction Text ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(NexusSurface.copy(alpha = 0.8f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = scenarioInfo.second.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = scenarioInfo.third,
                    fontSize = 12.sp,
                    color = NexusTextSecondary,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Scan Button ──
            Button(
                onClick = {
                    isProcessing = true
                    currentGate = 0

                    coroutineScope.launch(Dispatchers.IO) {
                        // Simulate gate progression for visual feedback
                        for (gate in 0..4) {
                            withContext(Dispatchers.Main) { currentGate = gate }
                            kotlinx.coroutines.delay(if (gate == 3) 100L else 50L)
                        }

                        val engineResult = NexusVerification.verify(
                            activity = context as androidx.activity.ComponentActivity,
                            apiKey = "nx_demo_key_12345"
                        )

                        withContext(Dispatchers.Main) {
                            isProcessing = false
                            currentGate = -1
                            onResult(engineResult)
                        }
                    }
                },
                enabled = !isProcessing && hasCameraPermission,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = scenarioInfo.second,
                    disabledContainerColor = NexusSurfaceVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = NexusDarkBg,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Memproses Pipeline...",
                        color = NexusDarkBg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = NexusDarkBg,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "MULAI VERIFIKASI",
                        color = NexusDarkBg,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun GateMiniPipeline(currentGate: Int) {
    val gates = listOf("DRM", "HAL", "CV", "AI", "WIPE")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(NexusSurface.copy(alpha = 0.9f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        gates.forEachIndexed { index, name ->
            val isPassed = index < currentGate
            val isCurrent = index == currentGate
            val isWaiting = index > currentGate

            val dotColor = when {
                isPassed -> NexusSuccess
                isCurrent -> NexusWarning
                else -> NexusTextSecondary.copy(alpha = 0.3f)
            }

            if (index > 0) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(2.dp)
                        .background(if (isPassed) NexusSuccess.copy(alpha = 0.5f) else NexusBorder)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = name,
                    fontSize = 9.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    color = if (isCurrent) NexusWarning else NexusTextSecondary
                )
            }
        }
    }
}
