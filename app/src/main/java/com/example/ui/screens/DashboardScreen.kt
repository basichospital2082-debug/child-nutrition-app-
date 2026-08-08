package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.MainViewModel
import com.example.ui.ScreenRoutes
import com.example.ui.components.StatCard
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val getString = { key: String -> viewModel.getString(key) }

    val totalChildren by viewModel.totalChildrenCount.collectAsState()
    val todaysAssessments by viewModel.todaysAssessmentsCount.collectAsState()
    val maleCount by viewModel.maleChildrenCount.collectAsState()
    val femaleCount by viewModel.femaleChildrenCount.collectAsState()
    val followUpCount by viewModel.followUpDueCount.collectAsState()

    val children by viewModel.allChildren.collectAsState()
    val assessments by viewModel.allAssessments.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Hero Header Banner
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = HealthTealContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = getString("app_title"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = HealthTealOnContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "0–59 Months Assessment & Monitoring System",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HealthTealPrimary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.size(64.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.child_health_hero_1785947733954),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dashboard Summary Grid Cards (Requirement 4)
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatCard(
                title = getString("total_children"),
                count = totalChildren,
                icon = Icons.Default.ChildCare,
                containerColor = HealthTealContainer,
                contentColor = HealthTealPrimary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoutes.CHILD_RECORDS) }
            )
            StatCard(
                title = getString("todays_assessments"),
                count = todaysAssessments,
                icon = Icons.Default.Assessment,
                containerColor = HealthBlueContainer,
                contentColor = HealthBlueSecondary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoutes.CHILD_RECORDS) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            StatCard(
                title = getString("male_children"),
                count = maleCount,
                icon = Icons.Default.Male,
                containerColor = HealthBlueContainer,
                contentColor = HealthBlueSecondary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoutes.CHILD_RECORDS) }
            )
            StatCard(
                title = getString("female_children"),
                count = femaleCount,
                icon = Icons.Default.Female,
                containerColor = StatusWarningOrangeBg,
                contentColor = StatusWarningOrange,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(ScreenRoutes.CHILD_RECORDS) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        StatCard(
            title = getString("follow_up_due"),
            count = followUpCount,
            icon = Icons.Default.EventRepeat,
            containerColor = StatusPendingYellowBg,
            contentColor = StatusPendingYellow,
            onClick = { onNavigate(ScreenRoutes.FOLLOW_UP) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Quick Actions
        Text(
            text = "Quick Actions & Offline Tools",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = { onNavigate(ScreenRoutes.NEW_CHILD) },
                colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("btn_quick_new_child")
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = getString("new_child"), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { onNavigate(ScreenRoutes.NEW_ASSESSMENT) },
                colors = ButtonDefaults.buttonColors(containerColor = HealthBlueSecondary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("btn_quick_new_assessment")
            ) {
                Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = getString("new_assessment"), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { onNavigate(ScreenRoutes.GROWTH_CHARTS) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(44.dp).testTag("btn_quick_growth_charts")
            ) {
                Icon(Icons.Default.ShowChart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Growth Charts", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = { onNavigate(ScreenRoutes.REPORTS) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(44.dp).testTag("btn_quick_reports")
            ) {
                Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reports", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = { onNavigate(ScreenRoutes.SYNC_CENTER) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(44.dp).testTag("btn_quick_sync_center")
            ) {
                Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Sync Center", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recent Registered Children List Preview
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Recently Registered Children",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(
                onClick = { onNavigate(ScreenRoutes.CHILD_RECORDS) },
                modifier = Modifier.testTag("view_all_children_button")
            ) {
                Text("View All (${children.size})", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        children.take(3).forEach { child ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("dashboard_child_card_${child.childId}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth()
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = child.childName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (child.sex.equals("Male", true)) HealthBlueContainer else StatusWarningOrangeBg
                            ) {
                                Text(
                                    text = child.sex,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "ID: ${child.childId} | DOB: ${child.dateOfBirth}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Mother: ${child.motherName} | Contact: ${child.contactNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.selectChildAndNavigateToProfile(child.childId) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Profile", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
