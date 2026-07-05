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

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val isDarkMode = userRepository.isDarkMode

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            userRepository.getUser().collect { user ->
                _uiState.update {
                    it.copy(user = user, isLoading = false)
                }
            }
        }
    }

    fun updateProfile(name: String, email: String, vehicleType: String, vehicleNumber: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(1000)
            val currentUser = _uiState.value.user ?: return@launch
            val updated = currentUser.copy(
                name = name,
                email = email,
                vehicleType = vehicleType,
                vehicleNumber = vehicleNumber
            )
            userRepository.updateUser(updated)
            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }

    fun toggleDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            userRepository.setDarkMode(isDark)
        }
    }

    fun logout() {
        viewModelScope.launch {
            userRepository.logout()
        }
    }

    fun clearSaved() {
        _uiState.update { it.copy(isSaved = false) }
    }
}