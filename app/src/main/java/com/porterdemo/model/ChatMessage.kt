package com.porterdemo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey
    val id: String,
    val jobId: String,
    val senderId: String,
    val senderName: String,
    val receiverId: String,
    val message: String,
    val messageType: MessageType = MessageType.TEXT,
    val mediaUrl: String? = null,
    val isRead: Boolean = false,
    val isDelivered: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double? = null,
    val longitude: Double? = null
)

enum class MessageType {
    TEXT,
    IMAGE,
    LOCATION,
    VOICE,
    DOCUMENT
}