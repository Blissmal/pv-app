package com.powervault

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.*
import com.powervault.ui.auth.AuthScreen
import com.powervault.ui.auth.AuthViewModel
import com.powervault.ui.dashboard.DashboardScreen
import com.powervault.ui.payment.PaymentScreen
import com.powervault.ui.payment.PaymentViewModel
import com.powervault.ui.token.TokensScreen

sealed class Screen(val route: String) {
    object Auth      : Screen("auth")
    object Dashboard : Screen("dashboard")
    object Payment   : Screen("payment")
    object Tokens    : Screen("tokens")
}

@Composable
fun PowerVaultApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val paymentViewModel: PaymentViewModel = hiltViewModel()

    val authState by authViewModel.uiState.collectAsState()
    val startDestination = if (authState.isAuthenticated) Screen.Dashboard.route else Screen.Auth.route

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 4 } },
        exitTransition  = { fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 4 } },
        popEnterTransition  = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 4 } },
        popExitTransition   = { fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 4 } }
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                viewModel = authViewModel,
                onAuthenticated = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                authViewModel = authViewModel,
                paymentViewModel = paymentViewModel,
                onBuyToken = { navController.navigate(Screen.Payment.route) },
                onViewTokens = { navController.navigate(Screen.Tokens.route) },
                onSignOut = {
                    authViewModel.signOut()
                    paymentViewModel.resetPaymentFlow()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Payment.route) {
            PaymentScreen(
                authViewModel = authViewModel,
                paymentViewModel = paymentViewModel,
                onBack = { navController.popBackStack() },
                onSuccess = {
                    paymentViewModel.resetPaymentFlow()
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Tokens.route) {
            TokensScreen(
                authViewModel = authViewModel,
                paymentViewModel = paymentViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
