package com.example.ml

import androidx.compose.ui.geometry.Rect

data class FaceDetection(
    val id: String,
    val boundingBox: Rect, // Normalized coordinates (0..1)
    val embedding: List<Float>, // 128-D vector
    val isKnown: Boolean,
    val matchedEmployeeId: String? = null,
    val matchedEmployeeName: String = "UNKNOWN SUBJECT",
    val matchedBadge: String = "UNREGISTERED",
    val clearanceLevel: Int = 0,
    val confidence: Float = 0f,
    val euclideanDistance: Float = 1.0f,
    val livenessScore: Float = 0.95f,
    val isLiveHuman: Boolean = true,
    val consecutiveUnrecognizedFrames: Int = 1,
    val earValue: Float = 0.28f // Eye Aspect Ratio
)

data class FrameAnalysisResult(
    val faces: List<FaceDetection>,
    val processingTimeMs: Long,
    val isAfterHours: Boolean,
    val activeAlarmTriggered: Boolean,
    val triggeredIntruderFace: FaceDetection? = null,
    val cooldownRemainingSec: Int = 0
)
