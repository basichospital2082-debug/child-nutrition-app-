package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FacilityEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.HealthTealPrimary
import kotlinx.coroutines.launch

@Composable
fun FacilitySettingsScreen(
    viewModel: MainViewModel
) {
    val getString = { key: String -> viewModel.getString(key) }
    val facility by viewModel.facility.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    var facilityName by remember(facility) { mutableStateOf(facility?.facilityName ?: "Basic Hospital Betahani") }
    var logoUrl by remember(facility) { mutableStateOf(facility?.logoUrl ?: "") }
    var province by remember(facility) { mutableStateOf(facility?.province ?: "Lumbini Province") }
    var district by remember(facility) { mutableStateOf(facility?.district ?: "Banke") }
    var municipality by remember(facility) { mutableStateOf(facility?.municipality ?: "Janaki Rural Municipality") }
    var ward by remember(facility) { mutableStateOf(facility?.ward ?: "4") }
    var address by remember(facility) { mutableStateOf(facility?.address ?: "Betahani-4, Banke, Lumbini") }
    var phone by remember(facility) { mutableStateOf(facility?.phone ?: "+977-81-520100") }
    var email by remember(facility) { mutableStateOf(facility?.email ?: "betahani.hospital@health.gov.np") }

    var saveSuccessMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val isAdmin = currentUser?.role == "ADMIN"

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
            Icon(
                imageVector = Icons.Default.Business,
                contentDescription = null,
                tint = HealthTealPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = getString("facility_settings"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = HealthTealPrimary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (!isAdmin) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Only ADMIN users can modify facility configurations.",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Facility Name
                OutlinedTextField(
                    value = facilityName,
                    onValueChange = { facilityName = it },
                    readOnly = !isAdmin,
                    label = { Text(getString("facility_name")) },
                    leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("facility_name_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Facility Logo URL
                OutlinedTextField(
                    value = logoUrl,
                    onValueChange = { logoUrl = it },
                    readOnly = !isAdmin,
                    label = { Text(getString("facility_logo")) },
                    modifier = Modifier.fillMaxWidth().testTag("facility_logo_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Address & Phone
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    readOnly = !isAdmin,
                    label = { Text("Address") },
                    leadingIcon = { Icon(Icons.Default.Place, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("facility_address_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = province,
                        onValueChange = { province = it },
                        readOnly = !isAdmin,
                        label = { Text(getString("province")) },
                        modifier = Modifier.weight(1f).testTag("facility_province_input")
                    )
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        readOnly = !isAdmin,
                        label = { Text(getString("district")) },
                        modifier = Modifier.weight(1f).testTag("facility_district_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = municipality,
                        onValueChange = { municipality = it },
                        readOnly = !isAdmin,
                        label = { Text(getString("municipality")) },
                        modifier = Modifier.weight(1.5f).testTag("facility_municipality_input")
                    )
                    OutlinedTextField(
                        value = ward,
                        onValueChange = { ward = it },
                        readOnly = !isAdmin,
                        label = { Text(getString("ward_no")) },
                        modifier = Modifier.weight(0.8f).testTag("facility_ward_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        readOnly = !isAdmin,
                        label = { Text(getString("phone")) },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        modifier = Modifier.weight(1f).testTag("facility_phone_input")
                    )
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        readOnly = !isAdmin,
                        label = { Text(getString("email_address")) },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        modifier = Modifier.weight(1f).testTag("facility_email_input")
                    )
                }

                if (saveSuccessMessage != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = saveSuccessMessage!!,
                        color = HealthTealPrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (isAdmin) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            coroutineScope.launch {
                                val updatedFacility = FacilityEntity(
                                    facilityId = facility?.facilityId ?: "FAC-001",
                                    facilityName = facilityName.trim(),
                                    logoUrl = logoUrl.trim(),
                                    province = province.trim(),
                                    district = district.trim(),
                                    municipality = municipality.trim(),
                                    ward = ward.trim(),
                                    address = address.trim(),
                                    phone = phone.trim(),
                                    email = email.trim(),
                                    updatedAt = System.currentTimeMillis()
                                )
                                viewModel.repository.saveFacility(updatedFacility)
                                saveSuccessMessage = "Facility settings saved successfully!"
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = HealthTealPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_facility_settings_button")
                    ) {
                        Text(
                            text = getString("save_settings"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
