package com.example.a216196_norfadhilahmnasir_nelsonsana_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a216196_norfadhilahmnasir_nelsonsana_project1.ui.theme.A216196_NORFADHILAHMNASIR_NELSONSANA_PROJECT1Theme

// Define Screens, guna untuk urus nama2 skrin (routes), bagi tersusun
enum class SiswaScreen {
    Home,
    FreeItemForm,
    SellItemForm,
    UKMEventForm,
    Summary,
    Details
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A216196_NORFADHILAHMNASIR_NELSONSANA_PROJECT1Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SiswaApp()
                }
            }
        }
    }
}

// ---FUNGSI UTAMA---
@Composable
fun SiswaApp() {
    val navController = rememberNavController() // navController urus pergerakan screen
    val viewModel: SiswaViewModel = viewModel() // viewModel urus data

    // NavHost Initilize semua skrin routes
    NavHost(navController = navController, startDestination = SiswaScreen.Home.name) {

        // Homepage Screen
        composable(route = SiswaScreen.Home.name) {
            SiswaHomeContainer(navController = navController, viewModel = viewModel)
        }

        // Free Item Form Screen
        composable(route = SiswaScreen.FreeItemForm.name) {
            viewModel.updateDetails(isFree = true)
            FreeItemScreen(
                viewModel = viewModel,
                onNextButtonClicked = { navController.navigate(SiswaScreen.Summary.name) },
                onCancelButtonClicked = { navController.popBackStack() }
            )
        }

        // Sell Item Form Screen
        composable(route = SiswaScreen.SellItemForm.name) {
            viewModel.updateDetails(isFree = false)
            SellItemScreen(
                viewModel = viewModel,
                onNextButtonClicked = { navController.navigate(SiswaScreen.Summary.name) },
                onCancelButtonClicked = { navController.popBackStack() }
            )
        }

        // UKM Events Form Screen
        composable(route = SiswaScreen.UKMEventForm.name) {
            viewModel.updateDetails(isFree = true, isEvent = true)
            UKMEventScreen(
                viewModel = viewModel,
                onNextButtonClicked = { navController.navigate(SiswaScreen.Summary.name) },
                onCancelButtonClicked = { navController.popBackStack() }
            )
        }

        // Summary Screen
        composable(route = SiswaScreen.Summary.name) {
            SummaryScreen(
                viewModel = viewModel,
                // NEW: Gunakan NavController dlm Summary untuk back stack
                navController = navController,
                onConfirmButtonClicked = {
                    // NEW: Simpan data ke list dlm ViewModel sebelum balik Home
                    viewModel.confirmAndPost()
                    navController.popBackStack(SiswaScreen.Home.name, inclusive = false)
                },
                onBackButtonClicked = { navController.popBackStack() }
            )
        }

        //Item Details Screen
        composable(route = SiswaScreen.Details.name) {
            val selectedItem by viewModel.selectedItem.collectAsState()
            selectedItem?.let { item ->
                ItemDetailScreen(
                    item = item,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
// --- Hompage Screen ---
fun SiswaHomeContainer(navController: NavHostController, viewModel: SiswaViewModel) {
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            SiswaBottomMenu(onAddClick = { showBottomSheet = true })
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            SiswaFeedLayout(
                onFreeClick = {
                    viewModel.resetOrder()
                    viewModel.updateDetails(isFree = true)
                    navController.navigate(SiswaScreen.FreeItemForm.name)
                },
                onSellClick = {
                    viewModel.resetOrder()
                    viewModel.updateDetails(isFree = false)
                    navController.navigate(SiswaScreen.SellItemForm.name)
                },
                // NEW: Hantar viewModel ke Feed supaya data dinamik boleh dibaca
                viewModel = viewModel,
                navController = navController
            )
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp, start = 16.dp, end = 16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    ListItem(
                        headlineContent = { Text("UKM Events", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Free items from any UKM Events") },
                        leadingContent = { Text("🔥", fontSize = 28.sp) },
                        modifier = Modifier.clickable {
                            viewModel.updateDetails(isFree = true, isEvent = true)
                            showBottomSheet = false
                            navController.navigate(SiswaScreen.UKMEventForm.name)
                        }
                    )
                    ListItem(
                        headlineContent = { Text("Giveaway", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Give away free items") },
                        leadingContent = { Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(30.dp)) },
                        modifier = Modifier.clickable {
                            viewModel.updateDetails(isFree = true)
                            showBottomSheet = false
                            navController.navigate(SiswaScreen.FreeItemForm.name)
                        }
                    )
                    ListItem(
                        headlineContent = { Text("Sell Item", fontWeight = FontWeight.Bold) },
                        supportingContent = { Text("Sell Cheap items") },
                        leadingContent = { Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(30.dp)) },
                        modifier = Modifier.clickable {
                            viewModel.updateDetails(isFree = false)
                            showBottomSheet = false
                            navController.navigate(SiswaScreen.SellItemForm.name)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun SiswaFeedLayout(
    onFreeClick: () -> Unit,
    onSellClick: () -> Unit,
    viewModel: SiswaViewModel,
    navController: NavHostController
) {
    var searchQuery by remember { mutableStateOf("") }
    var finalSearch by remember { mutableStateOf("") }
    var selectedCollege by remember { mutableStateOf("KPZ") }

    // NEW: Ambil data live dari ViewModel untuk paparan dinamik
    val allPosts by viewModel.postList.collectAsState()

    Column(
        modifier = Modifier
            .statusBarsPadding()
            .fillMaxSize()
            .padding(16.dp)
            .padding(bottom = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // ---HEADER ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            val logo = painterResource(R.drawable.siswafeed)
            Image(
                painter = logo,
                contentDescription = "SiswaFeed Logo",
                modifier = Modifier.size(75.dp).padding(4.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "SiswaFeed",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Sharing at UKM",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---GREETING CARD---
        var expanded by remember { mutableStateOf(false) }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                ),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Face, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Welcome back, Fadhilah!",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                if (expanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "💡 Campus Tip: Always meet in public areas like the library or cafe when exchanging items!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ---BUTTONS (Give & Sell) ---
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onFreeClick,
                modifier = Modifier.weight(1f).padding(end = 6.dp).height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Favorite, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Giveaway")
            }
            Button(
                onClick = onSellClick,
                modifier = Modifier.weight(1f).padding(start = 6.dp).height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sell Item")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- UKM EVENTS ---
        Text(
            text = " 🔥  UKM Events",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
            // NEW: Dummy Events now have click actions to see details
            RescueBox(
                name = "Ramadhan: Bubur Lambuk KPZ",
                stock = "45 left",
                onClick = {
                    viewModel.selectItem(ItemUiState(title = "Bubur Lambuk KPZ", quantity = 45, isFree = true, isEvent = true, address = "Lobi KPZ", description = "Delicious Ramadhan bubur lambuk for all students."))
                    navController.navigate(SiswaScreen.Details.name)
                }
            )
            RescueBox(
                name = "FTSM Program Food",
                stock = "20 left",
                onClick = {
                    viewModel.selectItem(ItemUiState(title = "FTSM Program Food", quantity = 20, isFree = true, isEvent = true, address = "FTSM Cafe", description = "Leftover packed food from today's program."))
                    navController.navigate(SiswaScreen.Details.name)
                }
            )
            RescueBox(
                name = "KUO: Stationery Aid",
                stock = "10 left",
                onClick = {
                    viewModel.selectItem(ItemUiState(title = "KUO: Stationery Aid", quantity = 10, isFree = true, isEvent = true, address = "Pejabat KUO", description = "Stationery sets for students in need."))
                    navController.navigate(SiswaScreen.Details.name)
                }
            )

            // NEW: Paparkan UKM Events yang baru ditambah (Dinamik dengan Kuantiti)
            allPosts.filter { it.isEvent && it.isFree }.forEach { event ->
                RescueBox(
                    name = event.title,
                    stock = "${event.quantity} left",
                    onClick = {
                        viewModel.selectItem(event)
                        navController.navigate(SiswaScreen.Details.name)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // --- LIST KOLEJ ---
        Text(text = "Select College (Showing: $selectedCollege)", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
            val senaraiKolej = listOf("KPZ", "KDO", "KAB", "KUO", "KBH", "KIB", "KIZ")
            for (kolej in senaraiKolej) {
                KolejChip(
                    name = kolej,
                    isSelected = selectedCollege == kolej,
                    onSelect = {
                        selectedCollege = kolej
                        finalSearch = ""
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // --- SEARCH BAR SECTION ---
        Column(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search for items...") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { finalSearch = searchQuery },
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Search")
            }
        }

        if (finalSearch.isNotEmpty()) {
            Text(
                text = "Showing results for: \"$finalSearch\"",
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- SENARAI BARANG (Percuma) ---
        Text(text = "Free Items in $selectedCollege", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
            // --- (If-Else) ---
            if (selectedCollege == "KPZ") {
                if ("Roti Chocolate".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Roti Chocolate", price = "Free", imageRes = R.drawable.roti, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Roti Chocolate", price = "0", isFree = true, college = "KPZ", description = "Delicious bread."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
                if ("Buku Tulis".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Buku Tulis", price = "Free", imageRes = R.drawable.buku, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Buku Tulis", price = "0", isFree = true, college = "KPZ", description = "Empty notebook."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            } else if (selectedCollege == "KDO") {
                if ("Maggie Cup 2x".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Maggie Cup 2x", price = "Free", imageRes = R.drawable.maggie, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Maggie Cup 2x", price = "0", isFree = true, college = "KDO", description = "Cup noodles."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            } else if (selectedCollege == "KAB") {
                if ("Air kotak manis".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Air kotak manis", price = "Free", imageRes = R.drawable.airkotak, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Air kotak manis", price = "0", isFree = true, college = "KAB", description = "Juice box."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            } else if (selectedCollege == "KUO") {
                if ("Air Mineral 2x".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Air Mineral 2x", price = "Free", imageRes = R.drawable.air_mineral, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Air Mineral 2x", price = "0", isFree = true, college = "KUO", description = "Water bottles."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
                if ("Pen Pilot 3x".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Pen Pilot 3x", price = "Free", imageRes = R.drawable.pen_pilot, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Pen Pilot 3x", price = "0", isFree = true, college = "KUO", description = "Pens."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
                if ("Bedak Baby".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Bedak Baby", price = "Free", imageRes = R.drawable.bedak, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Bedak Baby", price = "0", isFree = true, college = "KUO", description = "Talcum powder."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            }

            // NEW: Paparkan barang Percuma yang baru ditambah (Dinamik dengan Qty)
            allPosts.filter { it.isFree && it.college == selectedCollege && !it.isEvent }.forEach { item ->
                if (item.title.contains(finalSearch, ignoreCase = true)) {
                    ItemBox(
                        name = item.title,
                        price = "Free",
                        quantity = item.quantity.toString(),
                        imageRes = R.drawable.siswafeed,
                        modifier = Modifier.width(170.dp),
                        onClick = {
                            viewModel.selectItem(item)
                            navController.navigate(SiswaScreen.Details.name)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- SENARAI BARANG (Dijual) ---
        Text(text = "Buy Items in $selectedCollege", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
            // --- (If-Else) ---
            if (selectedCollege == "KPZ") {
                if ("Kabel USB".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Kabel USB", price = "RM 5.00", imageRes = R.drawable.usb, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Kabel USB", price = "5.00", isFree = false, college = "KPZ", description = "USB Cable."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            } else if (selectedCollege == "KDO") {
                if ("Ramen carbonara 2x".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Ramen carbonara 2x", price = "RM 7.00", imageRes = R.drawable.ramen, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Ramen carbonara 2x", price = "7.00", isFree = false, college = "KDO", description = "Ramen noodles."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
                if ("Biskut Julie 5x".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Biskut Julie 5x", price = "RM 3.00", imageRes = R.drawable.biskut, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Biskut Julie 5x", price = "3.00", isFree = false, college = "KDO", description = "Biscuits."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            } else if (selectedCollege == "KAB") {
                if ("Kipas Kecil".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Kipas Kecil", price = "RM 10.00", imageRes = R.drawable.kipas, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Kipas Kecil", price = "10.00", isFree = false, college = "KAB", description = "Small fan."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            } else if (selectedCollege == "KUO") {
                if ("Biskut Tin".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Biskut Tin", price = "RM 5.00", imageRes = R.drawable.biskut_tin, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Biskut Tin", price = "5.00", isFree = false, college = "KUO", description = "Tin of biscuits."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            } else if (selectedCollege == "KBH") {
                if ("Perfume Shimang".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Perfume Shimang", price = "RM 3.00", imageRes = R.drawable.perfume, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Perfume Shimang", price = "3.00", isFree = false, college = "KBH", description = "Perfume."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
                if ("Botol Tumbler".contains(finalSearch, ignoreCase = true)) {
                    ItemBox(name = "Botol Tumbler", price = "RM 7.00", imageRes = R.drawable.tumbler, modifier = Modifier.width(170.dp), onClick = {
                        viewModel.selectItem(ItemUiState(title = "Botol Tumbler", price = "7.00", isFree = false, college = "KBH", description = "Tumbler bottle."))
                        navController.navigate(SiswaScreen.Details.name)
                    })
                }
            }

            // NEW: Paparkan barang Dijual yang baru ditambah (Dinamik dengan Qty)
            allPosts.filter { !it.isFree && it.college == selectedCollege }.forEach { item ->
                if (item.title.contains(finalSearch, ignoreCase = true)) {
                    ItemBox(
                        name = item.title,
                        price = "RM ${item.price}",
                        quantity = item.quantity.toString(),
                        imageRes = R.drawable.siswafeed,
                        modifier = Modifier.width(170.dp),
                        onClick = {
                            viewModel.selectItem(item)
                            navController.navigate(SiswaScreen.Details.name)
                        }
                    )
                }
            }
        }
    }
}

// METHODS
@Composable
// NEW: RescueBox now includes animation logic and an onClick parameter to match other items
fun RescueBox(name: String, stock: String, onClick: () -> Unit = {}) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f)

    Card(
        modifier = Modifier
            .width(220.dp)
            .padding(end = 12.dp)
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { isPressed = true; try { awaitRelease() } finally { isPressed = false } },
                    onTap = { onClick() }
                )
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) // NEW: Added a soft border for beauty
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(name, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(stock, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun KolejChip(name: String, isSelected: Boolean, onSelect: () -> Unit) {
    Surface(modifier = Modifier.padding(end = 8.dp).clickable { onSelect() }, shape = RoundedCornerShape(25.dp), color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White, border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
        Text(name, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary)
    }
}

@Composable
// NEW: ItemBox handles the click logic for navigation
fun ItemBox(name: String, price: String, quantity: String = "", imageRes: Int, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f)
    Card(
        modifier = modifier
            .padding(6.dp)
            .height(190.dp)
            .scale(scale)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { isPressed = true; try { awaitRelease() } finally { isPressed = false } },
                    onTap = { onClick() }
                )
            },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            Image(painterResource(imageRes), contentDescription = null, modifier = Modifier.fillMaxWidth().height(100.dp).background(Color.LightGray), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
            Column(modifier = Modifier.padding(8.dp)) {
                Text(name, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(price, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                if (quantity.isNotEmpty()) {
                    Text("Qty: $quantity", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun SiswaBottomMenu(onAddClick: () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth().height(75.dp), color = MaterialTheme.colorScheme.primary) {
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Home, contentDescription = null, tint = Color.White)
            IconButton(onClick = onAddClick) { Icon(Icons.Default.AddCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(35.dp)) }
            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White)
        }
    }
}