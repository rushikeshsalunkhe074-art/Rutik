package com.example.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.data.model.UserRole
import com.example.ui.components.AdminPinDialog
import com.example.ui.components.PrivacyConsentDialog
import com.example.ui.theme.SocPrimary
import com.example.ui.theme.SocSurface
import com.example.ui.theme.SocSurfaceElevated
import com.example.ui.viewmodel.SecurityViewModel

@Composable
fun SettingsScreen(
    viewModel: SecurityViewModel,
    modifier: Modifier = Modifier
) {
    val role by viewModel.currentUserRole.collectAsState()
    val threshold by viewModel.recognitionThreshold.collectAsState()
    val curfewActive by viewModel.enforceWorkingHours.collectAsState()

    var showPinDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }

    var sirenEnabled by remember { mutableStateOf(viewModel.notificationManager.isSirenEnabled) }
    var fcmEnabled by remember { mutableStateOf(viewModel.notificationManager.isFcmEnabled) }
    var telegramEnabled by remember { mutableStateOf(viewModel.notificationManager.isTelegramEnabled) }
    var emailEnabled by remember { mutableStateOf(viewModel.notificationManager.isEmailEnabled) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("settings_screen")
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Tune, contentDescription = null, tint = SocPrimary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "SOC CONFIGURATION & POLICY",
                    color = SocPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "Threshold sensitivity, working hours rules, alert channels & RBAC",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Role & Access Control Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SocSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = SocPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CURRENT SOC ROLE",
                            color = SocPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                if (role == UserRole.ADMIN) Color(0x3300E5FF) else Color(0x3310B981),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = role.title.uppercase(),
                            color = if (role == UserRole.ADMIN) SocPrimary else Color(0xFF10B981),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (role == UserRole.ADMIN) {
                        "Administrator privileges active: Facility lockdown, employee directory modifications, threshold sensitivity adjustments, and notification routing enabled."
                    } else {
                        "Security Officer role: Live surveillance monitoring, incident investigation, guard dispatch, and resolution note logging."
                    },
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (role != UserRole.ADMIN) {
                                showPinDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (role == UserRole.ADMIN) SocPrimary else SocSurfaceElevated,
                            contentColor = if (role == UserRole.ADMIN) Color.Black else Color.White
                        ),
                        modifier = Modifier.weight(1f).testTag("select_admin_role_button")
                    ) {
                        Text("Admin (PIN: 1234)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.setUserRole(UserRole.GUARD) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (role == UserRole.GUARD) Color(0xFF10B981) else SocSurfaceElevated,
                            contentColor = if (role == UserRole.GUARD) Color.Black else Color.White
                        ),
                        modifier = Modifier.weight(1f).testTag("select_guard_role_button")
                    ) {
                        Text("Security Guard", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Working Hours Policy Card
        Card(
            colors = CardDefaults.cardColors(containerColor = SocSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = SocPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "AFTER-HOURS CURFEW RULE",
                                color = SocPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Authorized operational hours: 08:00 - 18:00",
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp
                            )
                        }
                    }

                    Switch(
                        checked = curfewActive,
                        onCheckedChange = { viewModel.toggleEnforceWorkingHours(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SocPrimary,
                            checkedTrackColor = Color(0x6600E5FF)
                        ),
                        modifier = Modifier.testTag("curfew_switch")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "When active, any subject entering after 18:00 or before 08:00 will be flagged as an off-hours breach in the access audit log and escalated to the SOC dispatcher.",
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Notification Dispatch Channels
        Card(
            colors = CardDefaults.cardColors(containerColor = SocSurface),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = SocPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "INCIDENT DISPATCH CHANNELS",
                        color = SocPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                ChannelToggleRow(
                    name = "Local Siren & Tactical Haptics",
                    desc = "Loudspeaker 880Hz warble & vibrator motor alert",
                    checked = sirenEnabled,
                    onCheckedChange = {
                        sirenEnabled = it
                        viewModel.notificationManager.isSirenEnabled = it
                    }
                )

                ChannelToggleRow(
                    name = "Firebase Cloud Messaging (FCM)",
                    desc = "Push notifications to patrol smartphone fleet",
                    checked = fcmEnabled,
                    onCheckedChange = {
                        fcmEnabled = it
                        viewModel.notificationManager.isFcmEnabled = it
                    }
                )

                ChannelToggleRow(
                    name = "Telegram Emergency Alert Bot",
                    desc = "Immediate snapshot dispatch to @SentinelAI_Alerts",
                    checked = telegramEnabled,
                    onCheckedChange = {
                        telegramEnabled = it
                        viewModel.notificationManager.isTelegramEnabled = it
                    }
                )

                ChannelToggleRow(
                    name = "Corporate SOC Security Email",
                    desc = "Sends incident brief to soc-response@company.corp",
                    checked = emailEnabled,
                    onCheckedChange = {
                        emailEnabled = it
                        viewModel.notificationManager.isEmailEnabled = it
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Compliance & Privacy Notice Button
        OutlinedButton(
            onClick = { showPrivacyDialog = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = SocPrimary),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("open_privacy_notice_button")
        ) {
            Icon(Icons.Default.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Biometric Privacy Policy & Consent Disclosure", fontSize = 11.sp)
        }
    }

    if (showPinDialog) {
        AdminPinDialog(
            onDismiss = { showPinDialog = false },
            onPinSuccess = {
                viewModel.setUserRole(UserRole.ADMIN)
                showPinDialog = false
            }
        )
    }

    if (showPrivacyDialog) {
        PrivacyConsentDialog(onDismiss = { showPrivacyDialog = false })
    }
}

@Composable
private fun ChannelToggleRow(
    name: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(text = desc, color = Color(0xFF94A3B8), fontSize = 10.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SocPrimary,
                checkedTrackColor = Color(0x6600E5FF)
            )
        )
    }
}
