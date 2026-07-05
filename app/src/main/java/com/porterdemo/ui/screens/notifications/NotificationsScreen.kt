package com.porterdemo.ui.screens.notifications

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.model.AppNotification
import com.porterdemo.model.NotificationType
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import com.porterdemo.utils.toRelativeTime
import com.porterdemo.viewmodel.NotificationsViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    navController: NavController,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            PorterTopBar(
                title = "Notifications",
                onBackClick = { navController.popBackStack() },
                actions = {
                    if (uiState.unreadCount > 0) {
                        TextButton(onClick = { viewModel.markAllAsRead() }) {
                            Text(
                                text = "Mark all read",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            PorterLoadingIndicator(modifier = Modifier.padding(padding))
            return@Scaffold
        }

        if (uiState.notifications.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.NotificationsNone,
                title = "No Notifications",
                subtitle = "You're all caught up! New notifications will appear here.",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 16.dp)
        ) {
            // Unread section
            val unread = uiState.notifications.filter { !it.isRead }
            val read = uiState.notifications.filter { it.isRead }

            if (unread.isNotEmpty()) {
                item {
                    NotificationSectionHeader(
                        title = "New",
                        count = unread.size
                    )
                }

                itemsIndexed(
                    items = unread,
                    key = { _, notif -> notif.id }
                ) { index, notification ->
                    var visible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        delay(index * 60L)
                        visible = true
                    }

                    AnimatedVisibility(
                        visible = visible,
                        enter = slideInHorizontally(
                            initialOffsetX = { it / 2 },
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        ) + fadeIn()
                    ) {
                        NotificationCard(
                            notification = notification,
                            onClick = { viewModel.markAsRead(notification.id) }
                        )
                    }
                }
            }

            if (read.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    NotificationSectionHeader(
                        title = "Earlier",
                        count = read.size
                    )
                }

                items(
                    items = read,
                    key = { it.id }
                ) { notification ->
                    NotificationCard(
                        notification = notification,
                        onClick = {}
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun NotificationSectionHeader(
    title: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Badge(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Text(text = "$count", fontSize = 10.sp)
        }
    }
}

@Composable
fun NotificationCard(
    notification: AppNotification,
    onClick: () -> Unit
) {
    val (icon, iconBg, iconTint) = getNotificationVisuals(notification.type)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!notification.isRead)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (!notification.isRead) 2.dp else 0.5.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (!notification.isRead) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = notification.createdAt.toRelativeTime(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                NotificationTypeChip(type = notification.type)
            }

            // Unread indicator
            if (!notification.isRead) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .align(Alignment.Top)
                )
            }
        }
    }
}

fun getNotificationVisuals(type: NotificationType): Triple<ImageVector, Color, Color> {
    return when (type) {
        NotificationType.DELIVERY_ASSIGNED -> Triple(
            Icons.Filled.LocalShipping,
            StatusCompleted.copy(alpha = 0.15f),
            StatusCompleted
        )
        NotificationType.PAYMENT_RECEIVED -> Triple(
            Icons.Filled.Payment,
            StatusActive.copy(alpha = 0.15f),
            StatusActive
        )
        NotificationType.DELIVERY_COMPLETED -> Triple(
            Icons.Filled.CheckCircle,
            StatusActive.copy(alpha = 0.15f),
            StatusActive
        )
        NotificationType.OFFER -> Triple(
            Icons.Filled.LocalOffer,
            EarningsGold.copy(alpha = 0.15f),
            EarningsDark
        )
        NotificationType.PROMOTION -> Triple(
            Icons.Filled.Campaign,
            Color(0xFF9C27B0).copy(alpha = 0.15f),
            Color(0xFF9C27B0)
        )
        NotificationType.SYSTEM -> Triple(
            Icons.Filled.Info,
            Color(0xFF607D8B).copy(alpha = 0.15f),
            Color(0xFF607D8B)
        )
        NotificationType.RATING_RECEIVED -> Triple(
            Icons.Filled.Star,
            EarningsGold.copy(alpha = 0.15f),
            EarningsDark
        )
        NotificationType.BONUS_CREDITED -> Triple(
            Icons.Filled.CardGiftcard,
            StatusActive.copy(alpha = 0.15f),
            StatusActive
        )
    }
}