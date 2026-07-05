package com.porterdemo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.porterdemo.model.Transaction
import com.porterdemo.model.User
import com.porterdemo.repository.TransactionRepository
import com.porterdemo.repository.UserRepository
import com.porterdemo.utils.DemoDataGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WalletUiState(
    val balance: Double = 0.0,
    val todayEarnings: Double = 0.0,
    val weeklyEarnings: Double = 0.0,
    val monthlyEarnings: Double = 0.0,
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true,
    val withdrawSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState: StateFlow<WalletUiState> = _uiState.asStateFlow()

    init {
        loadWalletData()
    }

    private fun loadWalletData() {
        viewModelScope.launch {
            userRepository.getUser().collect { user ->
                _uiState.update {
                    it.copy(balance = user?.walletBalance ?: 0.0)
                }
            }
        }

        viewModelScope.launch {
            transactionRepository.getAllTransactions().collect { transactions ->
                val stats = DemoDataGenerator.generateEarningStats()
                _uiState.update {
                    it.copy(
                        transactions = transactions,
                        todayEarnings = stats.todayEarnings,
                        weeklyEarnings = stats.weeklyEarnings,
                        monthlyEarnings = stats.monthlyEarnings,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun withdraw(amount: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(1500)
            val result = transactionRepository.withdraw(amount)
            result.onSuccess {
                val newBalance = _uiState.value.balance - amount
                userRepository.updateWalletBalance(newBalance)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        balance = newBalance,
                        withdrawSuccess = true
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isLoading = false, error = error.message)
                }
            }
        }
    }

    fun clearWithdrawSuccess() {
        _uiState.update { it.copy(withdrawSuccess = false) }
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(1000)
            loadWalletData()
        }
    }
}