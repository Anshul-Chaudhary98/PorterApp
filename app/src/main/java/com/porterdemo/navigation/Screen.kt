package com.porterdemo.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object OtpVerification : Screen("otp_verification/{phone}") {
        fun createRoute(phone: String) = "otp_verification/$phone"
    }
    object CreateProfile : Screen("create_profile")
    object ForgotPassword : Screen("forgot_password")

    object Home : Screen("home")
    object Jobs : Screen("jobs")
    object Wallet : Screen("wallet")
    object Profile : Screen("profile")

    object JobDetails : Screen("job_details/{jobId}") {
        fun createRoute(jobId: String) = "job_details/$jobId"
    }
    object LiveTracking : Screen("live_tracking/{jobId}") {
        fun createRoute(jobId: String) = "live_tracking/$jobId"
    }
    object Chat : Screen("chat/{jobId}") {
        fun createRoute(jobId: String) = "chat/$jobId"
    }
    object Notifications : Screen("notifications")
    object QrScanner : Screen("qr_scanner")
    object DeliveryHistory : Screen("delivery_history")
    object EarningsAnalytics : Screen("earnings_analytics")
    object Settings : Screen("settings")
    object EditProfile : Screen("edit_profile")
    object DeliverySuccess : Screen("delivery_success/{jobId}") {
        fun createRoute(jobId: String) = "delivery_success/$jobId"
    }
    object TransactionHistory : Screen("transaction_history")
    object WithdrawFunds : Screen("withdraw_funds")
}

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: String
) {
    object Home : BottomNavItem("home", "Home", "home")
    object Jobs : BottomNavItem("jobs", "Jobs", "work")
    object Wallet : BottomNavItem("wallet", "Wallet", "wallet")
    object Profile : BottomNavItem("profile", "Profile", "person")
}