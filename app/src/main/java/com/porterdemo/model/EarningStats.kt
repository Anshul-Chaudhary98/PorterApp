package com.porterdemo.model

data class EarningStats(
    val todayEarnings: Double = 0.0,
    val weeklyEarnings: Double = 0.0,
    val monthlyEarnings: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val todayDeliveries: Int = 0,
    val weeklyDeliveries: Int = 0,
    val monthlyDeliveries: Int = 0,
    val totalDeliveries: Int = 0,
    val pendingDeliveries: Int = 0,
    val averageRating: Float = 0f,
    val totalDistanceKm: Double = 0.0,
    val dailyEarningsChart: List<DailyEarning> = emptyList(),
    val weeklyEarningsChart: List<WeeklyEarning> = emptyList()
)

data class DailyEarning(
    val day: String,
    val amount: Double,
    val trips: Int
)

data class WeeklyEarning(
    val week: String,
    val amount: Double,
    val trips: Int
)