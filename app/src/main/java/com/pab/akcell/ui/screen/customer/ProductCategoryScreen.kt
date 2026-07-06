package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.SubcomposeAsyncImage
import com.pab.akcell.R
import com.pab.akcell.data.local.entity.ProductEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductCategoryScreen(
    category: String,
    initialProvider: String? = null,
    initialProductId: Int? = null,
    userId: Int,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    val products by viewModel.products.collectAsState(initial = emptyList())
    val user by viewModel.user.collectAsState(initial = null)
    val scope = rememberCoroutineScope()
    
    var selectedProvider by remember { mutableStateOf<ProviderData?>(null) }
    var targetNumber by remember { mutableStateOf("") }
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(null) }
    
    var showConfirmDialog by remember { mutableStateOf(false) }
    var isPinStage by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    
    // New State for Payment Simulation
    var selectedPaymentMethod by remember { mutableStateOf("Saldo") }
    var isSimulatingEWallet by remember { mutableStateOf(false) }
    var simulationStep by remember { mutableIntStateOf(0) } // 0: Loading, 1: Fake App UI
    
    // Fintech Dark Theme Colors
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val borderStroke = BorderStroke(1.dp, Color(0xFF2D2D3A))

    val providers = when (category) {
        "Pulsa", "Data" -> listOf(
            ProviderData("Telkomsel", R.drawable.logo_telkomsel),
            ProviderData("Indosat", R.drawable.logo_indosat),
            ProviderData("XL", R.drawable.logo_xl),
            ProviderData("Axis", R.drawable.logo_axis),
            ProviderData("Three", R.drawable.logo_three),
            ProviderData("Smartfren", R.drawable.logo_smartfren)
        )
        "E-wallet" -> listOf(
            ProviderData("Dana", R.drawable.logo_dana),
            ProviderData("Ovo", R.drawable.logo_ovo),
            ProviderData("GoPay", R.drawable.logo_gopay),
            ProviderData("ShopeePay", R.drawable.logo_shopeepay),
            ProviderData("LinkAja", R.drawable.logo_linkaja)
        )
        "PLN" -> listOf(
            ProviderData("PLN", R.drawable.logo_pln)
        )
        else -> emptyList()
    }

    // Handle Initial Values from Search
    LaunchedEffect(category, initialProvider, initialProductId, products) {
        if (initialProvider != null && selectedProvider == null) {
            selectedProvider = providers.find { it.name.equals(initialProvider, ignoreCase = true) }
        }
        
        if (initialProductId != null && selectedProduct == null && products.isNotEmpty()) {
            selectedProduct = products.find { it.id == initialProductId }
        }
        
        if (category == "PLN" && selectedProvider == null) {
            selectedProvider = ProviderData("PLN", R.drawable.logo_pln)
        }
    }

    val detectedProvider = remember(targetNumber) {
        if (targetNumber.length >= 4 && (category == "Pulsa" || category == "Data")) {
            when {
                targetNumber.startsWith("0811") || targetNumber.startsWith("0812") || targetNumber.startsWith("0813") ||
                        targetNumber.startsWith("0821") || targetNumber.startsWith("0822") || targetNumber.startsWith("0823") ||
                        targetNumber.startsWith("0851") || targetNumber.startsWith("0852") || targetNumber.startsWith("0853") -> "Telkomsel"
                targetNumber.startsWith("0814") || targetNumber.startsWith("0815") || targetNumber.startsWith("0816") ||
                        targetNumber.startsWith("0855") || targetNumber.startsWith("0856") || targetNumber.startsWith("0857") ||
                        targetNumber.startsWith("0858") -> "Indosat"
                targetNumber.startsWith("0817") || targetNumber.startsWith("0818") || targetNumber.startsWith("0819") ||
                        targetNumber.startsWith("0859") || targetNumber.startsWith("0877") || targetNumber.startsWith("0878") -> "XL"
                targetNumber.startsWith("0831") || targetNumber.startsWith("0832") || targetNumber.startsWith("0833") ||
                        targetNumber.startsWith("0838") -> "Axis"
                targetNumber.startsWith("0895") || targetNumber.startsWith("0896") || targetNumber.startsWith("0897") ||
                        targetNumber.startsWith("0898") || targetNumber.startsWith("0899") -> "Three"
                targetNumber.startsWith("0881") || targetNumber.startsWith("0882") || targetNumber.startsWith("0883") ||
                        targetNumber.startsWith("0884") || targetNumber.startsWith("0885") || targetNumber.startsWith("0886") ||
                        targetNumber.startsWith("0887") || targetNumber.startsWith("0888") || targetNumber.startsWith("0889") -> "Smartfren"
                else -> "Tidak Dikenal"
            }
        } else null
    }

    val isNumberValid = remember(detectedProvider, selectedProvider, targetNumber, category) {
        if (category == "Pulsa" || category == "Data") {
            if (targetNumber.length < 4) true
            else detectedProvider == selectedProvider?.name
        } else true
    }

    val filteredProducts = products.filter { product ->
        val matchCategory = product.category.equals(category, ignoreCase = true)
        val matchProvider = if (selectedProvider != null) {
            product.provider.equals(selectedProvider!!.name, ignoreCase = true)
        } else true
        
        matchCategory && matchProvider
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable {
                            if (selectedProvider != null && category != "PLN") {
                                selectedProvider = null
                                targetNumber = ""
                                selectedProduct = null
                            } else {
                                navController.popBackStack()
                            }
                        },
                    shape = CircleShape,
                    color = cardBg,
                    border = borderStroke
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = textWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = if (selectedProvider == null) "Pilih Provider" else category,
                    color = textWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        },
        bottomBar = {
            if (selectedProduct != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = cardBg,
                    border = BorderStroke(1.dp, Color(0xFF2D2D3A)),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth()
                            .navigationBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Pembayaran", fontSize = 12.sp, color = textGray, fontWeight = FontWeight.Medium)
                            Text("Rp ${formatPriceLocal(selectedProduct?.price ?: 0)}", fontSize = 20.sp, fontWeight = FontWeight.Black, color = textWhite)
                        }
                        Button(
                            onClick = { 
                                isPinStage = false
                                showConfirmDialog = true 
                            },
                            enabled = targetNumber.length >= 10 && isNumberValid,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryRed,
                                disabledContainerColor = Color(0xFF2D2D3A)
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.height(52.dp).padding(horizontal = 8.dp)
                        ) {
                            Text("Beli Sekarang", fontWeight = FontWeight.Black, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (selectedProvider == null) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(providers) { provider ->
                        ProviderCard(provider, primaryRed, cardBg, textWhite, borderStroke) {
                            selectedProvider = provider
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    // Header Selected Provider
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(24.dp),
                        border = borderStroke
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            ProviderIcon(selectedProvider!!, primaryRed, size = 48.dp)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = selectedProvider?.name ?: "",
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = textWhite
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Input Field
                    OutlinedTextField(
                        value = targetNumber,
                        onValueChange = { if (it.length <= 15) targetNumber = it },
                        label = { Text(if (category == "PLN") "Nomor Meter / ID Pelanggan" else "Nomor Handphone", color = textGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        isError = !isNumberValid,
                        supportingText = {
                            if (!isNumberValid) {
                                Text("Nomor yang dimasukkan bukan nomor ${selectedProvider?.name}", color = primaryRed)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryRed,
                            unfocusedBorderColor = Color(0xFF2D2D3A),
                            focusedTextColor = textWhite,
                            unfocusedTextColor = textWhite,
                            cursorColor = primaryRed,
                            errorBorderColor = primaryRed
                        )
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        "Pilih Produk",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = textWhite,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (filteredProducts.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("Produk tidak tersedia", color = textGray)
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filteredProducts) { product ->
                                val isSelected = selectedProduct == product
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedProduct = product },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) primaryRed.copy(alpha = 0.1f) else cardBg
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) primaryRed else Color(0xFF2D2D3A)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(20.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                product.name,
                                                fontWeight = FontWeight.Bold,
                                                color = textWhite,
                                                fontSize = 15.sp
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                "Rp ${formatPriceLocal(product.price)}",
                                                color = if (isSelected) primaryRed else textGray,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 16.sp
                                            )
                                        }
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedProduct = product },
                                            colors = RadioButtonDefaults.colors(
                                                selectedColor = primaryRed,
                                                unselectedColor = textGray
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConfirmDialog && selectedProduct != null) {
        ModalBottomSheet(
            onDismissRequest = { 
                showConfirmDialog = false
                isPinStage = false
                pinInput = ""
                pinError = null
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = cardBg,
            dragHandle = { BottomSheetDefaults.DragHandle(color = Color(0xFF2D2D3A)) }
        ) {
            Crossfade(targetState = isPinStage, label = "pin_transition") { stage ->
                if (!stage) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 40.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(primaryRed)
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Filled.List, null, tint = textWhite, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Rincian Pembayaran", color = textWhite, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }

                        Spacer(Modifier.height(24.dp))

                        ProductCategoryDetailRow("Pilihan Produk", selectedProduct!!.name, textGray, textWhite)
                        HorizontalDivider(color = Color(0xFF2D2D3A), thickness = 0.5.dp)
                        ProductCategoryDetailRow(if (category == "PLN") "Nomor Meter" else "Nomor Handphone", targetNumber, textGray, textWhite)
                        HorizontalDivider(color = Color(0xFF2D2D3A), thickness = 0.5.dp)

                        Spacer(Modifier.height(32.dp))

                        Text("Metode Pembayaran", fontWeight = FontWeight.Black, fontSize = 14.sp, color = textWhite)
                        Spacer(Modifier.height(12.dp))

                        PaymentMethodItem(
                            title = "Saldo Akun",
                            subtitle = "Tersedia: Rp ${formatPriceLocal(user?.balance ?: 0)}",
                            icon = Icons.Default.AccountBalanceWallet,
                            isSelected = selectedPaymentMethod == "Saldo",
                            primaryRed = primaryRed,
                            textWhite = textWhite,
                            textGray = textGray,
                            cardBg = cardBg,
                            onClick = { selectedPaymentMethod = "Saldo" }
                        )

                        Spacer(Modifier.height(12.dp))

                        PaymentMethodItem(
                            title = "E-Wallet (Simulasi)",
                            subtitle = "Bayar via Dana, Ovo, atau QRIS",
                            icon = Icons.Default.Wallet,
                            isSelected = selectedPaymentMethod == "E-Wallet",
                            primaryRed = primaryRed,
                            textWhite = textWhite,
                            textGray = textGray,
                            cardBg = cardBg,
                            onClick = { selectedPaymentMethod = "E-Wallet" }
                        )

                        Spacer(Modifier.height(40.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("Total Bayar", fontSize = 12.sp, color = textGray)
                                Text("Rp ${formatPriceLocal(selectedProduct!!.price)}", fontWeight = FontWeight.Black, fontSize = 24.sp, color = textWhite)
                            }
                            Button(
                                onClick = { 
                                    if (selectedPaymentMethod == "Saldo") {
                                        isPinStage = true 
                                    } else {
                                        // Simulasi Proses Pembayaran E-Wallet
                                        simulationStep = 0
                                        isSimulatingEWallet = true
                                        scope.launch {
                                            delay(2000) // Animasi loading buka app
                                            simulationStep = 1 // Masuk ke "Fake App UI"
                                        }
                                    }
                                },
                                modifier = Modifier.height(56.dp).width(160.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = primaryRed)
                            ) {
                                Text("LANJUT", fontWeight = FontWeight.Black, fontSize = 16.sp)
                            }
                        }
                    }
                } else {
                    // PIN STAGE...
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Masukkan PIN Transaksi", fontWeight = FontWeight.Black, fontSize = 18.sp, color = textWhite)
                        Spacer(Modifier.height(32.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            repeat(6) { index ->
                                val hasValue = index < pinInput.length
                                val isFocused = pinInput.length == index
                                Box(
                                    modifier = Modifier
                                        .size(width = 46.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isFocused) primaryRed.copy(alpha = 0.1f) else Color(0xFF0F0F15))
                                        .border(
                                            BorderStroke(
                                                width = if (isFocused) 2.dp else 1.dp,
                                                color = if (isFocused) primaryRed else Color(0xFF2D2D3A)
                                            ),
                                            RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (hasValue) {
                                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(textWhite))
                                    }
                                }
                            }
                        }

                        if (pinError != null) {
                            Text(pinError!!, color = primaryRed, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 16.dp))
                        }

                        Spacer(Modifier.height(32.dp))

                        FintechKeypad(
                            onDigitClick = { digit -> if (pinInput.length < 6) pinInput += digit; pinError = null },
                            onDeleteClick = { if (pinInput.isNotEmpty()) pinInput = pinInput.dropLast(1) }
                        )

                        Spacer(Modifier.height(32.dp))

                        Button(
                            onClick = {
                                if (pinInput == user?.pin) {
                                    scope.launch {
                                        val transactionId = viewModel.buyProduct(selectedProduct!!, targetNumber, "Saldo")
                                        if (transactionId != null) {
                                            showConfirmDialog = false
                                            navController.navigate("detail_transaksi/$transactionId") {
                                                popUpTo("category/$category") { inclusive = true }
                                            }
                                        }
                                    }
                                } else {
                                    pinError = "PIN yang Anda masukkan salah!"
                                    pinInput = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryRed, disabledContainerColor = Color(0xFF2D2D3A)),
                            enabled = pinInput.length == 6
                        ) {
                            Text("KONFIRMASI BAYAR", fontWeight = FontWeight.Black, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }

    // --- FULL SCREEN SIMULASI E-WALLET ---
    if (isSimulatingEWallet) {
        Dialog(
            onDismissRequest = { },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = if (simulationStep == 0) cardBg else Color(0xFF007AFF) // Biru ala E-Wallet
            ) {
                if (simulationStep == 0) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = primaryRed)
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Menghubungkan ke E-Wallet...", color = textWhite, fontWeight = FontWeight.Black)
                    }
                } else {
                    // TAMPILAN FAKE E-WALLET
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.height(60.dp))
                        Icon(Icons.Default.AccountBalanceWallet, null, tint = Color.White, modifier = Modifier.size(80.dp))
                        Spacer(Modifier.height(24.dp))
                        Text("SIMULASI PEMBAYARAN", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("AKCELL PAYMENT", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        
                        Spacer(Modifier.height(48.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(modifier = Modifier.padding(24.dp)) {
                                Text("Total Tagihan", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
                                Text("Rp ${formatPriceLocal(selectedProduct!!.price)}", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Black)
                                Spacer(Modifier.height(16.dp))
                                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                                Spacer(Modifier.height(16.dp))
                                Text("Produk: ${selectedProduct!!.name}", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Tujuan: $targetNumber", color = Color.White.copy(alpha = 0.7f))
                            }
                        }
                        
                        Spacer(Modifier.weight(1f))
                        
                        Button(
                            onClick = {
                                isSimulatingEWallet = false
                                scope.launch {
                                    val transactionId = viewModel.buyProduct(selectedProduct!!, targetNumber, "E-Wallet")
                                    if (transactionId != null) {
                                        showConfirmDialog = false
                                        navController.navigate("detail_transaksi/$transactionId") {
                                            popUpTo("category/$category") { inclusive = true }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(60.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF007AFF)),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("BAYAR SEKARANG", fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }
                        
                        TextButton(onClick = { isSimulatingEWallet = false }) {
                            Text("Batalkan Pembayaran", color = Color.White.copy(alpha = 0.6f))
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentMethodItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    primaryRed: Color,
    textWhite: Color,
    textGray: Color,
    cardBg: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) primaryRed.copy(alpha = 0.05f) else Color(0xFF0F0F15)
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) primaryRed else Color(0xFF2D2D3A)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) primaryRed else Color(0xFF1E1E2A)
            ) {
                Icon(
                    icon, 
                    null, 
                    tint = if (isSelected) Color.White else textGray, 
                    modifier = Modifier.padding(10.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = textWhite)
                Text(subtitle, color = textGray, fontSize = 12.sp)
            }
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, null, tint = primaryRed, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun FintechKeypad(
    onDigitClick: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val digits = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "delete")
    )

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        digits.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                row.forEach { item ->
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .clickable(enabled = item.isNotEmpty()) {
                                if (item == "delete") onDeleteClick() else onDigitClick(item)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (item) {
                            "delete" -> Icon(Icons.Default.Backspace, null, tint = Color.White, modifier = Modifier.size(24.dp))
                            "" -> {}
                            else -> Text(
                                text = item,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCategoryDetailRow(label: String, value: String, labelColor: Color, valueColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = labelColor, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Text(
            value, 
            fontWeight = FontWeight.Black, 
            fontSize = 14.sp, 
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}

@Composable
fun ProviderIcon(provider: ProviderData, primaryRed: Color, size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = provider.resId,
            contentDescription = provider.name,
            modifier = Modifier.fillMaxSize().padding(if (provider.name == "PLN") 8.dp else 4.dp),
            contentScale = ContentScale.Fit,
            error = {
                Box(
                    modifier = Modifier.fillMaxSize().background(primaryRed.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = provider.name.take(1),
                        color = primaryRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.4).sp
                    )
                }
            }
        )
    }
}

@Composable
fun ProviderCard(
    provider: ProviderData, 
    primaryRed: Color, 
    cardBg: Color, 
    textWhite: Color,
    borderStroke: BorderStroke,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = borderStroke
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ProviderIcon(provider, primaryRed, size = 52.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = provider.name, 
                fontSize = 13.sp, 
                fontWeight = FontWeight.Black, 
                textAlign = TextAlign.Center,
                color = textWhite
            )
        }
    }
}

private fun formatPriceLocal(price: Int): String {
    val symbols = java.text.DecimalFormatSymbols(java.util.Locale.US)
    symbols.groupingSeparator = '.'
    val decimalFormat = java.text.DecimalFormat("#,###", symbols)
    return decimalFormat.format(price)
}

data class ProviderData(val name: String, val resId: Int)
