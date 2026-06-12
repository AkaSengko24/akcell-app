package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import java.text.SimpleDateFormat
import java.util.*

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
    val akcellRed = Color(0xFFD32F2F)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        // TabRow dengan tema Merah AKCELL
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = akcellRed,
            contentColor = Color.White,
            indicator = { tabPositions ->
                if (selectedTab < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Color.White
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
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == index) Color.White else Color.White.copy(alpha = 0.7f)
                        ) 
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 0) {
            PendingList(pendingTopUps, navController, akcellRed)
        } else {
            HistoryList(historyTopUps, navController, akcellRed)
        }
    }
}

@Composable
fun PendingList(list: List<TopUpWithUser>, navController: NavHostController, primaryColor: Color) {
    if (list.isEmpty()) {
        EmptyState("Tidak ada permintaan pending")
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(list) { topUp ->
                AdminTopUpCard(topUp, primaryColor) {
                    navController.navigate("topup_detail/${topUp.id}")
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HistoryList(list: List<TopUpWithUser>, navController: NavHostController, primaryColor: Color) {
    if (list.isEmpty()) {
        EmptyState("Belum ada riwayat transaksi")
    } else {
        val grouped = list.groupBy { 
            SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID")).format(Date(it.date))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            grouped.forEach { (date, items) ->
                stickyHeader {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFF5F5F5)
                    ) {
                        Text(
                            text = date,
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                        )
                    }
                }

                items(items) { topUp ->
                    AdminTopUpCard(topUp, primaryColor) {
                        navController.navigate("topup_detail/${topUp.id}")
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
fun AdminTopUpCard(topUp: TopUpWithUser, primaryColor: Color, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        topUp.username, 
                        color = Color.Black, 
                        fontWeight = FontWeight.Bold, 
                        fontSize = 16.sp
                    )
                    Text(topUp.method, color = Color.Gray, fontSize = 12.sp)
                }
                Text(
                    "Rp ${topUp.amount}",
                    color = if(topUp.status == "REJECTED") primaryColor else Color(0xFF2E7D32),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp
                )
            }
            
            Divider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp, color = Color.LightGray)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(topUp.date)),
                    color = Color.Gray,
                    fontSize = 11.sp
                )
                
                // Status Badge
                val statusColor = when(topUp.status) {
                    "APPROVED" -> Color(0xFF2E7D32)
                    "REJECTED" -> primaryColor
                    else -> Color(0xFFEF6C00)
                }
                
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        topUp.status,
                        color = statusColor,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyState(msg: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(msg, color = Color.Gray)
    }
}
