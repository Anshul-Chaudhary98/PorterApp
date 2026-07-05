package com.porterdemo.repository

import com.porterdemo.database.UserDao
import com.porterdemo.datastore.UserPreferences
import com.porterdemo.model.User
import com.porterdemo.utils.DemoDataGenerator
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) {
    fun getUser(): Flow<User?> = userDao.getUser()

    suspend fun getUserOnce(): User? = userDao.getUserOnce()

    suspend fun saveUser(user: User) = userDao.insertUser(user)

    suspend fun updateUser(user: User) = userDao.updateUser(user)

    suspend fun updateDutyStatus(isOnDuty: Boolean) {
        userDao.updateDutyStatus(isOnDuty)
        userPreferences.setOnDuty(isOnDuty)
    }

    suspend fun updateWalletBalance(balance: Double) =
        userDao.updateWalletBalance(balance)

    suspend fun seedDemoUser() {
        val existing = userDao.getUserOnce()
        if (existing == null) {
            userDao.insertUser(DemoDataGenerator.generateDemoUser())
        }
    }

    suspend fun logout() {
        userDao.deleteAll()
        userPreferences.clearAll()
    }

    val isLoggedIn: Flow<Boolean> = userPreferences.isLoggedIn
    val isOnboardingDone: Flow<Boolean> = userPreferences.isOnboardingDone
    val isDarkMode: Flow<Boolean> = userPreferences.isDarkMode
    val isOnDuty: Flow<Boolean> = userPreferences.isOnDuty
    val isDemoDataSeeded: Flow<Boolean> = userPreferences.isDemoDataSeeded

    suspend fun setLoggedIn(loggedIn: Boolean) = userPreferences.setLoggedIn(loggedIn)
    suspend fun setOnboardingDone(done: Boolean) = userPreferences.setOnboardingDone(done)
    suspend fun setDarkMode(dark: Boolean) = userPreferences.setDarkMode(dark)
    suspend fun setDemoDataSeeded(seeded: Boolean) = userPreferences.setDemoDataSeeded(seeded)
    suspend fun setUserPhone(phone: String) = userPreferences.setUserPhone(phone)
    suspend fun setUserName(name: String) = userPreferences.setUserName(name)
}