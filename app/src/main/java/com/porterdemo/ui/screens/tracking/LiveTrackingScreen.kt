package com.porterdemo.ui.screens.tracking

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.model.JobStatus
import com.porterdemo.navigation.Screen
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import com.porterdemo.utils.toRupees
import com.porterdemo.viewmodel.JobDetailsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTrackingScreen(
    navController: NavController,
    jobId: String,
    viewModel: JobDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val job = uiState.job
    var showBottomSheet by remember { mutableStateOf(true) }

    LaunchedEffect(uiState.isDelivered) {
        if (uiState.isDelivered) {
            navController.navigate(Screen.DeliverySuccess.createRoute(jobId)) {
                popUpTo(Screen.Jobs.route) { inclusive = false }
            }
        }
    }

    if (job == null) {
        PorterLoadingIndicator()
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Map placeholder
        MapPlaceholder(
            pickupAddress = job.pickupAddress,
            dropAddress = job.dropAddress,
            pickupLat = job.pickupLat,
            pickupLng = job.pickupLng,
            dropLat = job.dropLat,
            dropLng = job.dropLng
        )

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 16.dp, end = 16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingActionButton(
                onClick = { navController.popBackStack() },
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBackIosNew,
                    contentDescription = "Back",
                    modifier = Modifier.size(18.dp)
                )
            }

            Text(
                text = "Live Tracking",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            FloatingActionButton(
                onClick = { /* SOS */ },
                containerColor = StatusCancelled,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Sos,
                    contentDescription = "SOS",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Floating Action Buttons
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FloatingActionButton(
                onClick = { /* Center map */ },
                containerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = "Center",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            FloatingActionButton(
                onClick = { /* Open navigation app */ },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Navigation,
                    contentDescription = "Navigate",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Bottom Sheet
        TrackingBottomSheet(
            job = job,
            isPickedUp = uiState.isPickedUp,
            isActionLoading = uiState.isActionLoading,
            onMarkPickedUp = { viewModel.markPickedUp() },
            onMarkDelivered = { viewModel.markDelivered() },
            onCallCustomer = { /* Call */ },
            onChatCustomer = {
                navController.navigate(Screen.Chat.createRoute(jobId))
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun MapPlaceholder(
    pickupAddress: String,
    dropAddress: String,
    pickupLat: Double,
    pickupLng: Double,
    dropLat: Double,
    dropLng: Double
) {
    val infiniteTransition = rememberInfiniteTransition(label = "map_anim")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE8F5E9),
                        Color(0xFFC8E6C9),
                        Color(0xFFE8F5E9)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Grid lines to simulate map
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            repeat(12) {
                HorizontalDivider(
                    color = Color(0xFFA5D6A7).copy(alpha = 0.3f),
                    thickness = 0.5.dp
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            repeat(8) {
                VerticalDivider(
                    color = Color(0xFFA5D6A7).copy(alpha = 0.3f),
                    thickness = 0.5.dp
                )
            }
        }

        // Route line placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(3.dp)
                .offset(y = (-30).dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            StatusCompleted,
                            StatusCancelled
                        )
                    )
                )
        )

        // Pickup Marker
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(x = (-80).dp, y = (-50).dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Pickup",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Pickup",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Drop Marker
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(x = 80.dp, y = (-10).dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Drop",
                tint = StatusCancelled,
                modifier = Modifier.size(36.dp)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(StatusCancelled)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Drop",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Current Location (animated)
        Box(
            modifier = Modifier
                .offset(x = (-20).dp, y = (-30).dp)
                .size((20 * pulseScale).dp)
                .clip(CircleShape)
                .background(StatusCompleted.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(StatusCompleted)
            )
        }

        // Map label
        Text(
            text = "📍 Map View - Integration Ready",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun TrackingBottomSheet(
    job: com.porterdemo.model.DeliveryJob,
    isPickedUp: Boolean,
    isActionLoading: Boolean,
    onMarkPickedUp: () -> Unit,
    onMarkDelivered: () -> Unit,
    onCallCustomer: () -> Unit,
    onChatCustomer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Handle
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.outlineVariant)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Job Info Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = job.jobNumber,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusChip(status = job.status)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${job.distanceKm} km • ${job.estimatedMinutes} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    text = job.deliveryPrice.toRupees(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = StatusActive
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Address info
            PickupDropCard(
                pickupAddress = job.pickupAddress,
                dropAddress = job.dropAddress
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Contact buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCallCustomer,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Phone,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Call")
                }
                OutlinedButton(
                    onClick = onChatCustomer,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chat")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Button
            when {
                job.status == JobStatus.ACCEPTED && !isPickedUp -> {
                    PorterPrimaryButton(
                        text = "Mark Picked Up",
                        onClick = onMarkPickedUp,
                        isLoading = isActionLoading,
                        leadingIcon = Icons.Filled.CheckCircle
                    )
                }
                isPickedUp -> {
                    PorterPrimaryButton(
                        text = "Mark Delivered",
                        onClick = onMarkDelivered,
                        isLoading = isActionLoading,
                        leadingIcon = Icons.Filled.Done
                    )
                }
                else -> {
                    PorterPrimaryButton(
                        text = "Mark Picked Up",
                        onClick = onMarkPickedUp,
                        isLoading = isActionLoading,
                        leadingIcon = Icons.Filled.CheckCircle
                    )
                }
            }
        }
    }
}