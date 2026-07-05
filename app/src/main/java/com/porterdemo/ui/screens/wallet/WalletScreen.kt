package com.porterdemo.ui.screens.wallet

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.model.Transaction
import com.porterdemo.navigation.Screen
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import com.porterdemo.utils.toRupees
import com.porterdemo.viewmodel.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    navController: NavController,
    walletViewModel: WalletViewModel = hiltViewModel()
) {
    val uiState by walletViewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            PorterTopBar(
                title = "Wallet",
                actions = {
                    IconButton(onClick = {
                        navController.navigate(Screen.TransactionHistory.route)
                    }) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = "History"
                        )
                    }
                }
            )
        }
    ) { padding ->
        PullRefreshWrapper(
            isRefreshing = uiState.isLoading,
            onRefresh = { walletViewModel.refreshData() }
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                // Balance Card
                item {
                    WalletBalanceCard(
                        balance = uiState.balance,
                        onWithdraw = {
                            navController.navigate(Screen.WithdrawFunds.route)
                        },
                        onAddMoney = { /* Add money */ },
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // Earnings Overview
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    EarningsOverviewSection(
                        todayEarnings = uiState.todayEarnings,
                        weeklyEarnings = uiState.weeklyEarnings,
                        monthlyEarnings = uiState.monthlyEarnings,
                        onViewAnalytics = {
                            navController.navigate(Screen.EarningsAnalytics.route)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Quick Actions
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    WalletQuickActions(
                        onWithdraw = {
                            navController.navigate(Screen.WithdrawFunds.route)
                        },
                        onTransactionHistory = {
                            navController.navigate(Screen.TransactionHistory.route)
                        },
                        onEarnings = {
                            navController.navigate(Screen.EarningsAnalytics.route)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Recent Transactions Header
                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    SectionTitle(
                        title = "Recent Transactions",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        actionText = "View All",
                        onActionClick = {
                            navController.navigate(Screen.TransactionHistory.route)
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Transaction List
                if (uiState.isLoading) {
                    items(5) {
                        ShimmerTransactionItem()
                    }
                } else if (uiState.transactions.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Filled.ReceiptLong,
                            title = "No Transactions",
                            subtitle = "Your transactions will appear here."
                        )
                    }
                } else {
                    items(
                        items = uiState.transactions.take(10),
                        key = { it.id }
                    ) { transaction ->
                        TransactionItem(
                            transaction = transaction,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        if (transaction != uiState.transactions.take(10).last()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalletBalanceCard(
    balance: Double,
    onWithdraw: () -> Unit,
    onAddMoney: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.9f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "balance_scale"
    )

    LaunchedEffect(Unit) { visible = true }

    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            GradientStart,
                            Color(0xFF2E7D32),
                            GradientEnd
                        )
                    )
                )
        ) {
            // Background pattern
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .offset(x = 200.dp, y = (-50).dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
            )
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .offset(x = (-40).dp, y = 80.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Available Balance",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "💳 Wallet",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Balance Amount
                Text(
                    text = balance.toRupees(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onWithdraw,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = GradientStart
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Withdraw",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onAddMoney,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Money",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EarningsOverviewSection(
    todayEarnings: Double,
    weeklyEarnings: Double,
    monthlyEarnings: Double,
    onViewAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Earnings Overview",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onViewAnalytics) {
                    Text(
                        text = "Analytics →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EarningsPeriodCard(
                    label = "Today",
                    amount = todayEarnings,
                    icon = Icons.Filled.Today,
                    color = StatusActive,
                    modifier = Modifier.weight(1f)
                )
                EarningsPeriodCard(
                    label = "This Week",
                    amount = weeklyEarnings,
                    icon = Icons.Filled.DateRange,
                    color = StatusCompleted,
                    modifier = Modifier.weight(1f)
                )
                EarningsPeriodCard(
                    label = "This Month",
                    amount = monthlyEarnings,
                    icon = Icons.Filled.CalendarMonth,
                    color = EarningsDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun EarningsPeriodCard(
    label: String,
    amount: Double,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.08f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = amount.toRupees(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = color,
                fontSize = 14.sp
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 9.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun WalletQuickActions(
    onWithdraw: () -> Unit,
    onTransactionHistory: () -> Unit,
    onEarnings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WalletQuickAction(
            icon = Icons.Filled.AccountBalance,
            label = "Withdraw",
            color = StatusActive,
            onClick = onWithdraw,
            modifier = Modifier.weight(1f)
        )
        WalletQuickAction(
            icon = Icons.Filled.ReceiptLong,
            label = "History",
            color = StatusCompleted,
            onClick = onTransactionHistory,
            modifier = Modifier.weight(1f)
        )
        WalletQuickAction(
            icon = Icons.Filled.TrendingUp,
            label = "Analytics",
            color = EarningsDark,
            onClick = onEarnings,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun WalletQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ShimmerTransactionItem() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShimmerEffect(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            ShimmerEffect(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(14.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            ShimmerEffect(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(10.dp)
            )
        }
        ShimmerEffect(
            modifier = Modifier
                .width(60.dp)
                .height(16.dp)
        )
    }
}