package com.example.budakattu_sante

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController // CRITICAL: This fixes the NavController error
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController) { // Updated parameter
    var loginMode by remember { mutableStateOf("selection") }

    Box(modifier = Modifier.fillMaxSize()) {
        VideoBackground(videoResId = R.raw.forest_video)

        Box(modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)))
        ))

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (loginMode) {
                "selection" -> {
                    Text("BUDAKATTU SANTE", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(48.dp))

                    LoginCard("I am a Seller", "Tribe & Harvest Portal", R.drawable.seller_bg) {
                        loginMode = "seller"
                    }
                    Spacer(Modifier.height(20.dp))
                    LoginCard("I am a Buyer", "Organic Marketplace", R.drawable.buyer_bg) {
                        loginMode = "buyer"
                    }
                }
                "seller" -> SellerLoginForm(navController) // Pass navController here
                "buyer" -> BuyerLoginForm(navController)  // Pass navController here
            }
        }
    }
}

@Composable
fun SellerLoginForm(navController: NavController) {
    var tribeName by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var isRegistering by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = if (isRegistering) "Register Tribe" else "Seller Login",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = tribeName,
                onValueChange = { tribeName = it },
                label = { Text("Tribe Name (Username)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = pin,
                onValueChange = { pin = it },
                label = { Text("Security PIN") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    scope.launch {
                        try {
                            if (isRegistering) {
                                // 1. Register Logic
                                val response = RetrofitClient.instance.registerUser(
                                    LoginRequest(username = tribeName, pin = pin, role = "Seller")
                                )
                                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                                isRegistering = false // Switch back to login after registering
                            } else {
                                // 2. Login Logic
                                val response = RetrofitClient.instance.loginUser(
                                    LoginRequest(username = tribeName, pin = pin)
                                )
                                // Check for "Seller" role to match server.js
                                if (response.role == "Seller") {
                                    Toast.makeText(context, "Welcome back!", Toast.LENGTH_SHORT).show()
                                    navController.navigate("seller_dashboard")
                                } else {
                                    navController.navigate("catalog_screen")
                                }
                            }
                        } catch (e: Exception) {
                            // If this triggers, check if server.js is running on 10.0.2.2
                            Toast.makeText(context, "Connection Error", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isRegistering) "Register as New Seller" else "Login to Portal")
            }

            TextButton(
                onClick = { isRegistering = !isRegistering },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(if (isRegistering) "Already registered? Login" else "First time? Register your Tribe")
            }
        }
    }
}

@Composable
fun BuyerLoginForm(navController: NavController) {
    var name by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.9f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Text("Buyer Login", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { if (it.length <= 10) phoneNumber = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (name.isBlank() || phoneNumber.isBlank()) {
                        Toast.makeText(context, "Please fill in all details", Toast.LENGTH_SHORT).show()
                    } else if (phoneNumber.length != 10) {
                        Toast.makeText(context, "Phone number must be exactly 10 digits", Toast.LENGTH_SHORT).show()
                    } else {
                        scope.launch {
                            try {
                                val response = RetrofitClient.instance.loginBuyer(
                                    LoginRequest(username = name, pin = phoneNumber)
                                )
                                if (response.success) {
                                    Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                                    navController.navigate("catalog_screen")
                                } else {
                                    Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Connection Error", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enter Market")
            }
        }
    }
}

@Composable
fun LoginCard(title: String, subtitle: String, imageRes: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(140.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp)
    ) {
        Box {
            Image(painter = painterResource(id = imageRes), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)))
            Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Bottom) {
                Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color.White.copy(alpha = 0.9f), fontSize = 14.sp)
            }
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun VideoBackground(videoResId: Int) {
    val context = LocalContext.current
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri("android.resource://${context.packageName}/$videoResId")
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
            repeatMode = Player.REPEAT_MODE_ALL
            volume = 0f
        }
    }
    AndroidView(
        factory = { PlayerView(context).apply { player = exoPlayer; useController = false; resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM } },
        modifier = Modifier.fillMaxSize()
    )
    DisposableEffect(Unit) { onDispose { exoPlayer.release() } }
}