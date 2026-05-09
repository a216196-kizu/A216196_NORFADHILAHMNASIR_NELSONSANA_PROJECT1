package com.example.a216196_norfadhilahmnasir_nelsonsana_project1

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UKMEventScreen(
    viewModel: SiswaViewModel,
    onNextButtonClicked: () -> Unit,
    onCancelButtonClicked: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val themeColor = MaterialTheme.colorScheme.secondary // Consistent Green for Community/SDG

    // State for time dropdowns
    var expandedFromAmPm by remember { mutableStateOf(false) }
    var expandedToAmPm by remember { mutableStateOf(false) }
    val pilihanAmPm = listOf("am", "pm")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "UKM Community Event",
            style = MaterialTheme.typography.headlineMedium,
            color = themeColor,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- 1. PHOTO SECTION (Consistent with other forms) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .clickable { /* Logic to add photo */ },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(40.dp), tint = themeColor)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Add Event Photo", color = themeColor, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- SECTION A: EVENT DETAILS ---
        FormSectionCard(title = "Item Details", icon = Icons.Default.Info) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.updateDetails(title = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("What are you giving away?") },
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.description,
                onValueChange = { viewModel.updateDetails(description = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quantity Selector (Consistent with Giveaway UI)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Quantity", fontWeight = FontWeight.Bold, color = themeColor)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (uiState.quantity > 1) viewModel.updateDetails(quantity = uiState.quantity - 1) },
                        modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                    ) {
                        Text("-", color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                    Text(
                        text = uiState.quantity.toString(),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = themeColor
                    )
                    IconButton(
                        onClick = { viewModel.updateDetails(quantity = uiState.quantity + 1) },
                        modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                    ) {
                        Text("+", color = MaterialTheme.colorScheme.onSecondaryContainer, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }
        }

        // --- SECTION B: CONTACT INFO ---
        FormSectionCard(title = "Contact Information", icon = Icons.Default.AccountCircle) {
            OutlinedTextField(
                value = uiState.contactName,
                onValueChange = { viewModel.updateDetails(contactName = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Name / Organizer") },
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = uiState.contactPhone,
                onValueChange = { viewModel.updateDetails(contactPhone = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Phone Number") },
                placeholder = { Text("+601...") },
                shape = RoundedCornerShape(12.dp)
            )
        }

        // --- SECTION C: LOCATION ---
        FormSectionCard(title = "Pick-up Location", icon = Icons.Default.LocationOn) {
            OutlinedTextField(
                value = uiState.address,
                onValueChange = { viewModel.updateDetails(address = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Address / Venue Details") },
                placeholder = { Text("e.g. Lobi FTSM / Panggung Seni") },
                shape = RoundedCornerShape(12.dp)
            )
        }

        // --- SECTION D: AVAILABILITY ---
        FormSectionCard(title = "Availability", icon = Icons.Default.DateRange) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = uiState.pickUpTimeFrom,
                    onValueChange = { viewModel.updateDetails(pickUpTimeFrom = it) },
                    label = { Text("From") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.width(8.dp))
                TimeDropdown(
                    value = uiState.amPmFrom,
                    expanded = expandedFromAmPm,
                    onExpandChange = { expandedFromAmPm = it },
                    onSelect = { viewModel.updateDetails(amPmFrom = it) },
                    options = pilihanAmPm,
                    modifier = Modifier.weight(0.7f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = uiState.pickUpTimeTo,
                    onValueChange = { viewModel.updateDetails(pickUpTimeTo = it) },
                    label = { Text("To") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.width(8.dp))
                TimeDropdown(
                    value = uiState.amPmTo,
                    expanded = expandedToAmPm,
                    onExpandChange = { expandedToAmPm = it },
                    onSelect = { viewModel.updateDetails(amPmTo = it) },
                    options = pilihanAmPm,
                    modifier = Modifier.weight(0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- SUBMIT BUTTON ---
        Button(
            onClick = onNextButtonClicked,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(4.dp)
        ) {
            Icon(Icons.Default.Send, null)
            Spacer(Modifier.width(8.dp))
            Text("SUBMIT", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        TextButton(
            onClick = onCancelButtonClicked,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Cancel", color = MaterialTheme.colorScheme.error, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}