package com.example.a216196_norfadhilahmnasir_nelsonsana_project1

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellItemScreen(
    viewModel: SiswaViewModel, // ambil data dari ViewModel yang sama
    onNextButtonClicked: () -> Unit,
    onCancelButtonClicked: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // State untuk kawal dropdown kolej & masa
    var expandedKolej by remember { mutableStateOf(false) }
    var expandedFromAmPm by remember { mutableStateOf(false) }
    var expandedToAmPm by remember { mutableStateOf(false) }

    val senaraiKolej = listOf("KPZ", "KDO", "KAB", "KUO", "KBH", "KIB", "KIZ")
    val pilihanAmPm = listOf("am", "pm")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()) // skrin boleh scroll
    ) {
        // Tajuk skrin - warna Primary (Navy) sbb mode Jualan
        Text(
            text = "Sell Your Item",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- 1. SEKSYEN GAMBAR ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(2.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .clickable { /* logic pilih gambar produk */ },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Add Product Photo", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- SECTION A: BUTIRAN PRODUK ---
        SellSectionCard(title = "Product Details", icon = Icons.Default.ShoppingCart) {
            // Input Nama Produk
            OutlinedTextField(
                value = uiState.title,
                onValueChange = { viewModel.updateDetails(title = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("What are you selling?") },
                placeholder = { Text("e.g. Kipas Kecil") },
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // --- INPUT HARGA (Guna KeyboardType.Decimal) ---
            OutlinedTextField(
                value = uiState.price,
                onValueChange = { viewModel.updateDetails(price = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Price (RM)") },
                prefix = { Text("RM ", fontWeight = FontWeight.Bold) },
                // Paksa keyboard keluar nombor sahaja untuk harga
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Input Deskripsi
            OutlinedTextField(
                value = uiState.description,
                onValueChange = { viewModel.updateDetails(description = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Description") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pemilih Kuantiti - warna Biru Cair (tertiaryContainer)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Quantity", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (uiState.quantity > 1) viewModel.updateDetails(quantity = uiState.quantity - 1) },
                        modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(8.dp))
                    ) {
                        Text("-", color = MaterialTheme.colorScheme.onTertiaryContainer, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }

                    Text(
                        text = uiState.quantity.toString(),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(
                        onClick = { viewModel.updateDetails(quantity = uiState.quantity + 1) },
                        modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(8.dp))
                    ) {
                        Text("+", color = MaterialTheme.colorScheme.onTertiaryContainer, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }
        }

        // --- SECTION B: LOKASI ---
        SellSectionCard(title = "Location", icon = Icons.Default.Place) {
            // Dropdown Kolej/Fakulti
            ExposedDropdownMenuBox(
                expanded = expandedKolej,
                onExpandedChange = { expandedKolej = !expandedKolej }
            ) {
                OutlinedTextField(
                    value = uiState.college,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("College/Faculty") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedKolej) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedKolej,
                    onDismissRequest = { expandedKolej = false }
                ) {
                    senaraiKolej.forEach { kolej ->
                        DropdownMenuItem(
                            text = { Text(kolej) },
                            onClick = {
                                viewModel.updateDetails(college = kolej)
                                expandedKolej = false
                            }
                        )
                    }
                }
            }

            // Input Blok & Aras
            Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                OutlinedTextField(
                    value = uiState.block,
                    onValueChange = { viewModel.updateDetails(block = it) },
                    label = { Text("Block") },
                    modifier = Modifier.weight(1f).padding(end = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = uiState.aras,
                    onValueChange = { viewModel.updateDetails(aras = it) },
                    label = { Text("Level") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        // --- SECTION C: MASA PENGAMBILAN ---
        SellSectionCard(title = "Collection Time", icon = Icons.Default.DateRange) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = uiState.pickUpTimeFrom,
                    onValueChange = { viewModel.updateDetails(pickUpTimeFrom = it) },
                    label = { Text("From") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(Modifier.width(8.dp))
                SellTimeDropdown(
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
                SellTimeDropdown(
                    value = uiState.amPmTo,
                    expanded = expandedToAmPm,
                    onExpandChange = { expandedToAmPm = it },
                    onSelect = { viewModel.updateDetails(amPmTo = it) },
                    options = pilihanAmPm,
                    modifier = Modifier.weight(0.7f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Arahan tambahan untuk buyer
            OutlinedTextField(
                value = uiState.instructions,
                onValueChange = { viewModel.updateDetails(instructions = it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Pick-up Instructions") },
                minLines = 2,
                shape = RoundedCornerShape(12.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Butang SUBMIT - warna Navy (Primary)
        Button(
            onClick = onNextButtonClicked,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(4.dp)
        ) {
            Icon(Icons.Default.Send, null)
            Spacer(Modifier.width(8.dp))
            Text("SUBMIT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        // Butang CANCEL - patah balik
        TextButton(
            onClick = onCancelButtonClicked,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) {
            Text("Cancel", color = MaterialTheme.colorScheme.error, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

// --- PEMBANTU UI (CARD SEKSYEN JUALAN) ---
@Composable
fun SellSectionCard(title: String, icon: ImageVector, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 16.sp)
            }
            Divider(Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            content() // masukkan input fields kat sini
        }
    }
}

// --- PEMBANTU UI (DROPDOWN AM/PM) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellTimeDropdown(
    value: String,
    expanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    onSelect: (String) -> Unit,
    options: List<String>,
    modifier: Modifier
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { onExpandChange(it) },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(),
            shape = RoundedCornerShape(12.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandChange(false) }
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelect(opt)
                        onExpandChange(false)
                    }
                )
            }
        }
    }
}