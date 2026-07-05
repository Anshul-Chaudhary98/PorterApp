package com.porterdemo.ui.screens.earnings

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import com.porterdemo.utils.toRupees
import com.porterdemo.viewmodel.EarningsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarningsAnalyticsScreen(
    navController: NavController,
    viewModel: EarningsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val stats = uiState.stats
    val periods = listOf("Daily", "Weekly", "Monthly")

    if (uiState.isLoading) {
        Scaffold(
            topBar = {
                PorterTopBar(
                    title = "Earnings Analytics",
                    onBackClick = { navController.popBackStack() }
                )
            }
        ) { padding ->
            PorterLoadingIndicator(modifier = Modifier.padding(padding))
        }
        return
    }

    Scaffold(
        topBar = {
            PorterTopBar(
                title = "Earnings Analytics",
                onBackClick = { navController.popBackStack() }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Total Earnings Card
            TotalEarningsCard(
                totalEarnings = stats.totalEarnings,
                totalDeliveries = stats.totalDeliveries,
                averageRating = stats.averageRating,
                totalDistance = stats.totalDistanceKm
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Period Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                periods.forEachIndexed { index, period ->
                    FilterChip(
                        selected = uiState.selectedPeriod == index,
                        onClick = { viewModel.setPeriod(index) },
                        label = {
                            Text(
                                text = period,
                                fontWeight = if (uiState.selectedPeriod == index)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Earnings Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EarningsMetricCard(
                    label = "Today",
                    value = stats.todayEarnings.toRupees(),
                    trips = "${stats.todayDeliveries} trips",
                    color = StatusActive,
                    modifier = Modifier.weight(1f)
                )
                EarningsMetricCard(
                    label = "This Week",
                    value = stats.weeklyEarnings.toRupees(),
                    trips = "${stats.weeklyDeliveries} trips",
                    color = StatusCompleted,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EarningsMetricCard(
                    label = "This Month",
                    value = stats.monthlyEarnings.toRupees(),
                    trips = "${stats.monthlyDeliveries} trips",
                    color = EarningsDark,
                    modifier = Modifier.weight(1f)
                )
                EarningsMetricCard(
                    label = "Pending",
                    value = "${stats.pendingDeliveries}",
                    trips = "Active jobs",
                    color = StatusPending,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Chart
            Text(
                text = "Daily Earnings",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    EarningsBarChart(
                        data = stats.dailyEarningsChart,
                        barColor = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Weekly Stats
            Text(
                text = "Weekly Breakdown",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            stats.weeklyEarningsChart.forEach { weekly ->
                WeeklyStatItem(
                    week = weekly.week,
                    earnings = weekly.amount.toRupees(),
                    trips = "${weekly.trips} trips"
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Performance Stats
            Text(
                text = "Performance",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    icon = Icons.Filled.Route,
                    label = "Total Distance",
                    value = "${(stats.totalDistanceKm / 1000).toInt()}K km",
                    iconBackgroundColor = StatusCompleted.copy(alpha = 0.15f),
                    iconTint = StatusCompleted,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    icon = Icons.Filled.Star,
                    label = "Avg Rating",
                    value = "${stats.averageRating} ⭐",
                    iconBackgroundColor = EarningsGold.copy(alpha = 0.15f),
                    iconTint = EarningsGold,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun TotalEarningsCard(
    totalEarnings: Double,
    totalDeliveries: Int,
    averageRating: Float,
    totalDistance: Double
) {
    GradientCard(
        modifier = Modifier.fillMaxWidth(),
        startColor = GradientStart,
        endColor = GradientEnd
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Total Earnings",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = totalEarnings.toRupees(),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                EarningsQuickStatItem(
                    label = "Deliveries",
                    value = "$totalDeliveries"
                )
                EarningsQuickStatItem(
                    label = "Rating",
                    value = "$averageRating ⭐"
                )
                EarningsQuickStatItem(
                    label = "Distance",
                    value = "${(totalDistance / 1000).toInt()}K km"
                )
            }
        }
    }
}

@Composable
fun EarningsQuickStatItem(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun EarningsMetricCard(
    label: String,
    value: String,
    trips: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.08f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = trips,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun WeeklyStatItem(
    week: String,
    earnings: String,
    trips: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = week,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = trips,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = earnings,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}