package com.porterdemo.utils

import java.text.SimpleDateFormat
import java.util.*

fun Long.toFormattedDate(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.toFormattedDateTime(): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.toFormattedTime(): String {
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return sdf.format(Date(this))
}

fun Long.toRelativeTime(): String {
    val now = System.currentTimeMillis()
    val diff = now - this
    return when {
        diff < 60_000 -> "Just now"
        diff < 3_600_000 -> "${diff / 60_000} min ago"
        diff < 86_400_000 -> "${diff / 3_600_000} hr ago"
        diff < 172_800_000 -> "Yesterday"
        else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(this))
    }
}

fun Double.toRupees(): String = "₹${String.format("%.2f", this)}"

fun Double.toRupeesShort(): String {
    return when {
        this >= 100_000 -> "₹${String.format("%.1f", this / 100_000)}L"
        this >= 1000 -> "₹${String.format("%.1f", this / 1000)}K"
        else -> "₹${String.format("%.0f", this)}"
    }
}

fun Int.toFormattedCount(): String {
    return when {
        this >= 1000 -> "${this / 1000}K+"
        else -> this.toString()
    }
}