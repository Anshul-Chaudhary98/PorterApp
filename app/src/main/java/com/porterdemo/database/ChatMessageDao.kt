package com.porterdemo.database

import androidx.room.*
import com.porterdemo.model.ChatMessage
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatMessageDao {

    @Query("SELECT * FROM chat_messages WHERE jobId = :jobId ORDER BY timestamp ASC")
    fun getMessagesByJobId(jobId: String): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessage>)

    @Query("UPDATE chat_messages SET isRead = 1 WHERE jobId = :jobId AND receiverId = :userId")
    suspend fun markMessagesAsRead(jobId: String, userId: String)

    @Query("SELECT COUNT(*) FROM chat_messages WHERE jobId = :jobId AND isRead = 0 AND receiverId = :userId")
    fun getUnreadCount(jobId: String, userId: String): Flow<Int>

    @Query("DELETE FROM chat_messages WHERE jobId = :jobId")
    suspend fun deleteJobMessages(jobId: String)
}