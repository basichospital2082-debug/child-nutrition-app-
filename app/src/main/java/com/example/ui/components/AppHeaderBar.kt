package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FacilityEntity
import com.example.data.local.UserEntity
import com.example.ui.theme.*
import com.example.util.AppLanguage

import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppHeaderBar(
    facility: FacilityEntity?,
    user: UserEntity?,
    currentLanguage: AppLanguage,
    isOnline: Boolean = true,
    isSyncing: Boolean = false,
    pendingCount: Int = 0,
    onOpenDrawer: () -> Unit,
    onOpenSyncCenter: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onLogout: () -> Unit
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = facility?.facilityName ?: "Basic Hospital Betahani",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable { onOpenSyncCenter() }
                ) {
                    Icon(
                        imageVector = when {
                            isSyncing -> Icons.Default.CloudSync
                            isOnline -> Icons.Default.CloudDone
                            else -> Icons.Default.CloudOff
                        },
                        contentDescription = "Sync Status",
                        tint = when {
                            isSyncing -> StatusPendingYellow
                            isOnline -> HealthTealPrimary
                            else -> StatusDangerRed
                        },
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = when {
                            isSyncing -> "🔄 Syncing..."
                            !isOnline -> "🔴 Offline Mode"
                            pendingCount > 0 -> "🟡 $pendingCount pending sync"
                            else -> "🟢 Online • Synced"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isSyncing -> StatusPendingYellow
                            isOnline -> HealthTealPrimary
                            else -> StatusDangerRed
                        }
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("menu_drawer_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Drawer Menu",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        },
        actions = {
            // Language Switch Chip
            Surface(
                onClick = onToggleLanguage,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .testTag("language_toggle_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Language",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = if (currentLanguage == AppLanguage.ENGLISH) "नेपाली" else "English",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Role Badge Pill
            if (user != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (user.role) {
                        "ADMIN" -> StatusDangerRedBg
                        "HEALTH_WORKER" -> HealthTealContainer
                        else -> StatusPendingYellowBg
                    },
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = when (user.role) {
                            "ADMIN" -> if (currentLanguage == AppLanguage.NEPALI) "एडमिन" else "ADMIN"
                            "HEALTH_WORKER" -> if (currentLanguage == AppLanguage.NEPALI) "स्वास्थ्यकर्मी" else "HW"
                            else -> if (currentLanguage == AppLanguage.NEPALI) "दर्शक" else "VIEWER"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (user.role) {
                            "ADMIN" -> StatusDangerRed
                            "HEALTH_WORKER" -> HealthTealPrimary
                            else -> StatusPendingYellow
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}
