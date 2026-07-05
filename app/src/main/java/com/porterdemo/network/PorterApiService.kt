package com.porterdemo.network

import com.porterdemo.model.*
import retrofit2.Response
import retrofit2.http.*

interface PorterApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: OtpRequest): Response<OtpResponse>

    @GET("jobs")
    suspend fun getJobs(): Response<List<DeliveryJob>>

    @POST("jobs/{jobId}/accept")
    suspend fun acceptJob(@Path("jobId") jobId: String): Response<DeliveryJob>

    @POST("jobs/{jobId}/pickup")
    suspend fun markPickedUp(@Path("jobId") jobId: String): Response<DeliveryJob>

    @POST("jobs/{jobId}/deliver")
    suspend fun markDelivered(@Path("jobId") jobId: String): Response<DeliveryJob>

    @GET("wallet/balance")
    suspend fun getWalletBalance(): Response<WalletResponse>

    @GET("transactions")
    suspend fun getTransactions(): Response<List<Transaction>>

    @GET("notifications")
    suspend fun getNotifications(): Response<List<AppNotification>>
}

data class LoginRequest(
    val phone: String,
    val countryCode: String = "+91"
)

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val otpSent: Boolean = true
)

data class OtpRequest(
    val phone: String,
    val otp: String
)

data class OtpResponse(
    val success: Boolean,
    val token: String,
    val user: User?
)

data class WalletResponse(
    val balance: Double,
    val todayEarnings: Double,
    val weeklyEarnings: Double,
    val monthlyEarnings: Double
)