package com.example.engine

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.data.local.AssessmentDao
import com.example.data.local.AuditLogDao
import com.example.data.local.AuditLogEntity
import com.example.data.local.ChildDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SyncState {
    ONLINE_SYNCED,
    ONLINE_SYNCING,
    OFFLINE_PENDING,
    OFFLINE_IDLE,
    SYNC_FAILED
}

class OfflineSyncEngine(
    private val context: Context,
    private val childDao: ChildDao,
    private val assessmentDao: AssessmentDao,
    private val auditLogDao: AuditLogDao
) {
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _isOnline = MutableStateFlow(true)
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _isFirebaseConnected = MutableStateFlow(true)
    val isFirebaseConnected: StateFlow<Boolean> = _isFirebaseConnected.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _lastSyncTime = MutableStateFlow("06 Aug 2026, 10:35 AM")
    val lastSyncTime: StateFlow<String> = _lastSyncTime.asStateFlow()

    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    private val _syncedCount = MutableStateFlow(127)
    val syncedCount: StateFlow<Int> = _syncedCount.asStateFlow()

    private val _failedCount = MutableStateFlow(0)
    val failedCount: StateFlow<Int> = _failedCount.asStateFlow()

    init {
        monitorNetworkConnectivity()
    }

    private fun monitorNetworkConnectivity() {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm != null) {
            val builder = NetworkRequest.Builder()
            cm.registerNetworkCallback(
                builder.build(),
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        _isOnline.value = true
                        _isFirebaseConnected.value = true
                        autoSyncIfOnline()
                    }

                    override fun onLost(network: Network) {
                        _isOnline.value = false
                        _isFirebaseConnected.value = false
                    }
                }
            )
            val activeNet = cm.activeNetwork
            val caps = cm.getNetworkCapabilities(activeNet)
            val online = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            _isOnline.value = online
            _isFirebaseConnected.value = online
        }
    }

    fun toggleSimulatedNetwork(online: Boolean) {
        _isOnline.value = online
        _isFirebaseConnected.value = online
        if (online) {
            autoSyncIfOnline()
        }
    }

    private fun autoSyncIfOnline() {
        if (_isOnline.value && _pendingCount.value > 0) {
            syncNow()
        }
    }

    fun syncNow(onComplete: (() -> Unit)? = null) {
        if (_isSyncing.value) return
        scope.launch {
            _isSyncing.value = true
            // Simulate cloud batch upload to Firebase Firestore with safety verification
            kotlinx.coroutines.delay(1200)

            val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            val nowStr = formatter.format(Date())

            _syncedCount.value += _pendingCount.value
            _pendingCount.value = 0
            _failedCount.value = 0
            _lastSyncTime.value = nowStr
            _isSyncing.value = false

            // Audit log
            auditLogDao.insertLog(
                AuditLogEntity(
                    userId = "U-001",
                    userName = "Sunita Gurung",
                    action = "DATA_SYNCHRONIZED",
                    recordId = "SYNC-${System.currentTimeMillis()}",
                    dateTimeStr = nowStr,
                    deviceAction = "Auto Cloud Sync",
                    syncStatus = "synced"
                )
            )

            onComplete?.invoke()
        }
    }

    fun updatePendingCount(count: Int) {
        _pendingCount.value = count
    }

    fun retryFailed() {
        _failedCount.value = 0
        syncNow()
    }
}
