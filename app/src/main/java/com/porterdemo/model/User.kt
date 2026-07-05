package com.porterdemo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val id: String = "user_001",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val profileImageUrl: String = "",
    val vehicleType: String = "",
    val vehicleNumber: String = "",
    val licenseNumber: String = "",
    val rating: Float = 4.8f,
    val totalDeliveries: Int = 0,
    val isOnDuty: Boolean = false,
    val walletBalance: Double = 0.0,
    val city: String = "",
    val state: String = "",
    val isVerified: Boolean = false,
    val joinedDate: Long = System.currentTimeMillis(),
    val fcmToken: String = ""
)