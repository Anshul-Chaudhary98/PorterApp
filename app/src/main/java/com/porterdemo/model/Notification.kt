package com.porterdemo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey
    val id: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val jobId: String? = null,
    val imageUrl: String? = null,
    val actionUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class NotificationType {
    DELIVERY_ASSIGNED,
    PAYMENT_RECEIVED,
    DELIVERY_COMPLETED,
    OFFER,
    PROMOTION,
    SYSTEM,
    RATING_RECEIVED,
    BONUS_CREDITED
}