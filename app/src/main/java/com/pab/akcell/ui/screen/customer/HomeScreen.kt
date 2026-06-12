package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.pab.akcell.R
import com.pab.akcell.data.local.database.dao.TransactionWithUser
import com.pab.akcell.utils.formatPrice
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CustomerScreen(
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
    val transactions by viewModel.transactions.collectAsState()
    var showPinPrompt by remember { mutableStateOf(false) }
    var isBalanceVisible by remember { mutableStateOf(true) }

    // Warna Fintech AKCELL
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val darkRed = Color(0xFFB71C1C)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val accentYellow = Color(0xFFFFD600)
    val successGreen = Color(0xFF00BFA5)
    val refundBlue = Color(0xFF42A5F5)

    LaunchedEffect(user) {
        if (user != null && user?.pin == null) showPinPrompt = true
    }

    val pagerState = rememberPagerState(pageCount = { 2 })
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            if (pagerState.pageCount > 0) {
                pagerState.animateScrollToPage((pagerState.currentPage + 1) % pagerState.pageCount)
            }
        }
    }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Selamat pagi 👋",
                            color = textGray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Hai, ${user?.username ?: ""}",
                            color = textWhite,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        HeaderIconButton(Icons.Outlined.Search, Color(0xFF1E1E2A)) {
                            navController.navigate("search")
                        }
                        HeaderIconButton(Icons.Outlined.Notifications, Color(0xFF1E1E2A)) {
                            navController.navigate("notifications")
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // SECTION: KARTU SALDO
            item {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(primaryRed, darkRed)
                            )
                        )
                ) {
                    // Watermark Rp
                    Text(
                        text = "Rp",
                        fontSize = 110.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White.copy(alpha = 0.07f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 10.dp, y = (-10).dp)
                            .rotate(10f)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable { isBalanceVisible = !isBalanceVisible }
                                ) {
                                    Text(
                                        "Saldo Akun",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Icon(
                                        imageVector = if (isBalanceVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle Visibility",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                val balanceFormatted = formatPrice(user?.balance ?: 0)
                                Text(
                                    text = if (isBalanceVisible) "Rp $balanceFormatted" else "Rp ••••••••",
                                    color = textWhite,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = if (isBalanceVisible) (-1).sp else 2.sp
                                )
                            }

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(100.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.dmpt),
                                    contentDescription = "Wallet",
                                    modifier = Modifier.size(90.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Button Top Up (Putih dengan teks merah)
                            Surface(
                                modifier = Modifier
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { navController.navigate("topup_customer") },
                                color = Color.White,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Add, null, tint = primaryRed, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Top Up", color = primaryRed, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                            
                            // Button Riwayat (Transparent Outlined)
                            Surface(
                                modifier = Modifier
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { navController.navigate("riwayat") },
                                color = Color.White.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.History, null, tint = textWhite, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Riwayat Saldo", color = textWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            // SECTION: BANNER PROMO (SEKARANG DI ATAS LAYANAN UTAMA)
            item {
                Spacer(modifier = Modifier.height(32.dp))
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .padding(horizontal = 20.dp)
                ) { page ->
                    val promoImage = if (page == 0) R.drawable.iklan1 else R.drawable.iklan2
                    Image(
                        painter = painterResource(id = promoImage),
                        contentDescription = "Promo Banner",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(28.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pagerState.pageCount) { i ->
                        val isActive = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (isActive) 20.dp else 8.dp, 6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isActive) primaryRed else Color(0xFF32323D))
                        )
                    }
                }
            }

            // SECTION: LAYANAN UTAMA
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    "LAYANAN UTAMA",
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = textGray,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ServiceItem("Pulsa", Icons.Default.Call, Color(0xFFFF5252).copy(alpha = 0.15f), Color(0xFFFF5252)) {
                        navController.navigate("category/Pulsa")
                    }
                    ServiceItem("Data", Icons.Default.Wifi, Color(0xFF00BFA5).copy(alpha = 0.15f), Color(0xFF00BFA5)) {
                        navController.navigate("category/Data")
                    }
                    ServiceItem("Tagihan", Icons.Default.Description, Color(0xFFFFD600).copy(alpha = 0.15f), Color(0xFFFFD600)) {
                        navController.navigate("category/PLN")
                    }
                    ServiceItem("E-Wallet", Icons.Default.Storefront, Color(0xFF7C4DFF).copy(alpha = 0.15f), Color(0xFF7C4DFF)) {
                        navController.navigate("category/E-wallet")
                    }
                }
            }

            // SECTION: TRANSAKSI TERAKHIR
            item {
                Spacer(modifier = Modifier.height(36.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Transaksi Terakhir",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = textWhite
                    )
                    Row(
                        modifier = Modifier.clickable {
                            navController.navigate("riwayat") {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Lihat Semua —", color = primaryRed, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (transactions.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("Belum ada transaksi terbaru", color = textGray, fontSize = 14.sp)
                    }
                }
            } else {
                items(transactions.take(4)) { tx ->
                    HomeTransactionItem(
                        transaction = tx,
                        cardBg = cardBg,
                        textWhite = textWhite,
                        textGray = textGray,
                        accentYellow = accentYellow,
                        successGreen = successGreen,
                        refundBlue = refundBlue,
                        onClick = {
                            navController.navigate("detail_transaksi/${tx.id}")
                        }
                    )
                }
            }
        }
    }

    if (showPinPrompt) {
        AlertDialog(
            onDismissRequest = { },
            confirmButton = {
                Button(
                    onClick = { showPinPrompt = false; navController.navigate("create_pin") },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Buat PIN", color = Color.White)
                }
            },
            title = { Text("Lengkapi Keamanan", fontWeight = FontWeight.Bold, color = textWhite) },
            text = { Text("Silakan buat PIN transaksi 6 digit untuk mengamankan saldo Anda.", color = textGray) },
            shape = RoundedCornerShape(24.dp),
            containerColor = cardBg
        )
    }
}

@Composable
fun HeaderIconButton(icon: ImageVector, bgColor: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clickable { onClick() },
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, Color(0xFF2D2D3A))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun ServiceItem(label: String, icon: ImageVector, bgColor: Color, iconColor: Color, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF1E1E2A),
            border = BorderStroke(1.dp, Color(0xFF2D2D3A))
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9BA1A6)
        )
    }
}

