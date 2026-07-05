package com.porterdemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.porterdemo.model.DeliveryJob
import com.porterdemo.model.PackageType
import com.porterdemo.model.VehicleType

@Composable
fun PackageDetailsCard(
    job: DeliveryJob,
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
                text = "Package Details",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PackageDetailItem(
                    icon = Icons.Filled.Inventory,
                    label = "Type",
                    value = job.packageType.name.replace("_", " "),
                    modifier = Modifier.weight(1f)
                )
                PackageDetailItem(
                    icon = Icons.Filled.Scale,
                    label = "Weight",
                    value = "${job.packageWeight} kg",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PackageDetailItem(
                    icon = Icons.Filled.AspectRatio,
                    label = "Size",
                    value = job.packageSize.name.replace("_", " "),
                    modifier = Modifier.weight(1f)
                )
                PackageDetailItem(
                    icon = Icons.Filled.Category,
                    label = "Category",
                    value = job.packageCategory,
                    modifier = Modifier.weight(1f)
                )
            }
            if (job.isFragile) {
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
                        text = "⚠ Fragile - Handle with Care",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFE65100),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            if (job.instructions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Note: ${job.instructions}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun PackageDetailItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

fun getPackageTypeIcon(type: PackageType): String {
    return when (type) {
        PackageType.DOCUMENT -> "📄"
        PackageType.PARCEL -> "📦"
        PackageType.FOOD -> "🍱"
        PackageType.MEDICINE -> "💊"
        PackageType.ELECTRONICS -> "📱"
        PackageType.FURNITURE -> "🪑"
        PackageType.CLOTHING -> "👕"
        PackageType.OTHER -> "📦"
    }
}

fun getVehicleTypeIcon(type: VehicleType): String {
    return when (type) {
        VehicleType.BIKE -> "🏍️"
        VehicleType.AUTO -> "🛺"
        VehicleType.CAR -> "🚗"
        VehicleType.MINI_TRUCK -> "🚐"
        VehicleType.TRUCK -> "🚛"
    }
}