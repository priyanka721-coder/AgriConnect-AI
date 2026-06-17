package com.example.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ui.screens.MainViewModel
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.RegisterScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MarketplaceScreen
import com.example.ui.screens.DiseaseDetectionScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.PricePredictionScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.FertilizerScreen
import com.example.ui.screens.WeatherScreen
import com.example.ui.screens.SchemesScreen
import com.example.ui.screens.MarketInsightsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.OrderConfirmationScreen
import androidx.navigation.NavType
import androidx.navigation.navArgument

@Composable
fun AppNavigation(navController: NavHostController, viewModel: MainViewModel) {
    val currentUserId by viewModel.currentUserId.collectAsState()

    NavHost(
        navController = navController,
        startDestination = "splash",
        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(500)) },
        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, animationSpec = tween(500)) },
        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(500)) },
        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, animationSpec = tween(500)) }
    ) {
        composable("splash") {
            SplashScreen(onSplashFinished = {
                val destination = if (currentUserId != null) "dashboard" else "login"
                navController.navigate(destination) {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("login") {
            LoginScreen(viewModel, onLoginSuccess = {
                navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
            }, onNavigateToRegister = {
                navController.navigate("register")
            })
        }
        composable("register") {
            RegisterScreen(viewModel, onRegisterSuccess = {
                navController.navigate("dashboard") { popUpTo("login") { inclusive = true } }
            }, onBack = { navController.popBackStack() })
        }
        composable("dashboard") {
            DashboardScreen(viewModel, navController)
        }
        composable("marketplace") {
            MarketplaceScreen(viewModel, navController)
        }
        composable("disease_detection") {
            DiseaseDetectionScreen(viewModel, navController)
        }
        composable("ai_assistant") {
            AiAssistantScreen(viewModel, navController)
        }
        composable("price_prediction") {
            PricePredictionScreen(viewModel, navController)
        }
        composable("notifications") {
            NotificationsScreen(viewModel, navController)
        }
        composable("fertilizer") {
            FertilizerScreen(viewModel, navController)
        }
        composable("weather") {
            WeatherScreen(viewModel, navController)
        }
        composable("schemes") {
            SchemesScreen(viewModel, navController)
        }
        composable("market_insights") {
            MarketInsightsScreen(viewModel, navController)
        }
        composable("settings") {
            SettingsScreen(viewModel, navController)
        }
        composable(
            "checkout/{cropName}/{price}",
            arguments = listOf(
                navArgument("cropName") { type = NavType.StringType },
                navArgument("price") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cropName = backStackEntry.arguments?.getString("cropName") ?: ""
            val price = backStackEntry.arguments?.getString("price") ?: ""
            CheckoutScreen(viewModel, navController, cropName, price)
        }
        composable("order_confirmation") {
            OrderConfirmationScreen(viewModel, navController)
        }
    }
}
