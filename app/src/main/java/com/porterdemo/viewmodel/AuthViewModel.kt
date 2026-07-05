package com.porterdemo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.porterdemo.model.User
import com.porterdemo.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isOtpSent: Boolean = false,
    val isOtpVerified: Boolean = false,
    val isProfileCreated: Boolean = false,
    val error: String? = null,
    val phone: String = "",
    val otp: String = "",
    val name: String = "",
    val email: String = "",
    val vehicleType: String = "",
    val vehicleNumber: String = ""
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun sendOtp(phone: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, phone = phone) }
            delay(1500) // Simulate API call
            _uiState.update { it.copy(isLoading = false, isOtpSent = true) }
        }
    }

    fun verifyOtp(otp: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, otp = otp) }
            delay(1500) // Simulate API call

            // DEMO MODE: Accept ANY 6-digit OTP
            if (otp.length == 6 && otp.all { it.isDigit() }) {
                userRepository.setLoggedIn(true)
                userRepository.setUserPhone(_uiState.value.phone)
                userRepository.seedDemoUser()
                _uiState.update { it.copy(isLoading = false, isOtpVerified = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Please enter a valid 6-digit OTP"
                    )
                }
            }
        }
    }

    fun createProfile(name: String, email: String, vehicleType: String, vehicleNumber: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            delay(1000)

            val user = User(
                id = "user_001",
                name = name,
                phone = _uiState.value.phone,
                email = email,
                vehicleType = vehicleType,
                vehicleNumber = vehicleNumber,
                rating = 4.8f,
                isVerified = true
            )
            userRepository.saveUser(user)
            userRepository.setUserName(name)
            userRepository.setLoggedIn(true)

            _uiState.update { it.copy(isLoading = false, isProfileCreated = true) }
        }
    }

    fun resendOtp() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            delay(1500)
            _uiState.update { it.copy(isLoading = false, error = null) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun setOnboardingDone() {
        viewModelScope.launch {
            userRepository.setOnboardingDone(true)
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
        }
    }
}