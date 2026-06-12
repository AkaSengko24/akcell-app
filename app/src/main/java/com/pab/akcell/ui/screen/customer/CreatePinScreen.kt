package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@Composable
fun CreatePinScreen(
    userId: Int,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    val user by viewModel.user.collectAsState(initial = null)
    var pinStep by remember { mutableIntStateOf(1) } // 0: Verify Old, 1: Create, 2: Confirm
    var isInitialized by remember { mutableStateOf(false) }
    
    var firstPin by remember { mutableStateOf("") }
    var currentPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Inisialisasi langkah berdasarkan apakah user sudah punya PIN
    LaunchedEffect(user) {
        if (user != null && !isInitialized) {
            pinStep = if (user?.pin != null) 0 else 1
            isInitialized = true
        }
    }

    // Fintech UI Colors (Konsisten dengan CustomerScreen/Home)
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)

    val title = when(pinStep) {
        0 -> "Masukkan PIN Lama"
        1 -> "Buat PIN Baru Anda"
        else -> "Konfirmasi PIN Anda"
    }
    
    val subtitle = when(pinStep) {
        0 -> "Masukkan 6 digit PIN lama Anda untuk verifikasi"
        1 -> "PIN ini akan digunakan untuk mengamankan setiap transaksi Anda"
        else -> "Masukkan sekali lagi PIN yang baru saja Anda buat"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        // Ikon Keamanan Top
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(primaryRed.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Lock, 
                contentDescription = null, 
                tint = primaryRed, 
                modifier = Modifier.size(32.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = textWhite
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = subtitle,
            fontSize = 14.sp,
            color = textGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
            lineHeight = 22.sp
        )

        Spacer(modifier = Modifier.height(56.dp))

        // PIN Indicator Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(6) { index ->
                val isFilled = index < currentPin.length
                val dotColor by animateColorAsState(
                    targetValue = if (isFilled) primaryRed else Color(0xFF2D2D3A),
                    label = "dotColor"
                )
                val dotSize by animateDpAsState(
                    targetValue = if (isFilled) 16.dp else 12.dp,
                    label = "dotSize"
                )
                
                Box(
                    modifier = Modifier
                        .size(dotSize)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
        
        if (errorMessage != null) {
            Surface(
                color = primaryRed.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = errorMessage!!,
                    color = primaryRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Custom Grid Number Pad
        val keys = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("Batal", "0", "Delete")
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            keys.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { key ->
                        PinKeyButton(
                            key = key,
                            textWhite = textWhite,
                            textGray = textGray,
                            cardBg = cardBg,
                            onClick = {
                                when (key) {
                                    "Batal" -> navController.popBackStack()
                                    "Delete" -> {
                                        if (currentPin.isNotEmpty()) {
                                            currentPin = currentPin.dropLast(1)
                                            errorMessage = null
                                        }
                                    }
                                    else -> {
                                        if (currentPin.length < 6) {
                                            currentPin += key
                                            errorMessage = null
                                            
                                            // Handle completion of 6 digits
                                            if (currentPin.length == 6) {
                                                when(pinStep) {
                                                    0 -> { // Verifikasi PIN Lama
                                                        if (currentPin == user?.pin) {
                                                            pinStep = 1
                                                            currentPin = ""
                                                        } else {
                                                            errorMessage = "PIN Lama Salah!"
                                                            currentPin = ""
                                                        }
                                                    }
                                                    1 -> { // Buat PIN Baru
                                                        firstPin = currentPin
                                                        currentPin = ""
                                                        pinStep = 2
                                                    }
                                                    2 -> { // Konfirmasi PIN Baru
                                                        if (currentPin == firstPin) {
                                                            viewModel.updatePin(currentPin)
                                                            navController.popBackStack()
                                                        } else {
                                                            errorMessage = "Konfirmasi PIN tidak sesuai!"
                                                            currentPin = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Footer Security Info
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                Icons.Default.Lock, 
                contentDescription = null, 
                tint = Color(0xFF00BFA5), 
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "PIN Anda akan dienkripsi secara otomatis", 
                fontSize = 12.sp, 
                color = textGray,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun PinKeyButton(
    key: String, 
    textWhite: Color, 
    textGray: Color, 
    cardBg: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        when (key) {
            "Delete" -> {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, 
                    contentDescription = null, 
                    tint = textWhite,
                    modifier = Modifier.size(24.dp)
                )
            }
            "Batal" -> {
                Text(
                    text = "Batal", 
                    fontSize = 15.sp, 
                    color = textGray, 
                    fontWeight = FontWeight.Bold
                )
            }
            else -> {
                Text(
                    text = key, 
                    fontSize = 28.sp, 
                    fontWeight = FontWeight.Black, 
                    color = textWhite
                )
            }
        }
    }
}
