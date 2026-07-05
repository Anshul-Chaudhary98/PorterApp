package com.porterdemo.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.porterdemo.model.DeliveryJob
import com.porterdemo.model.JobStatus
import com.porterdemo.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JobDetailsUiState(
    val job: DeliveryJob? = null,
    val isLoading: Boolean = true,
    val isActionLoading: Boolean = false,
    val error: String? = null,
    val isPickedUp: Boolean = false,
    val isDelivered: Boolean = false
)

@HiltViewModel
class JobDetailsViewModel @Inject constructor(
    private val jobRepository: JobRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val jobId: String = savedStateHandle["jobId"] ?: ""

    private val _uiState = MutableStateFlow(JobDetailsUiState())
    val uiState: StateFlow<JobDetailsUiState> = _uiState.asStateFlow()

    init {
        loadJob()
    }

    private fun loadJob() {
        viewModelScope.launch {
            jobRepository.getJobById(jobId).collect { job ->
                _uiState.update {
                    it.copy(
                        job = job,
                        isLoading = false,
                        isPickedUp = job?.status == JobStatus.PICKED_UP || job?.status == JobStatus.IN_TRANSIT,
                        isDelivered = job?.status == JobStatus.DELIVERED
                    )
                }
            }
        }
    }

    fun markPickedUp() {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true) }
            delay(1000)
            val result = jobRepository.markPickedUp(jobId)
            result.onSuccess {
                _uiState.update {
                    it.copy(isActionLoading = false, isPickedUp = true)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isActionLoading = false, error = error.message)
                }
            }
        }
    }

    fun markDelivered() {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true) }
            delay(1000)
            val result = jobRepository.markDelivered(jobId)
            result.onSuccess {
                _uiState.update {
                    it.copy(isActionLoading = false, isDelivered = true)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isActionLoading = false, error = error.message)
                }
            }
        }
    }

    fun cancelJob() {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true) }
            delay(500)
            jobRepository.cancelJob(jobId)
            _uiState.update { it.copy(isActionLoading = false) }
        }
    }
}