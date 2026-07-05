package com.porterdemo.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.porterdemo.model.DailyEarning

@Composable
fun EarningsBarChart(
    data: List<DailyEarning>,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val maxAmount = data.maxOfOrNull { it.amount } ?: 1.0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { earning ->
            BarItem(
                day = earning.day,
                amount = earning.amount,
                maxAmount = maxAmount,
                trips = earning.trips,
                barColor = barColor
            )
        }
    }
}

@Composable
fun BarItem(
    day: String,
    amount: Double,
    maxAmount: Double,
    trips: Int,
    barColor: Color
) {
    var visible by remember { mutableStateOf(false) }
    val animatedHeight by animateFloatAsState(
        targetValue = if (visible) (amount / maxAmount).toFloat() else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "bar_height"
    )

    LaunchedEffect(Unit) { visible = true }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        modifier = Modifier
            .width(36.dp)
            .fillMaxHeight()
    ) {
        Text(
            text = "₹${(amount / 1000).toInt()}k",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 8.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .width(28.dp)
                .fillMaxHeight(animatedHeight * 0.85f)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(barColor)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = day,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}