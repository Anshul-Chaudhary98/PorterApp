package com.porterdemo.ui.screens.delivery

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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.porterdemo.navigation.Screen
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import com.porterdemo.utils.toRupees
import com.porterdemo.viewmodel.JobDetailsViewModel
import kotlinx.coroutines.delay

@Composable
fun DeliverySuccessScreen(
    navController: NavController,
    jobId: String,
    viewModel: JobDetailsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val job = uiState.job

    var showContent by remember { mutableStateOf(false) }
    var showConfetti by remember { mutableStateOf(false) }

    val iconScale by animateFloatAsState(
        targetValue = if (showContent) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "icon_scale"
    )

    LaunchedEffect(Unit) {
        delay(300)
        showContent = true
        delay(500)
        showConfetti = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        StatusActive.copy(alpha = 0.05f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Confetti effect
        if (showConfetti) {
            ConfettiParticles()
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success Icon with animation
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .scale(iconScale)
                    .clip(CircleShape)
                    .background(StatusActive.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clip(CircleShape)
                        .background(StatusActive.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(StatusActive),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            AnimatedVisibility(
                visible = showContent,
                enter = fadeIn(tween(500)) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(500)
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "🎉 Delivery Successful!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Package has been delivered successfully.\nGreat job!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Earnings Card
                    if (job != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Earned",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = job.deliveryPrice.toRupees(),
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusActive
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    SuccessInfoItem(
                                        label = "Distance",
                                        value = "${job.distanceKm} km"
                                    )
                                    SuccessInfoItem(
                                        label = "Job",
                                        value = job.jobNumber
                                    )
                                    SuccessInfoItem(
                                        label = "Rating",
                                        value = "⭐ ${job.customerRating}"
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    // Action Buttons
                    PorterPrimaryButton(
                        text = "Back to Jobs",
                        onClick = {
                            navController.navigate(Screen.Jobs.route) {
                                popUpTo(Screen.Home.route) { inclusive = false }
                            }
                        },
                        leadingIcon = Icons.Filled.WorkHistory
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PorterSecondaryButton(
                        text = "Go Home",
                        onClick = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        },
                        leadingIcon = Icons.Filled.Home
                    )
                }
            }
        }
    }
}

@Composable
fun SuccessInfoItem(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp
        )
    }
}

@Composable
fun ConfettiParticles() {
    val particles = remember {
        (0..20).map {
            ConfettiParticle(
                x = (-150..150).random().toFloat(),
                y = (-300..-100).random().toFloat(),
                color = listOf(
                    StatusActive,
                    EarningsGold,
                    StatusCompleted,
                    Color(0xFF9C27B0),
                    Color(0xFFE91E63)
                ).random(),
                size = (4..10).random().toFloat()
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "confetti")

    particles.forEach { particle ->
        val yOffset by infiniteTransition.animateFloat(
            initialValue = particle.y,
            targetValue = 400f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = (2000..4000).random(),
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "confetti_y"
        )

        val rotation by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = (1000..3000).random(),
                    easing = LinearEasing
                )
            ),
            label = "confetti_rot"
        )

        Box(
            modifier = Modifier
                .offset(x = particle.x.dp, y = yOffset.dp)
                .size(particle.size.dp)
                .clip(
                    if (particle.size > 7) CircleShape
                    else RoundedCornerShape(2.dp)
                )
                .background(particle.color.copy(alpha = 0.7f))
        )
    }
}

data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val color: Color,
    val size: Float
)