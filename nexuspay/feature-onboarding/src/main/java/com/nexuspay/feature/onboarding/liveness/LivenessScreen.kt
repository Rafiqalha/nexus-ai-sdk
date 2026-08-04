package com.nexuspay.feature.onboarding.liveness

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.nexuspay.feature.onboarding.liveness.observability.RuntimeObservatory
import id.nexusai.sdk.NexusConfig
import id.nexusai.sdk.NexusResult
import id.nexusai.sdk.NexusVerification
import id.nexusai.sdk.SessionState
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.delay

@Composable
fun LivenessScreen(
    executionProfile: id.nexusai.sdk.ExecutionProfile = id.nexusai.sdk.ExecutionProfile.IDENTITY_PROOFING,
    onSuccess: (NexusResult) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    
    var verificationResult by remember { mutableStateOf<NexusResult?>(null) }
    var sessionKey by remember { mutableStateOf(0) }
    var showEvidenceExplorer by remember { mutableStateOf(false) }
    
    // Nexus Execution Session
    val session = remember(sessionKey) {
        NexusVerification.createSession(NexusConfig(
            profile = executionProfile,
            apiKey = "nx_demo_key_12345"
        ))
    }
    
    val sessionState by session.state.collectAsState()
    
    // Camera Controller
    val cameraController = remember {
        NexusCameraController(context, lifecycleOwner)
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> hasCameraPermission = isGranted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    
    DisposableEffect(sessionKey) {
        onDispose {
            cameraController.stop()
            session.release()
        }
    }

    DisposableEffect(cameraController) {
        onDispose {
            cameraController.destroy()
        }
    }

    LaunchedEffect(sessionState) {
        if (sessionState == SessionState.FACE_DETECTED) {
            // Tahan posisi wajah (Passive Liveness)
            delay(1500)
            // Jika wajah masih terdeteksi, trigger verifikasi
            if (session.state.value == SessionState.FACE_DETECTED) {
                coroutineScope.launch {
                    try {
                        val result = session.verify(context as androidx.activity.ComponentActivity)
                        verificationResult = result
                    } catch (e: kotlinx.coroutines.CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Toast.makeText(context, "Terjadi Kesalahan: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    var previewView by remember { mutableStateOf<PreviewView?>(null) }
    
    LaunchedEffect(sessionKey, previewView) {
        previewView?.let { view ->
            cameraController.startCamera(view, session)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.fillMaxWidth().weight(0.4f)) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                previewView = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    val isProcessing = sessionState == SessionState.ANALYZING || sessionState == SessionState.INITIALIZING
                    
                    FaceOverlay(isProcessing = isProcessing)
                    
                    // UI State Display
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val statusText = when (sessionState) {
                            SessionState.IDLE, SessionState.WAITING_FOR_FACE -> "Arahkan wajah ke dalam area oval"
                            SessionState.FACE_DETECTED -> "Mohon tahan posisi wajah Anda..."
                            SessionState.INITIALIZING, SessionState.ANALYZING, SessionState.LIVENESS_RUNNING -> "Menganalisis keamanan wajah..."
                            SessionState.ACCEPTED -> "Verifikasi Sukses"
                            SessionState.REJECTED -> "Wajah Ditolak"
                            SessionState.ERROR -> "Terjadi Kesalahan"
                        }

                        Text(
                            text = statusText,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (isProcessing || sessionState == SessionState.FACE_DETECTED) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(36.dp))
                        } else {
                            Spacer(modifier = Modifier.height(36.dp))
                        }
                    }
                }
                
                Box(modifier = Modifier.fillMaxWidth().weight(0.6f)) {
                    RuntimeObservatory()
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Izin Kamera Diperlukan", color = Color.White)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text("Berikan Izin")
                }
            }
        }
        
        // Back Button
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        ) {
            Text("Back", color = Color.White)
        }
        
        verificationResult?.let { result ->
            if (result.decision != NexusResult.Decision.ACCEPT) {
                // Re-run loop automatically to restart stream if rejected
                LaunchedEffect(result) {
                    delay(3000)
                    verificationResult = null
                    sessionKey++
                }
            } else {
                // Automatically proceed to the Evidence Explorer after showing the observatory result
                LaunchedEffect(result) {
                    delay(2500) // Tahan sebentar agar CTO bisa melihat "ACCEPT" dan timeline-nya selesai
                    showEvidenceExplorer = true
                }
            }
        }
    }
    
    if (showEvidenceExplorer && verificationResult != null) {
        EvidenceExplorer(
            result = verificationResult!!,
            onContinue = { onSuccess(verificationResult!!) }
        )
    }
}

