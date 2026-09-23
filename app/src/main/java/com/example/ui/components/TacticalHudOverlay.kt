package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClearanceLevel
import com.example.ml.FaceDetection
import com.example.ml.FrameAnalysisResult
import com.example.ui.theme.SocError
import com.example.ui.theme.SocPrimary
import com.example.ui.theme.SocSecondary
import com.example.ui.theme.SocTertiary

@Composable
fun TacticalHudOverlay(
    analysisResult: FrameAnalysisResult?,
    threshold: Float,
    isSpoofActive: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hud_anim")

    // Scanning scanline animation
    val scanlineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanline"
    )

    // Pulsing box border for alarm
    val alertPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("tactical_hud_overlay")
    ) {
        val width = maxWidth
        val height = maxHeight

        // Animated Tactical Scanning Laser
        Canvas(modifier = Modifier.fillMaxSize()) {
            val yPos = size.height * scanlineY
            drawLine(
                color = if (analysisResult?.activeAlarmTriggered == true) SocError.copy(alpha = 0.5f) else SocPrimary.copy(alpha = 0.35f),
                start = Offset(0f, yPos),
                end = Offset(size.width, yPos),
                strokeWidth = 2.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 10f), 0f)
            )
        }

        // Bounding Boxes for detected faces
        analysisResult?.faces?.forEach { face ->
            val boxLeft = width * face.boundingBox.left
            val boxTop = height * face.boundingBox.top
            val boxWidth = width * face.boundingBox.width
            val boxHeight = height * face.boundingBox.height

            val color = when {
                !face.isLiveHuman -> SocTertiary
                face.isKnown -> SocSecondary
                else -> SocError
            }

            Box(
                modifier = Modifier
                    .offset(x = boxLeft, y = boxTop)
                    .size(width = boxWidth, height = boxHeight)
                    .border(
                        width = 2.dp,
                        color = color.copy(alpha = if (!face.isKnown) alertPulse else 0.9f),
                        shape = RoundedCornerShape(4.dp)
                    )
            ) {
                // Tactical Corner brackets
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bracketLen = 22f
                    val stroke = 3.5f

                    // Top-Left
                    drawLine(color, Offset(0f, 0f), Offset(bracketLen, 0f), stroke)
                    drawLine(color, Offset(0f, 0f), Offset(0f, bracketLen), stroke)

                    // Top-Right
                    drawLine(color, Offset(size.width, 0f), Offset(size.width - bracketLen, 0f), stroke)
                    drawLine(color, Offset(size.width, 0f), Offset(size.width, bracketLen), stroke)

                    // Bottom-Left
                    drawLine(color, Offset(0f, size.height), Offset(bracketLen, size.height), stroke)
                    drawLine(color, Offset(0f, size.height), Offset(0f, size.height - bracketLen), stroke)

                    // Bottom-Right
                    drawLine(color, Offset(size.width, size.height), Offset(size.width - bracketLen, size.height), stroke)
                    drawLine(color, Offset(size.width, size.height), Offset(size.width, size.height - bracketLen), stroke)
                }

                // Top Badge Tag (Identity / Alert)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(y = (-28).dp)
                        .background(color.copy(alpha = 0.92f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (face.isKnown) Icons.Default.Security else Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (face.isKnown) face.matchedEmployeeName else if (!face.isLiveHuman) "PHOTO SPOOF" else "UNKNOWN INTRUDER",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                // Bottom Telemetry Tag (Distance, Confidence, EAR)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(y = 26.dp)
                        .background(Color(0xCC0A0F1D), RoundedCornerShape(4.dp))
                        .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Column {
                        Text(
                            text = if (face.isKnown) {
                                "ID: ${face.matchedBadge} • Conf: ${(face.confidence * 100).toInt()}% • Dist: ${"%.3f".format(face.euclideanDistance)}"
                            } else if (!face.isLiveHuman) {
                                "REJECT: Static 2D Texture • EAR: ${"%.2f".format(face.earValue)}"
                            } else {
                                "Frames: ${face.consecutiveUnrecognizedFrames}/3 • Dist: ${"%.3f".format(face.euclideanDistance)} [>${"%.2f".format(threshold)}]"
                            },
                            color = color,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "EAR: ${"%.2f".format(face.earValue)} (Liveness: ${(face.livenessScore * 100).toInt()}%)",
                            color = Color(0xFF94A3B8),
                            fontSize = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        // Top-Right Telemetry Panel
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .background(Color(0xBB080E1C), RoundedCornerShape(6.dp))
                .border(1.dp, Color(0xFF1E2D45), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "FPS: 30 • LATENCY: ${analysisResult?.processingTimeMs ?: 12}ms",
                    color = SocPrimary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "DISTANCE THRESHOLD: ${"%.2f".format(threshold)}",
                    color = Color(0xFF94A3B8),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace
                )
                if (analysisResult?.isAfterHours == true) {
                    Text(
                        text = "AFTER-HOURS LOCKDOWN ACTIVE",
                        color = SocTertiary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isSpoofActive) {
                    Text(
                        text = "SPOOF SIMULATOR: 2D PHOTO MODE",
                        color = Color(0xFFFF5252),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
