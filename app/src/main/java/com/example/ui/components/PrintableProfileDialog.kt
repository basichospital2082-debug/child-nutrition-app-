package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.AssessmentEntity
import com.example.data.local.ChildEntity
import com.example.data.local.FacilityEntity
import com.example.ui.theme.HealthTealContainer
import com.example.ui.theme.HealthTealPrimary

@Composable
fun PrintableProfileDialog(
    child: ChildEntity,
    facility: FacilityEntity?,
    assessments: List<AssessmentEntity>,
    getString: (String) -> String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.90f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Top Bar Action Buttons
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = getString("child_profile"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        Button(
                            onClick = { /* Print action */ },
                            colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
                            modifier = Modifier.testTag("dialog_print_button")
                        ) {
                            Icon(imageVector = Icons.Default.Print, contentDescription = "Print")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Print")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                // Scrollable Document Sheet
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .background(Color.White, shape = RoundedCornerShape(8.dp))
                        .padding(16.dp)
                ) {
                    // Medical Facility Header
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = facility?.facilityName ?: "Basic Hospital Betahani",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = HealthTealPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${facility?.address ?: "Betahani-4, Banke"} | ${facility?.phone ?: "+977-81-520100"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.DarkGray
                        )
                        Text(
                            text = getString("app_title"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Child Summary Table
                    Text(
                        text = "1. ${getString("child_info")}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthTealPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF7FBFB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "${getString("child_id")}: ", fontWeight = FontWeight.Bold)
                                Text(text = child.childId)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(text = "${getString("sex")}: ", fontWeight = FontWeight.Bold)
                                Text(text = child.sex)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "${getString("child_name")}: ", fontWeight = FontWeight.Bold)
                                Text(text = child.childName, fontWeight = FontWeight.SemiBold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "${getString("date_of_birth")}: ", fontWeight = FontWeight.Bold)
                                if (child.dateOfBirthKnown && !child.dateOfBirth.isNullOrBlank()) {
                                    Text(text = "${child.dateOfBirth} (${child.dateOfBirthBS})")
                                } else {
                                    Text(text = "${getString("dob_unknown")} (${getString("manually_entered")})")
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "${getString("mother_name")}: ", fontWeight = FontWeight.Bold)
                                Text(text = child.motherName)
                                Spacer(modifier = Modifier.weight(1f))
                                Text(text = "${getString("contact_number")}: ", fontWeight = FontWeight.Bold)
                                Text(text = child.contactNumber?.ifBlank { null } ?: getString("contact_not_provided"))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "${getString("address_info")}: ", fontWeight = FontWeight.Bold)
                                Text(text = "${child.tole}, Ward ${child.ward}, ${child.municipality}, ${child.district}")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Assessments Table
                    Text(
                        text = "2. ${getString("assessment_history")}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = HealthTealPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    AssessmentHistoryTable(assessments = assessments, getString = getString)

                    Spacer(modifier = Modifier.height(24.dp))

                    // Signatures
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "______________________", color = Color.Gray)
                            Text(text = getString("assessed_by"), style = MaterialTheme.typography.labelMedium)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "______________________", color = Color.Gray)
                            Text(text = "Health Facility Stamp", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
