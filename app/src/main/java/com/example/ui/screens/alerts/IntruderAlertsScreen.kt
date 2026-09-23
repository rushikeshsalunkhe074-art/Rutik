package com.example.ui.screens.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlertStatus
import com.example.data.model.IntruderAlert
import com.example.data.model.ThreatLevel
import com.example.ui.theme.SocError
import com.example.ui.theme.SocPrimary
import com.example.ui.theme.SocSecondary
import com.example.ui.theme.SocSurface
import com.example.ui.theme.SocSurfaceElevated
import com.example.ui.theme.SocTertiary
import com.example.ui.viewmodel.SecurityViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IntruderAlertsScreen(
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val alerts by viewModel.alerts.collectAsState()
    var selectedFilter by remember { mutableStateOf<AlertStatus?>(null) }
    var showDispatchLogs by remember { mutableStateOf(false) }

    val filteredAlerts = if (selectedFilter == null) {
        alerts
    } else {
        alerts.filter { it.status == selectedFilter }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(16.dp)
            .testTag("intruder_alerts_screen")
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "INTRUDER INCIDENT CENTER",
                    color = SocPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "${alerts.size} recorded incidents • 3-frame anti-fatigue rule active",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }

            OutlinedButton(
                onClick = { showDispatchLogs = !showDispatchLogs },
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (showDispatchLogs) SocPrimary else Color(0xFF94A3B8)
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.testTag("toggle_dispatch_logs")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showDispatchLogs) "Incidents" else "Dispatch Log", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (showDispatchLogs) {
            // Notification Dispatch Audit Trail
            DispatchAuditView(viewModel = viewModel)
        } else {
            // Status Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("All (${alerts.size})", fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SocSurfaceElevated,
                        selectedLabelColor = SocPrimary,
                        containerColor = Color(0xFF0F172A),
                        labelColor = Color(0xFF94A3B8)
                    )
                )
                AlertStatus.entries.forEach { st ->
                    val count = alerts.count { it.status == st }
                    val isSelected = selectedFilter == st
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedFilter = if (isSelected) null else st },
                        label = { Text("${st.label} ($count)", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SocSurfaceElevated,
                            selectedLabelColor = SocPrimary,
                            containerColor = Color(0xFF0F172A),
                            labelColor = Color(0xFF94A3B8)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Alerts List
            if (filteredAlerts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "No alerts found matching filter.",
                        color = Color(0xFF64748B),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredAlerts, key = { it.id }) { alert ->
                        AlertCard(
                            alert = alert,
                            onGeminiAnalysis = { viewModel.runGeminiDeepAnalysis(alert) },
                            onUpdateStatus = { newSt -> viewModel.updateAlertStatus(alert.id, newSt) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlertCard(
    alert: IntruderAlert,
    onGeminiAnalysis: () -> Unit,
    onUpdateStatus: (AlertStatus) -> Unit
) {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy • HH:mm:ss", Locale.US)
    val timeFormatted = dateFormat.format(Date(alert.timestamp))

    Card(
        colors = CardDefaults.cardColors(containerColor = SocSurface),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(alert.threatLevel.colorHex).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top Row: ID, Threat Level, Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(Color(alert.threatLevel.colorHex).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .border(1.dp, Color(alert.threatLevel.colorHex), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = alert.threatLevel.label,
                            color = Color(alert.threatLevel.colorHex),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "#${alert.id}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Text(
                    text = alert.status.label,
                    color = when (alert.status) {
                        AlertStatus.INVESTIGATING -> Color(0xFFFBBF24)
                        AlertStatus.DISPATCHED -> Color(0xFFEF4444)
                        AlertStatus.FALSE_ALARM -> Color(0xFF94A3B8)
                        AlertStatus.RESOLVED -> Color(0xFF10B981)
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${alert.cameraName} • $timeFormatted",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Telemetry snippet
            Text(
                text = "Euclidean Dist: ${"%.3f".format(alert.distance)} (Threshold 0.50) • Frames: ${alert.consecutiveFrames} consec.",
                color = SocPrimary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )

            // Gemini description if available
            if (!alert.geminiDescription.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x6600E5FF).copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = alert.geminiDescription,
                        color = Color(0xFFE2E8F0),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            if (alert.guardNotes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Guard Notes: ${alert.guardNotes}",
                    color = Color(0xFFCBD5E1),
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Gemini Vision Button
                Button(
                    onClick = onGeminiAnalysis,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SocSurfaceElevated,
                        contentColor = SocPrimary
                    ),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Gemini Intel", fontSize = 11.sp)
                }

                // Change status buttons
                when (alert.status) {
                    AlertStatus.INVESTIGATING -> {
                        Button(
                            onClick = { onUpdateStatus(AlertStatus.DISPATCHED) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Dispatch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onUpdateStatus(AlertStatus.FALSE_ALARM) },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("False Alarm", fontSize = 10.sp)
                        }
                    }
                    AlertStatus.DISPATCHED -> {
                        Button(
                            onClick = { onUpdateStatus(AlertStatus.RESOLVED) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    else -> {
                        OutlinedButton(
                            onClick = { onUpdateStatus(AlertStatus.INVESTIGATING) },
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reopen", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DispatchAuditView(viewModel: SecurityViewModel) {
    val history = viewModel.notificationManager.dispatchHistory
    val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "MULTI-CHANNEL DISPATCH AUDIT LOG (FCM / TELEGRAM / EMAIL)",
            color = SocPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No notification dispatches yet. Trigger an intruder alert to see live transmissions.",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(history) { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SocSurface),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1E293B), RoundedCornerShape(8.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "[${log.channel}] ${log.target}",
                                    color = SocPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                Text(
                                    text = dateFormat.format(Date(log.timestamp)),
                                    color = Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = log.message,
                                color = Color(0xFFE2E8F0),
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
