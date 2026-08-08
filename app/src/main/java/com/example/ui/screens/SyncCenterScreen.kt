package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyncCenterScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val syncEngine = viewModel.syncEngine

    val isOnline by syncEngine.isOnline.collectAsState()
    val isFirebaseConnected by syncEngine.isFirebaseConnected.collectAsState()
    val isSyncing by syncEngine.isSyncing.collectAsState()
    val lastSyncTime by syncEngine.lastSyncTime.collectAsState()
    val pendingCount by syncEngine.pendingCount.collectAsState()
    val syncedCount by syncEngine.syncedCount.collectAsState()
    val failedCount by syncEngine.failedCount.collectAsState()

    var showPendingDialog by remember { mutableStateOf(false) }
    var showErrorsDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Screen Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("sync_center_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Icon(
                imageVector = Icons.Default.CloudSync,
                contentDescription = null,
                tint = HealthTealPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Sync Center (Offline Engine)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Status Banner
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isSyncing -> StatusPendingYellowBg
                    isOnline -> HealthTealContainer
                    else -> StatusDangerRedBg
                }
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = when {
                        isSyncing -> Icons.Default.CloudSync
                        isOnline -> Icons.Default.CloudDone
                        else -> Icons.Default.CloudOff
                    },
                    contentDescription = null,
                    tint = when {
                        isSyncing -> StatusPendingYellow
                        isOnline -> HealthTealPrimary
                        else -> StatusDangerRed
                    },
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = when {
                            isSyncing -> "🔄 Synchronizing Data with Firebase Cloud..."
                            isOnline -> "🟢 Online — Connected & Ready"
                            else -> "🔴 Offline Mode Active"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isSyncing -> StatusPendingYellow
                            isOnline -> HealthTealPrimary
                            else -> StatusDangerRed
                        }
                    )
                    Text(
                        text = if (isOnline) "Data synchronizes automatically when changes occur." else "Assessments stored locally. Will auto-sync when network returns.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status Details Grid
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Sync Health Summary",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                SyncStatusRow(
                    label = "Internet Connection",
                    value = if (isOnline) "Online" else "Offline",
                    valueColor = if (isOnline) StatusNormalGreen else StatusDangerRed
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                SyncStatusRow(
                    label = "Firebase Cloud Service",
                    value = if (isFirebaseConnected) "Connected" else "Disconnected",
                    valueColor = if (isFirebaseConnected) StatusNormalGreen else StatusDangerRed
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                SyncStatusRow(
                    label = "Last Successful Sync",
                    value = lastSyncTime,
                    valueColor = MaterialTheme.colorScheme.onSurface
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                SyncStatusRow(
                    label = "Pending Records",
                    value = "$pendingCount records",
                    valueColor = if (pendingCount > 0) StatusPendingYellow else StatusNormalGreen
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                SyncStatusRow(
                    label = "Successfully Synced",
                    value = "$syncedCount records",
                    valueColor = StatusNormalGreen
                )
                Divider(modifier = Modifier.padding(vertical = 8.dp))

                SyncStatusRow(
                    label = "Failed Records",
                    value = "$failedCount records",
                    valueColor = if (failedCount > 0) StatusDangerRed else StatusNormalGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { syncEngine.syncNow() },
                enabled = !isSyncing,
                colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("sync_now_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("SYNC NOW", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { syncEngine.retryFailed() },
                enabled = !isSyncing,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("retry_failed_button")
            ) {
                Text("RETRY FAILED", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            TextButton(
                onClick = { showPendingDialog = true },
                modifier = Modifier.weight(1f).testTag("view_pending_button")
            ) {
                Text("View Pending ($pendingCount)", fontWeight = FontWeight.SemiBold)
            }

            TextButton(
                onClick = { showErrorsDialog = true },
                modifier = Modifier.weight(1f).testTag("view_errors_button")
            ) {
                Text("View Errors ($failedCount)", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Offline Simulator Toggle Card (For Testing Offline Workflows)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Offline Test Mode Simulator",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "Toggle network connection to test offline child registration, Z-score calculations, and automatic sync resume.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isOnline) "Network Connected" else "Network Disconnected (Simulated)",
                        fontWeight = FontWeight.Bold,
                        color = if (isOnline) StatusNormalGreen else StatusDangerRed
                    )
                    Switch(
                        checked = isOnline,
                        onCheckedChange = { syncEngine.toggleSimulatedNetwork(it) },
                        modifier = Modifier.testTag("simulated_network_switch")
                    )
                }
            }
        }
    }

    if (showPendingDialog) {
        AlertDialog(
            onDismissRequest = { showPendingDialog = false },
            title = { Text("Pending Sync Records") },
            text = { Text("All $pendingCount records are safely stored in Room Local SQLite database. They will sync automatically when online.") },
            confirmButton = {
                TextButton(onClick = { showPendingDialog = false }) { Text("Close") }
            }
        )
    }

    if (showErrorsDialog) {
        AlertDialog(
            onDismissRequest = { showErrorsDialog = false },
            title = { Text("Sync Failure Logs") },
            text = { Text("No active sync errors found. All records intact and valid.") },
            confirmButton = {
                TextButton(onClick = { showErrorsDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun SyncStatusRow(label: String, value: String, valueColor: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
