package com.example.ui.components

import android.view.ViewGroup
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.CameraFeed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CameraViewfinder(
    camera: CameraFeed? = null,
    hasCameraPermission: Boolean,
    isUsingFrontCamera: Boolean = true,
    isLiveFeedForced: Boolean = false,
    onCameraAvailableChanged: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isCameraFailed by remember(isUsingFrontCamera, camera?.id, isLiveFeedForced) {
        mutableStateOf(false)
    }
    var isHardwareCameraBound by remember { mutableStateOf(false) }

    val shouldAttemptLiveCamera = (isLiveFeedForced || camera?.isLiveSensor == true) && hasCameraPermission && !isCameraFailed

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF060A13))) {
        if (shouldAttemptLiveCamera) {
            // Live Hardware Camera via CameraX using TextureView (COMPATIBLE mode)
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        // Use COMPATIBLE mode (TextureView) to prevent BufferQueue abandonment in virtual displays
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }.also { previewView ->
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                val hasBack = try { cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) } catch (_: Exception) { false }
                                val hasFront = try { cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) } catch (_: Exception) { false }

                                val cameraSelector = when {
                                    isUsingFrontCamera && hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                                    !isUsingFrontCamera && hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                                    hasFront -> CameraSelector.DEFAULT_FRONT_CAMERA
                                    hasBack -> CameraSelector.DEFAULT_BACK_CAMERA
                                    else -> null
                                }

                                if (cameraSelector != null) {
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview
                                    )
                                    isHardwareCameraBound = true
                                    onCameraAvailableChanged?.invoke(true)
                                } else {
                                    isCameraFailed = true
                                    isHardwareCameraBound = false
                                    onCameraAvailableChanged?.invoke(false)
                                }
                            } catch (e: Exception) {
                                isCameraFailed = true
                                isHardwareCameraBound = false
                                onCameraAvailableChanged?.invoke(false)
                            }
                        }, androidx.core.content.ContextCompat.getMainExecutor(ctx))
                    }
                },
                onRelease = { previewView ->
                    try {
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(previewView.context)
                        if (cameraProviderFuture.isDone) {
                            cameraProviderFuture.get().unbindAll()
                        }
                    } catch (_: Exception) {}
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // High-fidelity Tactical SOC Simulated CCTV Feed
            SimulatedCctvBackground(
                zoneName = camera?.zone ?: "Sector Biometric Terminal",
                hasPermission = hasCameraPermission,
                isLiveForced = isLiveFeedForced
            )
        }

        // Tactical CCTV Timestamp & Center Reticle
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val crossSize = 18f

            drawLine(Color(0x4400E5FF), Offset(cx - crossSize, cy), Offset(cx + crossSize, cy), 1.5f)
            drawLine(Color(0x4400E5FF), Offset(cx, cy - crossSize), Offset(cx, cy + crossSize), 1.5f)
        }
    }
}

@Composable
private fun SimulatedCctvBackground(
    zoneName: String,
    hasPermission: Boolean,
    isLiveForced: Boolean
) {
    val timeFormatted = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0F1A2E), Color(0xFF060912)),
                    radius = 900f
                )
            )
    ) {
        // Perspective Grid Lines for SOC camera feel
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = size.height / 10f
            for (i in 1..9) {
                val y = i * step
                drawLine(
                    color = Color(0x1500E5FF),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
            }
        }

        // Camera Feed Overlay Label
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .background(Color(0xAA000000))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            val feedType = if (isLiveForced) "ENROLLMENT VIEWPORT" else if (!hasPermission) "OPTICAL STANDBY (NO PERM)" else "CCTV SIMULATOR"
            Text(
                text = "● $feedType [${zoneName.uppercase()}] $timeFormatted",
                color = Color(0xFF00E5FF),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
