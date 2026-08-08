package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AssessmentEntity
import com.example.ui.theme.*

@Composable
fun AssessmentHistoryTable(
    assessments: List<AssessmentEntity>,
    getString: (String) -> String
) {
    if (assessments.isEmpty()) {
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxWidth().padding(24.dp)
            ) {
                Text(
                    text = if (getString("language") == "ne") "कुनै मूल्याङ्कन अभिलेख भेटिएन।" else "No assessment records found.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                // Table Header
                Row(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = getString("assessment_date"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(90.dp)
                    )
                    Text(
                        text = getString("completed_months"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(70.dp)
                    )
                    Text(
                        text = getString("weight_kg"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(80.dp)
                    )
                    Text(
                        text = getString("height_length_cm"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(90.dp)
                    )
                    Text(
                        text = "WAZ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(70.dp)
                    )
                    Text(
                        text = "HAZ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(70.dp)
                    )
                    Text(
                        text = "WHZ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(70.dp)
                    )
                    Text(
                        text = getString("muac"),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(80.dp)
                    )
                    Text(
                        text = "Oedema",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(75.dp)
                    )
                    Text(
                        text = "Overall Status",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.width(230.dp)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                // Table Rows
                assessments.forEach { assessment ->
                    val statusStr = assessment.overallNutritionStatus
                    val isSam = statusStr.contains("SAM", ignoreCase = true) || statusStr.contains("Severe", ignoreCase = true) || assessment.oedemaPresent
                    val isMam = statusStr.contains("MAM", ignoreCase = true) || statusStr.contains("Moderate", ignoreCase = true) || statusStr.contains("Overweight", ignoreCase = true)

                    val statusBg = when {
                        isSam -> StatusSamRedBg
                        isMam -> StatusMamOrangeBg
                        statusStr.contains("Normal", ignoreCase = true) -> StatusNormalGreenBg
                        else -> StatusPendingYellowBg
                    }

                    val statusTextColor = when {
                        isSam -> StatusSamRed
                        isMam -> StatusMamOrange
                        statusStr.contains("Normal", ignoreCase = true) -> StatusNormalGreen
                        else -> StatusPendingYellow
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = assessment.assessmentDate,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(90.dp)
                        )
                        Text(
                            text = "${assessment.completedMonths}m ${assessment.remainingDays}d",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(70.dp)
                        )
                        Text(
                            text = "${String.format("%.2f", assessment.weightKg)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.width(80.dp)
                        )
                        Text(
                            text = "${String.format("%.1f", assessment.lengthHeightCm)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(90.dp)
                        )
                        Text(
                            text = assessment.waz?.let { String.format("%.2f", it) } ?: "—",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(70.dp)
                        )
                        Text(
                            text = assessment.haz?.let { String.format("%.2f", it) } ?: "—",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(70.dp)
                        )
                        Text(
                            text = assessment.whz?.let { String.format("%.2f", it) } ?: "—",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(70.dp)
                        )
                        Text(
                            text = "${String.format("%.1f", assessment.muacMm / 10.0)} cm",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.width(80.dp)
                        )
                        Text(
                            text = if (assessment.oedemaPresent) "Yes (${assessment.oedemaGrade})" else "No",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (assessment.oedemaPresent) FontWeight.Bold else FontWeight.Normal,
                            color = if (assessment.oedemaPresent) StatusSamRed else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(75.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = statusBg,
                            modifier = Modifier.width(230.dp)
                        ) {
                            Text(
                                text = statusStr,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusTextColor,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }
    }
}
