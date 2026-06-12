package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userId: Int,
    navController: NavHostController,
    rootNavController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    val user by viewModel.user.collectAsState(initial = null)
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    // Fintech Dark Theme Colors (Consistent with Home)
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val borderStroke = BorderStroke(1.dp, Color(0xFF2D2D3A))

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profil Saya",
                    color = textWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            // --- HEADER PROFILE ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(cardBg)
                        .border(2.dp, primaryRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp),
                        tint = textWhite
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = user?.username ?: "Memuat...",
                    fontSize = 22.sp,
                    color = textWhite,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = primaryRed.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, primaryRed.copy(alpha = 0.2f))
                ) {
                    Text(
                        text = "MEMBER ${user?.role?.uppercase() ?: "PELANGGAN"}",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        color = primaryRed,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }

            // --- INFO SALDO CARD (Style from Home) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFE53935), Color(0xFFB71C1C))
                        )
                    )
                    .clickable { navController.navigate("topup_customer") }
            ) {
                // Background Ornaments
                Box(
                    modifier = Modifier
                        .offset(x = 180.dp, y = (-40).dp)
                        .size(150.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                )

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "SALDO AKUN",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Rp ${formatPriceLocal(user?.balance ?: 0)}",
                            color = textWhite,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, null, tint = textWhite)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- MENU GROUP: AKUN ---
            MenuSectionTitle("PENGATURAN AKUN", textGray)
            ProfileMenuItem(Icons.Default.Person, "Ubah Profil", "Atur nama dan data diri Anda", cardBg, textWhite, textGray, borderStroke) {
                navController.navigate("edit_profile")
            }
            ProfileMenuItem(Icons.Default.Settings, "Keamanan Akun", "Ganti kata sandi & PIN", cardBg, textWhite, textGray, borderStroke) {
                navController.navigate("security_settings")
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            // --- MENU GROUP: BANTUAN ---
            MenuSectionTitle("BANTUAN & INFORMASI", textGray)
            ProfileMenuItem(Icons.Default.Info, "Tentang Aplikasi", "Versi 1.0.4-stable", cardBg, textWhite, textGray, borderStroke) {
                navController.navigate("about")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- TOMBOL LOGOUT ---
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLogoutDialog = true },
                color = cardBg,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, primaryRed.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(primaryRed.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = primaryRed, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        "Keluar Aplikasi",
                        fontWeight = FontWeight.Black,
                        color = primaryRed,
                        fontSize = 16.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        rootNavController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                    shape = RoundedCornerShape(12.dp)
                ) { 
                    Text("YA, KELUAR", color = textWhite, fontWeight = FontWeight.Black) 
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { 
                    Text("BATAL", color = textGray, fontWeight = FontWeight.Bold) 
                }
            },
            containerColor = cardBg,
            titleContentColor = textWhite,
            textContentColor = textGray,
            title = { Text("Konfirmasi Keluar", fontWeight = FontWeight.Black) },
            text = { Text("Apakah Anda yakin ingin keluar dari akun ini?") },
            shape = RoundedCornerShape(28.dp)
        )
    }
}

@Composable
fun MenuSectionTitle(title: String, color: Color) {
    Text(
        text = title,
        modifier = Modifier.padding(vertical = 12.dp),
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        color = color,
        letterSpacing = 1.5.sp
    )
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector, 
    title: String, 
    subtitle: String, 
    cardBg: Color, 
    textWhite: Color, 
    textGray: Color, 
    borderStroke: BorderStroke,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(20.dp),
        border = borderStroke
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(textGray.copy(alpha = 0.1f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = textWhite, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Black, fontSize = 15.sp, color = textWhite)
                Text(subtitle, fontSize = 12.sp, color = textGray)
            }
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = textGray)
        }
    }
}

private fun formatPriceLocal(price: Int): String {
    val symbols = java.text.DecimalFormatSymbols(java.util.Locale.US)
    symbols.groupingSeparator = '.'
    val decimalFormat = java.text.DecimalFormat("#,###", symbols)
    return decimalFormat.format(price)
}
