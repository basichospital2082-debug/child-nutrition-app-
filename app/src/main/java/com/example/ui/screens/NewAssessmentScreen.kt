package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AssessmentEntity
import com.example.engine.*
import com.example.ui.MainViewModel
import com.example.ui.ScreenRoutes
import com.example.ui.theme.*
import com.example.util.AgeCalculator
import com.example.util.MeasurementValidator
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewAssessmentScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onAssessmentSaved: () -> Unit
) {
    val getString = { key: String -> viewModel.getString(key) }
    val facility by viewModel.facility.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val children by viewModel.allChildren.collectAsState()
    val allAssessments by viewModel.allAssessments.collectAsState()
    val selectedChild by viewModel.selectedChild.collectAsState()

    var activeChildId by remember { mutableStateOf(selectedChild?.childId ?: children.firstOrNull()?.childId ?: "") }

    val currentChild = remember(children, activeChildId) {
        children.find { it.childId == activeChildId }
    }

    val nextAssIdNum = (allAssessments.size + 1)
    val autoAssId = remember(allAssessments.size) { "ASS-2026-${String.format("%04d", nextAssIdNum)}" }

    val todayStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    val nowTimeStr = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))

    var assessmentDate by remember { mutableStateOf(todayStr) }
    var assessmentTime by remember { mutableStateOf(nowTimeStr) }

    var weightKgStr by remember { mutableStateOf("9.85") }
    var lengthHeightCmStr by remember { mutableStateOf("76.2") }
    var measurementType by remember { mutableStateOf("Recumbent Length") }

    var muacStr by remember { mutableStateOf("14.2") }
    var muacUnit by remember { mutableStateOf("cm") } // "cm" or "mm"

    var oedemaPresent by remember { mutableStateOf(false) }
    var oedemaGrade by remember { mutableStateOf("+") }
    var rightFoot by remember { mutableStateOf(true) }
    var leftFoot by remember { mutableStateOf(true) }
    var bothFeet by remember { mutableStateOf(true) }

    val coroutineScope = rememberCoroutineScope()

    // Child Selector Dropdown Expanded
    var childDropdownExpanded by remember { mutableStateOf(false) }

    // Measurement Validation Check (Requirement 12)
    val validationResult = remember(weightKgStr, lengthHeightCmStr, muacStr, muacUnit) {
        MeasurementValidator.validateMeasurements(
            weightKgStr = weightKgStr,
            lengthHeightCmStr = lengthHeightCmStr,
            muacStr = muacStr,
            muacUnit = muacUnit
        )
    }

    // Age Calculation
    val age = remember(currentChild, assessmentDate) {
        if (currentChild != null) {
            if (currentChild.dateOfBirthKnown && !currentChild.dateOfBirth.isNullOrBlank()) {
                AgeCalculator.calculateAge(currentChild.dateOfBirth, assessmentDate)
            } else {
                AgeCalculator.calculateManualAge(
                    currentChild.manualAgeMonths?.toString() ?: "0",
                    currentChild.manualAgeDays?.toString() ?: "0"
                )
            }
        } else {
            null
        }
    }

    // Part 2 WHO Engine Live Calculations
    val parsedWeight = weightKgStr.toDoubleOrNull() ?: 0.0
    val parsedHeight = lengthHeightCmStr.toDoubleOrNull() ?: 0.0

    val whoResult = remember(currentChild, age, parsedWeight, parsedHeight, measurementType, assessmentDate) {
        if (currentChild != null && age != null && parsedWeight > 0.0 && parsedHeight > 0.0) {
            WhoGrowthEngine.calculateZScores(
                dob = currentChild.dateOfBirth,
                assessmentDate = assessmentDate,
                completedMonths = age.completedMonths,
                ageInDays = age.totalDays,
                sex = currentChild.sex,
                weightKg = parsedWeight,
                lengthHeightCm = parsedHeight,
                measurementType = measurementType
            )
        } else null
    }

    val muacResult = remember(validationResult.convertedMuacMm, age) {
        if (age != null) {
            MuacEngine.classifyMuac(
                rawMuacValue = validationResult.convertedMuacMm,
                inputUnit = "mm",
                completedMonths = age.completedMonths
            )
        } else null
    }

    val overallResult = remember(whoResult, muacResult, oedemaPresent, oedemaGrade) {
        if (whoResult != null && muacResult != null) {
            NutritionStatusEngine.calculateOverallStatus(
                whoResult = whoResult,
                muacResult = muacResult,
                oedemaPresent = oedemaPresent,
                oedemaGrade = oedemaGrade
            )
        } else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("assessment_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = getString("new_assessment"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1. Child Selection Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = getString("child_info"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = childDropdownExpanded,
                    onExpandedChange = { childDropdownExpanded = !childDropdownExpanded }
                ) {
                    OutlinedTextField(
                        value = currentChild?.let { "${it.childName} (${it.childId})" } ?: "Select Child",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select Child *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = childDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("child_select_dropdown")
                    )

                    ExposedDropdownMenu(
                        expanded = childDropdownExpanded,
                        onDismissRequest = { childDropdownExpanded = false }
                    ) {
                        children.forEach { childItem ->
                            DropdownMenuItem(
                                text = { Text("${childItem.childName} (${childItem.childId}) - ${childItem.motherName}") },
                                onClick = {
                                    activeChildId = childItem.childId
                                    childDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                if (currentChild != null && age != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sex: ${currentChild.sex} | DOB: ${currentChild.dateOfBirth} | Age: ${age.completedMonths}m ${age.remainingDays}d (${age.ageGroup})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Assessment Information Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Assessment Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = assessmentDate,
                        onValueChange = { assessmentDate = it },
                        label = { Text(getString("assessment_date")) },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                        modifier = Modifier.weight(1.2f).testTag("assessment_date_input")
                    )
                    OutlinedTextField(
                        value = assessmentTime,
                        onValueChange = { assessmentTime = it },
                        label = { Text(getString("assessment_time")) },
                        modifier = Modifier.weight(0.8f).testTag("assessment_time_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = currentUser?.name ?: "Sunita Gurung",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(getString("assessed_by")) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("assessed_by_input")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Anthropometric Measurements Card (Requirement 11)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = getString("anthropometric_measurements"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Weight (kg)
                OutlinedTextField(
                    value = weightKgStr,
                    onValueChange = { weightKgStr = it },
                    label = { Text(getString("weight_kg") + " * (0.01 kg)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("weight_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Height/Length (cm)
                OutlinedTextField(
                    value = lengthHeightCmStr,
                    onValueChange = { lengthHeightCmStr = it },
                    label = { Text(getString("height_length_cm") + " * (0.1 cm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("height_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Measurement Method
                Text(
                    text = getString("measurement_method") + " *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    FilterChip(
                        selected = measurementType == "Recumbent Length",
                        onClick = { measurementType = "Recumbent Length" },
                        label = { Text(getString("recumbent_length"), fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).testTag("recumbent_chip")
                    )
                    FilterChip(
                        selected = measurementType == "Standing Height",
                        onClick = { measurementType = "Standing Height" },
                        label = { Text(getString("standing_height"), fontSize = 11.sp) },
                        modifier = Modifier.weight(1f).testTag("standing_chip")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // MUAC Input + Unit Selector
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = muacStr,
                        onValueChange = { muacStr = it },
                        label = { Text(getString("muac") + " *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("muac_input")
                    )

                    Row {
                        FilterChip(
                            selected = muacUnit == "cm",
                            onClick = { muacUnit = "cm" },
                            label = { Text("cm") },
                            modifier = Modifier.testTag("muac_unit_cm")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FilterChip(
                            selected = muacUnit == "mm",
                            onClick = { muacUnit = "mm" },
                            label = { Text("mm") },
                            modifier = Modifier.testTag("muac_unit_mm")
                        )
                    }
                }

                Text(
                    text = "Converted Internal Value: ${String.format("%.1f", validationResult.convertedMuacMm)} mm",
                    style = MaterialTheme.typography.bodySmall,
                    color = HealthTealPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Unrealistic Measurement Warning Box (Requirement 12)
        if (validationResult.hasWarning) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = StatusWarningOrangeBg),
                modifier = Modifier.fillMaxWidth().testTag("measurement_warning_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = StatusWarningOrange,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = getString("warn_measurement"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = StatusWarningOrange
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Oedema Questionnaire Card (Requirement 11)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Oedema Assessment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = getString("oedema_question") + " *",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    FilterChip(
                        selected = !oedemaPresent,
                        onClick = { oedemaPresent = false },
                        label = { Text("No") },
                        modifier = Modifier.weight(1f).testTag("oedema_no_chip")
                    )
                    FilterChip(
                        selected = oedemaPresent,
                        onClick = { oedemaPresent = true },
                        label = { Text("Yes") },
                        modifier = Modifier.weight(1f).testTag("oedema_yes_chip")
                    )
                }

                if (oedemaPresent) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = getString("oedema_grade") + " *",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        listOf("+", "++", "+++").forEach { grade ->
                            FilterChip(
                                selected = oedemaGrade == grade,
                                onClick = { oedemaGrade = grade },
                                label = { Text(grade, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f).testTag("oedema_grade_$grade")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = getString("oedema_site") + ":",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        FilterChip(
                            selected = rightFoot,
                            onClick = { rightFoot = !rightFoot },
                            label = { Text(getString("right_foot"), fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = leftFoot,
                            onClick = { leftFoot = !leftFoot },
                            label = { Text(getString("left_foot"), fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = bothFeet,
                            onClick = { bothFeet = !bothFeet },
                            label = { Text(getString("both_feet"), fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5. Live Computed WHO Results Card (Part 2 Engine Output)
        if (whoResult != null && muacResult != null && overallResult != null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when (overallResult.severity) {
                        NutritionSeverity.CRITICAL -> StatusSamRedBg
                        NutritionSeverity.WARNING -> StatusMamOrangeBg
                        NutritionSeverity.NORMAL -> HealthTealContainer
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth().testTag("live_who_results_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = if (overallResult.severity == NutritionSeverity.NORMAL) Icons.Default.Check else Icons.Default.Warning,
                            contentDescription = "Status",
                            tint = when (overallResult.severity) {
                                NutritionSeverity.CRITICAL -> StatusSamRed
                                NutritionSeverity.WARNING -> StatusMamOrange
                                NutritionSeverity.NORMAL -> HealthTealPrimary
                            },
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = overallResult.primaryStatus,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = when (overallResult.severity) {
                                NutritionSeverity.CRITICAL -> StatusSamRed
                                NutritionSeverity.WARNING -> StatusMamOrange
                                NutritionSeverity.NORMAL -> HealthTealPrimary
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "WAZ: ${whoResult.waz} SD | LAZ/HAZ: ${whoResult.haz} SD | WLZ/WHZ: ${whoResult.whz} SD | BMIZ: ${whoResult.bmiz} SD",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "MUAC: ${muacResult.muacCm} cm (${muacResult.classification}) • Oedema: ${overallResult.oedemaClassification}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (whoResult.hasMeasurementWarning) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = whoResult.warningMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = StatusSamRed
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Save Assessment Button
        Button(
            enabled = currentChild != null && weightKgStr.isNotBlank() && lengthHeightCmStr.isNotBlank() && muacStr.isNotBlank() && whoResult != null,
            onClick = {
                if (currentChild != null && age != null && whoResult != null && muacResult != null && overallResult != null) {
                    coroutineScope.launch {
                        val newAssessment = AssessmentEntity(
                            assessmentId = autoAssId,
                            childId = currentChild.childId,
                            facilityId = facility?.facilityId ?: "FAC-001",
                            assessmentDate = assessmentDate,
                            assessmentTime = assessmentTime,
                            assessedBy = currentUser?.name ?: "Sunita Gurung",
                            weightKg = whoResult.weightKg,
                            lengthHeightCm = whoResult.lengthHeightCm,
                            measurementType = measurementType,
                            muacMm = validationResult.convertedMuacMm,
                            oedemaPresent = oedemaPresent,
                            oedemaGrade = if (oedemaPresent) oedemaGrade else "",
                            rightFoot = rightFoot,
                            leftFoot = leftFoot,
                            bothFeet = bothFeet,
                            ageInDays = age.totalDays,
                            completedMonths = age.completedMonths,
                            ageYears = age.ageYears,
                            remainingDays = age.remainingDays,
                            dateOfBirthKnown = currentChild.dateOfBirthKnown,
                            ageCalculationMethod = currentChild.ageCalculationMethod,
                            manualAgeMonths = currentChild.manualAgeMonths,
                            manualAgeDays = currentChild.manualAgeDays,
                            waz = whoResult.waz,
                            wazClassification = whoResult.wazClassification,
                            haz = whoResult.haz,
                            hazClassification = whoResult.hazClassification,
                            whz = whoResult.whz,
                            whzClassification = whoResult.whzClassification,
                            bmiz = whoResult.bmiz,
                            bmizClassification = whoResult.bmizClassification,
                            muacClassification = muacResult.classification,
                            oedemaClassification = overallResult.oedemaClassification,
                            overallNutritionStatus = overallResult.primaryStatus,
                            calculationVersion = "PART_2_WHO"
                        )

                        viewModel.repository.saveAssessment(newAssessment)
                        onAssessmentSaved()
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_assessment_button")
        ) {
            Text(
                text = getString("save_assessment"),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
