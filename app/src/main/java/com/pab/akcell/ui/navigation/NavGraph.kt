package com.pab.akcell.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.pab.akcell.ui.screen.admin.AdminMainScreen
import com.pab.akcell.ui.screen.admin.ManageTopUpScreen
import com.pab.akcell.ui.screen.admin.TopUpDetailScreen
import com.pab.akcell.ui.screen.auth.LoginScreen
import com.pab.akcell.ui.screen.auth.LoginViewModel
import com.pab.akcell.ui.screen.auth.RegisterScreen
import com.pab.akcell.ui.screen.auth.RegisterViewModel
import com.pab.akcell.ui.screen.customer.CustomerMainScreen
import com.pab.akcell.ui.screen.kasir.KasirScreen
import com.pab.akcell.ui.screen.splash.SplashScreen

@Composable
fun NavGraph(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        composable("splash") {
            SplashScreen(navController)
        }

        composable("login") {
            val viewModel: LoginViewModel = viewModel()

            LoginScreen(
                viewModel = viewModel,
                navController = navController,
                onLoginSuccess = { user ->
                    when (user.role) {
                        "admin" -> navController.navigate("admin_home") {
                            popUpTo("login") { inclusive = true }
                        }
                        "kasir" -> navController.navigate("kasir_home") {
                            popUpTo("login") { inclusive = true }
                        }
                        "pelanggan" -> navController.navigate("customer_home/${user.id}") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("register") {
            val viewModel: RegisterViewModel = viewModel()
            RegisterScreen(viewModel, navController)
        }

        composable("admin_home") {
            AdminMainScreen(navController)
        }

        composable("kasir_home") {
            KasirScreen(navController)
        }

        // 🔥 SEKARANG MENERIMA userId
        composable(
            route = "customer_home/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getInt("userId") ?: 0
            CustomerMainScreen(navController, userId)
        }

        composable("topup") {
            ManageTopUpScreen(navController = navController)
        }

        composable(
            route = "topup_detail/{topUpId}",
            arguments = listOf(navArgument("topUpId") { type = NavType.IntType })
        ) { backStackEntry ->
            val topUpId = backStackEntry.arguments?.getInt("topUpId") ?: 0
            TopUpDetailScreen(topUpId = topUpId, navController = navController)
        }
    }
}
