package com.nexuspay.feature.onboarding.liveness.adapters

import id.nexusai.sdk.NexusFrame
import id.nexusai.sdk.NexusVerification
import id.nexusai.sdk.observability.EventSeverity
import id.nexusai.sdk.observability.RuntimeTelemetry
import kotlinx.coroutines.*

enum class FaultScenario {
    NONE,
    CAMERA_DISCONNECT,
    FRAME_STARVATION,
    WORKER_TIMEOUT
}

class DiagnosticsInputAdapter : NexusInputAdapter {
    private var job: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)
    private var currentScenario = FaultScenario.NONE

    fun setScenario(scenario: FaultScenario) {
        this.currentScenario = scenario
        RuntimeTelemetry.logEvent(EventSeverity.INFO, "Diagnostic Scenario Active: ${scenario.name}")
    }

    override fun start(session: NexusVerification.ExecutionSession) {
        job?.cancel()
        job = scope.launch {
            RuntimeTelemetry.logEvent(EventSeverity.INFO, "Adapter attached to runtime stream")
            var frameCount = 0
            
            while (isActive) {
                frameCount++
                
                // Simulate scenario
                when (currentScenario) {
                    FaultScenario.CAMERA_DISCONNECT -> {
                        if (frameCount == 15) {
                            RuntimeTelemetry.logEvent(EventSeverity.WARN, "Simulating camera hardware disconnect")
                            delay(1200) // Wait over 1 second, natural timeout
                            RuntimeTelemetry.logEvent(EventSeverity.INFO, "Camera reconnection successful")
                            currentScenario = FaultScenario.NONE // Recovered
                        }
                    }
                    FaultScenario.FRAME_STARVATION -> {
                        if (frameCount in 20..25) {
                            RuntimeTelemetry.logEvent(EventSeverity.WARN, "Simulating frame starvation (dropped frames from source)")
                            delay(400) // Stuttering input
                        } else if (frameCount > 25) {
                            RuntimeTelemetry.logEvent(EventSeverity.INFO, "Frame starvation resolved")
                            currentScenario = FaultScenario.NONE
                        }
                    }
                    else -> {}
                }

                // Push a mock frame
                val mockData = ByteArray(640 * 480 * 3 / 2) // YUV420 size
                val frame = NexusFrame(
                    data = mockData, 
                    width = 480, 
                    height = 640, 
                    rotationDegrees = 0,
                    timestamp = System.currentTimeMillis(),
                    format = 35
                )
                
                try {
                    session.submit(frame)
                    RuntimeTelemetry.logEvent(EventSeverity.TRACE, "Frame #$frameCount submitted to ExecutionSession")
                } catch (e: Exception) {
                    RuntimeTelemetry.logEvent(EventSeverity.ERROR, "ExecutionSession rejected frame: ${e.message}")
                }
                
                delay(33) // ~30 fps
            }
        }
    }

    override fun stop() {
        job?.cancel()
        RuntimeTelemetry.logEvent(EventSeverity.INFO, "Adapter detached")
    }

    override fun destroy() {
        stop()
    }
}
