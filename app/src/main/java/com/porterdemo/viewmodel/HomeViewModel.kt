package com.porterdemo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.porterdemo.model.*
import com.porterdemo.repository.*
import com.porterdemo.utils.DemoDataGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val user: User? = null,
    val todayDeliveries: Int = 0,
    val earnings: Double = 0.0,
    val pendingDeliveries: Int = 0,
    val rating: Float = 0f,
    val isOnDuty: Boolean = false,
    val currentLocation: String = "Bangalore, Karnataka",
    val isLoading: Boolean = true,
    val unreadNotifications: Int = 0,
    val activeJob: DeliveryJob? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val jobRepository: JobRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            userRepository.getUser().collect { user ->
                _uiState.update {
                    it.copy(
                        user = user,
                        rating = user?.rating ?: 0f,
                        isOnDuty = user?.isOnDuty ?: false
                    )
                }
            }
        }

        viewModelScope.launch {
            jobRepository.getActiveJob().collect { job ->
                _uiState.update { it.copy(activeJob = job) }
            }
        }

        viewModelScope.launch {
            notificationRepository.getUnreadCount().collect { count ->
                _uiState.update { it.copy(unreadNotifications = count) }
            }
        }

        viewModelScope.launch {
            val completedCount = jobRepository.getCompletedCount()
            val pendingCount = jobRepository.getPendingCount()
            val totalEarnings = jobRepository.getTotalEarnings()

            _uiState.update {
                it.copy(
                    todayDeliveries = completedCount,
                    pendingDeliveries = pendingCount,
                    earnings = totalEarnings,
                    isLoading = false
                )
            }
        }
    }

    fun toggleDuty() {
        viewModelScope.launch {
            val newStatus = !_uiState.value.isOnDuty
            userRepository.updateDutyStatus(newStatus)
            _uiState.update { it.copy(isOnDuty = newStatus) }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(1000)
            loadHomeData()
        }
    }
}