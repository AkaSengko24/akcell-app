package com.pab.akcell.ui.screen.kasir

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.pab.akcell.data.local.database.dao.TransactionWithUser
import com.pab.akcell.data.local.entity.ProductEntity
import com.pab.akcell.utils.formatPrice
import java.text.SimpleDateFormat
import java.util.*

// Fintech Colors Consistency with CustomerScreen
private val bgColor = Color(0xFF0F0F15)
private val cardBg = Color(0xFF1A1A24)
private val primaryRed = Color(0xFFE53935)
private val darkRed = Color(0xFFB71C1C)
private val textWhite = Color.White
private val textGray = Color(0xFF9BA1A6)
private val accentYellow = Color(0xFFFFD600)
private val successGreen = Color(0xFF00BFA5)
private val refundBlue = Color(0xFF42A5F5)
private val borderStrokeColor = Color(0xFF2D2D3A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    rootNavController: NavHostController,
    viewModel: KasirViewModel = viewModel()
) {
    val nestedNavController = rememberNavController()
    val navBackStackEntry by nestedNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = bgColor,
        bottomBar = {
            if (currentRoute != null && !currentRoute.startsWith("detail")) {
                NavigationBar(
                    containerColor = cardBg,
                    tonalElevation = 0.dp,
                    modifier = Modifier.shadow(24.dp)
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "antrean",
                        onClick = { nestedNavController.navigate("antrean") { popUpTo("antrean") { inclusive = true } } },
                        label = { Text("Antrean", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = primaryRed,
                            selectedTextColor = primaryRed,
                            unselectedIconColor = textGray,
                            unselectedTextColor = textGray,
                            indicatorColor = primaryRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentRoute == "manual",
                        onClick = { nestedNavController.navigate("manual") { popUpTo("manual") { inclusive = true } } },
                        label = { Text("POS", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.AddCircle, contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = primaryRed,
                            selectedTextColor = primaryRed,
                            unselectedIconColor = textGray,
                            unselectedTextColor = textGray,
                            indicatorColor = primaryRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentRoute == "riwayat",
                        onClick = { nestedNavController.navigate("riwayat") { popUpTo("riwayat") { inclusive = true } } },
                        label = { Text("Laporan", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = primaryRed,
                            selectedTextColor = primaryRed,
                            unselectedIconColor = textGray,
                            unselectedTextColor = textGray,
                            indicatorColor = primaryRed.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (currentRoute?.startsWith("detail") == true) "Detail Transaksi" else "AKCELL POS",
                            color = textWhite,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                        if (currentRoute?.startsWith("detail") != true) {
                            Text("Panel Kasir Profesional", color = textGray, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor,
                    scrolledContainerColor = cardBg
                ),
                navigationIcon = {
                    if (currentRoute?.startsWith("detail") == true) {
                        IconButton(onClick = { nestedNavController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textWhite)
                        }
                    }
                },
                actions = {
                    if (currentRoute?.startsWith("detail") != true) {
                        IconButton(onClick = { showLogoutDialog = true }) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = textWhite)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            NavHost(navController = nestedNavController, startDestination = "antrean") {
                composable("antrean") { AntreanTab(viewModel) }
                composable("manual") { ManualTab(viewModel) }
                composable("riwayat") {
                    RiwayatKasirTab(viewModel) { transaction ->
                        nestedNavController.navigate("detail/${transaction.id}")
                    }
                }
                composable("detail/{id}") { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    TransactionDetailScreen(id, viewModel)
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout", fontWeight = FontWeight.Black, color = textWhite) },
            text = { Text("Apakah Anda yakin ingin keluar dari panel kasir?", color = textGray) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        rootNavController.navigate("login") { popUpTo(0) { inclusive = true } }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Keluar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = textGray, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = cardBg,
            textContentColor = textGray,
            titleContentColor = textWhite
        )
    }
}

@Composable
fun AntreanTab(viewModel: KasirViewModel) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val pending = transactions.filter { it.status == "PENDING" }
    
    var transactionToComplete by remember { mutableStateOf<TransactionWithUser?>(null) }
    var transactionToCancel by remember { mutableStateOf<TransactionWithUser?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pesanan Masuk", color = textWhite, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text("Kelola antrean dari aplikasi pelanggan", color = textGray, style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(20.dp))

        if (pending.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(80.dp), tint = cardBg)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Antrean kosong saat ini", color = textGray, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
                items(pending) { transaction ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(color = primaryRed.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = transaction.username ?: "Pelanggan",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = primaryRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(transaction.productName, color = textWhite, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                                }
                                Text("Rp ${formatPrice(transaction.price)}", color = textWhite, fontWeight = FontWeight.Black, fontSize = 20.sp)
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = textGray)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(transaction.phone, color = textGray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { transactionToComplete = transaction },
                                    modifier = Modifier.weight(1.2f).height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = successGreen),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Selesaikan", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                OutlinedButton(
                                    onClick = { transactionToCancel = transaction },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryRed),
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, primaryRed)
                                ) { Text("Batalkan", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (transactionToComplete != null) {
        AlertDialog(
            onDismissRequest = { transactionToComplete = null },
            title = { Text("Konfirmasi Selesai", fontWeight = FontWeight.Black, color = textWhite) },
            text = { Text("Selesaikan transaksi ${transactionToComplete?.productName} untuk nomor ${transactionToComplete?.phone}?", color = textGray) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateStatus(transactionToComplete!!.id, "SUCCESS")
                        transactionToComplete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = successGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Selesaikan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToComplete = null }) {
                    Text("Batal", color = textGray, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = cardBg,
            textContentColor = textGray,
            titleContentColor = textWhite
        )
    }

    if (transactionToCancel != null) {
        AlertDialog(
            onDismissRequest = { transactionToCancel = null },
            title = { Text("Konfirmasi Pembatalan", fontWeight = FontWeight.Black, color = textWhite) },
            text = { Text("Apakah Anda yakin ingin membatalkan transaksi ${transactionToCancel?.productName} ini? Dana akan dikembalikan ke saldo pelanggan.", color = textGray) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateStatus(transactionToCancel!!.id, "REFUND")
                        transactionToCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Batalkan Pesanan", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToCancel = null }) {
                    Text("Kembali", color = textGray, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = cardBg,
            textContentColor = textGray,
            titleContentColor = textWhite
        )
    }
}

@Composable
fun ManualTab(viewModel: KasirViewModel) {
    var phone by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var selectedCategory by remember { mutableStateOf("Pulsa") }
    var selectedProvider by remember { mutableStateOf("Semua") }
    val products by viewModel.products.collectAsState(initial = emptyList())

    // Success Dialog State
    var showSuccessDialog by remember { mutableStateOf(false) }
    var lastProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var lastPhone by remember { mutableStateOf("") }

    val providers = remember(products, selectedCategory) {
        val filtered = products.filter { it.category == selectedCategory }
        listOf("Semua") + filtered.map { it.provider }.filter { it.isNotBlank() }.distinct().sorted()
    }

    val filteredProducts = remember(products, selectedCategory, selectedProvider) {
        products.filter { product ->
            val matchCategory = product.category == selectedCategory
            val matchProvider = selectedProvider == "Semua" || product.provider == selectedProvider
            matchCategory && matchProvider
        }
    }

    val operatorName = remember(phone) {
        when {
            phone.startsWith("0811") || phone.startsWith("0812") || phone.startsWith("0813") || phone.startsWith("0821") || phone.startsWith("0822") || phone.startsWith("0852") || phone.startsWith("0853") -> "Telkomsel"
            phone.startsWith("0817") || phone.startsWith("0818") || phone.startsWith("0819") || phone.startsWith("0859") || phone.startsWith("0877") || phone.startsWith("0878") || phone.startsWith("0831") || phone.startsWith("0838") -> "XL / AXIS"
            phone.startsWith("0814") || phone.startsWith("0815") || phone.startsWith("0816") || phone.startsWith("0855") || phone.startsWith("0856") || phone.startsWith("0857") || phone.startsWith("0858") -> "Indosat"
            phone.startsWith("0895") || phone.startsWith("0896") || phone.startsWith("0897") || phone.startsWith("0898") || phone.startsWith("0899") -> "Three"
            phone.startsWith("0881") || phone.startsWith("0882") || phone.startsWith("0888") -> "Smartfren"
            phone.length >= 4 -> "Tidak Dikenal ❌"
            else -> ""
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Tujuan Transaksi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = textGray)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if(it.length <= 14) phone = it },
                        placeholder = { Text("Masukkan nomor HP pelanggan", color = textGray.copy(alpha = 0.5f)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryRed,
                            unfocusedBorderColor = borderStrokeColor,
                            focusedContainerColor = bgColor,
                            unfocusedContainerColor = bgColor,
                            focusedTextColor = textWhite,
                            unfocusedTextColor = textWhite
                        ),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = primaryRed) },
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    )
                    if (phone.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = if(operatorName.contains("❌")) primaryRed.copy(alpha = 0.1f) else refundBlue.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if(operatorName.contains("❌")) Icons.Default.Warning else Icons.Default.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = if(operatorName.contains("❌")) primaryRed else refundBlue
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Operator: $operatorName",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if(operatorName.contains("❌")) primaryRed else refundBlue
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text("Pilih Kategori", color = textWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PremiumKasirServiceItem("Pulsa", Icons.Default.Call, selectedCategory == "Pulsa", Color(0xFFFF5252)) {
                    selectedCategory = "Pulsa"; selectedProvider = "Semua"; selectedProduct = null
                }
                PremiumKasirServiceItem("Data", Icons.Default.Wifi, selectedCategory == "Data", Color(0xFF00BFA5)) {
                    selectedCategory = "Data"; selectedProvider = "Semua"; selectedProduct = null
                }
                PremiumKasirServiceItem("PLN", Icons.Default.Bolt, selectedCategory == "PLN", Color(0xFFFFD600)) {
                    selectedCategory = "PLN"; selectedProvider = "Semua"; selectedProduct = null
                }
                PremiumKasirServiceItem("E-Wallet", Icons.Default.AccountBalanceWallet, selectedCategory == "E-wallet", Color(0xFF7C4DFF)) {
                    selectedCategory = "E-wallet"; selectedProvider = "Semua"; selectedProduct = null
                }
            }

            if (providers.size > 1) {
                Spacer(modifier = Modifier.height(24.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(providers) { provider ->
                        val isSelected = selectedProvider == provider
                        Surface(
                            onClick = { selectedProvider = provider; selectedProduct = null },
                            color = if (isSelected) primaryRed else cardBg,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(40.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if(isSelected) primaryRed else borderStrokeColor)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
                                Text(provider, color = if (isSelected) textWhite else textGray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Pilih Produk", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = textGray)
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                items(filteredProducts) { product ->
                    val isSelected = selectedProduct == product
                    Card(
                        onClick = { selectedProduct = product },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) primaryRed.copy(alpha = 0.1f) else cardBg
                        ),
                        border = androidx.compose.foundation.BorderStroke(if (isSelected) 2.dp else 1.dp, if(isSelected) primaryRed else borderStrokeColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.Black, fontSize = 16.sp, color = textWhite)
                                Text("${product.provider} • ${product.category}", style = MaterialTheme.typography.bodySmall, color = textGray)
                            }
                            Text("Rp ${formatPrice(product.price)}", color = if(isSelected) primaryRed else textWhite, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                    }
                }
            }
        }

        // Floating Button Bottom
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = bgColor.copy(alpha = 0.95f),
            border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = {
                        if (phone.isNotBlank() && selectedProduct != null) {
                            lastProduct = selectedProduct
                            lastPhone = phone
                            viewModel.processManualTransaction(selectedProduct!!, phone)
                            phone = ""; selectedProduct = null
                            showSuccessDialog = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primaryRed,
                        disabledContainerColor = cardBg
                    ),
                    enabled = phone.length >= 10 && !operatorName.contains("❌") && selectedProduct != null
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("PROSES TRANSAKSI", fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp)
                }
            }
        }
    }

    if (showSuccessDialog && lastProduct != null) {
        Dialog(
            onDismissRequest = { showSuccessDialog = false },
            properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(80.dp).background(successGreen.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(60.dp), tint = successGreen)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Transaksi Sukses!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = textWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Pengisian ${lastProduct?.name} ke nomor $lastPhone telah berhasil diproses secara instan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = textGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { showSuccessDialog = false },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Selesai", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumKasirServiceItem(name: String, icon: ImageVector, isSelected: Boolean, iconColor: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(76.dp),
            shape = RoundedCornerShape(24.dp),
            color = if(isSelected) iconColor.copy(alpha = 0.2f) else cardBg,
            border = androidx.compose.foundation.BorderStroke(1.dp, if(isSelected) iconColor else borderStrokeColor)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = if(isSelected) iconColor else textGray, modifier = Modifier.size(32.dp))
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
            color = if (isSelected) textWhite else textGray
        )
    }
}

@Composable
fun RiwayatKasirTab(viewModel: KasirViewModel, onDetailClick: (TransactionWithUser) -> Unit) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val grouped = remember(transactions) {
        transactions.filter { it.status != "PENDING" }
            .groupBy { SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date(it.date)) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Laporan Penjualan", color = textWhite, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(20.dp))

        if (grouped.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada aktivitas hari ini", color = textGray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                grouped.forEach { (date, dailyTransactions) ->
                    val dailyTotal = dailyTransactions.filter { it.status == "SUCCESS" }.sumOf { it.price }

                    item {
                        Surface(
                            color = successGreen.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                            border = androidx.compose.foundation.BorderStroke(1.dp, successGreen.copy(alpha = 0.2f))
                        ) {
                            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(date, fontWeight = FontWeight.Bold, color = successGreen, style = MaterialTheme.typography.bodyMedium)
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Omzet Harian", fontSize = 10.sp, color = successGreen.copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                                    Text("Rp ${formatPrice(dailyTotal)}", fontWeight = FontWeight.Black, color = successGreen, fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    items(dailyTransactions) { transaction ->
                        RiwayatKasirItem(transaction) { onDetailClick(transaction) }
                    }
                }
            }
        }
    }
}

@Composable
fun RiwayatKasirItem(transaction: TransactionWithUser, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            val isSuccess = transaction.status == "SUCCESS"
            val statusColor = if(isSuccess) successGreen else primaryRed

            Box(
                modifier = Modifier.size(46.dp).background(
                    statusColor.copy(alpha = 0.1f),
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if(isSuccess) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.productName, color = textWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(transaction.phone, color = textGray, style = MaterialTheme.typography.bodySmall)
            }
            Text("Rp ${formatPrice(transaction.price)}", fontWeight = FontWeight.Black, color = textWhite)
        }
    }
}

@Composable
fun TransactionDetailScreen(transactionId: Int?, viewModel: KasirViewModel) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val transaction = transactions.find { it.id == transactionId }
    val context = LocalContext.current

    if (transaction == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = primaryRed)
        }
    } else {
        val isSuccess = transaction.status == "SUCCESS"
        val statusColor = if(isSuccess) successGreen else primaryRed

        Column(
            modifier = Modifier.fillMaxSize().background(bgColor).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg),
                modifier = Modifier.fillMaxWidth(),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(100.dp).background(statusColor.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if(isSuccess) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(70.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = if(isSuccess) "TRANSAKSI BERHASIL" else "TRANSAKSI GAGAL",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = statusColor
                    )

                    Text(
                        text = SimpleDateFormat("dd MMMM yyyy • HH:mm", Locale.getDefault()).format(Date(transaction.date)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = textGray
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                    DashedDivider()
                    Spacer(modifier = Modifier.height(32.dp))

                    DetailRowPremium("Nomor Tujuan", transaction.phone)
                    DetailRowPremium("Produk", transaction.productName)
                    DetailRowPremium("Metode", "TUNAI/SALDO")

                    Spacer(modifier = Modifier.height(32.dp))

                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("TOTAL BAYAR", fontWeight = FontWeight.Bold, color = textGray, fontSize = 12.sp)
                            Text("Rp ${formatPrice(transaction.price)}", fontWeight = FontWeight.Black, color = textWhite, fontSize = 26.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { shareReceipt(context, transaction) },
                modifier = Modifier.fillMaxWidth().height(60.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = textWhite, contentColor = bgColor)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(12.dp))
                Text("BAGIKAN BUKTI TRANSAKSI", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun DashedDivider() {
    Canvas(Modifier.fillMaxWidth().height(1.dp)) {
        drawLine(color = borderStrokeColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f))
    }
}

@Composable
fun DetailRowPremium(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = textGray, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = textWhite)
    }
}

fun shareReceipt(context: android.content.Context, t: TransactionWithUser) {
    val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(t.date))
    val receiptText = """
        ======= AKCELL POS =======
        STRUK PEMBAYARAN DIGITAL
        ===========================
        Tanggal : $dateStr
        Produk  : ${t.productName}
        Nomor   : ${t.phone}
        Harga   : Rp ${formatPrice(t.price)}
        Status  : ${t.status}
        ===========================
        TERIMA KASIH
    """.trimIndent()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, receiptText)
    }
    context.startActivity(Intent.createChooser(intent, "Kirim Struk"))
}
