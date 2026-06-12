package com.pab.akcell.ui.screen.customer

import android.app.Application
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    userId: Int,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    val transactions by viewModel.transactions.collectAsState()
    val topUps by viewModel.topUpHistory.collectAsState()
    
    // Fintech Dark Theme Colors (Konsisten dengan Home & ProductCategory)
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val successGreen = Color(0xFF00BFA5)
    val accentYellow = Color(0xFFFFD600)
    val borderStroke = BorderStroke(1.dp, Color(0xFF2D2D3A))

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
                        .clickable { navController.popBackStack() },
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
                    text = "Notifikasi",
                    color = textWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    ) { padding ->
        val notifications = (transactions.map { 
            NotificationItem(
                title = it.productName,
                message = "Transaksi Anda ${it.status}",
                date = it.date,
                type = "TX",
                status = it.status,
                price = it.price
            ) 
        } + topUps.map { 
            NotificationItem(
                title = "Top Up Akun",
                message = "Top up sebesar Rp ${formatPriceLocal(it.amount)} ${it.status}",
                date = it.date,
                type = "TOPUP",
                status = it.status,
                price = it.amount
            ) 
        }).sortedByDescending { it.date }

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(90.dp),
                        shape = CircleShape,
                        color = cardBg,
                        border = borderStroke
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.NotificationsNone, 
                                contentDescription = null, 
                                modifier = Modifier.size(40.dp), 
                                tint = textGray.copy(alpha = 0.3f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Belum ada notifikasi", 
                        color = textGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        "Semua aktivitas Anda akan muncul di sini", 
                        color = textGray.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    Text(
                        "AKTIVITAS TERBARU",
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = textGray,
                        letterSpacing = 1.5.sp
                    )
                }

                items(notifications) { item ->
                    NotificationCard(item, cardBg, textWhite, textGray, successGreen, accentYellow, primaryRed, borderStroke)
                }
            }
        }
    }
}

@Composable
fun NotificationCard(
    item: NotificationItem,
    cardBg: Color,
    textWhite: Color,
    textGray: Color,
    successGreen: Color,
    accentYellow: Color,
    primaryRed: Color,
    borderStroke: BorderStroke
) {
    val statusColor = when {
        item.status.contains("SUCCESS", ignoreCase = true) || 
        item.status.contains("APPROVED", ignoreCase = true) -> successGreen
        item.status.contains("PENDING", ignoreCase = true) -> accentYellow
        else -> primaryRed
    }

    val icon: ImageVector = when (item.type) {
        "TOPUP" -> Icons.Default.AccountBalanceWallet
        else -> {
            when {
                item.title.contains("Pulsa", true) -> Icons.Default.Smartphone
                item.title.contains("Data", true) -> Icons.Default.Wifi
                item.title.contains("PLN", true) -> Icons.Default.FlashOn
                else -> Icons.Default.ReceiptLong
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = borderStroke
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(18.dp),
                color = statusColor.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title, 
                    fontWeight = FontWeight.Black, 
                    fontSize = 15.sp,
                    color = textWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if(item.status == "SUCCESS" || item.status == "APPROVED") Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = item.status, 
                        fontSize = 12.sp, 
                        color = statusColor,
                        fontWeight = FontWeight.Black
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(item.date)),
                    fontSize = 11.sp,
                    color = textGray
                )
            }
            
            if (item.type == "TX" && item.status == "SUCCESS") {
                Text(
                    text = "Rp ${formatPriceLocal(item.price)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = primaryRed
                )
            } else if (item.type == "TOPUP" && item.status == "APPROVED") {
                Text(
                    text = "Rp ${formatPriceLocal(item.price)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = successGreen
                )
            }
        }
    }
}

private fun formatPriceLocal(price: Int): String {
    val symbols = java.text.DecimalFormatSymbols(java.util.Locale.US)
    symbols.groupingSeparator = '.'
    val decimalFormat = java.text.DecimalFormat("#,###", symbols)
    return decimalFormat.format(price)
}

data class NotificationItem(
    val title: String, 
    val message: String, 
    val date: Long, 
    val type: String,
    val status: String,
    val price: Int
)
