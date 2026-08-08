package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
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
import com.example.ui.theme.HealthBlueContainer
import com.example.ui.theme.HealthTealContainer
import com.example.ui.theme.HealthTealPrimary
import com.example.ui.theme.StatusWarningOrangeBg
import com.example.util.AgeCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChildRecordsScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val getString = { key: String -> viewModel.getString(key) }
    val children by viewModel.allChildren.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedGender by remember { mutableStateOf("All") } // "All", "Male", "Female"
    var selectedAgeGroup by remember { mutableStateOf("All") } // "All", "0–5 months", "6–11 months", etc.

    val ageGroups = listOf(
        "All",
        "0–5 months",
        "6–11 months",
        "12–23 months",
        "24–35 months",
        "36–47 months",
        "48–59 months"
    )

    // Filter Logic
    val filteredChildren = remember(children, searchQuery, selectedGender, selectedAgeGroup) {
        children.filter { child ->
            val matchesQuery = searchQuery.isBlank() ||
                    child.childId.contains(searchQuery, ignoreCase = true) ||
                    child.childName.contains(searchQuery, ignoreCase = true) ||
                    child.motherName.contains(searchQuery, ignoreCase = true) ||
                    child.fatherName.contains(searchQuery, ignoreCase = true) ||
                    (child.contactNumber?.contains(searchQuery, ignoreCase = true) == true)

            val matchesGender = selectedGender == "All" || child.sex.equals(selectedGender, ignoreCase = true)

            val childAgeResult = if (child.dateOfBirthKnown && !child.dateOfBirth.isNullOrBlank()) {
                AgeCalculator.calculateAge(child.dateOfBirth)
            } else {
                AgeCalculator.calculateManualAge(
                    child.manualAgeMonths?.toString() ?: "0",
                    child.manualAgeDays?.toString() ?: "0"
                )
            }
            val matchesAgeGroup = selectedAgeGroup == "All" || childAgeResult.ageGroup == selectedAgeGroup

            matchesQuery && matchesGender && matchesAgeGroup
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Title Row
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "${getString("child_records")} (${filteredChildren.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )

            FloatingActionButton(
                onClick = { onNavigate(ScreenRoutes.NEW_CHILD) },
                containerColor = HealthTealPrimary,
                contentColor = Color.White,
                modifier = Modifier
                    .size(44.dp)
                    .testTag("fab_add_child")
            ) {
                Icon(Icons.Default.Add, contentDescription = getString("new_child"))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search Bar (Requirement 15)
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(getString("search_placeholder"), fontSize = 13.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("child_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Gender Filter Chips
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = selectedGender == "All",
                onClick = { selectedGender = "All" },
                label = { Text(getString("all_genders")) },
                modifier = Modifier.testTag("filter_gender_all")
            )
            FilterChip(
                selected = selectedGender == "Male",
                onClick = { selectedGender = "Male" },
                label = { Text(getString("male")) },
                modifier = Modifier.testTag("filter_gender_male")
            )
            FilterChip(
                selected = selectedGender == "Female",
                onClick = { selectedGender = "Female" },
                label = { Text(getString("female")) },
                modifier = Modifier.testTag("filter_gender_female")
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Age Group Filter Scrollable Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(ageGroups) { group ->
                FilterChip(
                    selected = selectedAgeGroup == group,
                    onClick = { selectedAgeGroup = group },
                    label = { Text(if (group == "All") getString("all_age_groups") else group) },
                    modifier = Modifier.testTag("filter_age_${group.replace(" ", "_")}")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Children Records List
        if (filteredChildren.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "No matching child records found.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredChildren) { child ->
                    val age = if (child.dateOfBirthKnown && !child.dateOfBirth.isNullOrBlank()) {
                        AgeCalculator.calculateAge(child.dateOfBirth)
                    } else {
                        AgeCalculator.calculateManualAge(
                            child.manualAgeMonths?.toString() ?: "0",
                            child.manualAgeDays?.toString() ?: "0"
                        )
                    }
                    val dobDisplay = if (child.dateOfBirthKnown && !child.dateOfBirth.isNullOrBlank()) {
                        "DOB: ${child.dateOfBirth}"
                    } else {
                        "DOB: Unknown (Manual)"
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectChildAndNavigateToProfile(child.childId) }
                            .testTag("child_record_card_${child.childId}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = child.childName,
                                            style = MaterialTheme.typography.titleMedium,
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
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "ID: ${child.childId} | $dobDisplay",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = HealthTealContainer
                                ) {
                                    Text(
                                        text = "${age.completedMonths}m (${age.ageGroup})",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = HealthTealPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    Text(
                                        text = "Mother: ${child.motherName} | Contact: ${child.contactNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Address: ${child.tole}, Ward ${child.ward}, ${child.municipality}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.selectChildForNewAssessment(child.childId) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        modifier = Modifier.testTag("btn_assess_${child.childId}")
                                    ) {
                                        Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Assess", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
