package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.pab.akcell.data.local.entity.TransactionEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SalesReportScreen(
    rootNavController: NavHostController,
    viewModel: AdminViewModel = viewModel()
) {
    val selectedMonth by viewModel.selectedMonth.collectAsState()
    val transactions by viewModel.filteredTransactions.collectAsState()
    val topUps by viewModel.filteredTopUps.collectAsState()
    
    val salesRevenue by viewModel.monthlySalesRevenue.collectAsState()
    val topUpRevenue by viewModel.monthlyTopUpRevenue.collectAsState()
    val totalRevenue by viewModel.monthlyTotalRevenue.collectAsState()

    val akcellRed = Color(0xFFD32F2F)
    val monthName = SimpleDateFormat("MMMM yyyy", Locale("id", "ID")).format(selectedMonth.time)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Laporan Penjualan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pemilih Bulan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.changeMonth(-1) }) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Bulan Sebelumnya")
                }
                Text(
                    text = monthName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                IconButton(onClick = { viewModel.changeMonth(1) }) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Bulan Berikutnya")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card Ringkasan Pendapatan Terpisah
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Total Pendapatan Bulan Ini", color = Color.Gray, fontSize = 14.sp)
                    Text(
                        "Rp $totalRevenue",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.ExtraBold
                    )
                    
                    Divider(modifier = Modifier.padding(vertical = 12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Transaksi Produk", color = Color.Gray, fontSize = 12.sp)
                            Text("Rp $salesRevenue", fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Top Up Saldo", color = Color.Gray, fontSize = 12.sp)
                            Text("Rp $topUpRevenue", fontWeight = FontWeight.Bold, color = akcellRed)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Rincian Transaksi ($monthName)", 
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Tampilkan Transaksi Produk
                items(transactions.filter { it.status == "SUCCESS" }.reversed()) { transaction ->
                    ReportItemCard(
                        title = transaction.productName,
                        subtitle = "${transaction.phone} • Produk",
                        date = transaction.date,
                        amount = transaction.price,
                        isTopUp = false
                    )
                }
                
                // Tampilkan Top Up
                items(topUps.filter { it.status == "APPROVED" }.reversed()) { topUp ->
                    ReportItemCard(
                        title = "Top Up Saldo",
                        subtitle = "${topUp.method} • Saldo",
                        date = topUp.date,
                        amount = topUp.amount,
                        isTopUp = true
                    )
                }
            }
        }
    }
}

@Composable
fun ReportItemCard(title: String, subtitle: String, date: Long, amount: Int, isTopUp: Boolean) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(
                    "$subtitle • ${SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(date))}", 
                    color = Color.Gray, 
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(
                "Rp $amount", 
                color = if (isTopUp) Color(0xFFD32F2F) else Color(0xFF2E7D32),
                fontWeight = FontWeight.Bold
            )
        }
    }
}
