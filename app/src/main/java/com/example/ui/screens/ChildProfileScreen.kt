package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChildEntity
import com.example.ui.MainViewModel
import com.example.ui.ScreenRoutes
import com.example.ui.components.AssessmentHistoryTable
import com.example.ui.components.PrintableProfileDialog
import com.example.ui.theme.HealthBlueContainer
import com.example.ui.theme.HealthTealContainer
import com.example.ui.theme.HealthTealPrimary
import com.example.ui.theme.StatusWarningOrangeBg
import com.example.util.AgeCalculator
import kotlinx.coroutines.launch

@Composable
fun ChildProfileScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val getString = { key: String -> viewModel.getString(key) }
    val child by viewModel.selectedChild.collectAsState()
    val facility by viewModel.facility.collectAsState()
    val allAssessments by viewModel.allAssessments.collectAsState()

    var showPrintDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    if (child == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Child record not found.")
        }
        return
    }

    val currentChild = child!!
    val childAssessments = remember(allAssessments, currentChild.childId) {
        allAssessments.filter { it.childId == currentChild.childId }
    }

    val age = remember(currentChild) {
        if (currentChild.dateOfBirthKnown && !currentChild.dateOfBirth.isNullOrBlank()) {
            AgeCalculator.calculateAge(currentChild.dateOfBirth)
        } else {
            AgeCalculator.calculateManualAge(
                currentChild.manualAgeMonths?.toString() ?: "0",
                currentChild.manualAgeDays?.toString() ?: "0"
            )
        }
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
                modifier = Modifier.testTag("child_profile_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = getString("child_profile"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Child Profile Details Card (Requirement 10)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = currentChild.childName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = HealthTealPrimary
                        )
                        Text(
                            text = "${getString("child_id")}: ${currentChild.childId}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (currentChild.sex.equals("Male", true)) HealthBlueContainer else StatusWarningOrangeBg
                    ) {
                        Text(
                            text = currentChild.sex,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // Age & DOB info
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = HealthTealContainer),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = getString("date_of_birth"), style = MaterialTheme.typography.labelSmall)
                            if (currentChild.dateOfBirthKnown && !currentChild.dateOfBirth.isNullOrBlank()) {
                                Text(
                                    text = currentChild.dateOfBirth,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentChild.dateOfBirthBS ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HealthTealPrimary
                                )
                            } else {
                                Text(
                                    text = getString("dob_unknown"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${getString("age_source")}: ${getString("manually_entered")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HealthTealPrimary
                                )
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = HealthTealContainer),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = getString("age_breakdown"), style = MaterialTheme.typography.labelSmall)
                            Text(
                                text = "${age.completedMonths} months",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${age.ageYears}y ${age.remainingDays}d (${age.ageGroup})",
                                style = MaterialTheme.typography.labelSmall,
                                color = HealthTealPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Family & Contact
                val contactDisp = currentChild.contactNumber?.ifBlank { null } ?: getString("contact_not_provided")
                Text(
                    text = getString("parent_info"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "${getString("mother_name")}: ${currentChild.motherName}")
                Text(text = "${getString("father_name")}: ${currentChild.fatherName}")
                Text(text = "${getString("contact_number")}: $contactDisp")

                Spacer(modifier = Modifier.height(8.dp))

                // Address
                Text(
                    text = getString("address_info"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "${currentChild.tole}, Ward ${currentChild.ward}, ${currentChild.municipality}, ${currentChild.district}, ${currentChild.province}")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons Row (Requirement 10)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { viewModel.selectChildForNewAssessment(currentChild.childId) },
                colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).testTag("btn_profile_new_assessment")
            ) {
                Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New Assessment", fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = { showEditDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(0.8f).testTag("btn_profile_edit")
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Edit", fontSize = 12.sp)
            }

            OutlinedButton(
                onClick = { showPrintDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(0.8f).testTag("btn_profile_print")
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Print", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Assessment History Section (Requirement 10 & 14)
        Text(
            text = getString("assessment_history"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        AssessmentHistoryTable(assessments = childAssessments, getString = getString)
    }

    // Print Dialog
    if (showPrintDialog) {
        PrintableProfileDialog(
            child = currentChild,
            facility = facility,
            assessments = childAssessments,
            getString = getString,
            onDismiss = { showPrintDialog = false }
        )
    }

    // Edit Dialog
    if (showEditDialog) {
        var editName by remember { mutableStateOf(currentChild.childName) }
        var editMother by remember { mutableStateOf(currentChild.motherName) }
        var editContact by remember { mutableStateOf(currentChild.contactNumber ?: "") }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(getString("edit_child")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text(getString("child_name")) }
                    )
                    OutlinedTextField(
                        value = editMother,
                        onValueChange = { editMother = it },
                        label = { Text(getString("mother_name")) }
                    )
                    OutlinedTextField(
                        value = editContact,
                        onValueChange = { editContact = it },
                        label = { Text(getString("contact_number")) }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val updated = currentChild.copy(
                                childName = editName,
                                motherName = editMother,
                                contactNumber = editContact,
                                updatedAt = System.currentTimeMillis()
                            )
                            viewModel.repository.saveChild(updated)
                            showEditDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
