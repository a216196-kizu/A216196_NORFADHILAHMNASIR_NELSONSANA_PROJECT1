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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    item: ItemUiState,
    onBackClick: () -> Unit
) {
    // State untuk pengiraan kuantiti secara dinamik
    var reserveQty by remember { mutableStateOf(1) }
    val pricePerUnit = item.price.toDoubleOrNull() ?: 0.0
    val totalPrice = pricePerUnit * reserveQty

    // Penentuan warna tema mengikut jenis item (Secondary untuk Hijau, Primary untuk Navy)
    val themeColor = if (item.isFree) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary

    // BUTTONS
    val actionText = when {
        item.isEvent -> "CLAIM ITEM"
        item.isFree -> "CLAIM ITEM"
        else -> "RESERVE ITEM"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            item.isEvent -> "UKM Events"
                            item.isFree -> "Free Item"
                            else -> "Buy Item"
                        },
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = themeColor)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            // --- 1. SEKSYEN GAMBAR ---
            Card(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.siswafeed),
                        contentDescription = null,
                        modifier = Modifier.size(120.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // --- 2. ITEM DETAILS ---
            DetailSectionHeader(icon = Icons.Default.Info, title = "Item Details", color = themeColor)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(0.5.dp, Color.LightGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = item.title, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = themeColor)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = item.description, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                    if (!item.isFree) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "RM ${String.format("%.2f", pricePerUnit)} / unit",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- 3. MAKLUMAT HUBUNGAN (Khas untuk UKM Events) ---
            if (item.isEvent) {
                DetailSectionHeader(icon = Icons.Default.Call, title = "Contact Information", color = themeColor)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = themeColor.copy(alpha = 0.05f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = item.contactName, fontWeight = FontWeight.Bold)
                        Text(text = item.contactPhone, color = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            // --- 4. PEMILIHAN KUANTITI ---
            DetailSectionHeader(icon = Icons.Default.List, title = "Quantity", color = themeColor)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // button Tambah/Tolak
                QuantityButton(label = "-", color = themeColor) { if (reserveQty > 1) reserveQty-- }
                Text(
                    text = reserveQty.toString(),
                    modifier = Modifier.padding(horizontal = 24.dp),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = themeColor
                )
                QuantityButton(label = "+", color = themeColor) { if (reserveQty < item.quantity) reserveQty++ }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- 5. LOKASI PENGAMBILAN ---
            DetailSectionHeader(icon = Icons.Default.LocationOn, title = "Pick-up Location", color = themeColor)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                if (item.isEvent) {
                    Text(text = item.address, fontWeight = FontWeight.Medium)
                } else {
                    Text(text = "College", fontSize = 12.sp, color = Color.Gray)
                    Text(text = item.college, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.padding(top = 8.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Block", fontSize = 12.sp, color = Color.Gray)
                            Text(text = item.block, fontWeight = FontWeight.Medium)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Level", fontSize = 12.sp, color = Color.Gray)
                            Text(text = item.aras, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- 6. KETERSEDIAAN MASA ---
            DetailSectionHeader(icon = Icons.Default.DateRange, title = "Availability", color = themeColor)
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Row {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "From", fontSize = 12.sp, color = Color.Gray)
                        Text(text = "${item.pickUpTimeFrom} ${item.amPmFrom}", fontWeight = FontWeight.Medium)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "To", fontSize = 12.sp, color = Color.Gray)
                        Text(text = "${item.pickUpTimeTo} ${item.amPmTo}", fontWeight = FontWeight.Medium)
                    }
                }

                if (item.instructions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Instructions", fontSize = 12.sp, color = Color.Gray)
                    Text(text = item.instructions, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- 7. BUTANG TINDAKAN AKHIR  ---
            Button(
                onClick = {
                    // Panggil onBackClick() supaya selepas tekan, dia automatik balik ke Home
                    onBackClick()
                },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                elevation = ButtonDefaults.buttonElevation(8.dp)
            ) {
                Text(text = actionText, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }

            if (!item.isFree) {
                Text(
                    text = "Total Payment: RM ${String.format("%.2f", totalPrice)}",
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// Komponen pembantu untuk Header setiap seksyen supaya seragam
@Composable
fun DetailSectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 12.dp)) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = color)
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, fontWeight = FontWeight.Bold, color = color, fontSize = 17.sp)
    }
}

// Komponen butang kuantiti yang lebih cantik dan responsif
@Composable
fun QuantityButton(label: String, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.size(40.dp).clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, color)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = label, color = color, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        }
    }
}