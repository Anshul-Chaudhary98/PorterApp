package com.porterdemo.repository

import com.porterdemo.database.NotificationDao
import com.porterdemo.model.AppNotification
import com.porterdemo.utils.DemoDataGenerator
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val notificationDao: NotificationDao
) {
    fun getAllNotifications(): Flow<List<AppNotification>> =
        notificationDao.getAllNotifications()

    fun getUnreadCount(): Flow<Int> = notificationDao.getUnreadCount()

    suspend fun markAsRead(id: String) = notificationDao.markAsRead(id)

    suspend fun markAllAsRead() = notificationDao.markAllAsRead()

    suspend fun seedDemoNotifications() {
        val notifications = DemoDataGenerator.generateNotifications(20)
        notificationDao.insertNotifications(notifications)
    }
}