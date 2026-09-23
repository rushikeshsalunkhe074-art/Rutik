package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlertStatus
import com.example.data.model.UserRole
import com.example.ui.components.GeminiAnalysisDialog
import com.example.ui.screens.alerts.IntruderAlertsScreen
import com.example.ui.screens.analytics.AnalyticsScreen
import com.example.ui.screens.chat.SocAdvisorScreen
import com.example.ui.screens.employees.EmployeesScreen
import com.example.ui.screens.project.ProjectAcademicDocsScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.surveillance.SurveillanceScreen
import com.example.ui.theme.SocError
import com.example.ui.theme.SocPrimary
import com.example.ui.theme.SocSecondary
import com.example.ui.theme.SocSurface
import com.example.ui.theme.SocSurfaceElevated
import com.example.ui.viewmodel.SecurityViewModel

sealed class NavTab(val title: String, val icon: ImageVector) {
    data object Surveillance : NavTab("CCTV", Icons.Default.Videocam)
    data object Alerts : NavTab("Alerts", Icons.Default.NotificationsActive)
    data object Directory : NavTab("Staff", Icons.Default.Badge)
    data object Metrics : NavTab("Metrics", Icons.Default.Insights)
    data object Advisor : NavTab("Advisor", Icons.Default.AutoAwesome)
    data object Settings : NavTab("Policy", Icons.Default.Tune)
    data object Thesis : NavTab("Thesis", Icons.AutoMirrored.Filled.MenuBook)
}

@Composable
fun MainApp(viewModel: SecurityViewModel) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        NavTab.Surveillance,
        NavTab.Alerts,
        NavTab.Directory,
        NavTab.Metrics,
        NavTab.Advisor,
        NavTab.Settings,
        NavTab.Thesis
    )

    val alerts by viewModel.alerts.collectAsState()
    val activeAlertsCount = alerts.count { it.status == AlertStatus.INVESTIGATING }
    val role by viewModel.currentUserRole.collectAsState()
    val geminiReportData by viewModel.geminiDialogReport.collectAsState()
    val isGeminiAnalyzing by viewModel.isGeminiAnalyzing.collectAsState()

    Scaffold(
        topBar = {
            TacticalTopAppBar(
                role = role,
                isSirenActive = viewModel.notificationManager.isSirenSounding
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF060A14),
                contentColor = SocPrimary,
                modifier = Modifier.border(1.dp, Color(0xFF1E293B))
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = selectedTabIndex == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTabIndex = index },
                        icon = {
                            if (tab is NavTab.Alerts && activeAlertsCount > 0) {
                                BadgedBox(badge = {
                                    Badge(containerColor = SocError) {
                                        Text("$activeAlertsCount", color = Color.White, fontSize = 9.sp)
                                    }
                                }) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.title,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SocPrimary,
                            selectedTextColor = SocPrimary,
                            indicatorColor = SocSurfaceElevated,
                            unselectedIconColor = Color(0xFF64748B),
                            unselectedTextColor = Color(0xFF64748B)
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.title.lowercase()}")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTabIndex) {
                0 -> SurveillanceScreen(viewModel = viewModel)
                1 -> IntruderAlertsScreen(viewModel = viewModel)
                2 -> EmployeesScreen(viewModel = viewModel)
                3 -> AnalyticsScreen(viewModel = viewModel)
                4 -> SocAdvisorScreen(viewModel = viewModel)
                5 -> SettingsScreen(viewModel = viewModel)
                6 -> ProjectAcademicDocsScreen()
            }

            // Gemini Threat Assessment Dialog
            if (geminiReportData != null || isGeminiAnalyzing) {
                GeminiAnalysisDialog(
                    data = geminiReportData,
                    isLoading = isGeminiAnalyzing,
                    onDismiss = { viewModel.closeGeminiDialog() }
                )
            }
        }
    }
}

@Composable
private fun TacticalTopAppBar(
    role: UserRole,
    isSirenActive: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF090F1C))
            .border(1.dp, Color(0xFF1E293B))
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("tactical_top_bar")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Glowing status pulse circle
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(if (isSirenActive) SocError else SocSecondary, CircleShape)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "SENTINEL",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "AI",
                        color = SocPrimary,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
                Text(
                    text = "BIOMETRIC SURVEILLANCE SOC",
                    color = Color(0xFF64748B),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (isSirenActive) {
                Box(
                    modifier = Modifier
                        .background(Color(0x33EF4444), RoundedCornerShape(4.dp))
                        .border(1.dp, SocError, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "SIREN ACTIVE",
                        color = SocError,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            // Role Badge
            Box(
                modifier = Modifier
                    .background(
                        if (role == UserRole.ADMIN) Color(0x2200E5FF) else Color(0x2210B981),
                        RoundedCornerShape(4.dp)
                    )
                    .border(
                        1.dp,
                        if (role == UserRole.ADMIN) SocPrimary else Color(0xFF10B981),
                        RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = role.title.uppercase(),
                    color = if (role == UserRole.ADMIN) SocPrimary else Color(0xFF10B981),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
