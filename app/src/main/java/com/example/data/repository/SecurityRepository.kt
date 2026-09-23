package com.example.data.repository

import com.example.data.model.AccessLog
import com.example.data.model.AlertStatus
import com.example.data.model.CameraFeed
import com.example.data.model.Employee
import com.example.data.model.IntruderAlert
import com.example.data.model.ThreatLevel
import com.example.data.model.UserRole
import com.example.ml.FaceRecognitionEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class SecurityRepository(private val faceEngine: FaceRecognitionEngine) {

    private val _employees = MutableStateFlow<List<Employee>>(emptyList())
    val employees: StateFlow<List<Employee>> = _employees.asStateFlow()

    private val _alerts = MutableStateFlow<List<IntruderAlert>>(emptyList())
    val alerts: StateFlow<List<IntruderAlert>> = _alerts.asStateFlow()

    private val _accessLogs = MutableStateFlow<List<AccessLog>>(emptyList())
    val accessLogs: StateFlow<List<AccessLog>> = _accessLogs.asStateFlow()

    private val _cameras = MutableStateFlow<List<CameraFeed>>(emptyList())
    val cameras: StateFlow<List<CameraFeed>> = _cameras.asStateFlow()

    private val _currentUserRole = MutableStateFlow(UserRole.ADMIN)
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _isLockdownActive = MutableStateFlow(false)
    val isLockdownActive: StateFlow<Boolean> = _isLockdownActive.asStateFlow()

    init {
        initializeCameras()
        initializeDemoEmployees()
        initializeDemoAlerts()
        initializeDemoAccessLogs()
    }

    private fun initializeCameras() {
        _cameras.value = listOf(
            CameraFeed(
                id = "CAM-01-LOBBY",
                name = "Gate Alpha - Main Turnstiles",
                zone = "Zone 1 - Main Lobby",
                isLiveSensor = true,
                status = "ONLINE",
                fps = 30,
                resolution = "1080p FHD"
            ),
            CameraFeed(
                id = "CAM-02-VAULT",
                name = "Vault Corridor - Server Room",
                zone = "Zone 2 - High Security Vault",
                isLiveSensor = false,
                status = "ONLINE",
                fps = 30,
                resolution = "4K UHD"
            ),
            CameraFeed(
                id = "CAM-03-RND",
                name = "R&D Lab 4 - Biometric Wing",
                zone = "Zone 3 - Research & Development",
                isLiveSensor = false,
                status = "ONLINE",
                fps = 25,
                resolution = "1080p FHD"
            ),
            CameraFeed(
                id = "CAM-04-EXEC",
                name = "Executive Suite - Floor 12",
                zone = "Zone 4 - Executive Wing",
                isLiveSensor = false,
                status = "ONLINE",
                fps = 30,
                resolution = "1080p FHD"
            )
        )
    }

    private fun initializeDemoEmployees() {
        val demoStaff = listOf(
            Employee(
                id = "EMP-001",
                badgeNumber = "SA-901",
                fullName = "Dr. Elena Vance",
                department = "AI Research",
                role = "Principal Scientist",
                clearanceLevel = 5,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Elena_Vance_SA901")
            ),
            Employee(
                id = "EMP-002",
                badgeNumber = "SA-102",
                fullName = "Marcus Brody",
                department = "Corporate Security",
                role = "Chief Security Officer",
                clearanceLevel = 5,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Marcus_Brody_SA102")
            ),
            Employee(
                id = "EMP-003",
                badgeNumber = "SA-441",
                fullName = "Sarah Jenkins",
                department = "Cloud Infrastructure",
                role = "Lead DevOps Engineer",
                clearanceLevel = 4,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Sarah_Jenkins_SA441")
            ),
            Employee(
                id = "EMP-004",
                badgeNumber = "SA-312",
                fullName = "David Chen",
                department = "Hardware Engineering",
                role = "Senior Architect",
                clearanceLevel = 3,
                embeddingVector = faceEngine.generateDeterministicEmbedding("David_Chen_SA312")
            ),
            Employee(
                id = "EMP-005",
                badgeNumber = "SA-205",
                fullName = "Aisha Al-Mansoor",
                department = "Cyber Defense",
                role = "Threat Hunter",
                clearanceLevel = 4,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Aisha_Mansoor_SA205")
            ),
            Employee(
                id = "EMP-006",
                badgeNumber = "SA-619",
                fullName = "Robert Kowalski",
                department = "Facilities & Operations",
                role = "Operations Manager",
                clearanceLevel = 3,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Robert_Kowalski_SA619")
            ),
            Employee(
                id = "EMP-007",
                badgeNumber = "SA-118",
                fullName = "Priya Sharma",
                department = "SOC Surveillance",
                role = "Lead Controller",
                clearanceLevel = 4,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Priya_Sharma_SA118")
            ),
            Employee(
                id = "EMP-008",
                badgeNumber = "SA-004",
                fullName = "Carlos Rodriguez",
                department = "Executive Board",
                role = "Managing Director",
                clearanceLevel = 5,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Carlos_Rodriguez_SA004")
            ),
            Employee(
                id = "EMP-009",
                badgeNumber = "SA-520",
                fullName = "Emily Watson",
                department = "Human Resources",
                role = "Compliance Director",
                clearanceLevel = 2,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Emily_Watson_SA520")
            ),
            Employee(
                id = "EMP-010",
                badgeNumber = "SA-109",
                fullName = "Liam O'Connor",
                department = "Corporate Security",
                role = "Patrol Officer",
                clearanceLevel = 2,
                embeddingVector = faceEngine.generateDeterministicEmbedding("Liam_OConnor_SA109")
            )
        )
        _employees.value = demoStaff
    }

    private fun initializeDemoAlerts() {
        val now = System.currentTimeMillis()
        val oneHour = 3_600_000L
        _alerts.value = listOf(
            IntruderAlert(
                id = "ALT-8842",
                timestamp = now - (oneHour * 2),
                cameraId = "CAM-02-VAULT",
                cameraName = "Vault Corridor - Server Room",
                snapshotUri = "",
                confidence = 0.89f,
                distance = 0.74f,
                consecutiveFrames = 4,
                threatLevel = ThreatLevel.CRITICAL,
                status = AlertStatus.INVESTIGATING,
                geminiDescription = "Gemini Vision: Adult subject wearing hooded sweatshirt and surgical mask detected attempting manual access at server room airlock. Distance: 0.74 (Threshold: 0.50). High intrusion risk.",
                guardNotes = "Guard team dispatched to Vault Level B."
            ),
            IntruderAlert(
                id = "ALT-8839",
                timestamp = now - (oneHour * 5),
                cameraId = "CAM-03-RND",
                cameraName = "R&D Lab 4 - Biometric Wing",
                snapshotUri = "",
                confidence = 0.81f,
                distance = 0.68f,
                consecutiveFrames = 3,
                threatLevel = ThreatLevel.HIGH,
                status = AlertStatus.DISPATCHED,
                geminiDescription = "Gemini Vision: Unrecognized visitor lingering near Quantum Prototype display without security escort badge.",
                guardNotes = "Officer Liam O'Connor intercepted subject; verified as external vendor courier. Escorted to reception."
            ),
            IntruderAlert(
                id = "ALT-8821",
                timestamp = now - (oneHour * 18),
                cameraId = "CAM-01-LOBBY",
                cameraName = "Gate Alpha - Main Turnstiles",
                snapshotUri = "",
                confidence = 0.62f,
                distance = 0.54f,
                consecutiveFrames = 3,
                threatLevel = ThreatLevel.LOW,
                status = AlertStatus.FALSE_ALARM,
                geminiDescription = "Gemini Vision: Transient detection caused by rapid glare on turnstile glass; face cleared within 2 frames.",
                guardNotes = "Marked as false alarm after video playback review."
            )
        )
    }

    private fun initializeDemoAccessLogs() {
        val now = System.currentTimeMillis()
        val halfHour = 1_800_000L
        _accessLogs.value = listOf(
            AccessLog(
                id = UUID.randomUUID().toString(),
                timestamp = now - (halfHour * 1),
                personName = "Dr. Elena Vance",
                badgeNumber = "SA-901",
                isKnown = true,
                cameraId = "CAM-01-LOBBY",
                cameraName = "Gate Alpha - Main Turnstiles",
                confidence = 0.96f,
                distance = 0.28f,
                isAfterHours = false,
                notes = "Biometric entry verified: Level 5 Top Secret clearance."
            ),
            AccessLog(
                id = UUID.randomUUID().toString(),
                timestamp = now - (halfHour * 2),
                personName = "Sarah Jenkins",
                badgeNumber = "SA-441",
                isKnown = true,
                cameraId = "CAM-02-VAULT",
                cameraName = "Vault Corridor - Server Room",
                confidence = 0.94f,
                distance = 0.32f,
                isAfterHours = false,
                notes = "Authorized access: Scheduled maintenance window."
            ),
            AccessLog(
                id = UUID.randomUUID().toString(),
                timestamp = now - (halfHour * 3),
                personName = "UNKNOWN SUBJECT",
                badgeNumber = "UNREGISTERED",
                isKnown = false,
                cameraId = "CAM-02-VAULT",
                cameraName = "Vault Corridor - Server Room",
                confidence = 0.89f,
                distance = 0.74f,
                isAfterHours = false,
                notes = "ALERT: Subject failed biometric match across 4 frames."
            ),
            AccessLog(
                id = UUID.randomUUID().toString(),
                timestamp = now - (halfHour * 5),
                personName = "David Chen",
                badgeNumber = "SA-312",
                isKnown = true,
                cameraId = "CAM-03-RND",
                cameraName = "R&D Lab 4 - Biometric Wing",
                confidence = 0.92f,
                distance = 0.35f,
                isAfterHours = false,
                notes = "Entry verified."
            )
        )
    }

    fun addEmployee(employee: Employee) {
        _employees.value = listOf(employee) + _employees.value
    }

    fun updateEmployee(employee: Employee) {
        _employees.value = _employees.value.map {
            if (it.id == employee.id) employee else it
        }
    }

    fun deleteEmployee(id: String) {
        _employees.value = _employees.value.filter { it.id != id }
    }

    fun bulkImportDemoEmployees(count: Int = 90) {
        val departments = listOf("AI Research", "Security", "DevOps", "Hardware", "Cyber Defense", "Legal", "Operations", "Finance")
        val roles = listOf("Engineer", "Specialist", "Analyst", "Lead", "Manager", "Coordinator", "Director")
        val firstNames = listOf("Alex", "Jordan", "Taylor", "Morgan", "Sam", "Chris", "Pat", "Riley", "Casey", "Avery", "Jamie", "Logan")
        val lastNames = listOf("Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller", "Davis", "Martinez", "Hernandez")

        val currentCount = _employees.value.size
        val newEmployees = (1..count).map { idx ->
            val num = currentCount + idx
            val fname = firstNames[idx % firstNames.size]
            val lname = lastNames[(idx * 3) % lastNames.size]
            val dept = departments[idx % departments.size]
            val role = roles[idx % roles.size]
            val clearance = (idx % 5) + 1
            val badge = "SA-${1000 + num}"

            Employee(
                id = "EMP-${1000 + num}",
                badgeNumber = badge,
                fullName = "$fname $lname",
                department = dept,
                role = role,
                clearanceLevel = clearance,
                embeddingVector = faceEngine.generateDeterministicEmbedding("$fname$lname$badge"),
                enrolledAnglesCount = 5
            )
        }
        _employees.value = _employees.value + newEmployees
    }

    fun recordIntruderAlert(alert: IntruderAlert) {
        _alerts.value = listOf(alert) + _alerts.value
    }

    fun updateAlertStatus(alertId: String, newStatus: AlertStatus, guardNotes: String? = null) {
        _alerts.value = _alerts.value.map {
            if (it.id == alertId) {
                it.copy(
                    status = newStatus,
                    guardNotes = guardNotes ?: it.guardNotes
                )
            } else it
        }
    }

    fun recordAccessLog(log: AccessLog) {
        _accessLogs.value = listOf(log) + _accessLogs.value.take(200)
    }

    fun setUserRole(role: UserRole) {
        _currentUserRole.value = role
    }

    fun toggleFacilityLockdown(active: Boolean) {
        _isLockdownActive.value = active
    }
}
