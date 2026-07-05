package com.porterdemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.porterdemo.model.JobStatus
import com.porterdemo.model.NotificationType
import com.porterdemo.model.TransactionType
import com.porterdemo.theme.*

@Composable
fun StatusChip(
    status: JobStatus,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, label) = when (status) {
        JobStatus.AVAILABLE -> Triple(
            StatusActive.copy(alpha = 0.15f),
            StatusActive,
            "Available"
        )
        JobStatus.ACCEPTED -> Triple(
            StatusCompleted.copy(alpha = 0.15f),
            StatusCompleted,
            "Accepted"
        )
        JobStatus.PICKED_UP -> Triple(
            StatusPending.copy(alpha = 0.15f),
            StatusPending,
            "Picked Up"
        )
        JobStatus.IN_TRANSIT -> Triple(
            Color(0xFF9C27B0).copy(alpha = 0.15f),
            Color(0xFF9C27B0),
            "In Transit"
        )
        JobStatus.DELIVERED -> Triple(
            StatusActive.copy(alpha = 0.15f),
            StatusActive,
            "Delivered"
        )
        JobStatus.CANCELLED -> Triple(
            StatusCancelled.copy(alpha = 0.15f),
            StatusCancelled,
            "Cancelled"
        )
        JobStatus.FAILED -> Triple(
            StatusCancelled.copy(alpha = 0.15f),
            StatusCancelled,
            "Failed"
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun TransactionChip(
    type: TransactionType,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, label) = when (type) {
        TransactionType.CREDIT -> Triple(
            StatusActive.copy(alpha = 0.15f),
            StatusActive,
            "Credit"
        )
        TransactionType.DEBIT -> Triple(
            StatusCancelled.copy(alpha = 0.15f),
            StatusCancelled,
            "Debit"
        )
        TransactionType.WITHDRAWAL -> Triple(
            StatusPending.copy(alpha = 0.15f),
            StatusPending,
            "Withdrawal"
        )
        TransactionType.BONUS -> Triple(
            EarningsGold.copy(alpha = 0.15f),
            EarningsDark,
            "Bonus"
        )
        TransactionType.PENALTY -> Triple(
            StatusCancelled.copy(alpha = 0.15f),
            StatusCancelled,
            "Penalty"
        )
        TransactionType.REFUND -> Triple(
            StatusCompleted.copy(alpha = 0.15f),
            StatusCompleted,
            "Refund"
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun NotificationTypeChip(
    type: NotificationType,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, label) = when (type) {
        NotificationType.DELIVERY_ASSIGNED -> Triple(
            StatusCompleted.copy(alpha = 0.15f),
            StatusCompleted,
            "Delivery"
        )
        NotificationType.PAYMENT_RECEIVED -> Triple(
            StatusActive.copy(alpha = 0.15f),
            StatusActive,
            "Payment"
        )
        NotificationType.DELIVERY_COMPLETED -> Triple(
            StatusActive.copy(alpha = 0.15f),
            StatusActive,
            "Completed"
        )
        NotificationType.OFFER -> Triple(
            EarningsGold.copy(alpha = 0.15f),
            EarningsDark,
            "Offer"
        )
        NotificationType.PROMOTION -> Triple(
            Color(0xFF9C27B0).copy(alpha = 0.15f),
            Color(0xFF9C27B0),
            "Promo"
        )
        NotificationType.SYSTEM -> Triple(
            Color(0xFF607D8B).copy(alpha = 0.15f),
            Color(0xFF607D8B),
            "System"
        )
        NotificationType.RATING_RECEIVED -> Triple(
            EarningsGold.copy(alpha = 0.15f),
            EarningsDark,
            "Rating"
        )
        NotificationType.BONUS_CREDITED -> Triple(
            StatusActive.copy(alpha = 0.15f),
            StatusActive,
            "Bonus"
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50.dp))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}