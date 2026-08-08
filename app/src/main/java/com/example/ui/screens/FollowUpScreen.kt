package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.HealthTealContainer
import com.example.ui.theme.HealthTealPrimary
import com.example.ui.theme.StatusPendingYellow
import com.example.ui.theme.StatusPendingYellowBg
import com.example.util.AgeCalculator
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun FollowUpScreen(
    viewModel: MainViewModel,
    onNavigateToNewAssessment: (String) -> Unit
) {
    val getString = { key: String -> viewModel.getString(key) }
    val children by viewModel.allChildren.collectAsState()
    val allAssessments by viewModel.allAssessments.collectAsState()

    val thirtyDaysAgo = remember {
        LocalDate.now().minusDays(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    }

    val followUpChildren = remember(children, allAssessments) {
        children.filter { child ->
            val childAss = allAssessments.filter { it.childId == child.childId }
            if (childAss.isEmpty()) true
            else {
                val latest = childAss.maxOf { it.assessmentDate }
                latest <= thirtyDaysAgo
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.EventRepeat,
                contentDescription = null,
                tint = HealthTealPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${getString("follow_up")} (${followUpChildren.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = StatusPendingYellowBg),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Children listed below have no recent assessment in the last 30 days and require follow-up evaluation.",
                style = MaterialTheme.typography.bodySmall,
                color = StatusPendingYellow,
                modifier = Modifier.padding(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (followUpChildren.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "No follow-ups due at this time.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(followUpChildren) { child ->
                    val childAss = allAssessments.filter { it.childId == child.childId }
                    val lastDate = childAss.maxOfOrNull { it.assessmentDate } ?: "None"
                    val age = if (child.dateOfBirthKnown && !child.dateOfBirth.isNullOrBlank()) {
                        AgeCalculator.calculateAge(child.dateOfBirth)
                    } else {
                        AgeCalculator.calculateManualAge(
                            child.manualAgeMonths?.toString() ?: "0",
                            child.manualAgeDays?.toString() ?: "0"
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("follow_up_card_${child.childId}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = child.childName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ID: ${child.childId} | Mother: ${child.motherName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Last Assessment: $lastDate | Age: ${age.completedMonths}m",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HealthTealPrimary
                                    )
                                }

                                Button(
                                    onClick = { onNavigateToNewAssessment(child.childId) },
                                    colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("btn_followup_assess_${child.childId}")
                                ) {
                                    Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add Follow-up", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
