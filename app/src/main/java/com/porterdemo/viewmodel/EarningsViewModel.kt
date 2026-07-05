package com.porterdemo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.porterdemo.model.EarningStats
import com.porterdemo.repository.JobRepository
import com.porterdemo.utils.DemoDataGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EarningsUiState(
    val stats: EarningStats = EarningStats(),
    val isLoading: Boolean = true,
    val selectedPeriod: Int = 0
)

@HiltViewModel
class EarningsViewModel @Inject constructor(
    private val jobRepository: JobRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EarningsUiState())
    val uiState: StateFlow<EarningsUiState> = _uiState.asStateFlow()

    init {
        loadEarnings()
    }

    private fun loadEarnings() {
        viewModelScope.launch {
            delay(500)
            val stats = DemoDataGenerator.generateEarningStats()
            _uiState.update {
                it.copy(stats = stats, isLoading = false)
            }
        }
    }

    fun setPeriod(period: Int) {
        _uiState.update { it.copy(selectedPeriod = period) }
    }
}