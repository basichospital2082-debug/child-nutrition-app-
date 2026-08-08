package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MainViewModel
import com.example.ui.ScreenRoutes
import com.example.ui.components.AppHeaderBar
import com.example.ui.components.AppNavigationDrawerContent
import com.example.ui.screens.*
import com.example.ui.theme.ChildNutritionTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ChildNutritionTheme {
                val mainViewModel: MainViewModel = viewModel()
                val currentRoute by mainViewModel.currentRoute.collectAsState()
                val currentUser by mainViewModel.currentUser.collectAsState()
                val currentLanguage by mainViewModel.currentLanguage.collectAsState()
                val facility by mainViewModel.facility.collectAsState()

                val isOnline by mainViewModel.syncEngine.isOnline.collectAsState()
                val isSyncing by mainViewModel.syncEngine.isSyncing.collectAsState()
                val pendingCount by mainViewModel.syncEngine.pendingCount.collectAsState()

                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val coroutineScope = rememberCoroutineScope()

                val getString = { key: String -> mainViewModel.getString(key) }

                if (currentUser == null || currentRoute == ScreenRoutes.LOGIN) {
                    LoginScreen(
                        viewModel = mainViewModel,
                        onLoginSuccess = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) }
                    )
                } else {
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            AppNavigationDrawerContent(
                                currentRoute = currentRoute,
                                currentUser = currentUser,
                                getString = getString,
                                onNavigate = { route ->
                                    mainViewModel.navigateTo(route)
                                    coroutineScope.launch { drawerState.close() }
                                },
                                onLogout = {
                                    mainViewModel.logout()
                                    coroutineScope.launch { drawerState.close() }
                                }
                            )
                        }
                    ) {
                        Scaffold(
                            topBar = {
                                AppHeaderBar(
                                    facility = facility,
                                    user = currentUser,
                                    currentLanguage = currentLanguage,
                                    isOnline = isOnline,
                                    isSyncing = isSyncing,
                                    pendingCount = pendingCount,
                                    onOpenDrawer = {
                                        coroutineScope.launch { drawerState.open() }
                                    },
                                    onOpenSyncCenter = {
                                        mainViewModel.navigateTo(ScreenRoutes.SYNC_CENTER)
                                    },
                                    onToggleLanguage = { mainViewModel.toggleLanguage() },
                                    onLogout = { mainViewModel.logout() }
                                )
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                when (currentRoute) {
                                    ScreenRoutes.DASHBOARD -> DashboardScreen(
                                        viewModel = mainViewModel,
                                        onNavigate = { mainViewModel.navigateTo(it) }
                                    )
                                    ScreenRoutes.NEW_CHILD -> NewChildScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) },
                                        onChildSaved = { childId ->
                                            mainViewModel.selectChildAndNavigateToProfile(childId)
                                        }
                                    )
                                    ScreenRoutes.CHILD_RECORDS -> ChildRecordsScreen(
                                        viewModel = mainViewModel,
                                        onNavigate = { mainViewModel.navigateTo(it) }
                                    )
                                    ScreenRoutes.CHILD_PROFILE -> ChildProfileScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.CHILD_RECORDS) }
                                    )
                                    ScreenRoutes.NEW_ASSESSMENT -> NewAssessmentScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) },
                                        onAssessmentSaved = { mainViewModel.navigateTo(ScreenRoutes.CHILD_RECORDS) }
                                    )
                                    ScreenRoutes.FOLLOW_UP -> FollowUpScreen(
                                        viewModel = mainViewModel,
                                        onNavigateToNewAssessment = { childId ->
                                            mainViewModel.selectChildForNewAssessment(childId)
                                        }
                                    )
                                    ScreenRoutes.GROWTH_CHARTS -> GrowthChartsScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) }
                                    )
                                    ScreenRoutes.REPORTS -> ReportsScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) }
                                    )
                                    ScreenRoutes.INDIVIDUAL_REPORT -> IndividualReportScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) }
                                    )
                                    ScreenRoutes.BACKUP_RESTORE -> BackupRestoreScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) }
                                    )
                                    ScreenRoutes.SYNC_CENTER -> SyncCenterScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) }
                                    )
                                    ScreenRoutes.FACILITY_SETTINGS -> FacilitySettingsScreen(
                                        viewModel = mainViewModel
                                    )
                                    ScreenRoutes.USER_MANAGEMENT -> UserManagementScreen(
                                        viewModel = mainViewModel
                                    )
                                    ScreenRoutes.WHO_VALIDATION -> WhoValidationScreen(
                                        viewModel = mainViewModel,
                                        onNavigateBack = { mainViewModel.navigateTo(ScreenRoutes.DASHBOARD) }
                                    )
                                    else -> DashboardScreen(
                                        viewModel = mainViewModel,
                                        onNavigate = { mainViewModel.navigateTo(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
