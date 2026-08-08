package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChildEntity
import com.example.ui.MainViewModel
import com.example.ui.ScreenRoutes
import com.example.ui.theme.*
import com.example.util.AgeCalculator
import com.example.util.BikramSambatConverter
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun NewChildScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    onChildSaved: (String) -> Unit
) {
    val getString = { key: String -> viewModel.getString(key) }
    val facility by viewModel.facility.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allChildren by viewModel.allChildren.collectAsState()

    val nextIdNum = (allChildren.size + 1)
    val autoChildId = remember(allChildren.size) { "CHI-2026-${String.format("%04d", nextIdNum)}" }

    var childName by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf("Male") }

    var isDobKnown by remember { mutableStateOf(true) }
    val defaultDob = LocalDate.now().minusMonths(12).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    var dob by remember { mutableStateOf(defaultDob) }
    var manualAgeMonthsStr by remember { mutableStateOf("") }
    var manualAgeDaysStr by remember { mutableStateOf("") }

    var motherName by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var caregiverName by remember { mutableStateOf("") }
    var contactNumber by remember { mutableStateOf("") }
    var motherPatientId by remember { mutableStateOf("") }
    var birthOrder by remember { mutableStateOf("") }

    var province by remember { mutableStateOf(facility?.province ?: "Lumbini Province") }
    var district by remember { mutableStateOf(facility?.district ?: "Banke") }
    var municipality by remember { mutableStateOf(facility?.municipality ?: "Janaki Rural Municipality") }
    var ward by remember { mutableStateOf(facility?.ward ?: "4") }
    var tole by remember { mutableStateOf("Betahani") }

    val coroutineScope = rememberCoroutineScope()

    // Automatic Age Calculation & Validation
    val ageResult = remember(isDobKnown, dob, manualAgeMonthsStr, manualAgeDaysStr) {
        if (isDobKnown) {
            AgeCalculator.calculateAge(dob)
        } else {
            AgeCalculator.calculateManualAge(manualAgeMonthsStr, manualAgeDaysStr)
        }
    }

    val nepaliBsDob = remember(dob, isDobKnown) {
        if (isDobKnown) BikramSambatConverter.toNepaliBs(dob) else null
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
                modifier = Modifier.testTag("new_child_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = getString("new_child"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 1. Child Information Section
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

                Spacer(modifier = Modifier.height(12.dp))

                // Auto Child ID
                OutlinedTextField(
                    value = autoChildId,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(getString("child_id")) },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("child_id_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Child Name
                OutlinedTextField(
                    value = childName,
                    onValueChange = { childName = it },
                    label = { Text(getString("child_name") + " *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("child_name_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Sex Selector
                Text(
                    text = getString("sex") + " *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    FilterChip(
                        selected = sex == "Male",
                        onClick = { sex = "Male" },
                        label = { Text(getString("male")) },
                        leadingIcon = {
                            if (sex == "Male") Icon(Icons.Default.Check, contentDescription = null)
                        },
                        modifier = Modifier.weight(1f).testTag("sex_male_chip")
                    )
                    FilterChip(
                        selected = sex == "Female",
                        onClick = { sex = "Female" },
                        label = { Text(getString("female")) },
                        leadingIcon = {
                            if (sex == "Female") Icon(Icons.Default.Check, contentDescription = null)
                        },
                        modifier = Modifier.weight(1f).testTag("sex_female_chip")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // DOB Status Selection (DOB Known vs Unknown)
                Text(
                    text = getString("age_entry_option") + " *",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                ) {
                    FilterChip(
                        selected = isDobKnown,
                        onClick = { isDobKnown = true },
                        label = { Text(getString("dob_known")) },
                        leadingIcon = {
                            if (isDobKnown) Icon(Icons.Default.Check, contentDescription = null)
                        },
                        modifier = Modifier.weight(1f).testTag("dob_known_chip")
                    )
                    FilterChip(
                        selected = !isDobKnown,
                        onClick = { isDobKnown = false },
                        label = { Text(getString("dob_unknown")) },
                        leadingIcon = {
                            if (!isDobKnown) Icon(Icons.Default.Check, contentDescription = null)
                        },
                        modifier = Modifier.weight(1f).testTag("dob_unknown_chip")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (isDobKnown) {
                    // Date of Birth Entry
                    OutlinedTextField(
                        value = dob,
                        onValueChange = { dob = it },
                        label = { Text(getString("gregorian_dob") + " (YYYY-MM-DD) *") },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("dob_input")
                    )

                    if (nepaliBsDob != null) {
                        Text(
                            text = "${getString("nepali_bs_dob")}: $nepaliBsDob",
                            style = MaterialTheme.typography.bodySmall,
                            color = HealthTealPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                } else {
                    // Manual Age Entry (Completed Months & Optional Days)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = manualAgeMonthsStr,
                            onValueChange = { manualAgeMonthsStr = it.filter { char -> char.isDigit() } },
                            label = { Text(getString("manual_age_months") + " *") },
                            placeholder = { Text("0–59") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("manual_age_months_input")
                        )
                        OutlinedTextField(
                            value = manualAgeDaysStr,
                            onValueChange = { manualAgeDaysStr = it.filter { char -> char.isDigit() } },
                            label = { Text(getString("manual_age_days")) },
                            placeholder = { Text("0–30") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("manual_age_days_input")
                        )
                    }
                    Text(
                        text = "${getString("age_source")}: ${getString("manually_entered")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. Automatic Age Breakdown & Validation Display (Requirement 6 & 9)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (!ageResult.isValid) StatusDangerRedBg else HealthTealContainer
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = getString("age_breakdown"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (!ageResult.isValid) StatusDangerRed else HealthTealOnContainer
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (!ageResult.isValid && ageResult.errorMessageKey != null) {
                    // Age Error Alert Box
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Age Error",
                            tint = StatusDangerRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = getString(ageResult.errorMessageKey),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = StatusDangerRed
                        )
                    }
                } else {
                    // Age Breakdown Grid
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(text = getString("completed_months"), style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = "${ageResult.completedMonths} mos",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = HealthTealPrimary
                            )
                        }
                        Column {
                            Text(text = getString("age_years"), style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = "${ageResult.ageYears} yrs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = HealthTealPrimary
                            )
                        }
                        Column {
                            Text(text = getString("remaining_days"), style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = "${ageResult.remainingDays} days",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = HealthTealPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${getString("total_days")}: ${ageResult.totalDays} days",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "${getString("age_group")}: ${ageResult.ageGroup}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = HealthTealPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Parent / Caregiver Information
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = getString("parent_info"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = motherName,
                    onValueChange = { motherName = it },
                    label = { Text(getString("mother_name") + " *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("mother_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = fatherName,
                    onValueChange = { fatherName = it },
                    label = { Text(getString("father_name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("father_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = caregiverName,
                    onValueChange = { caregiverName = it },
                    label = { Text(getString("caregiver_name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("caregiver_name_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it },
                    label = { Text(getString("contact_number")) },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("contact_number_input")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. Address Details
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = getString("address_info"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = province,
                        onValueChange = { province = it },
                        label = { Text(getString("province")) },
                        modifier = Modifier.weight(1f).testTag("province_input")
                    )
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text(getString("district")) },
                        modifier = Modifier.weight(1f).testTag("district_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = municipality,
                        onValueChange = { municipality = it },
                        label = { Text(getString("municipality")) },
                        modifier = Modifier.weight(1.5f).testTag("municipality_input")
                    )
                    OutlinedTextField(
                        value = ward,
                        onValueChange = { ward = it },
                        label = { Text(getString("ward_no")) },
                        modifier = Modifier.weight(0.8f).testTag("ward_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = tole,
                    onValueChange = { tole = it },
                    label = { Text(getString("tole_village")) },
                    leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("tole_input")
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Save Child Button
        Button(
            enabled = ageResult.isValid && childName.isNotBlank() && motherName.isNotBlank(),
            onClick = {
                coroutineScope.launch {
                    val newChild = ChildEntity(
                        childId = autoChildId,
                        childName = childName.trim(),
                        sex = sex,
                        dateOfBirthKnown = isDobKnown,
                        ageCalculationMethod = if (isDobKnown) "DOB" else "MANUAL",
                        dateOfBirth = if (isDobKnown) dob else null,
                        dateOfBirthBS = if (isDobKnown) nepaliBsDob else null,
                        manualAgeMonths = if (!isDobKnown) manualAgeMonthsStr.toIntOrNull() else null,
                        manualAgeDays = if (!isDobKnown) (manualAgeDaysStr.toIntOrNull() ?: 0) else null,
                        motherName = motherName.trim(),
                        fatherName = fatherName.trim().ifEmpty { motherName.trim() },
                        caregiverName = caregiverName.trim().ifEmpty { motherName.trim() },
                        contactNumber = contactNumber.trim(),
                        province = province,
                        district = district,
                        municipality = municipality,
                        ward = ward,
                        tole = tole,
                        facilityId = facility?.facilityId ?: "FAC-001",
                        createdBy = currentUser?.name ?: "Health Worker"
                    )
                    viewModel.repository.saveChild(newChild)
                    onChildSaved(autoChildId)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("save_child_button")
        ) {
            Text(
                text = getString("save_child"),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
