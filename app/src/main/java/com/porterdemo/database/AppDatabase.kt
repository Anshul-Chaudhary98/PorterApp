package com.porterdemo.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.porterdemo.model.*

@Database(
    entities = [
        User::class,
        DeliveryJob::class,
        Transaction::class,
        AppNotification::class,
        ChatMessage::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun deliveryJobDao(): DeliveryJobDao
    abstract fun transactionDao(): TransactionDao
    abstract fun notificationDao(): NotificationDao
    abstract fun chatMessageDao(): ChatMessageDao
}