package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.pab.akcell.utils.formatPrice
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiwayatScreen(
    userId: Int,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val topUpHistory by viewModel.topUpHistory.collectAsState(initial = emptyList())
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Transaksi", "Top Up")

    // Modern Fintech Dark Theme Colors
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val borderColor = Color(0xFF2D2D3A)
    val accentYellow = Color(0xFFFFD600)
    val successGreen = Color(0xFF00BFA5)
    val refundBlue = Color(0xFF42A5F5)

    Scaffold(
        containerColor = bgColor,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .background(bgColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textWhite)
                    }
                    Text(
                        "Riwayat Aktivitas",
                        color = textWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = bgColor,
                    contentColor = primaryRed,
                    divider = { HorizontalDivider(color = borderColor) },
                    indicator = { tabPositions ->
                        Box(
                            Modifier
                                .tabIndicatorOffset(tabPositions[selectedTab])
                                .padding(horizontal = 40.dp)
                                .height(3.dp)
                                .background(primaryRed, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { 
                                Text(
                                    title, 
                                    color = if (selectedTab == index) textWhite else textGray, 
                                    fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp
                                ) 
                            }
                        )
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
            if (selectedTab == 0) {
                // TAB TRANSAKSI
                if (transactions.isEmpty()) {
                    EmptyHistoryState("Belum ada riwayat transaksi", textGray)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Perbaikan: Hapus .reversed() agar urutan tetap sesuai Database (Newest First)
                        items(transactions) { transaction ->
                            FintechTransactionItem(
                                transaction = transaction,
                                cardBg = cardBg,
                                textWhite = textWhite,
                                textGray = textGray,
                                accentYellow = accentYellow,
                                successGreen = successGreen,
                                refundBlue = refundBlue,
                                onClick = {
                                    navController.navigate("detail_transaksi/${transaction.id}")
                                }
                            )
                        }
                    }
                }
            } else {
                // TAB TOP UP
                if (topUpHistory.isEmpty()) {
                    EmptyHistoryState("Belum ada riwayat Top Up", textGray)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Perbaikan: Hapus .reversed() agar urutan tetap sesuai Database (Newest First)
                        items(topUpHistory) { topUp ->
                            FintechTopUpItem(
                                topUp = topUp,
                                cardBg = cardBg,
                                textWhite = textWhite,
                                textGray = textGray,
                                accentYellow = accentYellow,
                                successGreen = successGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FintechTransactionItem(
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
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val status = transaction.status.trim().uppercase()
            val isRefund = status.contains("REFUND")
            val isSuccess = status == "SUCCESS"
            
            val statusColor = when {
                isRefund -> refundBlue
                isSuccess -> successGreen
                else -> accentYellow
            }
            
            val icon = when {
                transaction.productName.contains("Pulsa", ignoreCase = true) -> Icons.Default.Smartphone
                transaction.productName.contains("Data", ignoreCase = true) || transaction.productName.contains("GB", ignoreCase = true) -> Icons.Default.Wifi
                else -> Icons.Default.Description
            }

            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = statusColor.copy(alpha = 0.1f),
                border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        if (isRefund) Icons.Default.Refresh else icon, 
                        null, 
                        tint = statusColor, 
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaction.productName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = textWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        when {
                            isSuccess -> Icons.Default.CheckCircle
                            isRefund -> Icons.Default.Refresh
                            else -> Icons.Default.HourglassEmpty
                        },
                        null,
                        tint = statusColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        status,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        formatTimestamp(transaction.date),
                        color = textGray,
                        fontSize = 11.sp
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
                fontSize = 15.sp,
                color = priceColor
            )
        }
    }
}

@Composable
fun FintechTopUpItem(
    topUp: com.pab.akcell.data.local.entity.TopUpEntity,
    cardBg: Color,
    textWhite: Color,
    textGray: Color,
    accentYellow: Color,
    successGreen: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val status = topUp.status.trim().uppercase()
            val statusColor = if(status == "SUCCESS" || status == "APPROVED") successGreen else if(status == "PENDING") accentYellow else Color(0xFFFF5252)
            
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = statusColor.copy(alpha = 0.1f),
                border = androidx.compose.foundation.BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Wallet, null, tint = statusColor, modifier = Modifier.size(22.dp))
                }
            }
            
            Spacer(Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Top Up Saldo",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = textWhite
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        topUp.method,
                        color = textGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "•",
                        color = textGray,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        status,
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text(
                    formatTimestamp(topUp.date),
                    color = textGray,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            
            Text(
                "Rp ${formatPrice(topUp.amount)}",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = if(status == "SUCCESS" || status == "APPROVED") successGreen else textGray
            )
        }
    }
}

@Composable
fun EmptyHistoryState(msg: String, textGray: Color) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.Description, null, tint = textGray.copy(alpha = 0.3f), modifier = Modifier.size(64.dp))
            Spacer(Modifier.height(16.dp))
            Text(msg, color = textGray, fontSize = 14.sp)
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID"))
    return sdf.format(Date(timestamp))
}
