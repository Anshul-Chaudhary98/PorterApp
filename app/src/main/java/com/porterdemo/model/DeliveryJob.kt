package com.porterdemo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "delivery_jobs")
data class DeliveryJob(
    @PrimaryKey
    val id: String,
    val jobNumber: String,
    val status: JobStatus = JobStatus.AVAILABLE,
    val pickupContactName: String,
    val pickupPhone: String,
    val pickupAddress: String,
    val pickupLat: Double,
    val pickupLng: Double,
    val pickupLandmark: String = "",
    val dropContactName: String,
    val dropPhone: String,
    val dropAddress: String,
    val dropLat: Double,
    val dropLng: Double,
    val dropLandmark: String = "",
    val distanceKm: Double,
    val estimatedMinutes: Int,
    val deliveryPrice: Double,
    val packageType: PackageType,
    val vehicleType: VehicleType,
    val packageWeight: Double,
    val packageSize: PackageSize,
    val packageCategory: String,
    val isFragile: Boolean = false,
    val customerRating: Float,
    val customerName: String,
    val customerImageUrl: String = "",
    val instructions: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val acceptedAt: Long? = null,
    val pickedUpAt: Long? = null,
    val deliveredAt: Long? = null,
    val qrCode: String = "",
    val paymentMethod: String = "Cash",
    val isPrepaid: Boolean = false
)

enum class JobStatus {
    AVAILABLE,
    ACCEPTED,
    PICKED_UP,
    IN_TRANSIT,
    DELIVERED,
    CANCELLED,
    FAILED
}

enum class PackageType {
    DOCUMENT,
    PARCEL,
    FOOD,
    MEDICINE,
    ELECTRONICS,
    FURNITURE,
    CLOTHING,
    OTHER
}

enum class VehicleType {
    BIKE,
    AUTO,
    CAR,
    MINI_TRUCK,
    TRUCK
}

enum class PackageSize {
    SMALL,
    MEDIUM,
    LARGE,
    EXTRA_LARGE
}