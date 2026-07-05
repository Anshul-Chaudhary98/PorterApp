package com.porterdemo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.porterdemo.model.Transaction
import com.porterdemo.model.TransactionType
import com.porterdemo.theme.StatusActive
import com.porterdemo.theme.StatusCancelled
import com.porterdemo.theme.EarningsGold
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TransactionItem(
    transaction: Transaction,
    modifier: Modifier = Modifier
) {
    val isCredit = transaction.type == TransactionType.CREDIT ||
            transaction.type == TransactionType.BONUS ||
            transaction.type == TransactionType.REFUND
    val amountColor = if (isCredit) StatusActive else StatusCancelled
    val amountPrefix = if (isCredit) "+" else "-"
    val (icon, bgColor) = getTransactionIcon(transaction.type)
    val dateFormatter = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.description,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TransactionChip(type = transaction.type)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = dateFormatter.format(Date(transaction.createdAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp
                )
            }
            if (!transaction.referenceNumber.isNullOrEmpty()) {
                Text(
                    text = "Ref: ${transaction.referenceNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp
                )
            }
        }
        Text(
            text = "$amountPrefix₹${String.format("%.2f", transaction.amount)}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = amountColor
        )
    }
}

fun getTransactionIcon(type: TransactionType): Pair<ImageVector, Color> {
    return when (type) {
        TransactionType.CREDIT -> Pair(Icons.Filled.ArrowDownward, Color(0xFF2E7D32))
        TransactionType.DEBIT -> Pair(Icons.Filled.ArrowUpward, Color(0xFFC62828))
        TransactionType.WITHDRAWAL -> Pair(Icons.Filled.AccountBalance, Color(0xFFE65100))
        TransactionType.BONUS -> Pair(Icons.Filled.Star, Color(0xFFF57F17))
        TransactionType.PENALTY -> Pair(Icons.Filled.Warning, Color(0xFFC62828))
        TransactionType.REFUND -> Pair(Icons.Filled.Refresh, Color(0xFF1565C0))
    }
}