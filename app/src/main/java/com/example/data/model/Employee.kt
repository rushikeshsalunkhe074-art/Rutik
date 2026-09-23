package com.example.data.model

data class Employee(
    val id: String,
    val badgeNumber: String,
    val fullName: String,
    val department: String,
    val role: String,
    val clearanceLevel: Int, // 1 to 5
    val photoUri: String = "",
    val embeddingVector: List<Float> = emptyList(), // 128-D centroid embedding
    val enrolledAnglesCount: Int = 5,
    val createdAt: Long = System.currentTimeMillis(),
    val lastVerifiedAt: Long? = null
)

enum class ClearanceLevel(val level: Int, val title: String, val badgeColorHex: Long) {
    LEVEL_1(1, "Public Access", 0xFF64748B),
    LEVEL_2(2, "General Staff", 0xFF0284C7),
    LEVEL_3(3, "Operations", 0xFF10B981),
    LEVEL_4(4, "Restricted Vault", 0xFFF59E0B),
    LEVEL_5(5, "Top Secret (SOC)", 0xFFEF4444);

    companion object {
        fun fromLevel(lvl: Int): ClearanceLevel =
            entries.find { it.level == lvl } ?: LEVEL_1
    }
}

data class CameraFeed(
    val id: String,
    val name: String,
    val zone: String,
    val isLiveSensor: Boolean = false,
    val status: String = "ONLINE",
    val fps: Int = 30,
    val resolution: String = "1080p FHD"
)

enum class ThreatLevel(val label: String, val colorHex: Long) {
    LOW("LOW THREAT", 0xFF10B981),
    MEDIUM("MODERATE", 0xFFFBBF24),
    HIGH("HIGH ALERT", 0xFFFF6B2B),
    CRITICAL("CRITICAL BREACH", 0xFFFF2A4B)
}

enum class AlertStatus(val label: String) {
    INVESTIGATING("Investigating"),
    DISPATCHED("Guard Dispatched"),
    FALSE_ALARM("False Alarm"),
    RESOLVED("Resolved")
}

data class IntruderAlert(
    val id: String,
    val timestamp: Long,
    val cameraId: String,
    val cameraName: String,
    val snapshotUri: String,
    val confidence: Float,
    val distance: Float,
    val consecutiveFrames: Int,
    val threatLevel: ThreatLevel,
    val status: AlertStatus = AlertStatus.INVESTIGATING,
    val geminiDescription: String? = null,
    val guardNotes: String = ""
)

data class AccessLog(
    val id: String,
    val timestamp: Long,
    val personName: String,
    val badgeNumber: String,
    val isKnown: Boolean,
    val cameraId: String,
    val cameraName: String,
    val confidence: Float,
    val distance: Float,
    val isAfterHours: Boolean,
    val notes: String = ""
)

enum class UserRole(val title: String) {
    ADMIN("SOC Administrator"),
    GUARD("Security Officer")
}
