package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.AssessmentEntity
import com.example.data.local.ChildEntity
import com.example.data.local.FacilityEntity
import com.example.data.local.UserEntity
import com.example.util.AgeCalculator
import com.example.util.BikramSambatConverter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class NutritionRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val facilityDao = db.facilityDao()
    private val childDao = db.childDao()
    private val assessmentDao = db.assessmentDao()
    val auditLogDao = db.auditLogDao()

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
            // Auto login as default Health Worker for convenience or let user login
            val defaultHw = userDao.getUserByEmail("hw@facility.org")
            _currentUser.value = defaultHw
        }
    }

    val allChildren: Flow<List<ChildEntity>> = childDao.getAllChildren()
    val allAssessments: Flow<List<AssessmentEntity>> = assessmentDao.getAllAssessments()
    val facility: Flow<FacilityEntity?> = facilityDao.getFacility()
    val allUsers: Flow<List<UserEntity>> = userDao.getAllUsers()

    fun getChildById(childId: String): Flow<ChildEntity?> = childDao.getChildFlowById(childId)

    fun getAssessmentsForChild(childId: String): Flow<List<AssessmentEntity>> =
        assessmentDao.getAssessmentsForChild(childId)

    suspend fun login(email: String, password: String): Boolean {
        val user = userDao.getUserByEmail(email.trim())
        return if (user != null && user.active) {
            _currentUser.value = user
            true
        } else {
            false
        }
    }

    fun setCurrentUserRolePreset(role: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val email = when (role) {
                "ADMIN" -> "admin@facility.org"
                "HEALTH_WORKER" -> "hw@facility.org"
                else -> "viewer@facility.org"
            }
            val user = userDao.getUserByEmail(email)
            if (user != null) {
                _currentUser.value = user
            }
        }
    }

    fun logout() {
        _currentUser.value = null
    }

    suspend fun saveChild(child: ChildEntity) {
        childDao.insertChild(child)
    }

    suspend fun saveAssessment(assessment: AssessmentEntity) {
        assessmentDao.insertAssessment(assessment)
    }

    suspend fun saveFacility(facilityEntity: FacilityEntity) {
        facilityDao.insertFacility(facilityEntity)
    }

    suspend fun saveUser(userEntity: UserEntity) {
        userDao.insertUser(userEntity)
    }

    suspend fun deleteChild(childId: String) {
        childDao.deleteChild(childId)
    }

    suspend fun deleteUser(uid: String) {
        userDao.deleteUser(uid)
    }

    private suspend fun seedInitialDataIfNeeded() {
        if (facilityDao.getFacilitySync() == null) {
            val defaultFacility = FacilityEntity(
                facilityId = "FAC-001",
                facilityName = "Basic Hospital Betahani",
                logoUrl = "",
                province = "Lumbini Province",
                district = "Banke",
                municipality = "Janaki Rural Municipality",
                ward = "4",
                address = "Betahani-4, Banke, Lumbini",
                phone = "+977-81-520100",
                email = "betahani.hospital@health.gov.np"
            )
            facilityDao.insertFacility(defaultFacility)

            val users = listOf(
                UserEntity(
                    uid = "USR-ADMIN-01",
                    name = "Dr. Rajesh Sharma (Admin)",
                    email = "admin@facility.org",
                    role = "ADMIN",
                    phone = "9858011111",
                    facilityId = "FAC-001"
                ),
                UserEntity(
                    uid = "USR-HW-01",
                    name = "Sunita Gurung (Health Worker)",
                    email = "hw@facility.org",
                    role = "HEALTH_WORKER",
                    phone = "9848022222",
                    facilityId = "FAC-001"
                ),
                UserEntity(
                    uid = "USR-VIEWER-01",
                    name = "Inspector Karki (Viewer)",
                    email = "viewer@facility.org",
                    role = "VIEWER",
                    phone = "9808033333",
                    facilityId = "FAC-001"
                )
            )
            userDao.insertUsers(users)

            val todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

            val child1 = ChildEntity(
                childId = "CHI-2026-0001",
                childName = "Aarav Sharma",
                sex = "Male",
                dateOfBirth = "2025-05-15",
                dateOfBirthBS = BikramSambatConverter.toNepaliBs("2025-05-15"),
                motherName = "Sita Sharma",
                fatherName = "Ram Sharma",
                caregiverName = "Sita Sharma",
                contactNumber = "9848012345",
                province = "Lumbini Province",
                district = "Banke",
                municipality = "Janaki Rural Municipality",
                ward = "4",
                tole = "Betahani Bazaar",
                facilityId = "FAC-001",
                createdBy = "Sunita Gurung"
            )

            val child2 = ChildEntity(
                childId = "CHI-2026-0002",
                childName = "Ananya Thapa",
                sex = "Female",
                dateOfBirth = "2024-11-20",
                dateOfBirthBS = BikramSambatConverter.toNepaliBs("2024-11-20"),
                motherName = "Laxmi Thapa",
                fatherName = "Hari Thapa",
                caregiverName = "Laxmi Thapa",
                contactNumber = "9808123456",
                province = "Lumbini Province",
                district = "Banke",
                municipality = "Janaki Rural Municipality",
                ward = "3",
                tole = "Ganeshpur",
                facilityId = "FAC-001",
                createdBy = "Sunita Gurung"
            )

            val child3 = ChildEntity(
                childId = "CHI-2026-0003",
                childName = "Bikash Chaudhary",
                sex = "Male",
                dateOfBirth = "2025-10-10",
                dateOfBirthBS = BikramSambatConverter.toNepaliBs("2025-10-10"),
                motherName = "Gita Chaudhary",
                fatherName = "Ashok Chaudhary",
                caregiverName = "Gita Chaudhary",
                contactNumber = "9812345678",
                province = "Lumbini Province",
                district = "Banke",
                municipality = "Janaki Rural Municipality",
                ward = "5",
                tole = "Belaspur",
                facilityId = "FAC-001",
                createdBy = "Sunita Gurung"
            )

            childDao.insertChildren(listOf(child1, child2, child3))

            // Seed initial assessments
            val age1 = AgeCalculator.calculateAge("2025-05-15", todayStr)
            val ass1 = AssessmentEntity(
                assessmentId = "ASS-2026-0001",
                childId = "CHI-2026-0001",
                facilityId = "FAC-001",
                assessmentDate = todayStr,
                assessmentTime = "10:30",
                assessedBy = "Sunita Gurung",
                weightKg = 9.85,
                lengthHeightCm = 76.2,
                measurementType = "Recumbent Length",
                muacMm = 142.0,
                oedemaPresent = false,
                ageInDays = age1.totalDays,
                completedMonths = age1.completedMonths,
                ageYears = age1.ageYears,
                remainingDays = age1.remainingDays,
                overallNutritionStatus = "Pending Part 2 calculation engine"
            )

            val age2 = AgeCalculator.calculateAge("2024-11-20", todayStr)
            val ass2 = AssessmentEntity(
                assessmentId = "ASS-2026-0002",
                childId = "CHI-2026-0002",
                facilityId = "FAC-001",
                assessmentDate = todayStr,
                assessmentTime = "11:15",
                assessedBy = "Sunita Gurung",
                weightKg = 11.4,
                lengthHeightCm = 82.5,
                measurementType = "Standing Height",
                muacMm = 138.0,
                oedemaPresent = false,
                ageInDays = age2.totalDays,
                completedMonths = age2.completedMonths,
                ageYears = age2.ageYears,
                remainingDays = age2.remainingDays,
                overallNutritionStatus = "Pending Part 2 calculation engine"
            )

            assessmentDao.insertAssessments(listOf(ass1, ass2))
        }
    }
}
