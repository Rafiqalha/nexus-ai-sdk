package id.nexusai.demo.camera

import android.content.Context
import android.graphics.ImageFormat
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import id.nexusai.sdk.NexusAI
import java.util.concurrent.Executors

/**
 * CameraX wrapper — provides preview for UI and frame capture for NexusAI SDK.
 *
 * Usage:
 *   1. Call [bindToLifecycle] with a PreviewView and LifecycleOwner
 *   2. Frames are automatically forwarded to NexusAI.setFrameData()
 *   3. Call NexusAI.runCognitiveDefense() when ready to analyze
 */
object NexusCameraManager {

    private const val TAG = "NexusCameraManager"
    private val analysisExecutor = Executors.newSingleThreadExecutor()
    private var cameraProvider: ProcessCameraProvider? = null

    /**
     * Bind CameraX preview + image analysis to the given lifecycle.
     */
    fun bindToLifecycle(
        context: Context,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val provider = cameraProviderFuture.get()
            cameraProvider = provider

            // Preview use case — shows camera feed in the UI
            val preview = Preview.Builder()
                .build()
                .also { it.setSurfaceProvider(previewView.surfaceProvider) }

            // ImageAnalysis use case — captures frames for SDK processing
            val imageAnalysis = ImageAnalysis.Builder()
                .setTargetResolution(android.util.Size(1280, 720))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                .build()

            imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                val plane = imageProxy.planes[0]
                val buffer = plane.buffer
                val data = ByteArray(buffer.remaining())
                buffer.get(data)

                NexusAI.setFrameData(
                    data,
                    imageProxy.width,
                    imageProxy.height,
                    ImageFormat.YUV_420_888
                )

                imageProxy.close()
            }

            // Use front camera for e-KYC face verification
            val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

            // Unbind existing use cases before rebinding
            provider.unbindAll()

            provider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )

            Log.d(TAG, "CameraX bound successfully")

        }, ContextCompat.getMainExecutor(context))
    }

    /**
     * Unbind all camera use cases and release resources.
     */
    fun release() {
        cameraProvider?.unbindAll()
        cameraProvider = null
    }
}
