package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.AssessmentEntity
import com.example.data.local.ChildEntity
import com.example.data.local.FacilityEntity
import com.example.data.local.UserEntity
import com.example.data.repository.NutritionRepository
import com.example.util.AppLanguage
import com.example.util.LanguageProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

import com.example.data.local.AuditLogEntity
import com.example.engine.OfflineSyncEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = NutritionRepository(db)

    val syncEngine = OfflineSyncEngine(
        context = application,
        childDao = db.childDao(),
        assessmentDao = db.assessmentDao(),
        auditLogDao = db.auditLogDao()
    )

    fun logAuditAction(action: String, recordId: String, deviceAction: String) {
        viewModelScope.launch {
            val user = currentUser.value
            val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            db.auditLogDao().insertLog(
                AuditLogEntity(
                    userId = user?.uid ?: "USR-001",
                    userName = user?.name ?: "Sunita Gurung",
                    action = action,
                    recordId = recordId,
                    dateTimeStr = formatter.format(Date()),
                    deviceAction = deviceAction,
                    syncStatus = "synced"
                )
            )
        }
    }

    private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
    val facility: StateFlow<FacilityEntity?> = repository.facility
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allChildren: StateFlow<List<ChildEntity>> = repository.allChildren
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAssessments: StateFlow<List<AssessmentEntity>> = repository.allAssessments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentRoute = MutableStateFlow(ScreenRoutes.DASHBOARD)
    val currentRoute: StateFlow<String> = _currentRoute.asStateFlow()

    private val _selectedChildId = MutableStateFlow<String?>(null)
    val selectedChildId: StateFlow<String?> = _selectedChildId.asStateFlow()

    val selectedChild: StateFlow<ChildEntity?> = combine(
        allChildren,
        _selectedChildId
    ) { children, id ->
        if (id == null) null else children.find { it.childId == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == AppLanguage.ENGLISH) {
            AppLanguage.NEPALI
        } else {
            AppLanguage.ENGLISH
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _currentLanguage.value = lang
    }

    fun navigateTo(route: String, childId: String? = null) {
        if (childId != null) {
            _selectedChildId.value = childId
        }
        _currentRoute.value = route
    }

    fun selectChildAndNavigateToProfile(childId: String) {
        _selectedChildId.value = childId
        _currentRoute.value = ScreenRoutes.CHILD_PROFILE
    }

    fun selectChildForNewAssessment(childId: String) {
        _selectedChildId.value = childId
        _currentRoute.value = ScreenRoutes.NEW_ASSESSMENT
    }

    fun setRolePreset(role: String) {
        repository.setCurrentUserRolePreset(role)
    }

    fun logout() {
        repository.logout()
        _currentRoute.value = ScreenRoutes.LOGIN
    }

    fun getString(key: String): String {
        return LanguageProvider.getString(key, _currentLanguage.value)
    }

    // Dashboard metrics
    val totalChildrenCount: StateFlow<Int> = combine(allChildren) { children ->
        children.first().size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val maleChildrenCount: StateFlow<Int> = combine(allChildren) { children ->
        children.first().count { it.sex.equals("Male", ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val femaleChildrenCount: StateFlow<Int> = combine(allChildren) { children ->
        children.first().count { it.sex.equals("Female", ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val todaysAssessmentsCount: StateFlow<Int> = combine(allAssessments) { assessments ->
        val todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        assessments.first().count { it.assessmentDate == todayStr }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val followUpDueCount: StateFlow<Int> = combine(allChildren, allAssessments) { children, assessments ->
        // Children whose last assessment was more than 30 days ago or have no assessment
        val thirtyDaysAgo = LocalDate.now().minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        children.count { child ->
            val childAss = assessments.filter { it.childId == child.childId }
            if (childAss.isEmpty()) true
            else {
                val latestDate = childAss.maxOf { it.assessmentDate }
                latestDate <= thirtyDaysAgo
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
}
