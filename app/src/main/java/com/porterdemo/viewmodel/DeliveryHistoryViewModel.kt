package com.porterdemo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.porterdemo.model.DeliveryJob
import com.porterdemo.repository.JobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DeliveryHistoryUiState(
    val completedJobs: List<DeliveryJob> = emptyList(),
    val cancelledJobs: List<DeliveryJob> = emptyList(),
    val isLoading: Boolean = true,
    val selectedTab: Int = 0,
    val searchQuery: String = ""
)

@HiltViewModel
class DeliveryHistoryViewModel @Inject constructor(
    private val jobRepository: JobRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeliveryHistoryUiState())
    val uiState: StateFlow<DeliveryHistoryUiState> = _uiState.asStateFlow()

    init {
        loadHistory()
    }

    private fun loadHistory() {
        viewModelScope.launch {
            jobRepository.getCompletedJobs().collect { jobs ->
                _uiState.update {
                    it.copy(completedJobs = jobs, isLoading = false)
                }
            }
        }
        viewModelScope.launch {
            jobRepository.getCancelledJobs().collect { jobs ->
                _uiState.update { it.copy(cancelledJobs = jobs) }
            }
        }
    }

    fun setTab(tab: Int) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun search(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }
}