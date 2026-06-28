package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pab.akcell.data.local.entity.TransactionEntity
import com.pab.akcell.utils.formatPrice
import java.text.SimpleDateFormat
import java.util.*

private val bgColor = Color(0xFF0F0F15)
private val cardBg = Color(0xFF1A1A24)
private val primaryRed = Color(0xFFE53935)
private val textWhite = Color.White
private val textGray = Color(0xFF9BA1A6)
private val successGreen = Color(0xFF00BFA5)
private val accentYellow = Color(0xFFFFD600)
private val borderStrokeColor = Color(0xFF2D2D3A)

@Composable
fun AdminTransactionScreen(
    viewModel: AdminViewModel = viewModel()
) {
    val transactions by viewModel.allTransactions.collectAsState(initial = emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
    ) {
        Text(
            "MONITORING TRANSAKSI",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            color = textGray,
            letterSpacing = 1.5.sp
        )
        
        Spacer(modifier = Modifier.height(20.dp))

        if (transactions.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Belum ada data transaksi", color = textGray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(transactions.reversed()) { transaction: TransactionEntity ->
                    AdminTransactionItem(transaction)
                }
            }
        }
    }
}

@Composable
private fun AdminTransactionItem(transaction: TransactionEntity) {
    val statusStr = transaction.status.trim().uppercase()
    val isSuccess = statusStr == "SUCCESS"
    val isPending = statusStr == "PENDING"
    
    val statusColor = when {
        isSuccess -> successGreen
        isPending -> accentYellow
        else -> primaryRed
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderStrokeColor)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = statusColor.copy(alpha = 0.1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when {
                                    isSuccess -> Icons.Default.CheckCircle
                                    isPending -> Icons.Default.HourglassEmpty
                                    else -> Icons.Default.Warning
                                },
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            transaction.productName,
                            color = textWhite,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            transaction.phone,
                            color = textGray,
                            fontSize = 12.sp
                        )
                    }
                }
                Text(
                    "Rp ${formatPrice(transaction.price)}",
                    color = textWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = 17.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = borderStrokeColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = statusStr,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        color = statusColor,
                        fontWeight = FontWeight.Black
                    )
                }

                Text(
                    text = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(transaction.date)),
                    fontSize = 11.sp,
                    color = textGray,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
