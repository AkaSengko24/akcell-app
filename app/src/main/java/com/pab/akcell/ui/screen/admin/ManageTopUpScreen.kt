package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.pab.akcell.data.local.database.dao.TopUpWithUser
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ManageTopUpScreen(
    navController: NavHostController,
    viewModel: AdminViewModel = viewModel()
) {
    val pendingTopUps by viewModel.pendingTopUps.collectAsState(initial = emptyList())
    val historyTopUps by viewModel.historyTopUps.collectAsState(initial = emptyList())
    
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Permintaan", "Riwayat")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = cardBg,
            contentColor = primaryRed,
            divider = {},
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = primaryRed
                    )
                }
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { 
                        Text(
                            title, 
                            fontWeight = if (selectedTab == index) FontWeight.Black else FontWeight.Bold,
                            color = if (selectedTab == index) textWhite else textGray
                        ) 
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 0) {
            PendingList(pendingTopUps, navController)
        } else {
            HistoryList(historyTopUps, navController)
        }
    }
}

@Composable
fun PendingList(list: List<TopUpWithUser>, navController: NavHostController) {
    if (list.isEmpty()) {
        EmptyState("Tidak ada permintaan pending")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "MENUNGGU PERSETUJUAN",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = textGray,
                    letterSpacing = 1.5.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            items(list) { topUp ->
                AdminTopUpCard(topUp) {
                    navController.navigate("topup_detail/${topUp.id}")
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryList(list: List<TopUpWithUser>, navController: NavHostController) {
    if (list.isEmpty()) {
        EmptyState("Belum ada riwayat transaksi")
    } else {
        val grouped = list.groupBy { 
            SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date(it.date))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            grouped.forEach { (date, items) ->
                stickyHeader {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = bgColor
                    ) {
                        Text(
                            text = date.uppercase(),
                            color = textGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp)
                        )
                    }
                }

                items(items) { topUp ->
                    AdminTopUpCard(topUp) {
                        navController.navigate("topup_detail/${topUp.id}")
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun AdminTopUpCard(topUp: TopUpWithUser, onClick: () -> Unit) {
    val isPending = topUp.status == "PENDING"
    val isRejected = topUp.status == "REJECTED"
    val isApproved = topUp.status == "APPROVED"
    
    val statusColor = when {
        isApproved -> successGreen
        isRejected -> primaryRed
        else -> accentYellow
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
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
                        modifier = Modifier.size(44.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = statusColor.copy(alpha = 0.1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPending) Icons.Default.HourglassEmpty else Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            topUp.username, 
                            color = textWhite, 
                            fontWeight = FontWeight.Black, 
                            fontSize = 16.sp
                        )
                        Text(topUp.method, color = textGray, fontSize = 12.sp)
                    }
                }
                Text(
                    "Rp ${formatPrice(topUp.amount)}",
                    color = textWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp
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
                Text(
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(topUp.date)),
                    color = textGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                
                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        topUp.status,
                        color = statusColor,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState(msg: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.History, null, modifier = Modifier.size(60.dp), tint = cardBg)
            Spacer(Modifier.height(16.dp))
            Text(msg, color = textGray, fontWeight = FontWeight.Medium)
        }
    }
}
