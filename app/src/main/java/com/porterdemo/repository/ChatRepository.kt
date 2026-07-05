package com.porterdemo.repository

import com.porterdemo.database.ChatMessageDao
import com.porterdemo.model.ChatMessage
import com.porterdemo.model.MessageType
import com.porterdemo.utils.DemoDataGenerator
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val chatMessageDao: ChatMessageDao
) {
    fun getMessages(jobId: String): Flow<List<ChatMessage>> =
        chatMessageDao.getMessagesByJobId(jobId)

    suspend fun sendMessage(
        jobId: String,
        message: String,
        type: MessageType = MessageType.TEXT
    ): ChatMessage {
        val chatMessage = ChatMessage(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            jobId = jobId,
            senderId = "user_001",
            senderName = "You",
            receiverId = "customer_001",
            message = message,
            messageType = type,
            isRead = false,
            isDelivered = true,
            timestamp = System.currentTimeMillis()
        )
        chatMessageDao.insertMessage(chatMessage)
        return chatMessage
    }

    suspend fun seedDemoMessages(jobId: String) {
        val messages = DemoDataGenerator.generateChatMessages(jobId, 20)
        chatMessageDao.insertMessages(messages)
    }

    suspend fun markMessagesAsRead(jobId: String) =
        chatMessageDao.markMessagesAsRead(jobId, "user_001")

    fun getUnreadCount(jobId: String): Flow<Int> =
        chatMessageDao.getUnreadCount(jobId, "user_001")
}