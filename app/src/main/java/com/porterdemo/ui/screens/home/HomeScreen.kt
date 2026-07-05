package com.porterdemo.ui.screens.home

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.model.DeliveryJob
import com.porterdemo.model.JobStatus
import com.porterdemo.navigation.Screen
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import com.porterdemo.utils.toRupees
import com.porterdemo.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by homeViewModel.uiState.collectAsState()

    PullRefreshWrapper(
        isRefreshing = uiState.isLoading,
        onRefresh = { homeViewModel.refreshData() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Top Header Section
            HomeHeader(
                userName = uiState.user?.name ?: "Driver",
                location = uiState.currentLocation,
                profileImageUrl = uiState.user?.profileImageUrl ?: "",
                unreadNotifications = uiState.unreadNotifications,
                onNotificationClick = {
                    navController.navigate(Screen.Notifications.route)
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Duty Toggle Card
            DutyToggleCard(
                isOnDuty = uiState.isOnDuty,
                onToggle = { homeViewModel.toggleDuty() },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Statistics Cards
            SectionTitle(
                title = "Today's Overview",
                modifier = Modifier.padding(horizontal = 16.dp),
                actionText = "View All",
                onActionClick = {
                    navController.navigate(Screen.EarningsAnalytics.route)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(4) { ShimmerStatCard() }
                }
            } else {
                StatisticsRow(
                    todayDeliveries = uiState.todayDeliveries,
                    earnings = uiState.earnings,
                    pendingDeliveries = uiState.pendingDeliveries,
                    rating = uiState.rating
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Actions
            SectionTitle(
                title = "Quick Actions",
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            QuickActionsGrid(
                isOnDuty = uiState.isOnDuty,
                onStartDuty = { homeViewModel.toggleDuty() },
                onEndDuty = { homeViewModel.toggleDuty() },
                onViewJobs = { navController.navigate(Screen.Jobs.route) },
                onWallet = { navController.navigate(Screen.Wallet.route) },
                onScanQr = { navController.navigate(Screen.QrScanner.route) },
                onHistory = { navController.navigate(Screen.DeliveryHistory.route) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Active Job Card (if any)
            uiState.activeJob?.let { job ->
                SectionTitle(
                    title = "Active Delivery",
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                ActiveJobCard(
                    job = job,
                    onCardClick = {
                        navController.navigate(Screen.JobDetails.createRoute(job.id))
                    },
                    onNavigateClick = {
                        navController.navigate(Screen.LiveTracking.createRoute(job.id))
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Earnings Summary Card
            EarningsSummaryCard(
                balance = uiState.user?.walletBalance ?: 0.0,
                todayEarnings = uiState.earnings,
                onViewClick = { navController.navigate(Screen.Wallet.route) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Promo Banner
            PromoBanner(
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun HomeHeader(
    userName: String,
    location: String,
    profileImageUrl: String,
    unreadNotifications: Int,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GradientStart, GradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onProfileClick() }
                        .padding(4.dp)
                ) {
                    // Profile Avatar
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userName.firstOrNull()?.uppercase() ?: "D",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Good ${getGreeting()} 👋",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = userName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Notification Bell
                Box {
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White
                        )
                    }

                    if (unreadNotifications > 0) {
                        Badge(
                            containerColor = Color(0xFFFF5252),
                            contentColor = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 2.dp, y = (-2).dp)
                        ) {
                            Text(
                                text = if (unreadNotifications > 9) "9+" else "$unreadNotifications",
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Location Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = location,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun DutyToggleCard(
    isOnDuty: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedColor by animateColorAsState(
        targetValue = if (isOnDuty) StatusActive else MaterialTheme.colorScheme.surface,
        animationSpec = tween(500),
        label = "duty_color"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = animatedColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isOnDuty) Color.White.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isOnDuty) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        contentDescription = null,
                        tint = if (isOnDuty) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = if (isOnDuty) "You're Online" else "You're Offline",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isOnDuty) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isOnDuty) "Accepting deliveries" else "Tap switch to go online",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isOnDuty) Color.White.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Switch(
                checked = isOnDuty,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color.White.copy(alpha = 0.3f),
                    uncheckedThumbColor = MaterialTheme.colorScheme.primary,
                    uncheckedTrackColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

@Composable
fun StatisticsRow(
    todayDeliveries: Int,
    earnings: Double,
    pendingDeliveries: Int,
    rating: Float
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StatCard(
                icon = Icons.Filled.LocalShipping,
                label = "Deliveries",
                value = "$todayDeliveries",
                iconBackgroundColor = StatusCompleted.copy(alpha = 0.15f),
                iconTint = StatusCompleted,
                modifier = Modifier.width(150.dp),
                subLabel = "Today"
            )
        }
        item {
            StatCard(
                icon = Icons.Filled.CurrencyRupee,
                label = "Earnings",
                value = earnings.toRupees(),
                iconBackgroundColor = StatusActive.copy(alpha = 0.15f),
                iconTint = StatusActive,
                modifier = Modifier.width(150.dp),
                subLabel = "Today"
            )
        }
        item {
            StatCard(
                icon = Icons.Filled.PendingActions,
                label = "Pending",
                value = "$pendingDeliveries",
                iconBackgroundColor = StatusPending.copy(alpha = 0.15f),
                iconTint = StatusPending,
                modifier = Modifier.width(150.dp),
                subLabel = "Active"
            )
        }
        item {
            StatCard(
                icon = Icons.Filled.Star,
                label = "Rating",
                value = "$rating ★",
                iconBackgroundColor = EarningsGold.copy(alpha = 0.15f),
                iconTint = EarningsGold,
                modifier = Modifier.width(150.dp),
                subLabel = "Average"
            )
        }
    }
}

@Composable
fun QuickActionsGrid(
    isOnDuty: Boolean,
    onStartDuty: () -> Unit,
    onEndDuty: () -> Unit,
    onViewJobs: () -> Unit,
    onWallet: () -> Unit,
    onScanQr: () -> Unit,
    onHistory: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        QuickActionButton(
            icon = if (isOnDuty) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
            label = if (isOnDuty) "End\nDuty" else "Start\nDuty",
            onClick = if (isOnDuty) onEndDuty else onStartDuty,
            iconBackgroundColor = if (isOnDuty) StatusCancelled.copy(alpha = 0.15f)
            else StatusActive.copy(alpha = 0.15f),
            iconTint = if (isOnDuty) StatusCancelled else StatusActive,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Filled.WorkHistory,
            label = "View\nJobs",
            onClick = onViewJobs,
            iconBackgroundColor = StatusCompleted.copy(alpha = 0.15f),
            iconTint = StatusCompleted,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Filled.AccountBalanceWallet,
            label = "My\nWallet",
            onClick = onWallet,
            iconBackgroundColor = EarningsGold.copy(alpha = 0.15f),
            iconTint = EarningsDark,
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Filled.QrCodeScanner,
            label = "Scan\nQR",
            onClick = onScanQr,
            iconBackgroundColor = Color(0xFF9C27B0).copy(alpha = 0.15f),
            iconTint = Color(0xFF9C27B0),
            modifier = Modifier.weight(1f)
        )
        QuickActionButton(
            icon = Icons.Filled.History,
            label = "Delivery\nHistory",
            onClick = onHistory,
            iconBackgroundColor = Color(0xFF607D8B).copy(alpha = 0.15f),
            iconTint = Color(0xFF607D8B),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ActiveJobCard(
    job: DeliveryJob,
    onCardClick: () -> Unit,
    onNavigateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "active_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(StatusActive.copy(alpha = pulseAlpha))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Live Delivery",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                StatusChip(status = job.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pickup & Drop
            PickupDropCard(
                pickupAddress = job.pickupAddress,
                dropAddress = job.dropAddress
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Route,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${job.distanceKm} km",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${job.estimatedMinutes} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledIconButton(
                        onClick = onNavigateClick,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Navigation,
                            contentDescription = "Navigate",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EarningsSummaryCard(
    balance: Double,
    todayEarnings: Double,
    onViewClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1B5E20),
                            Color(0xFF2E7D32),
                            Color(0xFF388E3C)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Wallet Balance",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = balance.toRupees(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    IconButton(
                        onClick = onViewClick,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowForward,
                            contentDescription = "View Wallet",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    EarningsQuickStat(
                        label = "Today",
                        value = todayEarnings.toRupees()
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(36.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    )
                    EarningsQuickStat(
                        label = "This Week",
                        value = "₹8,750"
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(36.dp)
                            .background(Color.White.copy(alpha = 0.2f))
                    )
                    EarningsQuickStat(
                        label = "This Month",
                        value = "₹34,500"
                    )
                }
            }
        }
    }
}

@Composable
fun EarningsQuickStat(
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
fun PromoBanner(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFF8F00),
                            Color(0xFFFFC107)
                        )
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🎉 Weekend Bonus!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Complete 10 deliveries this weekend and earn ₹500 bonus!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CardGiftcard,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

fun getGreeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Morning"
        hour < 17 -> "Afternoon"
        else -> "Evening"
    }
}