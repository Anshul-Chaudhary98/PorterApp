package com.porterdemo.viewmodel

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

data class JobsUiState(
    val availableJobs: List<DeliveryJob> = emptyList(),
    val activeJobs: List<DeliveryJob> = emptyList(),
    val isLoading: Boolean = true,
    val selectedTab: Int = 0,
    val error: String? = null,
    val acceptedJobId: String? = null
)

@HiltViewModel
class JobsViewModel @Inject constructor(
    private val jobRepository: JobRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(JobsUiState())
    val uiState: StateFlow<JobsUiState> = _uiState.asStateFlow()

    init {
        loadJobs()
    }

    private fun loadJobs() {
        viewModelScope.launch {
            jobRepository.getAvailableJobs().collect { jobs ->
                _uiState.update {
                    it.copy(availableJobs = jobs, isLoading = false)
                }
            }
        }

        viewModelScope.launch {
            jobRepository.getAllJobs().collect { jobs ->
                val active = jobs.filter {
                    it.status in listOf(
                        JobStatus.ACCEPTED,
                        JobStatus.PICKED_UP,
                        JobStatus.IN_TRANSIT
                    )
                }
                _uiState.update { it.copy(activeJobs = active) }
            }
        }
    }

    fun acceptJob(job: DeliveryJob) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(800)
            val result = jobRepository.acceptJob(job)
            result.onSuccess { updatedJob ->
                _uiState.update {
                    it.copy(isLoading = false, acceptedJobId = updatedJob.id)
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, error = error.message)
                }
            }
        }
    }

    fun clearAcceptedJob() {
        _uiState.update { it.copy(acceptedJobId = null) }
    }

    fun setTab(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun refreshJobs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(1000)
            loadJobs()
        }
    }
}