@Composable
private fun HomeTransactionItem(
    transaction: com.pab.akcell.data.local.database.dao.TransactionWithUser,
    cardBg: Color,
    textWhite: Color,
    textGray: Color,
    accentYellow: Color,
    successGreen: Color,
    refundBlue: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val statusStr = transaction.status.trim().uppercase()
            val isSuccess = statusStr == "SUCCESS"
            val isRefund = statusStr.contains("REFUND")
            
            val statusColor = when {
                isSuccess -> successGreen
                isRefund -> refundBlue
                else -> accentYellow
            }
            val iconBgColor = statusColor.copy(alpha = 0.1f)
            
            val icon = when {
                isRefund -> Icons.Default.Refresh
                transaction.productName.contains("Pulsa", ignoreCase = true) -> Icons.Default.Smartphone
                transaction.productName.contains("Data", ignoreCase = true) || transaction.productName.contains("GB", ignoreCase = true) -> Icons.Default.Wifi
                else -> Icons.Default.Description
            }

            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(18.dp),
                color = iconBgColor,
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        icon,
                        null,
                        tint = statusColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaction.productName,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = textWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        when {
                            isSuccess -> Icons.Default.Check
                            isRefund -> Icons.Default.Refresh
                            else -> Icons.Default.HourglassEmpty
                        },
                        null,
                        tint = statusColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        statusStr,
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Baru saja", 
                        color = textGray,
                        fontSize = 12.sp
                    )
                }
            }
            
            val priceColor = when {
                isRefund -> successGreen
                isSuccess -> Color(0xFFFF5252)
                else -> accentYellow
            }

            Text(
                "Rp ${formatPrice(transaction.price)}",
                fontWeight = FontWeight.Black,
                fontSize = 16.sp,
                color = priceColor
            )
        }
    }
}
