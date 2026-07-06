package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
import com.pab.akcell.utils.ExportUtils
import com.pab.akcell.utils.formatPrice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

private val bgColor = Color(0xFF0F0F15)
private val cardBg = Color(0xFF1A1A24)
private val primaryRed = Color(0xFFE53935)
private val textWhite = Color.White
private val textGray = Color(0xFF9BA1A6)
private val successGreen = Color(0xFF00BFA5)
private val borderStrokeColor = Color(0xFF2D2D3A)

@Composable
fun SalesReportScreen(
    rootNavController: NavHostController,
    viewModel: AdminViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val transactions by viewModel.filteredTransactions.collectAsState()
    val topUps by viewModel.filteredTopUps.collectAsState()
    
    val salesRevenue by viewModel.monthlySalesRevenue.collectAsState()
    val salesProfit by viewModel.monthlySalesProfit.collectAsState() // New State
    val topUpRevenue by viewModel.monthlyTopUpRevenue.collectAsState()
    val totalRevenue by viewModel.monthlyTotalRevenue.collectAsState()

    val monthName = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(selectedMonth.time)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "LAPORAN PENJUALAN",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = textGray,
                    letterSpacing = 1.5.sp
                )
                
                Row {
                    IconButton(onClick = {
                        scope.launch(Dispatchers.IO) {
                            ExportUtils.printPdf(context, monthName, transactions, topUps, totalRevenue)
                        }
                    }) {
                        Icon(Icons.Default.Print, "Print", tint = textWhite)
                    }
                    IconButton(onClick = {
                        scope.launch(Dispatchers.IO) {
                            ExportUtils.exportToExcel(
                                context, monthName, transactions, topUps, 
                                salesRevenue, salesProfit, topUpRevenue, totalRevenue
                            )
                        }
                    }) {
                        Icon(Icons.Default.FileDownload, "Export Excel", tint = successGreen)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pemilih Bulan
            Surface(
                color = cardBg,
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.changeMonth(-1) }) {
                        Icon(Icons.Default.ArrowBackIosNew, "Prev", tint = textWhite, modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = monthName.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = textWhite,
                        letterSpacing = 1.sp
                    )
                    IconButton(onClick = { viewModel.changeMonth(1) }) {
                        Icon(Icons.Default.ArrowForwardIos, "Next", tint = textWhite, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Card Ringkasan Pendapatan & Keuntungan
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp),
                color = cardBg,
                border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = successGreen.copy(alpha = 0.1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.TrendingUp, null, tint = successGreen, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("Total Pendapatan", color = textGray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                    
                    Text(
                        "Rp ${formatPrice(totalRevenue)}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = textWhite,
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Box Keuntungan
                    Surface(
                        color = successGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Estimasi Keuntungan", color = successGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Rp ${formatPrice(salesProfit)}", color = textWhite, fontSize = 18.sp, fontWeight = FontWeight.Black)
                            }
                            Icon(Icons.Default.AccountBalanceWallet, null, tint = successGreen, modifier = Modifier.size(24.dp))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = borderStrokeColor, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Omzet Produk", color = textGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Rp ${formatPrice(salesRevenue)}", fontWeight = FontWeight.Black, color = textWhite, fontSize = 16.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Omzet Top Up", color = textGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Rp ${formatPrice(topUpRevenue)}", fontWeight = FontWeight.Black, color = primaryRed, fontSize = 16.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                "RINCIAN AKTIVITAS", 
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = textGray,
                letterSpacing = 1.5.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(transactions.filter { it.status == "SUCCESS" }.reversed()) { transaction ->
                    ReportItemCard(
                        title = transaction.productName,
                        subtitle = "${transaction.phone} • Untung Rp ${formatPrice(transaction.price - transaction.originalPrice)}",
                        date = transaction.date,
                        amount = transaction.price,
                        isTopUp = false
                    )
                }
                
                items(topUps.filter { it.status == "APPROVED" }.reversed()) { topUp ->
                    ReportItemCard(
                        title = "Top Up Saldo",
                        subtitle = "${topUp.method} • Saldo",
                        date = topUp.date,
                        amount = topUp.amount,
                        isTopUp = true
                    )
                }
                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun ReportItemCard(title: String, subtitle: String, date: Long, amount: Int, isTopUp: Boolean) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = (if (isTopUp) primaryRed else successGreen).copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isTopUp) Icons.Default.BarChart else Icons.Default.ReceiptLong,
                            null,
                            tint = if (isTopUp) primaryRed else successGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        title, 
                        fontWeight = FontWeight.Black, 
                        color = textWhite, 
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        subtitle, 
                        color = textGray, 
                        fontSize = 11.sp
                    )
                }
            }
            Text(
                "Rp ${formatPrice(amount)}", 
                color = textWhite,
                fontWeight = FontWeight.Black,
                fontSize = 16.sp
            )
        }
    }
}
