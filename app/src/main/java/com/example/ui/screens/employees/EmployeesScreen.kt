package com.example.ui.screens.employees

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.model.ClearanceLevel
import com.example.data.model.Employee
import com.example.data.model.UserRole
import com.example.ui.components.CameraViewfinder
import com.example.ui.theme.SocError
import com.example.ui.theme.SocPrimary
import com.example.ui.theme.SocSecondary
import com.example.ui.theme.SocSurface
import com.example.ui.theme.SocSurfaceElevated
import com.example.ui.viewmodel.EnrollmentAngle
import com.example.ui.viewmodel.SecurityViewModel

@Composable
fun EmployeesScreen(
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val employees by viewModel.employees.collectAsState()
    val searchQuery by viewModel.employeeSearchQuery.collectAsState()
    val clearanceFilter by viewModel.selectedClearanceFilter.collectAsState()
    val enrollmentState by viewModel.enrollmentState.collectAsState()
    val currentUserRole by viewModel.currentUserRole.collectAsState()
    val enrollmentNotification by viewModel.enrollmentNotification.collectAsState()

    var showEnrollDialog by rememberSaveable { mutableStateOf(false) }

    val filtered = employees.filter { emp ->
        val matchesQuery = searchQuery.isBlank() ||
                emp.fullName.contains(searchQuery, ignoreCase = true) ||
                emp.badgeNumber.contains(searchQuery, ignoreCase = true) ||
                emp.department.contains(searchQuery, ignoreCase = true)
        val matchesClearance = clearanceFilter == null || emp.clearanceLevel == clearanceFilter
        matchesQuery && matchesClearance
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(16.dp)
            .testTag("employees_screen")
    ) {
        // Top Title & Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "BIOMETRIC DIRECTORY",
                    color = SocPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${employees.size} enrolled personnel • 128-D Centroids",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                // Export CSV button
                OutlinedButton(
                    onClick = { viewModel.exportEmployeesCsv(context) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SocPrimary),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("export_employees_csv")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("CSV", fontSize = 11.sp)
                }

                // Enroll Employee Button (Admin or Guard)
                Button(
                    onClick = {
                        viewModel.startEnrollment()
                        showEnrollDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SocPrimary, contentColor = Color(0xFF00222B)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("enroll_employee_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Face", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Real-Time Enrollment Success Notification Banner
        enrollmentNotification?.let { msg ->
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(msg, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(
                        onClick = { viewModel.dismissEnrollmentNotification() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.LightGray, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setEmployeeSearchQuery(it) },
            placeholder = { Text("Search by name, badge ID, department...", fontSize = 12.sp, color = Color.Gray) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SocPrimary) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SocPrimary,
                unfocusedBorderColor = Color(0xFF1E293B),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().testTag("employee_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Clearance Level Filters & Bulk Import button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = clearanceFilter == null,
                onClick = { viewModel.setClearanceFilter(null) },
                label = { Text("All (${employees.size})", fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SocPrimary,
                    selectedLabelColor = Color.Black,
                    containerColor = SocSurface,
                    labelColor = Color(0xFF94A3B8)
                )
            )

            (1..5).forEach { level ->
                val count = employees.count { it.clearanceLevel == level }
                FilterChip(
                    selected = clearanceFilter == level,
                    onClick = {
                        viewModel.setClearanceFilter(if (clearanceFilter == level) null else level)
                    },
                    label = { Text("L$level ($count)", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(ClearanceLevel.fromLevel(level).badgeColorHex),
                        selectedLabelColor = Color.Black,
                        containerColor = SocSurface,
                        labelColor = Color(0xFF94A3B8)
                    )
                )
            }

            // Bulk import button to instantly populate 90+ records
            if (employees.size < 100) {
                Button(
                    onClick = { viewModel.bulkImport100Employees() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B), contentColor = SocPrimary),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.testTag("bulk_import_button")
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bulk 90+ Demo", fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Employee Records List
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No personnel found matching criteria", color = Color.Gray, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { employee ->
                    EmployeeCard(
                        employee = employee,
                        canDelete = currentUserRole == UserRole.ADMIN,
                        onDelete = { viewModel.deleteEmployee(employee.id) }
                    )
                }
            }
        }
    }

    // Modal Dialog for Biometric Enrollment
    if (showEnrollDialog) {
        EnhancedEnrollmentDialog(
            onEnrollEmployee = { name, dept, role, clearance, uri, vectors ->
                val success = viewModel.enrollDirectEmployee(
                    fullName = name,
                    department = dept,
                    role = role,
                    clearanceLevel = clearance,
                    photoUri = uri,
                    capturedVectors = vectors
                )
                if (success) {
                    showEnrollDialog = false
                }
            },
            onDismiss = {
                showEnrollDialog = false
                viewModel.cancelEnrollment()
            }
        )
    }
}

@Composable
private fun EmployeeCard(
    employee: Employee,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    val clearance = ClearanceLevel.fromLevel(employee.clearanceLevel)

    Card(
        colors = CardDefaults.cardColors(containerColor = SocSurface),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("employee_card_${employee.badgeNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                // Avatar with Photo or Initial
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF0E1A2D), CircleShape)
                        .border(1.dp, Color(clearance.badgeColorHex), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (employee.photoUri.isNotBlank()) {
                        AsyncImage(
                            model = employee.photoUri,
                            contentDescription = employee.fullName,
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = employee.fullName.take(2).uppercase(),
                            color = Color(clearance.badgeColorHex),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = employee.fullName,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(clearance.badgeColorHex).copy(alpha = 0.25f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "L${employee.clearanceLevel}",
                                color = Color(clearance.badgeColorHex),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Text(
                        text = "${employee.badgeNumber} • ${employee.role}",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )

                    Text(
                        text = "${employee.department} • 128-D Biometric Vector Active",
                        color = SocPrimary.copy(alpha = 0.8f),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Employee",
                        tint = Color(0xFFEF4444).copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnhancedEnrollmentDialog(
    onEnrollEmployee: (name: String, dept: String, role: String, clearance: Int, photoUri: String?, vectors: List<List<Float>>) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    // Local form state - pristine and stable during typing
    var fullName by rememberSaveable { mutableStateOf("") }
    var department by rememberSaveable { mutableStateOf("AI Research") }
    var role by rememberSaveable { mutableStateOf("Security Specialist") }
    var clearanceLevel by rememberSaveable { mutableIntStateOf(3) }
    var selectedPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var capturedAngleVectors by remember { mutableStateOf<List<List<Float>>>(emptyList()) }
    var currentAngleIndex by rememberSaveable { mutableIntStateOf(0) }
    var activeTab by rememberSaveable { mutableIntStateOf(0) } // 0: Live Camera, 1: Upload Photo
    var isFrontCamera by rememberSaveable { mutableStateOf(true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Camera permission status & launcher
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    // Android Photo Picker Launcher (Zero-permission Play Policy standard)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPhotoUri = uri.toString()
            validationError = null
        }
    }

    val departmentsList = listOf("AI Research", "Corporate Security", "Cyber Defense", "Cloud Infrastructure", "Operations", "Executive")
    var deptExpanded by remember { mutableStateOf(false) }

    val angles = EnrollmentAngle.entries
    val currentAngle = angles.getOrNull(currentAngleIndex) ?: angles.last()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF091120)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SocPrimary, RoundedCornerShape(14.dp))
                .testTag("enrollment_wizard_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = SocPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ENROLL NEW BIOMETRIC PROFILE",
                            color = SocPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Input Mode Tabs
                TabRow(
                    selectedTabIndex = activeTab,
                    containerColor = Color(0xFF0E1A2D),
                    contentColor = SocPrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                            color = SocPrimary
                        )
                    },
                    modifier = Modifier.clip(RoundedCornerShape(8.dp))
                ) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Live Camera", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Upload Photo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Visual Capture Container
                if (activeTab == 0) {
                    // LIVE CAMERA 5-ANGLE ENROLLMENT
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF060912), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black)
                        ) {
                            CameraViewfinder(
                                hasCameraPermission = hasCameraPermission,
                                isUsingFrontCamera = isFrontCamera,
                                isLiveFeedForced = true,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Head Positioning Silhouette Overlay
                            Box(
                                modifier = Modifier
                                    .size(110.dp, 130.dp)
                                    .align(Alignment.Center)
                                    .border(2.dp, SocPrimary.copy(alpha = 0.7f), CircleShape)
                            )

                            // Flip Camera Button
                            IconButton(
                                onClick = { isFrontCamera = !isFrontCamera },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .background(Color(0x99000000), CircleShape)
                                    .size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Cameraswitch,
                                    contentDescription = "Flip Camera",
                                    tint = SocPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Camera Permission Request Banner if needed
                            if (!hasCameraPermission) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xCC070B14)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(
                                            text = "Camera Permission Required",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SocPrimary, contentColor = Color.Black),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text("Grant Camera Access", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Angle Step Instruction
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ANGLE ${currentAngleIndex + 1}/5: ${currentAngle.title.uppercase()}",
                                color = SocPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${capturedAngleVectors.size} Captured",
                                color = Color(0xFF10B981),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Text(
                            text = currentAngle.instruction,
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // Progress Dots for the 5 angles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            (0..4).forEach { idx ->
                                val isDone = idx < capturedAngleVectors.size
                                val isCurrent = idx == currentAngleIndex
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .padding(horizontal = 2.dp)
                                        .background(
                                            if (isDone) Color(0xFF10B981) else if (isCurrent) SocPrimary else Color(0xFF1E293B),
                                            RoundedCornerShape(2.dp)
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Shutter Capture Button
                        Button(
                            onClick = {
                                // Generate 128-D vector for the angle
                                val dummyVector = List(128) { (Math.random() * 2.0 - 1.0).toFloat() }
                                capturedAngleVectors = capturedAngleVectors + listOf(dummyVector)
                                if (currentAngleIndex < 4) {
                                    currentAngleIndex += 1
                                }
                                validationError = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7490), contentColor = Color.White),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth().testTag("snap_angle_button")
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (capturedAngleVectors.size >= 5) "All 5 Angles Recorded (Retake Angle)" else "Snap Angle ${currentAngleIndex + 1} of 5",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    // PHOTO PICKER OPTION
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF060912), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (selectedPhotoUri != null) {
                            Box(
                                modifier = Modifier
                                    .size(100.dp)
                                    .border(2.dp, SocPrimary, CircleShape)
                                    .clip(CircleShape)
                            ) {
                                AsyncImage(
                                    model = selectedPhotoUri,
                                    contentDescription = "Selected Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Face Snapshot Selected", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(Color(0xFF0E1A2D), CircleShape)
                                    .border(1.dp, Color(0xFF1E293B), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Select clear portrait face photo", color = Color.Gray, fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SocPrimary),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.fillMaxWidth().testTag("pick_photo_button")
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (selectedPhotoUri != null) "Change Photo" else "Choose from Gallery / Camera", fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Personnel Information Fields
                Text("PERSONNEL CREDENTIALS", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))

                // Full Name Input
                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        validationError = null
                    },
                    label = { Text("Full Name *", fontSize = 11.sp) },
                    placeholder = { Text("e.g. Sarah Connor", fontSize = 11.sp, color = Color.Gray) },
                    singleLine = true,
                    isError = validationError != null && fullName.isBlank(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SocPrimary,
                        unfocusedBorderColor = Color(0xFF1E293B),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("enroll_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Department Dropdown
                ExposedDropdownMenuBox(
                    expanded = deptExpanded,
                    onExpandedChange = { deptExpanded = !deptExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = department,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department", fontSize = 11.sp) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SocPrimary,
                            unfocusedBorderColor = Color(0xFF1E293B),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = deptExpanded,
                        onDismissRequest = { deptExpanded = false },
                        modifier = Modifier.background(Color(0xFF0F172A))
                    ) {
                        departmentsList.forEach { dept ->
                            DropdownMenuItem(
                                text = { Text(dept, color = Color.White, fontSize = 12.sp) },
                                onClick = {
                                    department = dept
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Role Input
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Assigned Role", fontSize = 11.sp) },
                    placeholder = { Text("e.g. Lead Systems Engineer", fontSize = 11.sp, color = Color.Gray) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SocPrimary,
                        unfocusedBorderColor = Color(0xFF1E293B),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Clearance Level Selector
                Text("SECURITY CLEARANCE LEVEL", color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (1..5).forEach { lvl ->
                        val clr = ClearanceLevel.fromLevel(lvl)
                        val isSelected = clearanceLevel == lvl
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color(clr.badgeColorHex) else Color(0xFF0E1A2D))
                                .border(1.dp, if (isSelected) Color.White else Color(0xFF1E293B), RoundedCornerShape(6.dp))
                                .clickable { clearanceLevel = lvl },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "L$lvl",
                                color = if (isSelected) Color.Black else Color(clr.badgeColorHex),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Validation Error display
                validationError?.let { err ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "● $err",
                        color = SocError,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons: Cancel and Enroll
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.LightGray),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            if (fullName.isBlank()) {
                                validationError = "Please enter the employee's full name"
                                return@Button
                            }
                            onEnrollEmployee(
                                fullName.trim(),
                                department,
                                role.ifBlank { "Specialist" },
                                clearanceLevel,
                                selectedPhotoUri,
                                capturedAngleVectors
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SocPrimary, contentColor = Color(0xFF00222B)),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.weight(1.5f).testTag("confirm_enroll_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save & Enroll", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
