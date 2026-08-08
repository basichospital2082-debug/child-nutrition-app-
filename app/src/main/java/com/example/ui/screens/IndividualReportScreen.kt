package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AssessmentEntity
import com.example.data.local.ChildEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import com.example.util.ReportExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IndividualReportScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    childId: String? = null
) {
    val context = LocalContext.current
    val allChildren by viewModel.allChildren.collectAsState()
    val allAssessments by viewModel.allAssessments.collectAsState()

    val selectedChild = remember(childId, allChildren) {
        allChildren.find { it.childId == childId } ?: allChildren.firstOrNull()
    }

    val latestAssessment = remember(selectedChild, allAssessments) {
        if (selectedChild != null) {
            allAssessments.filter { it.childId == selectedChild.childId }
                .maxByOrNull { it.assessmentDate }
        } else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("individual_report_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Individual Child Nutrition Report",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Action Buttons Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    if (latestAssessment != null && selectedChild != null) {
                        ReportExporter.printReport(context, listOf(latestAssessment), listOf(selectedChild))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
                modifier = Modifier.weight(1f).height(46.dp).testTag("print_individual_pdf_button")
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("PRINT / PDF", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    if (latestAssessment != null && selectedChild != null) {
                        ReportExporter.exportCsv(context, listOf(latestAssessment), listOf(selectedChild))
                    }
                },
                modifier = Modifier.weight(1f).height(46.dp).testTag("export_individual_csv_button")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("EXPORT CSV", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Document Paper Frame (A4 Layout Style)
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Header Details
                Text(
                    text = "BASIC HEALTH POST BETAHANI",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )
                Text(
                    text = "Ward 4, Banke District, Lumbini Province, Nepal • Phone: +977-81-520111",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                Text(
                    text = "INDIVIDUAL CHILD NUTRITION ASSESSMENT REPORT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedChild != null && latestAssessment != null) {
                    // Section 1: Child Demographic Information
                    SectionHeader("1. Child Demographic Profile")
                    ReportDetailRow("Child ID", selectedChild.childId)
                    ReportDetailRow("Full Name", selectedChild.childName)
                    ReportDetailRow("Sex", selectedChild.sex)
                    val dobDisplay = if (selectedChild.dateOfBirthKnown && !selectedChild.dateOfBirth.isNullOrBlank()) {
                        "${selectedChild.dateOfBirth} (${selectedChild.dateOfBirthBS})"
                    } else {
                        "Unknown (Manually Entered Age)"
                    }
                    ReportDetailRow("Date of Birth", dobDisplay)
                    ReportDetailRow("Age at Assessment", "${latestAssessment.completedMonths} months ${latestAssessment.remainingDays} days")
                    ReportDetailRow("Mother / Caregiver", "${selectedChild.motherName} / ${selectedChild.caregiverName}")
                    ReportDetailRow("Address", "${selectedChild.municipality}-${selectedChild.ward}, ${selectedChild.district}")

                    Spacer(modifier = Modifier.height(12.dp))

                    // Section 2: Clinical Anthropometric Measurements
                    SectionHeader("2. Anthropometric Measurements")
                    ReportDetailRow("Assessment Date & Time", "${latestAssessment.assessmentDate} at ${latestAssessment.assessmentTime}")
                    ReportDetailRow("Weight (kg)", "${latestAssessment.weightKg} kg")
                    ReportDetailRow("Length / Height (cm)", "${latestAssessment.lengthHeightCm} cm (${latestAssessment.measurementType})")
                    ReportDetailRow("MUAC", "${latestAssessment.muacMm / 10.0} cm (${latestAssessment.muacMm} mm)")
                    ReportDetailRow("Bilateral Pitting Oedema", if (latestAssessment.oedemaPresent) "YES (${latestAssessment.oedemaGrade})" else "NO")

                    Spacer(modifier = Modifier.height(12.dp))

                    // Section 3: WHO Z-Score Classifications
                    SectionHeader("3. WHO Z-Score Standard Assessment")
                    ReportDetailRow("Weight-for-Age (WAZ)", "${latestAssessment.waz ?: "—"} SD (${latestAssessment.wazClassification ?: "Normal"})")
                    ReportDetailRow("Length/Height-for-Age (HAZ)", "${latestAssessment.haz ?: "—"} SD (${latestAssessment.hazClassification ?: "Normal"})")
                    ReportDetailRow("Weight-for-Length/Height (WHZ)", "${latestAssessment.whz ?: "—"} SD (${latestAssessment.whzClassification ?: "Normal"})")
                    ReportDetailRow("BMI-for-Age (BMIZ)", "${latestAssessment.bmiz ?: "—"} SD (${latestAssessment.bmizClassification ?: "Normal"})")
                    ReportDetailRow("MUAC Protocol Classification", latestAssessment.muacClassification ?: "Normal")

                    Spacer(modifier = Modifier.height(12.dp))

                    // Section 4: Overall Diagnosis
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = HealthTealContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "OVERALL NUTRITION DIAGNOSIS:",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = HealthTealPrimary
                            )
                            Text(
                                text = latestAssessment.overallNutritionStatus,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = StatusDangerRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Metadata Footer
                    Text(
                        text = "WHO Reference Dataset: WHO Child Growth Standards 2006 (0-60m)\nMUAC Protocol: Nepal National Guidelines 2026\nCalculation Engine: v1.0 Offline Engine • Assessed By: ${latestAssessment.assessedBy}",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(text = "No assessment record selected.", color = StatusDangerRed)
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = HealthTealPrimary,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
fun ReportDetailRow(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
