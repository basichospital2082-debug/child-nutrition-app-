package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserEntity
import com.example.ui.ScreenRoutes
import com.example.ui.theme.HealthTealContainer
import com.example.ui.theme.HealthTealPrimary

data class DrawerMenuItem(
    val route: String,
    val labelKey: String,
    val icon: ImageVector,
    val isPart3Placeholder: Boolean = false,
    val adminOnly: Boolean = false
)

val drawerMenuItems = listOf(
    DrawerMenuItem(ScreenRoutes.DASHBOARD, "dashboard", Icons.Default.Dashboard),
    DrawerMenuItem(ScreenRoutes.NEW_CHILD, "new_child", Icons.Default.PersonAdd),
    DrawerMenuItem(ScreenRoutes.CHILD_RECORDS, "child_records", Icons.Default.FolderShared),
    DrawerMenuItem(ScreenRoutes.NEW_ASSESSMENT, "new_assessment", Icons.Default.Assignment),
    DrawerMenuItem(ScreenRoutes.FOLLOW_UP, "follow_up", Icons.Default.EventRepeat),
    DrawerMenuItem(ScreenRoutes.GROWTH_CHARTS, "growth_charts", Icons.Default.ShowChart),
    DrawerMenuItem(ScreenRoutes.REPORTS, "reports", Icons.Default.Assessment),
    DrawerMenuItem(ScreenRoutes.INDIVIDUAL_REPORT, "individual_reports", Icons.Default.Description),
    DrawerMenuItem(ScreenRoutes.BACKUP_RESTORE, "backup_restore", Icons.Default.Backup),
    DrawerMenuItem(ScreenRoutes.SYNC_CENTER, "sync_center", Icons.Default.CloudSync),
    DrawerMenuItem(ScreenRoutes.FACILITY_SETTINGS, "facility_settings", Icons.Default.Settings),
    DrawerMenuItem(ScreenRoutes.USER_MANAGEMENT, "user_management", Icons.Default.Group, adminOnly = true),
    DrawerMenuItem(ScreenRoutes.WHO_VALIDATION, "who_validation_tool", Icons.Default.Science)
)

@Composable
fun AppNavigationDrawerContent(
    currentRoute: String,
    currentUser: UserEntity?,
    getString: (String) -> String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = HealthTealContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChildCare,
                        contentDescription = null,
                        tint = HealthTealPrimary,
                        modifier = Modifier
                            .padding(8.dp)
                            .fillMaxSize()
                    )
                }
                Column {
                    Text(
                        text = getString("app_title"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = currentUser?.name ?: getString("health_worker"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Navigation Items
            Column(
                modifier = Modifier.weight(1f)
            ) {
                drawerMenuItems.forEach { item ->
                    if (!item.adminOnly || currentUser?.role == "ADMIN") {
                        val isSelected = currentRoute == item.route
                        NavigationDrawerItem(
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = getString(item.labelKey),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (item.isPart3Placeholder) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = "Part 3",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontSize = 9.sp,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = getString(item.labelKey)
                                )
                            },
                            selected = isSelected,
                            onClick = { onNavigate(item.route) },
                            modifier = Modifier
                                .padding(vertical = 2.dp)
                                .testTag("nav_item_${item.route}")
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Logout
            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_logout_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = getString("logout"),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = getString("logout"))
            }
        }
    }
}
