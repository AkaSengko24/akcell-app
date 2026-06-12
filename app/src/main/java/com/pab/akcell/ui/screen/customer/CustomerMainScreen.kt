package com.pab.akcell.ui.screen.customer

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument

@Composable
fun CustomerMainScreen(rootNavController: NavHostController, userId: Int) {
    val navController = rememberNavController()
    val bgColor = Color(0xFF0F0F15)
    val primaryRed = Color(0xFFE53935)

    Scaffold(
        containerColor = bgColor,
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val hideBottomBarRoutes = listOf("category", "detail_transaksi", "topup_customer", "create_pin", "edit_profile", "security_settings", "search", "notifications", "about")
            val shouldShowBottomBar = currentDestination != null && hideBottomBarRoutes.none { route -> 
                currentDestination.route?.startsWith(route) == true 
            }
            
            if (shouldShowBottomBar) {
                FintechBottomBar(navController, primaryRed)
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") { CustomerScreen(userId = userId, navController = navController) }
            composable("riwayat") { RiwayatScreen(userId = userId, navController = navController) }
            composable("profil") { ProfileScreen(userId = userId, navController = navController, rootNavController = rootNavController) }
            
            composable(
                route = "category/{categoryName}?provider={provider}&productId={productId}",
                arguments = listOf(
                    navArgument("categoryName") { type = NavType.StringType },
                    navArgument("provider") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("productId") { type = NavType.IntType; defaultValue = -1 }
                )
            ) { backStackEntry ->
                ProductCategoryScreen(
                    category = backStackEntry.arguments?.getString("categoryName") ?: "",
                    initialProvider = backStackEntry.arguments?.getString("provider"),
                    initialProductId = backStackEntry.arguments?.getInt("productId")?.takeIf { it != -1 },
                    userId = userId, 
                    navController = navController
                )
            }

            composable(
                route = "detail_transaksi/{transactionId}",
                arguments = listOf(navArgument("transactionId") { type = NavType.IntType })
            ) { backStackEntry ->
                TransactionDetailScreen(transactionId = backStackEntry.arguments?.getInt("transactionId") ?: 0, userId = userId, navController = navController)
            }

            composable("topup_customer") { TopUpScreen(userId = userId, navController = navController) }
            composable("create_pin") { CreatePinScreen(userId = userId, navController = navController) }
            composable("edit_profile") { EditProfileScreen(userId = userId, navController = navController) }
            composable("security_settings") { SecuritySettingsScreen(userId = userId, navController = navController) }
            composable("search") { SearchScreen(userId = userId, navController = navController) }
            composable("notifications") { NotificationScreen(userId = userId, navController = navController) }
            composable("about") { AboutScreen(navController = navController) }
        }
    }
}

@Composable
fun FintechBottomBar(navController: NavHostController, primaryColor: Color) {
    val items = listOf(
        NavigationItem("home", "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
        NavigationItem("riwayat", "Riwayat", Icons.Filled.History, Icons.Outlined.History),
        NavigationItem("profil", "Profil", Icons.Filled.Person, Icons.Outlined.Person)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .shadow(24.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            color = Color(0xFF1A1A24),
            tonalElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val isSelected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) primaryColor else Color(0xFF626270),
                        label = "color"
                    )

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title,
                                modifier = Modifier.size(26.dp),
                                tint = contentColor
                            )
                            if (isSelected) {
                                Text(
                                    text = item.title,
                                    color = contentColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val route: String, 
    val title: String, 
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
