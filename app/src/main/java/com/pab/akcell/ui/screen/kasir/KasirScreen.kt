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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.pab.akcell.data.local.database.dao.TransactionWithUser
import com.pab.akcell.data.local.entity.ProductEntity
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    rootNavController: NavHostController,
    viewModel: KasirViewModel = viewModel()
) {
    val nestedNavController = rememberNavController()
    val navBackStackEntry by nestedNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val akcellRed = Color(0xFFD32F2F)
    val akcellDark = Color(0xFFB71C1C)

    Scaffold(
        containerColor = Color(0xFFF8F9FA),
        bottomBar = {
            if (currentRoute != null && !currentRoute.startsWith("detail")) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 0.dp,
                    modifier = Modifier.shadow(24.dp)
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "antrean",
                        onClick = { nestedNavController.navigate("antrean") { popUpTo("antrean") { inclusive = true } } },
                        label = { Text("Antrean", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = akcellRed,
                            selectedTextColor = akcellRed,
                            indicatorColor = akcellRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentRoute == "manual",
                        onClick = { nestedNavController.navigate("manual") { popUpTo("manual") { inclusive = true } } },
                        label = { Text("POS", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.Default.AddCircle, contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = akcellRed,
                            selectedTextColor = akcellRed,
                            indicatorColor = akcellRed.copy(alpha = 0.1f)
                        )
                    )
                    NavigationBarItem(
                        selected = currentRoute == "riwayat",
                        onClick = { nestedNavController.navigate("riwayat") { popUpTo("riwayat") { inclusive = true } } },
                        label = { Text("Laporan", fontWeight = FontWeight.Bold) },
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = akcellRed,
                            selectedTextColor = akcellRed,
                            indicatorColor = akcellRed.copy(alpha = 0.1f)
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
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                        if (currentRoute?.startsWith("detail") != true) {
                            Text("Panel Kasir Profesional", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = akcellRed,
                    scrolledContainerColor = akcellDark
                ),
                navigationIcon = {
                    if (currentRoute?.startsWith("detail") == true) {
                        IconButton(onClick = { nestedNavController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }
                },
                actions = {
                    if (currentRoute?.startsWith("detail") != true) {
                        IconButton(onClick = {
                            rootNavController.navigate("login") { popUpTo(0) { inclusive = true } }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = Color.White)
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            NavHost(navController = nestedNavController, startDestination = "antrean") {
                composable("antrean") { AntreanTab(viewModel, akcellRed) }
                composable("manual") { ManualTab(viewModel, akcellRed) }
                composable("riwayat") {
                    RiwayatKasirTab(viewModel, akcellRed) { transaction ->
                        nestedNavController.navigate("detail/${transaction.id}")
                    }
                }
                composable("detail/{id}") { backStackEntry ->
                    val id = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                    TransactionDetailScreen(id, viewModel, akcellRed)
                }
            }
        }
    }
}

@Composable
fun AntreanTab(viewModel: KasirViewModel, akcellRed: Color) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val pending = transactions.filter { it.status == "PENDING" }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pesanan Masuk", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Text("Kelola antrean dari aplikasi pelanggan", color = Color.Gray, style = MaterialTheme.typography.bodySmall)

        Spacer(modifier = Modifier.height(20.dp))

        if (pending.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(80.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Antrean kosong saat ini", color = Color.Gray, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.weight(1f)) {
                items(pending) { transaction ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(color = akcellRed.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = transaction.username ?: "Pelanggan",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = akcellRed,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(transaction.productName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                                }
                                Text("Rp ${transaction.price}", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 20.sp)
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(transaction.phone, color = Color.DarkGray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { viewModel.updateStatus(transaction.id, "SUCCESS") },
                                    modifier = Modifier.weight(1.2f).height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Selesaikan", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                OutlinedButton(
                                    onClick = { viewModel.updateStatus(transaction.id, "REFUND") },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = akcellRed),
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.5.dp, akcellRed)
                                ) { Text("Batalkan", fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ManualTab(viewModel: KasirViewModel, akcellRed: Color) {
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
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Tujuan Transaksi", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if(it.length <= 14) phone = it },
                        placeholder = { Text("Masukkan nomor HP pelanggan", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = akcellRed,
                            unfocusedBorderColor = Color(0xFFF1F1F1),
                            focusedContainerColor = Color(0xFFFAFAFA),
                            unfocusedContainerColor = Color(0xFFFAFAFA)
                        ),
                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = akcellRed) },
                        textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    )
                    if (phone.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = if(operatorName.contains("❌")) akcellRed.copy(alpha = 0.1f) else Color(0xFFE3F2FD),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if(operatorName.contains("❌")) Icons.Default.Warning else Icons.Default.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = if(operatorName.contains("❌")) akcellRed else Color(0xFF1565C0)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Operator: $operatorName",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if(operatorName.contains("❌")) akcellRed else Color(0xFF1565C0)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text("Pilih Kategori", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PremiumKasirServiceItem("Pulsa", "📱", selectedCategory == "Pulsa") {
                    selectedCategory = "Pulsa"; selectedProvider = "Semua"; selectedProduct = null
                }
                PremiumKasirServiceItem("Data", "🌐", selectedCategory == "Data") {
                    selectedCategory = "Data"; selectedProvider = "Semua"; selectedProduct = null
                }
                PremiumKasirServiceItem("PLN", "⚡", selectedCategory == "PLN") {
                    selectedCategory = "PLN"; selectedProvider = "Semua"; selectedProduct = null
                }
                PremiumKasirServiceItem("E-Wallet", "💳", selectedCategory == "E-wallet") {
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
                            color = if (isSelected) akcellRed else Color.White,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(40.dp).shadow(if(isSelected) 4.dp else 0.dp, RoundedCornerShape(12.dp)),
                            border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)) else null
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
                                Text(provider, color = if (isSelected) Color.White else Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Pilih Produk", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 80.dp)) {
                items(filteredProducts) { product ->
                    val isSelected = selectedProduct == product
                    Card(
                        onClick = { selectedProduct = product },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) akcellRed.copy(alpha = 0.05f) else Color.White
                        ),
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, akcellRed) else null,
                        modifier = Modifier.fillMaxWidth().shadow(if(isSelected) 8.dp else 0.dp, RoundedCornerShape(20.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(product.name, fontWeight = FontWeight.Black, fontSize = 16.sp, color = if(isSelected) akcellRed else Color.Black)
                                Text("${product.provider} • ${product.category}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Text("Rp ${product.price}", color = if(isSelected) akcellRed else Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                    }
                }
            }
        }

        // Floating Button Bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.8f), Color.White)
                    )
                )
                .padding(16.dp)
        ) {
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
                modifier = Modifier.fillMaxWidth().height(56.dp).shadow(12.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = akcellRed),
                enabled = phone.length >= 10 && !operatorName.contains("❌") && selectedProduct != null
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(12.dp))
                Text("PROSES TRANSAKSI", fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp)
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
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(80.dp).background(Color(0xFF4CAF50).copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(60.dp), tint = Color(0xFF4CAF50))
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Transaksi Sukses!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Pengisian ${lastProduct?.name} ke nomor $lastPhone telah berhasil diproses secara instan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { showSuccessDialog = false },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = akcellRed),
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
fun PremiumKasirServiceItem(name: String, icon: String, isSelected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(76.dp),
            shape = RoundedCornerShape(24.dp),
            color = if(isSelected) Color(0xFFD32F2F) else Color.White,
            shadowElevation = if(isSelected) 12.dp else 2.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 36.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
            color = if (isSelected) Color(0xFFD32F2F) else Color.Black
        )
    }
}

@Composable
fun RiwayatKasirTab(viewModel: KasirViewModel, akcellRed: Color, onDetailClick: (TransactionWithUser) -> Unit) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val grouped = remember(transactions) {
        transactions.filter { it.status != "PENDING" }
            .groupBy { SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date(it.date)) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Laporan Penjualan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        Spacer(modifier = Modifier.height(20.dp))

        if (grouped.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada aktivitas hari ini", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                grouped.forEach { (date, dailyTransactions) ->
                    val dailyTotal = dailyTransactions.filter { it.status == "SUCCESS" }.sumOf { it.price }

                    item {
                        Surface(
                            color = Color(0xFFF1F8E9),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(date, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodyMedium)
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Omzet Harian", fontSize = 10.sp, color = Color(0xFF2E7D32).copy(alpha = 0.6f), fontWeight = FontWeight.Bold)
                                    Text("Rp $dailyTotal", fontWeight = FontWeight.Black, color = Color(0xFF2E7D32), fontSize = 16.sp)
                                }
                            }
                        }
                    }

                    items(dailyTransactions) { transaction ->
                        RiwayatKasirItem(transaction, akcellRed) { onDetailClick(transaction) }
                    }
                }
            }
        }
    }
}

