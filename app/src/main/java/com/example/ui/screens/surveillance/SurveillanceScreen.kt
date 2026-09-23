package com.example.ui.screens.surveillance

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.UserRole
import com.example.ui.components.AlertBanner
import com.example.ui.components.CameraViewfinder
import com.example.ui.components.TacticalHudOverlay
import com.example.ui.theme.SocError
import com.example.ui.theme.SocPrimary
import com.example.ui.theme.SocSecondary
import com.example.ui.theme.SocSurface
import com.example.ui.theme.SocSurfaceElevated
import com.example.ui.theme.SocSurfaceVariant
import com.example.ui.viewmodel.SecurityViewModel

@Composable
fun SurveillanceScreen(
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var isFrontCamera by remember { mutableStateOf(true) }

    val cameras by viewModel.cameras.collectAsState()
    val selectedCamera by viewModel.selectedCamera.collectAsState()
    val activeAnalysis by viewModel.activeAnalysisResult.collectAsState()
    val activeAlertBanner by viewModel.activeAlertBanner.collectAsState()
    val isSpoofActive by viewModel.isPhotoSpoofSimulationActive.collectAsState()
    val threshold by viewModel.recognitionThreshold.collectAsState()
    val role by viewModel.currentUserRole.collectAsState()
    val isLockdownActive by viewModel.isLockdownActive.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .testTag("surveillance_screen")
    ) {
        // Active Alert Banner if triggered
        AlertBanner(
            alert = activeAlertBanner,
            isSirenSounding = viewModel.notificationManager.isSirenSounding,
            onDismiss = { viewModel.dismissAlertBanner() },
            onMuteSiren = { viewModel.stopSiren() },
            onGeminiAnalysis = { viewModel.runGeminiDeepAnalysis(it) },
            onDispatchGuard = {
                viewModel.updateAlertStatus(it.id, com.example.data.model.AlertStatus.DISPATCHED, "Patrol squad dispatched from Surveillance Hub")
            },
            onMarkFalseAlarm = {
                viewModel.updateAlertStatus(it.id, com.example.data.model.AlertStatus.FALSE_ALARM)
                viewModel.dismissAlertBanner()
            }
        )

        // Camera Permission Request Banner if not granted
        if (!hasCameraPermission) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = SocPrimary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Live Optical Camera requires permission", color = Color.White, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(containerColor = SocPrimary, contentColor = Color.Black),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Enable Camera", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Main Viewfinder Container (16:9 aspect ratio or flexible)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.Black)
        ) {
            CameraViewfinder(
                camera = selectedCamera,
                hasCameraPermission = hasCameraPermission,
                isUsingFrontCamera = isFrontCamera
            )

            // Tactical Biometric HUD Overlay
            TacticalHudOverlay(
                analysisResult = activeAnalysis,
                threshold = threshold,
                isSpoofActive = isSpoofActive
            )

            // Camera status chip & lens switch button
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xBB000000), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    val lensText = if (selectedCamera?.isLiveSensor == true && hasCameraPermission) {
                        if (isFrontCamera) "CAM: FRONT" else "CAM: BACK"
                    } else "FEED: SIMULATED"
                    Text(
                        text = lensText,
                        color = SocPrimary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(
                    onClick = { isFrontCamera = !isFrontCamera },
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xBB000000), CircleShape)
                        .testTag("switch_camera_lens")
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Switch Camera Lens",
                        tint = SocPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Facility Lockdown Strobe Overlay
            if (isLockdownActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x44EF4444))
                        .border(4.dp, SocError)
                ) {
                    Text(
                        text = "EMERGENCY SECTOR LOCKDOWN ENGAGED",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(8.dp)
                            .background(SocError, RoundedCornerShape(4.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Camera Feed Switcher Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SocSurface)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            cameras.forEach { cam ->
                val isSelected = cam.id == selectedCamera?.id
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectCamera(cam) },
                    label = {
                        Text(
                            text = cam.name.take(22),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = if (isSelected) SocPrimary else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SocSurfaceElevated,
                        selectedLabelColor = SocPrimary,
                        containerColor = Color(0xFF0F172A),
                        labelColor = Color(0xFF94A3B8)
                    )
                )
            }
        }

        // Tactical Controls Bottom Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .background(SocSurfaceVariant),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            colors = CardDefaults.cardColors(containerColor = SocSurfaceVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Row 1: Spoof Simulator & Siren Test
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ANTI-SPOOF PHOTO SIMULATOR",
                            color = if (isSpoofActive) Color(0xFFFF5252) else SocPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (isSpoofActive) "Presenting static 2D print (EAR 0 variance)" else "Live human subject with blink dynamics",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )
                    }

                    Switch(
                        checked = isSpoofActive,
                        onCheckedChange = { viewModel.togglePhotoSpoofSimulation(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFFF5252),
                            checkedTrackColor = Color(0x66FF5252)
                        ),
                        modifier = Modifier.testTag("spoof_toggle_switch")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 2: Recognition Euclidean Threshold Slider (0.30 - 0.70)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "EUCLIDEAN DISTANCE THRESHOLD",
                                color = SocPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${"%.2f".format(threshold)} (Def: 0.50)",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Slider(
                            value = threshold,
                            onValueChange = { viewModel.updateRecognitionThreshold(it) },
                            valueRange = 0.30f..0.70f,
                            steps = 8,
                            colors = SliderDefaults.colors(
                                thumbColor = SocPrimary,
                                activeTrackColor = SocPrimary,
                                inactiveTrackColor = Color(0xFF1E293B)
                            ),
                            modifier = Modifier.testTag("threshold_slider")
                        )
                    }
                }

                // Row 3: Admin Lockdown / Siren Action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (role == UserRole.ADMIN) {
                        Button(
                            onClick = { viewModel.toggleFacilityLockdown(!isLockdownActive) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLockdownActive) Color(0xFF10B981) else Color(0xFFEF4444),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f).testTag("lockdown_button")
                        ) {
                            Icon(
                                imageVector = if (isLockdownActive) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isLockdownActive) "Cancel Lockdown" else "Sector Lockdown",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (viewModel.notificationManager.isSirenSounding) {
                                viewModel.stopSiren()
                            } else {
                                viewModel.triggerManualSiren()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (viewModel.notificationManager.isSirenSounding) Color(0xFFF59E0B) else SocSurfaceElevated,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).testTag("manual_siren_button")
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (viewModel.notificationManager.isSirenSounding) "Stop Siren" else "Test Siren",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
