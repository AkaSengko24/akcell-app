package com.pab.akcell.ui.screen.customer

import android.app.Application
import android.content.Intent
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(
    transactionId: Int,
    userId: Int,
    navController: NavHostController,
    viewModel: CustomerViewModel = viewModel(
        factory = CustomerViewModelFactory(
            userId = userId,
            application = LocalContext.current.applicationContext as Application
        )
    )
) {
    val context = LocalContext.current
    val transactions by viewModel.transactions.collectAsState(initial = emptyList())
    val transaction = transactions.find { it.id == transactionId }
    val scrollState = rememberScrollState()
    
    // Fintech Dark Theme Colors
    val bgColor = Color(0xFF0F0F15)
    val cardBg = Color(0xFF1A1A24)
    val primaryRed = Color(0xFFE53935)
    val textWhite = Color.White
    val textGray = Color(0xFF9BA1A6)
    val successGreen = Color(0xFF00BFA5)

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
                    border = BorderStroke(1.dp, Color(0xFF2D2D3A))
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
                    text = "Detail Transaksi",
                    color = textWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    ) { padding ->
        if (transaction == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = primaryRed)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                
                // --- STATUS SECTION ---
                val isRefund = transaction.status.contains("REFUND", ignoreCase = true) || transaction.status == "FAILED"
                val statusColor = if (isRefund) primaryRed else if (transaction.status == "SUCCESS") successGreen else Color(0xFFFFD600)
                
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.1f))
                        .border(1.dp, statusColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRefund) Icons.Default.Block else if (transaction.status == "SUCCESS") Icons.Default.Check else Icons.Default.HourglassTop,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = statusColor
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "STATUS TRANSAKSI", color = textGray, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = transaction.status, color = statusColor, fontSize = 32.sp, fontWeight = FontWeight.Black)

                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f))
                ) {
                    Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, null, tint = statusColor, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when(transaction.status) {
                                "SUCCESS" -> "Transaksi berhasil diproses"
                                "PENDING" -> "Menunggu konfirmasi pembayaran"
                                else -> "Dana dikembalikan ke saldo"
                            },
                            color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // --- DETAIL CARD ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, Color(0xFF2D2D3A))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        ReceiptRow(Icons.Default.Tag, "ID Transaksi", "#AKC-${transaction.id}")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), thickness = 0.5.dp, color = Color(0xFF2D2D3A))
                        ReceiptRow(Icons.Default.Schedule, "Waktu", formatTimestampLocal(transaction.date))
                        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), thickness = 0.5.dp, color = Color(0xFF2D2D3A))
                        ReceiptRow(Icons.Default.Inbox, "Produk", transaction.productName)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), thickness = 0.5.dp, color = Color(0xFF2D2D3A))
                        ReceiptRow(Icons.Default.Smartphone, "Nomor Tujuan", formatPhoneLocal(transaction.phone))
                        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), thickness = 0.5.dp, color = Color(0xFF2D2D3A))
                        ReceiptRow(Icons.Default.AccountBalanceWallet, "Metode Bayar", transaction.paymentMethod)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // --- TOTAL CARD ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, Color(0xFF2D2D3A))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Bayar", color = textWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Rp ${formatCurrencyLocal(transaction.price)}", fontWeight = FontWeight.Black, fontSize = 22.sp, color = statusColor)
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
                
                // --- ACTION BUTTONS (Responsif & Berjarak) ---
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF2D2D3A)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = textWhite)
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardReturn, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Kembali", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(16.dp)) // Memberikan jarak yang cukup antar tombol

                OutlinedButton(
                    onClick = {
                        val shareText = """
                            AKCELL - STRUK TRANSAKSI
                            -------------------------
                            ID Transaksi: #AKC-${transaction.id}
                            Waktu: ${formatTimestampLocal(transaction.date)}
                            Produk: ${transaction.productName}
                            Tujuan: ${transaction.phone}
                            Status: ${transaction.status}
                            Total Bayar: Rp ${formatCurrencyLocal(transaction.price)}
                            -------------------------
                            Terima kasih telah menggunakan AKCELL
                        """.trimIndent()
                        
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Bagikan Struk Melalui")
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF2D2D3A)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = textWhite)
                ) {
                    Icon(Icons.Default.Share, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Bagikan Struk", fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
                
                Spacer(modifier = Modifier.height(48.dp)) // Padding bawah ekstra agar scroll lebih nyaman
            }
        }
    }
}

@Composable
fun ReceiptRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color(0xFF9BA1A6), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(12.dp))
            Text(text = label, color = Color(0xFF9BA1A6), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Text(text = value, color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp, textAlign = TextAlign.End)
    }
}

private fun formatTimestampLocal(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
    return sdf.format(Date(timestamp))
}

private fun formatCurrencyLocal(price: Int): String {
    val symbols = DecimalFormatSymbols(Locale.US)
    symbols.groupingSeparator = '.'
    return DecimalFormat("#,###", symbols).format(price)
}

private fun formatPhoneLocal(phone: String): String {
    if (phone.length < 8) return phone
    return phone.chunked(4).joinToString(" ")
}
