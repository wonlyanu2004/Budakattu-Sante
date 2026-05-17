package com.example.budakattu_sante

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerDashboard() {
    var showAddProduct by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    
    val productList by db.productDao().getAllProducts().collectAsState(initial = emptyList())
    val salesList by db.saleDao().getAllSales().collectAsState(initial = emptyList())
    val totalEarnings by db.saleDao().getTotalEarnings().collectAsState(initial = 0)
    val totalSold by db.saleDao().getTotalProductsSold().collectAsState(initial = 0)
    
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            Column(Modifier.background(Color(0xFF1B5E20))) {
                TopAppBar(
                    title = { Text("Seller Portal", fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1B5E20), titleContentColor = Color.White)
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF1B5E20),
                    contentColor = Color.White,
                    indicator = { TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(it[selectedTab]), color = Color.White) }
                ) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Inventory", color = Color.White) })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Sales & Tracking", color = Color.White) })
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = { showAddProduct = true },
                    containerColor = Color(0xFF1B5E20),
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Add Produce") }
                )
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (selectedTab == 0) {
                LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item { Text("Active Listings", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B5E20)) }
                    items(productList) { product ->
                        InventoryCard(product, onDelete = { scope.launch { db.productDao().deleteProduct(product) } })
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatCard("Total Earnings", "₹${totalEarnings ?: 0}", Icons.Default.Payments, Modifier.weight(1f))
                            StatCard("Items Sold", "${totalSold ?: 0}", Icons.Default.ShoppingBasket, Modifier.weight(1f))
                        }
                    }
                    item { Text("Sales History", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF1B5E20)) }
                    if (salesList.isEmpty()) {
                        item { Text("No sales recorded yet.", color = Color.Gray, modifier = Modifier.padding(top = 20.dp)) }
                    }
                    items(salesList) { sale ->
                        SaleRecordCard(sale)
                    }
                }
            }
        }
    }

    if (showAddProduct) {
        AddProductDialog(onDismiss = { showAddProduct = false })
    }
}

@Composable
fun InventoryCard(product: ProductEntity, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = product.imageUri,
                contentDescription = null,
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(8.dp)).background(Color.LightGray),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("₹${product.price} | Stock: ${product.stockLimit}", color = Color.Gray)
                if(product.isPreOrder) SuggestionChip(onClick = {}, label = { Text("Pre-Order Enabled", fontSize = 10.sp) })
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, null, tint = Color.Red.copy(0.6f)) }
        }
    }
}

@Composable
fun SaleRecordCard(sale: SaleEntity) {
    val date = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(sale.timestamp))
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9))) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(sale.productName, fontWeight = FontWeight.Bold)
                Text("Quantity Sold: ${sale.quantity}", fontSize = 13.sp)
                Text(date, fontSize = 11.sp, color = Color.Gray)
            }
            Text("+ ₹${sale.totalPrice}", fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32), fontSize = 18.sp)
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = Color(0xFF1B5E20))
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1B5E20))
        }
    }
}

@Composable
fun AddProductDialog(onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var mat by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var isPre by remember { mutableStateOf(false) }
    
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }
    val scope = rememberCoroutineScope()
    val db = AppDatabase.getDatabase(LocalContext.current)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                if(name.isNotBlank() && price.isNotBlank()) {
                    scope.launch {
                        db.productDao().insertProduct(ProductEntity(
                            name = name, material = mat, price = price, stockLimit = stock.toIntOrNull() ?: 0,
                            isPreOrder = isPre, description = desc.ifBlank { "Organic Produce" }, quality = "Pure",
                            sourceFamilyName = "Tribe Family", villageName = "Forest Region",
                            imageUri = imageUri?.toString()
                        ))
                        onDismiss()
                    }
                }
            }) { Text("List Product") }
        },
        title = { Text("New Harvest Listing") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.LightGray)
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri == null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, null)
                            Text("Upload Image", fontSize = 12.sp)
                        }
                    } else {
                        AsyncImage(model = imageUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") })
                OutlinedTextField(value = mat, onValueChange = { mat = it }, label = { Text("Material/Type") })
                OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = stock, onValueChange = { stock = it }, label = { Text("Initial Stock") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPre, onCheckedChange = { isPre = it })
                    Text("Allow Pre-Order")
                }
            }
        }
    )
}
