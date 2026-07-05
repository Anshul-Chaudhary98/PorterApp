package com.porterdemo.ui.screens.jobs

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.model.JobStatus
import com.porterdemo.navigation.Screen
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import com.porterdemo.utils.toFormattedDateTime
import com.porterdemo.utils.toRupees
import com.porterdemo.viewmodel.JobDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobDetailsScreen(
    navController: NavController,
    jobId: String,
    viewModel: JobDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val job = uiState.job

    LaunchedEffect(uiState.isDelivered) {
        if (uiState.isDelivered) {
            navController.navigate(Screen.DeliverySuccess.createRoute(jobId)) {
                popUpTo(Screen.Jobs.route) { inclusive = false }
            }
        }
    }

    if (uiState.isLoading || job == null) {
        PorterLoadingIndicator()
        return
    }

    Scaffold(
        topBar = {
            PorterTopBar(
                title = "Job ${job.jobNumber}",
                onBackClick = { navController.popBackStack() },
                actions = {
                    IconButton(onClick = {
                        navController.navigate(Screen.Chat.createRoute(jobId))
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Chat,
                            contentDescription = "Chat"
                        )
                    }
                }
            )
        },
        bottomBar = {
            JobDetailsBottomBar(
                job = job,
                isPickedUp = uiState.isPickedUp,
                isDelivered = uiState.isDelivered,
                isActionLoading = uiState.isActionLoading,
                onStartPickup = {
                    navController.navigate(Screen.LiveTracking.createRoute(jobId))
                },
                onMarkPickedUp = { viewModel.markPickedUp() },
                onMarkDelivered = { viewModel.markDelivered() },
                onNavigate = {
                    navController.navigate(Screen.LiveTracking.createRoute(jobId))
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Status Progress
            JobStatusProgress(
                status = job.status,
                modifier = Modifier.padding(16.dp)
            )

            // Price & Distance Card
            PriceDistanceCard(
                price = job.deliveryPrice,
                distance = job.distanceKm,
                time = job.estimatedMinutes,
                paymentMethod = job.paymentMethod,
                isPrepaid = job.isPrepaid,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pickup Contact
            ContactCard(
                name = job.pickupContactName,
                phone = job.pickupPhone,
                address = job.pickupAddress,
                label = "Pickup Location",
                isPickup = true,
                onCallClick = { /* Call pickup */ },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Drop Contact
            ContactCard(
                name = job.dropContactName,
                phone = job.dropPhone,
                address = job.dropAddress,
                label = "Drop Location",
                isPickup = false,
                onCallClick = { /* Call drop */ },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Package Details
            PackageDetailsCard(
                job = job,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Customer Info Card
            CustomerInfoCard(
                customerName = job.customerName,
                customerRating = job.customerRating,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Action Buttons
            QuickActionRow(
                onNavigateClick = {
                    navController.navigate(Screen.LiveTracking.createRoute(jobId))
                },
                onCallClick = { /* Call */ },
                onChatClick = {
                    navController.navigate(Screen.Chat.createRoute(jobId))
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Job Timeline
            JobTimeline(
                createdAt = job.createdAt,
                acceptedAt = job.acceptedAt,
                pickedUpAt = job.pickedUpAt,
                deliveredAt = job.deliveredAt,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun JobStatusProgress(
    status: JobStatus,
    modifier: Modifier = Modifier
) {
    val steps = listOf("Accepted", "Picked Up", "In Transit", "Delivered")
    val currentStep = when (status) {
        JobStatus.ACCEPTED -> 0
        JobStatus.PICKED_UP -> 1
        JobStatus.IN_TRANSIT -> 2
        JobStatus.DELIVERED -> 3
        else -> -1
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Delivery Progress",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { index, step ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        val isCompleted = index <= currentStep
                        val isCurrent = index == currentStep

                        Box(
                            modifier = Modifier
                                .size(if (isCurrent) 32.dp else 24.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isCompleted -> MaterialTheme.colorScheme.primary
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCompleted) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (isCurrent) 18.dp else 14.dp)
                                )
                            } else {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = step,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = if (isCompleted) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    if (index < steps.size - 1) {
                        Box(
                            modifier = Modifier
                                .weight(0.5f)
                                .height(2.dp)
                                .background(
                                    if (index < currentStep) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PriceDistanceCard(
    price: Double,
    distance: Double,
    time: Int,
    paymentMethod: String,
    isPrepaid: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(GradientStart, GradientEnd)
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = price.toRupees(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Earnings",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(40.dp)
                        .background(Color.White.copy(alpha = 0.3f))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$distance km",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Distance",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(40.dp)
                        .background(Color.White.copy(alpha = 0.3f))
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$time min",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "ETA",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Payment Method
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Payment,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = paymentMethod,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
            if (isPrepaid) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(StatusActive.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "PREPAID",
                        style = MaterialTheme.typography.labelSmall,
                        color = StatusActive,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CustomerInfoCard(
    customerName: String,
    customerRating: Float,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = customerName.firstOrNull()?.uppercase() ?: "C",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customerName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RatingBar(rating = customerRating, starSize = 14.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$customerRating",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = StatusCompleted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun QuickActionRow(
    onNavigateClick: () -> Unit,
    onCallClick: () -> Unit,
    onChatClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ActionCard(
            icon = Icons.Filled.Navigation,
            label = "Navigate",
            color = StatusCompleted,
            onClick = onNavigateClick,
            modifier = Modifier.weight(1f)
        )
        ActionCard(
            icon = Icons.Filled.Phone,
            label = "Call",
            color = StatusActive,
            onClick = onCallClick,
            modifier = Modifier.weight(1f)
        )
        ActionCard(
            icon = Icons.Filled.Chat,
            label = "Chat",
            color = Color(0xFF9C27B0),
            onClick = onChatClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun JobTimeline(
    createdAt: Long,
    acceptedAt: Long?,
    pickedUpAt: Long?,
    deliveredAt: Long?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Timeline",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            TimelineItem(
                label = "Job Created",
                time = createdAt.toFormattedDateTime(),
                isCompleted = true,
                isLast = acceptedAt == null && pickedUpAt == null && deliveredAt == null
            )

            acceptedAt?.let {
                TimelineItem(
                    label = "Job Accepted",
                    time = it.toFormattedDateTime(),
                    isCompleted = true,
                    isLast = pickedUpAt == null && deliveredAt == null
                )
            }

            pickedUpAt?.let {
                TimelineItem(
                    label = "Package Picked Up",
                    time = it.toFormattedDateTime(),
                    isCompleted = true,
                    isLast = deliveredAt == null
                )
            }

            deliveredAt?.let {
                TimelineItem(
                    label = "Package Delivered",
                    time = it.toFormattedDateTime(),
                    isCompleted = true,
                    isLast = true
                )
            }
        }
    }
}

@Composable
fun TimelineItem(
    label: String,
    time: String,
    isCompleted: Boolean,
    isLast: Boolean
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(
                        if (isCompleted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(32.dp)
                        .background(
                            if (isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = time,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )
            if (!isLast) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun JobDetailsBottomBar(
    job: com.porterdemo.model.DeliveryJob,
    isPickedUp: Boolean,
    isDelivered: Boolean,
    isActionLoading: Boolean,
    onStartPickup: () -> Unit,
    onMarkPickedUp: () -> Unit,
    onMarkDelivered: () -> Unit,
    onNavigate: () -> Unit
) {
    if (isDelivered) return

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 12.dp,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Navigate button
            OutlinedButton(
                onClick = onNavigate,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Navigation,
                    contentDescription = "Navigate",
                    modifier = Modifier.size(20.dp)
                )
            }

            // Main action button
            when {
                job.status == JobStatus.ACCEPTED && !isPickedUp -> {
                    PorterPrimaryButton(
                        text = "Start Pickup",
                        onClick = onStartPickup,
                        isLoading = isActionLoading,
                        leadingIcon = Icons.Filled.PlayArrow,
                        modifier = Modifier.weight(1f)
                    )
                }

                job.status == JobStatus.PICKED_UP || (job.status == JobStatus.ACCEPTED && isPickedUp) -> {
                    if (!isPickedUp) {
                        PorterPrimaryButton(
                            text = "Mark Picked Up",
                            onClick = onMarkPickedUp,
                            isLoading = isActionLoading,
                            leadingIcon = Icons.Filled.CheckCircle,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        PorterPrimaryButton(
                            text = "Mark Delivered",
                            onClick = onMarkDelivered,
                            isLoading = isActionLoading,
                            leadingIcon = Icons.Filled.Done,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                else -> {
                    PorterPrimaryButton(
                        text = "Mark Picked Up",
                        onClick = onMarkPickedUp,
                        isLoading = isActionLoading,
                        leadingIcon = Icons.Filled.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}