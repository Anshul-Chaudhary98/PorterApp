package com.porterdemo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.porterdemo.model.ChatMessage
import com.porterdemo.model.MessageType
import com.porterdemo.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = true,
    val isTyping: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val jobId: String = savedStateHandle["jobId"] ?: ""

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadMessages()
    }

    private fun loadMessages() {
        viewModelScope.launch {
            chatRepository.getMessages(jobId).collect { messages ->
                _uiState.update {
                    it.copy(messages = messages, isLoading = false)
                }
            }
        }
    }

    fun sendMessage(text: String) {
        viewModelScope.launch {
            chatRepository.sendMessage(jobId, text, MessageType.TEXT)
            simulateReply()
        }
    }

    fun sendLocationMessage(lat: Double, lng: Double) {
        viewModelScope.launch {
            chatRepository.sendMessage(
                jobId,
                "📍 Current Location: $lat, $lng",
                MessageType.LOCATION
            )
        }
    }

    fun sendImageMessage(imageUrl: String) {
        viewModelScope.launch {
            chatRepository.sendMessage(jobId, "📷 Image sent", MessageType.IMAGE)
        }
    }

    private fun simulateReply() {
        viewModelScope.launch {
            delay(1000)
            _uiState.update { it.copy(isTyping = true) }
            delay(2000)
            _uiState.update { it.copy(isTyping = false) }

            val replies = listOf(
                "Okay, got it!",
                "Thank you! I'll be ready.",
                "How long will it take?",
                "Please handle carefully.",
                "Great, see you soon!",
                "I am at the gate.",
                "Confirmed. Thank you."
            )

            val reply = ChatMessage(
                id = "msg_reply_${System.currentTimeMillis()}",
                jobId = jobId,
                senderId = "customer_001",
                senderName = "Customer",
                receiverId = "user_001",
                message = replies.random(),
                messageType = MessageType.TEXT,
                isRead = false,
                isDelivered = true,
                timestamp = System.currentTimeMillis()
            )
            chatRepository.sendMessage(jobId, reply.message, reply.messageType)
        }
    }

    fun markAsRead() {
        viewModelScope.launch {
            chatRepository.markMessagesAsRead(jobId)
        }
    }
}