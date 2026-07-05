package com.porterdemo.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.porterdemo.ui.screens.auth.*
import com.porterdemo.ui.screens.chat.ChatScreen
import com.porterdemo.ui.screens.delivery.DeliveryHistoryScreen
import com.porterdemo.ui.screens.delivery.DeliverySuccessScreen
import com.porterdemo.ui.screens.earnings.EarningsAnalyticsScreen
import com.porterdemo.ui.screens.home.HomeScreen
import com.porterdemo.ui.screens.jobs.JobDetailsScreen
import com.porterdemo.ui.screens.jobs.JobsScreen
import com.porterdemo.ui.screens.notifications.NotificationsScreen
import com.porterdemo.ui.screens.onboarding.OnboardingScreen
import com.porterdemo.ui.screens.profile.EditProfileScreen
import com.porterdemo.ui.screens.profile.ProfileScreen
import com.porterdemo.ui.screens.qr.QrScannerScreen
import com.porterdemo.ui.screens.settings.SettingsScreen
import com.porterdemo.ui.screens.splash.SplashScreen
import com.porterdemo.ui.screens.tracking.LiveTrackingScreen
import com.porterdemo.ui.screens.wallet.TransactionHistoryScreen
import com.porterdemo.ui.screens.wallet.WalletScreen
import com.porterdemo.ui.screens.wallet.WithdrawScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Splash.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300))
        }
    ) {
        // Auth Flow
        composable(Screen.Splash.route) {
            SplashScreen(navController = navController)
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(navController = navController)
        }

        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }

        composable(
            route = Screen.OtpVerification.route,
            arguments = listOf(navArgument("phone") { type = NavType.StringType })
        ) { backStackEntry ->
            val phone = backStackEntry.arguments?.getString("phone") ?: ""
            OtpVerificationScreen(navController = navController, phone = phone)
        }

        composable(Screen.CreateProfile.route) {
            CreateProfileScreen(navController = navController)
        }

        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController = navController)
        }

        // Main Screens
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        composable(Screen.Jobs.route) {
            JobsScreen(navController = navController)
        }

        composable(Screen.Wallet.route) {
            WalletScreen(navController = navController)
        }

        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }

        // Detail Screens
        composable(
            route = Screen.JobDetails.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            JobDetailsScreen(navController = navController, jobId = jobId)
        }

        composable(
            route = Screen.LiveTracking.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            LiveTrackingScreen(navController = navController, jobId = jobId)
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            ChatScreen(navController = navController, jobId = jobId)
        }

        composable(Screen.Notifications.route) {
            NotificationsScreen(navController = navController)
        }

        composable(Screen.QrScanner.route) {
            QrScannerScreen(navController = navController)
        }

        composable(Screen.DeliveryHistory.route) {
            DeliveryHistoryScreen(navController = navController)
        }

        composable(Screen.EarningsAnalytics.route) {
            EarningsAnalyticsScreen(navController = navController)
        }

        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(navController = navController)
        }

        composable(
            route = Screen.DeliverySuccess.route,
            arguments = listOf(navArgument("jobId") { type = NavType.StringType })
        ) { backStackEntry ->
            val jobId = backStackEntry.arguments?.getString("jobId") ?: ""
            DeliverySuccessScreen(navController = navController, jobId = jobId)
        }

        composable(Screen.TransactionHistory.route) {
            TransactionHistoryScreen(navController = navController)
        }

        composable(Screen.WithdrawFunds.route) {
            WithdrawScreen(navController = navController)
        }
    }
}