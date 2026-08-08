package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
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
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import com.example.util.ReportExporter

enum class ReportTab { DAILY, MONTHLY }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val allAssessments by viewModel.allAssessments.collectAsState()
    val allChildren by viewModel.allChildren.collectAsState()

    var activeTab by remember { mutableStateOf(ReportTab.DAILY) }

    var selectedDate by remember { mutableStateOf("2026-08-06") }
    var selectedMonth by remember { mutableStateOf("August") }
    var selectedYear by remember { mutableStateOf("2026") }

    val totalAssessed = allAssessments.size
    val maleCount = remember(allAssessments, allChildren) {
        allAssessments.count { ass ->
            allChildren.find { it.childId == ass.childId }?.sex?.equals("Male", ignoreCase = true) == true
        }
    }
    val femaleCount = totalAssessed - maleCount

    val samCount = allAssessments.count { it.overallNutritionStatus.contains("SAM", ignoreCase = true) || it.oedemaPresent }
    val mamCount = allAssessments.count { it.overallNutritionStatus.contains("MAM", ignoreCase = true) }
    val normalCount = allAssessments.count { it.overallNutritionStatus.contains("Normal", ignoreCase = true) }

    val age0to5 = allAssessments.count { it.completedMonths in 0..5 }
    val age6to11 = allAssessments.count { it.completedMonths in 6..11 }
    val age12to23 = allAssessments.count { it.completedMonths in 12..23 }
    val age24to35 = allAssessments.count { it.completedMonths in 24..35 }
    val age36to47 = allAssessments.count { it.completedMonths in 36..47 }
    val age48to59 = allAssessments.count { it.completedMonths in 48..59 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Screen Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("reports_back_button")
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Icon(
                imageVector = Icons.Default.Assessment,
                contentDescription = null,
                tint = HealthTealPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Nutrition Reports (Offline Engine)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tab Selector
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = activeTab == ReportTab.DAILY,
                onClick = { activeTab = ReportTab.DAILY },
                label = { Text("Daily Nutrition Report", fontWeight = FontWeight.Bold) },
                modifier = Modifier.weight(1f).testTag("tab_daily_report")
            )
            FilterChip(
                selected = activeTab == ReportTab.MONTHLY,
                onClick = { activeTab = ReportTab.MONTHLY },
                label = { Text("Monthly Aggregated Report", fontWeight = FontWeight.Bold) },
                modifier = Modifier.weight(1f).testTag("tab_monthly_report")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons: Export & Print
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { ReportExporter.exportCsv(context, allAssessments, allChildren) },
                colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
                modifier = Modifier.weight(1f).height(48.dp).testTag("export_csv_button")
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("EXPORT CSV", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { ReportExporter.printReport(context, allAssessments, allChildren) },
                modifier = Modifier.weight(1f).height(48.dp).testTag("print_summary_report_button")
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("PRINT REPORT", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main Report Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (activeTab == ReportTab.DAILY) "Daily Assessment Summary ($selectedDate)" else "Monthly Aggregated Summary ($selectedMonth $selectedYear)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HealthTealPrimary
                )
                Text(
                    text = "Basic Health Post Betahani • Ward 4 • Nepal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Breakdown Section 1: Demographics & Gender
                Text(
                    text = "1. Demographic Breakdown",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                ReportMetricRow("Total Children Assessed", "$totalAssessed")
                ReportMetricRow("Male Children", "$maleCount (${if (totalAssessed>0) maleCount*100/totalAssessed else 0}%)")
                ReportMetricRow("Female Children", "$femaleCount (${if (totalAssessed>0) femaleCount*100/totalAssessed else 0}%)")

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                // Breakdown Section 2: Age Groups
                Text(
                    text = "2. Age Group Distribution (0–59 Months)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                ReportMetricRow("0–5 Months", "$age0to5")
                ReportMetricRow("6–11 Months", "$age6to11")
                ReportMetricRow("12–23 Months", "$age12to23")
                ReportMetricRow("24–35 Months", "$age24to35")
                ReportMetricRow("36–47 Months", "$age36to47")
                ReportMetricRow("48–59 Months", "$age48to59")

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                // Breakdown Section 3: Clinical Findings
                Text(
                    text = "3. Nutrition Clinical Findings (WHO & MUAC)",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                ReportMetricRow("Normal Nutrition", "$normalCount", StatusNormalGreen)
                ReportMetricRow("Moderate Wasting (MAM)", "$mamCount", StatusWarningOrange)
                ReportMetricRow("Severe Wasting / SAM", "$samCount", StatusDangerRed)
            }
        }
    }
}

@Composable
fun ReportMetricRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
