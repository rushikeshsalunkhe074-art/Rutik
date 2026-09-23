package com.example.ui.viewmodel

import android.content.Context
import androidx.compose.ui.geometry.Rect
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiThreatReport
import com.example.ai.GeminiVisionService
import com.example.data.model.AccessLog
import com.example.data.model.AlertStatus
import com.example.data.model.CameraFeed
import com.example.data.model.ClearanceLevel
import com.example.data.model.Employee
import com.example.data.model.IntruderAlert
import com.example.data.model.ThreatLevel
import com.example.data.model.UserRole
import com.example.data.repository.SecurityRepository
import com.example.ml.FaceDetection
import com.example.ml.FaceRecognitionEngine
import com.example.ml.FrameAnalysisResult
import com.example.service.AlertNotificationManager
import com.example.service.CsvExportHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

enum class EnrollmentAngle(val step: Int, val title: String, val instruction: String) {
    FRONTAL(1, "Frontal Center", "Look straight directly into the camera"),
    LEFT_PROFILE(2, "Left 30° Profile", "Slowly turn your head 30 degrees to the left"),
    RIGHT_PROFILE(3, "Right 30° Profile", "Slowly turn your head 30 degrees to the right"),
    TILT_UP(4, "Elevated +15°", "Slightly tilt your chin upward"),
    TILT_DOWN(5, "Declined -15°", "Slightly tilt your chin downward")
}

data class EnrollmentWizardState(
    val isActive: Boolean = false,
    val fullName: String = "",
    val badgeNumber: String = "",
    val department: String = "AI Research",
    val role: String = "Research Specialist",
    val clearanceLevel: Int = 3,
    val currentAngleIndex: Int = 0,
    val capturedVectors: List<List<Float>> = emptyList(),
    val isComplete: Boolean = false
)

