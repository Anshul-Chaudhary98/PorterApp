package com.porterdemo.ui.screens.qr

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.porterdemo.theme.*
import com.porterdemo.ui.components.*
import kotlinx.coroutines.delay

@Composable
fun QrScannerScreen(
    navController: NavController
) {
    var isScanning by remember { mutableStateOf(true) }
    var isScanned by remember { mutableStateOf(false) }
    var scannedData by remember { mutableStateOf<ScannedPackage?>(null) }

    // Simulate scan
    LaunchedEffect(isScanning) {
        if (isScanning && !isScanned) {
            delay(3000)
            scannedData = ScannedPackage(
                packageId = "PKG100042",
                jobNumber = "PRD100042",
                customerName = "Rahul Sharma",
                pickupAddress = "12, MG Road, Bangalore",
                dropAddress = "Whitefield, Bangalore",
                weight = "3.5 kg",
                packageType = "Electronics",
                isFragile = true,
                isVerified = true
            )
            isScanned = true
            isScanning = false
        }
    }

    Scaffold(
        topBar = {
            PorterTopBar(
                title = "Scan Package",
                onBackClick = { navController.popBackStack() },
                containerColor = Color.Transparent,
                contentColor = if (isScanned) MaterialTheme.colorScheme.onSurface
                else Color.White
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            AnimatedContent(
                targetState = isScanned,
                transitionSpec = {
                    fadeIn(animationSpec = tween(500)) togetherWith
                            fadeOut(animationSpec = tween(500))
                },
                label = "scan_content"
            ) { scanned ->
                if (!scanned) {
                    QrScannerView(
                        isScanning = isScanning,
                        onToggleFlash = { /* Toggle flash */ }
                    )
                } else {
                    scannedData?.let { data ->
                        ScannedResultView(
                            packageData = data,
                            onVerify = { navController.popBackStack() },
                            onRescan = {
                                isScanned = false
                                isScanning = true
                                scannedData = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QrScannerView(
    isScanning: Boolean,
    onToggleFlash: () -> Unit
) {
    // Scanner line animation
    val infiniteTransition = rememberInfiniteTransition(label = "scanner")
    val scanLineOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Scanner Frame
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Scanning animation
                if (isScanning) {
                    // Scan line
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(3.dp)
                            .offset(y = ((-120 + 240 * scanLineOffset).dp))
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                RoundedCornerShape(2.dp)
                            )
                    )
                }

                // Corner markers
                CornerMarkers()

                // Center icon
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.QrCodeScanner,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = if (isScanning) "Scanning..." else "Position QR Code in frame",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Align the package QR code within the\nscanner frame to verify",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Flash toggle
            OutlinedButton(
                onClick = onToggleFlash,
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    width = 1.dp
                ),
                modifier = Modifier.size(56.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FlashOn,
                    contentDescription = "Toggle Flash",
                    tint = Color.White
                )
            }

            if (isScanning) {
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    modifier = Modifier
                        .width(200.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }
    }
}

@Composable
fun CornerMarkers() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Top Left
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(4.dp)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(30.dp)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
        }
        // Top Right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(4.dp)
                    .align(Alignment.TopEnd)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(30.dp)
                    .align(Alignment.TopEnd)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
        }
        // Bottom Left
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(4.dp)
                    .align(Alignment.BottomStart)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(30.dp)
                    .align(Alignment.BottomStart)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
        }
        // Bottom Right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(30.dp)
                    .height(4.dp)
                    .align(Alignment.BottomEnd)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(30.dp)
                    .align(Alignment.BottomEnd)
                    .background(Color.White, RoundedCornerShape(2.dp))
            )
        }
    }
}

data class ScannedPackage(
    val packageId: String,
    val jobNumber: String,
    val customerName: String,
    val pickupAddress: String,
    val dropAddress: String,
    val weight: String,
    val packageType: String,
    val isFragile: Boolean,
    val isVerified: Boolean
)

@Composable
fun ScannedResultView(
    packageData: ScannedPackage,
    onVerify: () -> Unit,
    onRescan: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Success Icon
        var visible by remember { mutableStateOf(false) }
        val scale by animateFloatAsState(
            targetValue = if (visible) 1f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            ),
            label = "success_scale"
        )
        LaunchedEffect(Unit) { visible = true }

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(StatusActive.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = StatusActive,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Package Scanned Successfully!",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Package Details Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Package Details",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(
                    icon = Icons.Filled.QrCode,
                    label = "Package ID",
                    value = packageData.packageId
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoRow(
                    icon = Icons.Filled.Numbers,
                    label = "Job Number",
                    value = packageData.jobNumber
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoRow(
                    icon = Icons.Filled.Person,
                    label = "Customer",
                    value = packageData.customerName
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoRow(
                    icon = Icons.Filled.Scale,
                    label = "Weight",
                    value = packageData.weight
                )
                Spacer(modifier = Modifier.height(12.dp))
                InfoRow(
                    icon = Icons.Filled.Category,
                    label = "Type",
                    value = packageData.packageType
                )

                if (packageData.isFragile) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFFFF3E0))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Warning,
                            contentDescription = null,
                            tint = Color(0xFFE65100),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "⚠ Fragile Package",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE65100),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Address Card
        PickupDropCard(
            pickupAddress = packageData.pickupAddress,
            dropAddress = packageData.dropAddress
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Verification Badge
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = StatusActive.copy(alpha = 0.1f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = StatusActive,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Package Verified ✓",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = StatusActive
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Action Buttons
        PorterPrimaryButton(
            text = "Confirm & Continue",
            onClick = onVerify,
            leadingIcon = Icons.Filled.CheckCircle
        )

        Spacer(modifier = Modifier.height(12.dp))

        PorterSecondaryButton(
            text = "Scan Again",
            onClick = onRescan,
            leadingIcon = Icons.Filled.QrCodeScanner
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun rememberScrollState() = androidx.compose.foundation.rememberScrollState()