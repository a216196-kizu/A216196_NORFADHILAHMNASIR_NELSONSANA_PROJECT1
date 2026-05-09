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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController // NEW: Import untuk NavHostController

@Composable
fun SummaryScreen(
    viewModel: SiswaViewModel, // rujukan ViewModel untuk ambil data
    navController: NavHostController, // TAMBAH BARIS INI (NEW)
    onConfirmButtonClicked: () -> Unit, // fungsi hantar post
    onBackButtonClicked: () -> Unit // fungsi balik skrin borang untuk edit
) {
    // Ambil state terkini (apa yang user taip dalam borang)
    val uiState by viewModel.uiState.collectAsState()

    // Tentukan Tema Warna secara dinamik
    // Giveaway & Event guna Hijau (Secondary), Sell guna Navy (Primary)
    val themeColor = if (uiState.isFree) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

    // Tentukan Label Kategori secara dinamik
    val categoryLabel = when {
        uiState.isEvent -> "UKM Event / Aid"
        uiState.isFree -> "Giveaway Item"
        else -> "Sell Item"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = if (uiState.isEvent) "Review Event Details" else "Review Your Post",
            style = MaterialTheme.typography.headlineMedium,
            color = themeColor,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- SECTION 1: ITEM / EVENT DETAILS ---
        SummaryInfoCard(
            title = if (uiState.isEvent) "Event Information" else "Item Information",
            // Ikon dinamik mengikut jenis
            icon = when {
                uiState.isEvent -> Icons.Default.Star
                uiState.isFree -> Icons.Default.Favorite
                else -> Icons.Default.ShoppingCart
            },
            accentColor = themeColor
        ) {
            DetailRow(label = "Category", value = categoryLabel, valueColor = themeColor)
            DetailRow(label = "Title", value = uiState.title)

            // Maklumat tambahan khas untuk UKM EVENTS
            if (uiState.isEvent) {
                DetailRow(label = "Organizer", value = uiState.contactName)
                DetailRow(label = "Contact", value = uiState.contactPhone)
            }

            // Harga hanya muncul untuk SELL ITEM
            if (!uiState.isFree && !uiState.isEvent) {
                DetailRow(
                    label = "Price",
                    value = "RM ${uiState.price}",
                    valueColor = MaterialTheme.colorScheme.error
                )
            }

            DetailRow(label = "Quantity", value = "${uiState.quantity} Unit(s)")
            DetailRow(label = "Description", value = uiState.description)
        }

        // --- SECTION 2: LOCATION INFO ---
        SummaryInfoCard(
            title = "Location Details",
            icon = Icons.Default.LocationOn,
            accentColor = themeColor
        ) {
            if (uiState.isEvent) {
                // Untuk Event, paparkan alamat venue
                DetailRow(label = "Venue", value = uiState.address)
            } else {
                // Untuk Giveaway/Sell, paparkan Kolej & Blok
                DetailRow(label = "College", value = uiState.college)
                DetailRow(label = "Location", value = "Block ${uiState.block}, Aras ${uiState.aras}")
            }

            DetailRow(
                label = "Time Slot",
                value = "${uiState.pickUpTimeFrom} ${uiState.amPmFrom} - ${uiState.pickUpTimeTo} ${uiState.amPmTo}"
            )
        }

        // --- SECTION 3: INSTRUCTIONS ---
        SummaryInfoCard(
            title = "Extra Instructions",
            icon = Icons.Default.Info,
            accentColor = themeColor
        ) {
            Text(
                text = if (uiState.instructions.isEmpty()) "None" else uiState.instructions,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // --- BUTTONS ---
        Button(
            onClick = {
                // NEW: Parameter navController akan guna dlm skop naviagte if need
                // tapi logic utama confirm hantar post tetap melalui onConfirmButtonClicked()
                onConfirmButtonClicked()
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("CONFIRM & POST", fontWeight = FontWeight.Bold)
        }

        TextButton(
            onClick = onBackButtonClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Edit Details", color = Color.Gray)
        }
    }
}

// --- PEMBANTU UI ---
@Composable
fun SummaryInfoCard(title: String, icon: ImageVector, accentColor: Color, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = accentColor, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = title, fontWeight = FontWeight.Bold, color = accentColor)
            }
            Divider(Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
            content()
        }
    }
}

@Composable
fun DetailRow(label: String, value: String, valueColor: Color = Color.Unspecified) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
        Text(value, fontWeight = FontWeight.Bold, color = valueColor, style = MaterialTheme.typography.bodyLarge)
    }
}