class SecurityViewModel(
    val repository: SecurityRepository,
    val faceEngine: FaceRecognitionEngine,
    val geminiService: GeminiVisionService,
    val notificationManager: AlertNotificationManager
) : ViewModel() {

    val employees = repository.employees
    val alerts = repository.alerts
    val accessLogs = repository.accessLogs
    val cameras = repository.cameras
    val currentUserRole = repository.currentUserRole
    val isLockdownActive = repository.isLockdownActive

    // Surveillance State
    private val _selectedCamera = MutableStateFlow<CameraFeed?>(null)
    val selectedCamera: StateFlow<CameraFeed?> = _selectedCamera.asStateFlow()

    private val _activeAnalysisResult = MutableStateFlow<FrameAnalysisResult?>(null)
    val activeAnalysisResult: StateFlow<FrameAnalysisResult?> = _activeAnalysisResult.asStateFlow()

    private val _activeAlertBanner = MutableStateFlow<IntruderAlert?>(null)
    val activeAlertBanner: StateFlow<IntruderAlert?> = _activeAlertBanner.asStateFlow()

    private val _isPhotoSpoofSimulationActive = MutableStateFlow(false)
    val isPhotoSpoofSimulationActive: StateFlow<Boolean> = _isPhotoSpoofSimulationActive.asStateFlow()

    // Threshold & Curfew settings
    private val _recognitionThreshold = MutableStateFlow(faceEngine.matchThreshold)
    val recognitionThreshold: StateFlow<Float> = _recognitionThreshold.asStateFlow()

    private val _enforceWorkingHours = MutableStateFlow(faceEngine.enforceWorkingHours)
    val enforceWorkingHours: StateFlow<Boolean> = _enforceWorkingHours.asStateFlow()

    // Filtering
    private val _employeeSearchQuery = MutableStateFlow("")
    val employeeSearchQuery: StateFlow<String> = _employeeSearchQuery.asStateFlow()

    private val _selectedClearanceFilter = MutableStateFlow<Int?>(null)
    val selectedClearanceFilter: StateFlow<Int?> = _selectedClearanceFilter.asStateFlow()

    // Enrollment Wizard
    private val _enrollmentState = MutableStateFlow(EnrollmentWizardState())
    val enrollmentState: StateFlow<EnrollmentWizardState> = _enrollmentState.asStateFlow()

    private val _enrollmentNotification = MutableStateFlow<String?>(null)
    val enrollmentNotification: StateFlow<String?> = _enrollmentNotification.asStateFlow()

    fun dismissEnrollmentNotification() {
        _enrollmentNotification.value = null
    }

    // Gemini Deep Analysis Dialog
    private val _geminiDialogReport = MutableStateFlow<Pair<IntruderAlert, GeminiThreatReport>?>(null)
    val geminiDialogReport: StateFlow<Pair<IntruderAlert, GeminiThreatReport>?> = _geminiDialogReport.asStateFlow()

    private val _isGeminiAnalyzing = MutableStateFlow(false)
    val isGeminiAnalyzing: StateFlow<Boolean> = _isGeminiAnalyzing.asStateFlow()

    // SOC Tactical Advisor Chat
    private val _chatMessages = MutableStateFlow<List<Pair<String, String>>>(
        listOf(
            "model" to "SentinelAI Tactical Advisor active. All camera zones and biometric classification matrices are online. Ask about threat levels, ISO 27001 physical security standards, or threshold tuning."
        )
    )
    val chatMessages: StateFlow<List<Pair<String, String>>> = _chatMessages.asStateFlow()

    private val _isChatGenerating = MutableStateFlow(false)
    val isChatGenerating: StateFlow<Boolean> = _isChatGenerating.asStateFlow()

    private var simulationJob: Job? = null

    init {
        _selectedCamera.value = repository.cameras.value.firstOrNull()
        startLiveFrameSimulation()
    }

    private fun startLiveFrameSimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            var cycleCounter = 0
            while (true) {
                delay(650)
                cycleCounter++

                val currentCam = _selectedCamera.value ?: continue
                val emps = repository.employees.value

                // Generate simulated subject on camera stream
                val observedFaces = mutableListOf<Pair<Rect, List<Float>>>()

                // Every few cycles, alternate between known employee, unknown intruder, or clear frame
                val mode = (cycleCounter / 6) % 3
                when (mode) {
                    0 -> {
                        // Known employee in frame (Dr. Elena Vance or Marcus Brody)
                        val sampleEmp = emps.getOrNull(cycleCounter % emps.size)
                        if (sampleEmp != null) {
                            val jitteredVector = sampleEmp.embeddingVector.map { it + ((Math.random().toFloat() - 0.5f) * 0.04f) }
                            observedFaces.add(Rect(0.25f, 0.20f, 0.75f, 0.75f) to jitteredVector)
                        }
                    }
                    1 -> {
                        // Unknown person (potential intruder)
                        val strangerVector = faceEngine.generateDeterministicEmbedding("unknown_intruder_$cycleCounter")
                        observedFaces.add(Rect(0.30f, 0.22f, 0.70f, 0.72f) to strangerVector)
                    }
                    else -> {
                        // Clear corridor / idle frame
                    }
                }

                val result = faceEngine.analyzeFrame(
                    observedFaces = observedFaces,
                    enrolledEmployees = emps,
                    isPhotoSpoofSimulation = _isPhotoSpoofSimulationActive.value
                )

                _activeAnalysisResult.value = result

                // Handle known verified employee attendance log
                val knownFace = result.faces.find { it.isKnown }
                if (knownFace != null && cycleCounter % 8 == 0) {
                    val log = AccessLog(
                        id = UUID.randomUUID().toString(),
                        timestamp = System.currentTimeMillis(),
                        personName = knownFace.matchedEmployeeName,
                        badgeNumber = knownFace.matchedBadge,
                        isKnown = true,
                        cameraId = currentCam.id,
                        cameraName = currentCam.name,
                        confidence = knownFace.confidence,
                        distance = knownFace.euclideanDistance,
                        isAfterHours = result.isAfterHours,
                        notes = "Biometric facial identification verified (Level ${knownFace.clearanceLevel})"
                    )
                    repository.recordAccessLog(log)
                }

                // Handle intruder detection & 3-consecutive-frame alarm trigger
                if (result.activeAlarmTriggered && result.triggeredIntruderFace != null) {
                    val intruder = result.triggeredIntruderFace
                    val newAlert = IntruderAlert(
                        id = "ALT-${1000 + (Math.random() * 8999).toInt()}",
                        timestamp = System.currentTimeMillis(),
                        cameraId = currentCam.id,
                        cameraName = currentCam.name,
                        snapshotUri = "",
                        confidence = intruder.confidence,
                        distance = intruder.euclideanDistance,
                        consecutiveFrames = intruder.consecutiveUnrecognizedFrames,
                        threatLevel = if (result.isAfterHours || currentCam.zone.contains("Vault")) ThreatLevel.CRITICAL else ThreatLevel.HIGH,
                        status = AlertStatus.INVESTIGATING,
                        geminiDescription = "3 Consecutive Unrecognized Frames detected at ${currentCam.zone}. Euclidean Distance: ${"%.3f".format(intruder.euclideanDistance)}",
                        guardNotes = ""
                    )
                    repository.recordIntruderAlert(newAlert)
                    _activeAlertBanner.value = newAlert

                    // Dispatch Siren + Push + Telegram + Email
                    notificationManager.dispatchIntruderAlert(newAlert)
                }
            }
        }
    }

    fun selectCamera(camera: CameraFeed) {
        _selectedCamera.value = camera
        faceEngine.resetTracking()
    }

    fun dismissAlertBanner() {
        _activeAlertBanner.value = null
        notificationManager.stopSiren()
    }

    fun triggerManualSiren() {
        notificationManager.startSiren()
    }

    fun stopSiren() {
        notificationManager.stopSiren()
    }

    fun togglePhotoSpoofSimulation(enabled: Boolean) {
        _isPhotoSpoofSimulationActive.value = enabled
    }

    fun updateRecognitionThreshold(newThreshold: Float) {
        val clamped = newThreshold.coerceIn(0.30f, 0.70f)
        faceEngine.matchThreshold = clamped
        _recognitionThreshold.value = clamped
    }

    fun toggleEnforceWorkingHours(enabled: Boolean) {
        faceEngine.enforceWorkingHours = enabled
        _enforceWorkingHours.value = enabled
    }

    fun setEmployeeSearchQuery(query: String) {
        _employeeSearchQuery.value = query
    }

    fun setClearanceFilter(level: Int?) {
        _selectedClearanceFilter.value = level
    }

    fun setUserRole(role: UserRole) {
        repository.setUserRole(role)
    }

    fun toggleFacilityLockdown(active: Boolean) {
        repository.toggleFacilityLockdown(active)
        if (active) {
            notificationManager.startSiren()
        } else {
            notificationManager.stopSiren()
        }
    }

    fun updateAlertStatus(alertId: String, newStatus: AlertStatus, guardNotes: String? = null) {
        repository.updateAlertStatus(alertId, newStatus, guardNotes)
        if (_activeAlertBanner.value?.id == alertId) {
            _activeAlertBanner.value = _activeAlertBanner.value?.copy(status = newStatus)
        }
    }

    // Gemini Vision Threat Analysis
    fun runGeminiDeepAnalysis(alert: IntruderAlert) {
        viewModelScope.launch {
            _isGeminiAnalyzing.value = true
            val report = geminiService.analyzeIntruderSnapshot(
                cameraZone = alert.cameraName,
                isAfterHours = faceEngine.isAfterHours(),
                bitmapSnapshot = null
            )
            repository.updateAlertStatus(
                alert.id,
                alert.status,
                "${report.intentAnalysis} (Threat: ${report.threatLevel.label})"
            )
            _geminiDialogReport.value = alert to report
            _isGeminiAnalyzing.value = false
        }
    }

    fun closeGeminiDialog() {
        _geminiDialogReport.value = null
    }

    // SOC Tactical Advisor Chat
    fun sendChatMessage(message: String) {
        if (message.isBlank()) return
        val current = _chatMessages.value
        _chatMessages.value = current + ("user" to message)
        viewModelScope.launch {
            _isChatGenerating.value = true
            val reply = geminiService.sendSocAdvisorMessage(current, message)
            _chatMessages.value = _chatMessages.value + ("model" to reply)
            _isChatGenerating.value = false
        }
    }

    // Enrollment Wizard
    fun startEnrollment() {
        _enrollmentState.value = EnrollmentWizardState(
            isActive = true,
            fullName = "",
            badgeNumber = "SA-${(100 + (Math.random() * 899)).toInt()}",
            department = "AI Research",
            role = "Security Officer",
            clearanceLevel = 3,
            currentAngleIndex = 0,
            capturedVectors = emptyList(),
            isComplete = false
        )
    }

    fun updateEnrollmentFields(name: String, dept: String, role: String, clearance: Int) {
        _enrollmentState.value = _enrollmentState.value.copy(
            fullName = name,
            department = dept,
            role = role,
            clearanceLevel = clearance
        )
    }

    fun captureEnrollmentAngle() {
        val current = _enrollmentState.value
        val angles = EnrollmentAngle.entries
        val angle = angles[current.currentAngleIndex]

        val angleVector = faceEngine.generateDeterministicEmbedding("${current.fullName}_${angle.name}")
        val updatedVectors = current.capturedVectors + listOf(angleVector)

        if (updatedVectors.size >= 5) {
            // Compute centroid across all 5 angles
            val centroid = faceEngine.computeCentroidEmbedding(updatedVectors)
            val newEmp = Employee(
                id = UUID.randomUUID().toString(),
                badgeNumber = current.badgeNumber,
                fullName = current.fullName.ifBlank { "Enrolled Employee" },
                department = current.department,
                role = current.role,
                clearanceLevel = current.clearanceLevel,
                embeddingVector = centroid,
                enrolledAnglesCount = 5
            )
            repository.addEmployee(newEmp)
            _enrollmentState.value = current.copy(
                capturedVectors = updatedVectors,
                isComplete = true
            )
        } else {
            _enrollmentState.value = current.copy(
                currentAngleIndex = current.currentAngleIndex + 1,
                capturedVectors = updatedVectors
            )
        }
    }

    fun cancelEnrollment() {
        _enrollmentState.value = EnrollmentWizardState(isActive = false)
    }

    fun enrollDirectEmployee(
        fullName: String,
        department: String,
        role: String,
        clearanceLevel: Int,
        photoUri: String? = null,
        capturedVectors: List<List<Float>> = emptyList()
    ): Boolean {
        val trimmed = fullName.trim()
        if (trimmed.isBlank()) return false
        val badge = "SA-${(100 + (Math.random() * 899)).toInt()}"
        val embedding = if (capturedVectors.isNotEmpty()) {
            faceEngine.computeCentroidEmbedding(capturedVectors)
        } else {
            faceEngine.generateDeterministicEmbedding("${trimmed}_${badge}")
        }

        val newEmp = Employee(
            id = UUID.randomUUID().toString(),
            badgeNumber = badge,
            fullName = trimmed,
            department = department.ifBlank { "Corporate Security" },
            role = role.ifBlank { "Specialist" },
            clearanceLevel = clearanceLevel,
            embeddingVector = embedding,
            enrolledAnglesCount = maxOf(1, capturedVectors.size),
            photoUri = photoUri ?: ""
        )
        repository.addEmployee(newEmp)
        _enrollmentNotification.value = "Enrolled ${newEmp.fullName} (${newEmp.badgeNumber}) into Level $clearanceLevel Directory"
        _enrollmentState.value = EnrollmentWizardState(isActive = false)
        return true
    }

    fun bulkImport100Employees() {
        repository.bulkImportDemoEmployees(90)
    }

    fun deleteEmployee(id: String) {
        repository.deleteEmployee(id)
    }

    fun exportEmployeesCsv(context: Context) {
        val file = CsvExportHelper.exportEmployeesToCsv(context, repository.employees.value)
        CsvExportHelper.shareCsvFile(context, file, "SentinelAI Personnel Directory")
    }

    fun exportIncidentLogsCsv(context: Context) {
        val file = CsvExportHelper.exportIncidentLogsToCsv(
            context,
            repository.alerts.value,
            repository.accessLogs.value
        )
        CsvExportHelper.shareCsvFile(context, file, "SentinelAI Security Logs & Intruder Incidents")
    }
}
