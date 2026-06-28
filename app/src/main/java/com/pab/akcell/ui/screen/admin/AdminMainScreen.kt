package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*

// Fintech Colors Consistency
private val bgColor = Color(0xFF0F0F15)
private val cardBg = Color(0xFF1A1A24)
private val primaryRed = Color(0xFFE53935)
private val textWhite = Color.White
private val textGray = Color(0xFF9BA1A6)
private val borderStrokeColor = Color(0xFF2D2D3A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(rootNavController: NavHostController) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = bgColor,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "ADMIN PANEL",
                            color = textWhite,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Manajemen Sistem Akcell",
                            color = textGray,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bgColor,
                    scrolledContainerColor = cardBg
                ),
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = textWhite
                        )
                    }
                }
            )
        },
        bottomBar = {
            AdminBottomBar(navController)
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            NavHost(
                navController = navController,
                startDestination = "produk"
            ) {
                composable("produk") { ManageProductScreen() }
                composable("transaksi") { AdminTransactionScreen() }
                composable("topup") { ManageTopUpScreen(navController = rootNavController) }
                composable("user") { ManageKasirScreen() }
                composable("laporan") { SalesReportScreen(rootNavController) }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Keluar", fontWeight = FontWeight.Black, color = textWhite) },
            text = { Text("Apakah Anda yakin ingin keluar dari panel admin?", color = textGray) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        rootNavController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryRed),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Keluar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = textGray, fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = cardBg,
            textContentColor = textGray,
            titleContentColor = textWhite
        )
    }
}

@Composable
fun AdminBottomBar(navController: NavHostController) {
    val items = listOf(
        NavigationItem("produk", "Produk", Icons.Default.Inventory),
        NavigationItem("transaksi", "Transaksi", Icons.Default.ReceiptLong),
        NavigationItem("topup", "Topup", Icons.Default.AccountBalanceWallet),
        NavigationItem("user", "Kasir", Icons.Default.Badge),
        NavigationItem("laporan", "Laporan", Icons.Default.BarChart)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = cardBg,
        tonalElevation = 0.dp,
        modifier = Modifier.shadow(24.dp)
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                label = { 
                    Text(
                        item.title, 
                        fontWeight = if(isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 10.sp
                    ) 
                },
                icon = { 
                    Icon(item.icon, contentDescription = item.title) 
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = primaryRed,
                    selectedTextColor = primaryRed,
                    unselectedIconColor = textGray,
                    unselectedTextColor = textGray,
                    indicatorColor = primaryRed.copy(alpha = 0.1f)
                )
            )
        }
    }
}

private data class NavigationItem(val route: String, val title: String, val icon: ImageVector)
