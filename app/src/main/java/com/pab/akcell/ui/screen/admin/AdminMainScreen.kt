package com.pab.akcell.ui.screen.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(rootNavController: NavHostController) {
    val navController = rememberNavController()
    val akcellRed = Color(0xFFD32F2F)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel Admin AKCELL", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = akcellRed),
                actions = {
                    TextButton(onClick = { 
                        rootNavController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    }) {
                        Text("Keluar", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        bottomBar = {
            AdminBottomBar(navController, akcellRed)
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "produk",
            modifier = Modifier.padding(padding)
        ) {
            composable("produk") { ManageProductScreen() }
            composable("transaksi") { AdminTransactionScreen() }
            composable("topup") { ManageTopUpScreen(navController = rootNavController) }
            composable("user") { ManageKasirScreen() }
            composable("laporan") { SalesReportScreen(rootNavController) }
        }
    }
}

@Composable
fun AdminBottomBar(navController: NavHostController, primaryColor: Color) {
    val items = listOf(
        NavigationItem("produk", "Produk", Icons.Default.ShoppingCart),
        NavigationItem("transaksi", "Transaksi", Icons.Default.List),
        NavigationItem("topup", "Topup", Icons.Default.AddCircle),
        NavigationItem("user", "Kasir", Icons.Default.Person),
        NavigationItem("laporan", "Laporan", Icons.Default.Info)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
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
                        fontWeight = if(currentRoute == item.route) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 10.sp
                    ) 
                },
                icon = { 
                    Icon(item.icon, contentDescription = item.title) 
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = primaryColor,
                    selectedTextColor = primaryColor,
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = primaryColor.copy(alpha = 0.1f)
                )
            )
        }
    }
}

data class NavigationItem(val route: String, val title: String, val icon: ImageVector)
