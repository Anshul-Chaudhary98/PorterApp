package com.porterdemo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.porterdemo.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val jobRepository: JobRepository,
    private val transactionRepository: TransactionRepository,
    private val notificationRepository: NotificationRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    val isDarkMode = userRepository.isDarkMode
    val isLoggedIn = userRepository.isLoggedIn
    val isOnboardingDone = userRepository.isOnboardingDone
    val isDemoDataSeeded = userRepository.isDemoDataSeeded

    fun toggleDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            userRepository.setDarkMode(isDark)
        }
    }

    fun seedDemoData() {
        viewModelScope.launch {
            try {
                userRepository.seedDemoUser()
                jobRepository.seedDemoJobs()
                transactionRepository.seedDemoTransactions()
                notificationRepository.seedDemoNotifications()

                // Seed chat messages for first few jobs
                val jobs = jobRepository.getAllJobs().first()
                jobs.take(5).forEach { job ->
                    chatRepository.seedDemoMessages(job.id)
                }

                userRepository.setDemoDataSeeded(true)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}