@Composable
fun RiwayatKasirItem(transaction: TransactionWithUser, akcellRed: Color, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(46.dp).background(
                    if(transaction.status == "SUCCESS") Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if(transaction.status == "SUCCESS") Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if(transaction.status == "SUCCESS") Color(0xFF388E3C) else akcellRed,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.productName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(transaction.phone, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
            Text("Rp ${transaction.price}", fontWeight = FontWeight.Black, color = Color.Black)
        }
    }
}

@Composable
fun TransactionDetailScreen(transactionId: Int?, viewModel: KasirViewModel, akcellRed: Color) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val transaction = transactions.find { it.id == transactionId }
    val context = LocalContext.current

    if (transaction == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = akcellRed)
        }
    } else {
        val isSuccess = transaction.status == "SUCCESS"

        Column(
            modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = if(isSuccess) Icons.Default.CheckCircle else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if(isSuccess) Color(0xFF388E3C) else akcellRed,
                        modifier = Modifier.size(88.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = if(isSuccess) "TRANSAKSI BERHASIL" else "TRANSAKSI GAGAL",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = if(isSuccess) Color(0xFF388E3C) else akcellRed
                    )

                    Text(
                        text = SimpleDateFormat("dd MMMM yyyy • HH:mm", Locale.getDefault()).format(Date(transaction.date)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(32.dp))
                    DashedDivider()
                    Spacer(modifier = Modifier.height(32.dp))

                    DetailRowPremium("Nomor Tujuan", transaction.phone)
                    DetailRowPremium("Produk", transaction.productName)
                    DetailRowPremium("Metode", "TUNAI/SALDO")

                    Spacer(modifier = Modifier.height(32.dp))

                    Surface(
                        color = Color(0xFFF9F9F9),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("TOTAL BAYAR", fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                            Text("Rp ${transaction.price}", fontWeight = FontWeight.Black, color = Color.Black, fontSize = 26.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { shareReceipt(context, transaction) },
                modifier = Modifier.fillMaxWidth().height(60.dp).shadow(8.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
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
        drawLine(color = Color.LightGray, start = Offset(0f, 0f), end = Offset(size.width, 0f), pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f))
    }
}

@Composable
fun DetailRowPremium(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = Color.Black)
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
        Harga   : Rp ${t.price}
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
