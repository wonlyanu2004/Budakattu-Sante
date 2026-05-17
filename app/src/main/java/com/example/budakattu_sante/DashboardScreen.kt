package com.example.budakattu_sante

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyerDashboard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val db = remember { AppDatabase.getDatabase(context) }
    val productList by db.productDao().getAllProducts().collectAsState(initial = emptyList())
    
    var cartItems by remember { mutableStateOf(mapOf<Int, Int>()) }
    var showCartSheet by remember { mutableStateOf(false) }
    val totalCount = cartItems.values.sum()

    // TTS Setup for Localization (Audio descriptions)
    val tts = remember {
        var textToSpeech: TextToSpeech? = null
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale("kn", "IN") // Default to Kannada/Local or System
            }
        }
        textToSpeech
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Budakattu Sante", fontWeight = FontWeight.ExtraBold, color = Color(0xFF1B5E20)) },
                actions = {
                    BadgedBox(badge = { if(totalCount > 0) Badge { Text("$totalCount") } }) {
                        IconButton(onClick = { if(totalCount > 0) showCartSheet = true }) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = "Cart", tint = Color(0xFF1B5E20))
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFFF1F8E9))
            )
        },
        containerColor = Color(0xFFF1F8E9)
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Spacer(Modifier.height(8.dp)) }
            
            items(productList) { product ->
                val qty = cartItems[product.id] ?: 0
                BuyerProductCard(
                    product = product,
                    qtyInCart = qty,
                    onListen = { 
                        val speech = "${product.name}. Price ${product.price} rupees. ${product.description}"
                        tts?.speak(speech, TextToSpeech.QUEUE_FLUSH, null, null)
                    },
                    onAddToCart = {
                        if (qty < product.stockLimit) {
                            cartItems = cartItems.toMutableMap().apply { this[product.id] = qty + 1 }
                        } else {
                            Toast.makeText(context, "Limit reached", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
            item { Spacer(Modifier.height(80.dp)) }
        }

        if (showCartSheet) {
            ModalBottomSheet(onDismissRequest = { showCartSheet = false }, containerColor = Color.White) {
                CartSheetContent(
                    cartItems = cartItems,
                    products = productList,
                    onUpdateQty = { id, delta ->
                        val current = cartItems[id] ?: 0
                        val prod = productList.find { it.id == id }
                        val next = current + delta
                        if (next <= 0) {
                            cartItems = cartItems.toMutableMap().apply { remove(id) }
                        } else if (prod != null && next <= prod.stockLimit) {
                            cartItems = cartItems.toMutableMap().apply { this[id] = next }
                        }
                    },
                    onCheckout = {
                        scope.launch {
                            cartItems.forEach { (id, qty) ->
                                val p = productList.find { it.id == id }
                                if (p != null) {
                                    db.productDao().updateProduct(p.copy(stockLimit = (p.stockLimit - qty).coerceAtLeast(0)))
                                    db.saleDao().insertSale(SaleEntity(
                                        productId = p.id,
                                        productName = p.name,
                                        quantity = qty,
                                        totalPrice = (p.price.toIntOrNull() ?: 0) * qty
                                    ))
                                }
                            }
                            cartItems = emptyMap()
                            showCartSheet = false
                        }
                    }
                )
            }
        }
    }
    
    DisposableEffect(Unit) {
        onDispose { tts?.stop(); tts?.shutdown() }
    }
}

@Composable
fun BuyerProductCard(product: ProductEntity, qtyInCart: Int, onListen: () -> Unit, onAddToCart: () -> Unit) {
    val isOutOfStock = product.stockLimit <= 0
    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // High-quality image loading using Coil
                AsyncImage(
                    model = product.imageUri,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF1F8E9)),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(Modifier.width(16.dp))
                
                Column(Modifier.weight(1f)) {
                    Text(product.name, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF1B5E20))
                    Text("₹${product.price}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = Color(0xFF1B5E20))
                    
                    // Audio Localization Feature: "Listen" button for semi-literate users
                    TextButton(onClick = onListen, contentPadding = PaddingValues(0.dp)) {
                        Icon(Icons.Default.VolumeUp, null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Listen Description", fontSize = 12.sp, color = Color(0xFF2E7D32))
                    }
                }
            }
            
            Text(product.description, fontSize = 14.sp, color = Color.DarkGray, modifier = Modifier.padding(vertical = 8.dp))
            HorizontalDivider(color = Color.LightGray.copy(0.4f))
            Spacer(Modifier.height(12.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(if(isOutOfStock) "Sold Out" else "Stock: ${product.stockLimit}", color = if(isOutOfStock) Color.Red else Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onAddToCart,
                    enabled = !isOutOfStock && qtyInCart < product.stockLimit,
                    colors = ButtonDefaults.buttonColors(containerColor = if(product.isPreOrder) Color(0xFFE65100) else Color(0xFF1B5E20)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if(product.isPreOrder) "Pre-Order" else if(qtyInCart > 0) "Added ($qtyInCart)" else "Add to Cart")
                }
            }
        }
    }
}

@Composable
fun CartSheetContent(cartItems: Map<Int, Int>, products: List<ProductEntity>, onUpdateQty: (Int, Int) -> Unit, onCheckout: () -> Unit) {
    val cartProds = products.filter { cartItems.containsKey(it.id) }
    val total = cartProds.sumOf { (it.price.toIntOrNull() ?: 0) * (cartItems[it.id] ?: 0) }

    Column(Modifier.fillMaxWidth().padding(24.dp)) {
        Text("Your Cart", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1B5E20))
        Spacer(Modifier.height(16.dp))
        LazyColumn(Modifier.weight(1f, fill = false)) {
            items(cartProds) { p ->
                val q = cartItems[p.id] ?: 0
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(p.name, fontWeight = FontWeight.Bold)
                        Text("₹${p.price}", color = Color.Gray, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onUpdateQty(p.id, -1) }) { Icon(Icons.Default.Remove, null, tint = Color.Red) }
                        Text("$q", fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 4.dp))
                        IconButton(onClick = { onUpdateQty(p.id, 1) }) { Icon(Icons.Default.Add, null, tint = Color(0xFF1B5E20)) }
                    }
                }
                HorizontalDivider(color = Color.LightGray.copy(0.3f))
            }
        }
        Spacer(Modifier.height(24.dp))
        Surface(color = Color(0xFFF1F8E9), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total", fontWeight = FontWeight.Bold)
                Text("₹$total", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = Color(0xFF1B5E20))
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(onClick = onCheckout, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))) {
            Text("Confirm & Pay", fontWeight = FontWeight.Bold)
        }
    }
}
