package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Science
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
import com.example.engine.MuacEngine
import com.example.engine.NutritionSeverity
import com.example.engine.NutritionStatusEngine
import com.example.engine.WhoGrowthEngine
import com.example.ui.MainViewModel
import com.example.ui.theme.*

data class WhoTestCase(
    val title: String,
    val sex: String,
    val completedMonths: Int,
    val weightKg: Double,
    val lengthHeightCm: Double,
    val measurementType: String,
    val muacCm: Double,
    val oedemaPresent: Boolean,
    val oedemaGrade: String,
    val expectedWazRange: String,
    val expectedHazRange: String,
    val expectedWhzRange: String,
    val expectedStatus: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhoValidationScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val getString = { key: String -> viewModel.getString(key) }

    var sex by remember { mutableStateOf("Male") }
    var completedMonthsStr by remember { mutableStateOf("12") }
    var weightKgStr by remember { mutableStateOf("9.6") }
    var lengthHeightCmStr by remember { mutableStateOf(75.7.toString()) }
    var measurementType by remember { mutableStateOf("Recumbent Length") }
    var muacCmStr by remember { mutableStateOf("14.0") }
    var oedemaPresent by remember { mutableStateOf(false) }
    var oedemaGrade by remember { mutableStateOf("+") }

    val presetCases = listOf(
        WhoTestCase(
            title = "Test Case 1: Normal 12m Boy",
            sex = "Male",
            completedMonths = 12,
            weightKg = 9.6,
            lengthHeightCm = 75.7,
            measurementType = "Recumbent Length",
            muacCm = 14.5,
            oedemaPresent = false,
            oedemaGrade = "",
            expectedWazRange = "~ 0.00 SD",
            expectedHazRange = "~ 0.00 SD",
            expectedWhzRange = "~ 0.00 SD",
            expectedStatus = "Normal / Well Nourished"
        ),
        WhoTestCase(
            title = "Test Case 2: Severe Wasting (SAM) 18m Girl",
            sex = "Female",
            completedMonths = 18,
            weightKg = 6.8,
            lengthHeightCm = 78.5,
            measurementType = "Recumbent Length",
            muacCm = 11.2,
            oedemaPresent = false,
            oedemaGrade = "",
            expectedWazRange = "< -3.0 SD",
            expectedHazRange = "~ -1.5 SD",
            expectedWhzRange = "< -3.0 SD",
            expectedStatus = "Severe Acute Malnutrition (SAM)"
        ),
        WhoTestCase(
            title = "Test Case 3: SAM with Bilateral Pitting Oedema (24m Boy)",
            sex = "Male",
            completedMonths = 24,
            weightKg = 10.2,
            lengthHeightCm = 84.0,
            measurementType = "Standing Height",
            muacCm = 12.8,
            oedemaPresent = true,
            oedemaGrade = "++",
            expectedWazRange = "-1.5 SD",
            expectedHazRange = "-1.2 SD",
            expectedWhzRange = "-1.0 SD",
            expectedStatus = "SAM with Oedema (Emergency)"
        ),
        WhoTestCase(
            title = "Test Case 4: Severe Stunting (36m Girl)",
            sex = "Female",
            completedMonths = 36,
            weightKg = 11.0,
            lengthHeightCm = 85.0,
            measurementType = "Standing Height",
            muacCm = 13.5,
            oedemaPresent = false,
            oedemaGrade = "",
            expectedWazRange = "-2.2 SD",
            expectedHazRange = "< -3.0 SD",
            expectedWhzRange = "+0.5 SD",
            expectedStatus = "Severe Stunting"
        )
    )

    val months = completedMonthsStr.toIntOrNull() ?: 0
    val weight = weightKgStr.toDoubleOrNull() ?: 0.0
    val height = lengthHeightCmStr.toDoubleOrNull() ?: 0.0
    val muacVal = muacCmStr.toDoubleOrNull() ?: 0.0

    val whoResult = remember(months, sex, weight, height, measurementType) {
        WhoGrowthEngine.calculateZScores(
            dob = "2025-01-01",
            assessmentDate = "2026-01-01",
            completedMonths = months,
            ageInDays = (months * 30.4375).toLong(),
            sex = sex,
            weightKg = weight,
            lengthHeightCm = height,
            measurementType = measurementType
        )
    }

    val muacResult = remember(muacVal, months) {
        MuacEngine.classifyMuac(
            rawMuacValue = muacVal,
            inputUnit = "cm",
            completedMonths = months
        )
    }

    val overallResult = remember(whoResult, muacResult, oedemaPresent, oedemaGrade) {
        NutritionStatusEngine.calculateOverallStatus(
            whoResult = whoResult,
            muacResult = muacResult,
            oedemaPresent = oedemaPresent,
            oedemaGrade = oedemaGrade
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("who_validation_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Icon(
                imageVector = Icons.Default.Science,
                contentDescription = null,
                tint = HealthTealPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = getString("who_validation_tool"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Preset Test Vector Selectors
        Text(
            text = getString("preset_test_cases"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = HealthTealPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            presetCases.forEachIndexed { idx, tc ->
                OutlinedButton(
                    onClick = {
                        sex = tc.sex
                        completedMonthsStr = tc.completedMonths.toString()
                        weightKgStr = tc.weightKg.toString()
                        lengthHeightCmStr = tc.lengthHeightCm.toString()
                        measurementType = tc.measurementType
                        muacCmStr = tc.muacCm.toString()
                        oedemaPresent = tc.oedemaPresent
                        oedemaGrade = tc.oedemaGrade
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("load_preset_test_$idx")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = HealthTealPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tc.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Text(tc.expectedStatus, fontSize = 11.sp, color = HealthTealSecondary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Input Form
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = getString("test_calculator"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = sex == "Male",
                        onClick = { sex = "Male" },
                        label = { Text("Boy (Male)") },
                        modifier = Modifier.weight(1f).testTag("val_sex_male")
                    )
                    FilterChip(
                        selected = sex == "Female",
                        onClick = { sex = "Female" },
                        label = { Text("Girl (Female)") },
                        modifier = Modifier.weight(1f).testTag("val_sex_female")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = completedMonthsStr,
                        onValueChange = { completedMonthsStr = it },
                        label = { Text("Age (Months)") },
                        modifier = Modifier.weight(1f).testTag("val_months_input")
                    )
                    OutlinedTextField(
                        value = weightKgStr,
                        onValueChange = { weightKgStr = it },
                        label = { Text("Weight (kg)") },
                        modifier = Modifier.weight(1f).testTag("val_weight_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lengthHeightCmStr,
                        onValueChange = { lengthHeightCmStr = it },
                        label = { Text("Length/Height (cm)") },
                        modifier = Modifier.weight(1f).testTag("val_height_input")
                    )
                    OutlinedTextField(
                        value = muacCmStr,
                        onValueChange = { muacCmStr = it },
                        label = { Text("MUAC (cm)") },
                        modifier = Modifier.weight(1f).testTag("val_muac_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = measurementType == "Recumbent Length",
                        onClick = { measurementType = "Recumbent Length" },
                        label = { Text("Recumbent Length", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = measurementType == "Standing Height",
                        onClick = { measurementType = "Standing Height" },
                        label = { Text("Standing Height", fontSize = 11.sp) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Bilateral Pitting Oedema Present?", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Switch(
                        checked = oedemaPresent,
                        onCheckedChange = { oedemaPresent = it },
                        modifier = Modifier.testTag("val_oedema_switch")
                    )
                }

                if (oedemaPresent) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        listOf("+", "++", "+++").forEach { g ->
                            FilterChip(
                                selected = oedemaGrade == g,
                                onClick = { oedemaGrade = g },
                                label = { Text("Grade $g") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Computed Engine Output Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = when (overallResult.severity) {
                    NutritionSeverity.CRITICAL -> StatusSamRedBg
                    NutritionSeverity.WARNING -> StatusMamOrangeBg
                    NutritionSeverity.NORMAL -> HealthTealContainer
                }
            ),
            modifier = Modifier.fillMaxWidth().testTag("val_computed_result_card")
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (overallResult.severity == NutritionSeverity.NORMAL) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = when (overallResult.severity) {
                            NutritionSeverity.CRITICAL -> StatusSamRed
                            NutritionSeverity.WARNING -> StatusMamOrange
                            NutritionSeverity.NORMAL -> HealthTealPrimary
                        },
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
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
                        Text(
                            text = "Engine: WHO Child Growth Standards (LMS Algorithm)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))

                // Z-Score Grid
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ZScoreMetricBadge(
                        label = "WAZ (Weight/Age)",
                        zscore = whoResult.waz,
                        classification = whoResult.wazClassification,
                        modifier = Modifier.weight(1f)
                    )
                    ZScoreMetricBadge(
                        label = "LAZ/HAZ (Height/Age)",
                        zscore = whoResult.haz,
                        classification = whoResult.hazClassification,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ZScoreMetricBadge(
                        label = "WLZ/WHZ (Weight/Height)",
                        zscore = whoResult.whz,
                        classification = whoResult.whzClassification,
                        modifier = Modifier.weight(1f)
                    )
                    ZScoreMetricBadge(
                        label = "BMIZ (BMI/Age)",
                        zscore = whoResult.bmiz,
                        classification = whoResult.bmizClassification,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // MUAC & Oedema Details
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "MUAC: ${muacResult.muacCm} cm (${muacResult.classification})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Oedema Status: ${overallResult.oedemaClassification}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Summary: ${overallResult.diagnosticSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = HealthTealPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Clinical Care Pathway Box
                Text(
                    text = getString("clinical_action_pathway"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = overallResult.clinicalPathway,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun ZScoreMetricBadge(
    label: String,
    zscore: Double,
    classification: String,
    modifier: Modifier = Modifier
) {
    val badgeBg = when {
        zscore < -3.0 || zscore > 3.0 -> StatusSamRedBg
        zscore < -2.0 || zscore > 2.0 -> StatusMamOrangeBg
        else -> StatusNormalGreenBg
    }
    val badgeText = when {
        zscore < -3.0 || zscore > 3.0 -> StatusSamRed
        zscore < -2.0 || zscore > 2.0 -> StatusMamOrange
        else -> StatusNormalGreen
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = badgeBg,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "${if (zscore >= 0) "+" else ""}${String.format("%.2f", zscore)} SD",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = badgeText
            )
            Text(
                text = classification,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = badgeText
            )
        }
    }
}
