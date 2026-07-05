package com.porterdemo.database

import androidx.room.*
import com.porterdemo.model.DeliveryJob
import com.porterdemo.model.JobStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface DeliveryJobDao {

    @Query("SELECT * FROM delivery_jobs ORDER BY createdAt DESC")
    fun getAllJobs(): Flow<List<DeliveryJob>>

    @Query("SELECT * FROM delivery_jobs WHERE status = 'AVAILABLE' ORDER BY createdAt DESC")
    fun getAvailableJobs(): Flow<List<DeliveryJob>>

    @Query("SELECT * FROM delivery_jobs WHERE status = :status ORDER BY createdAt DESC")
    fun getJobsByStatus(status: String): Flow<List<DeliveryJob>>

    @Query("SELECT * FROM delivery_jobs WHERE status IN ('ACCEPTED','PICKED_UP','IN_TRANSIT') LIMIT 1")
    fun getActiveJob(): Flow<DeliveryJob?>

    @Query("SELECT * FROM delivery_jobs WHERE id = :jobId LIMIT 1")
    fun getJobById(jobId: String): Flow<DeliveryJob?>

    @Query("SELECT * FROM delivery_jobs WHERE id = :jobId LIMIT 1")
    suspend fun getJobByIdOnce(jobId: String): DeliveryJob?

    @Query("SELECT * FROM delivery_jobs WHERE status = 'DELIVERED' ORDER BY deliveredAt DESC")
    fun getCompletedJobs(): Flow<List<DeliveryJob>>

    @Query("SELECT * FROM delivery_jobs WHERE status = 'CANCELLED' ORDER BY createdAt DESC")
    fun getCancelledJobs(): Flow<List<DeliveryJob>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJob(job: DeliveryJob)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<DeliveryJob>)

    @Update
    suspend fun updateJob(job: DeliveryJob)

    @Query("UPDATE delivery_jobs SET status = :status WHERE id = :jobId")
    suspend fun updateJobStatus(jobId: String, status: String)

    @Query("DELETE FROM delivery_jobs WHERE id = :jobId")
    suspend fun deleteJob(jobId: String)

    @Query("SELECT COUNT(*) FROM delivery_jobs WHERE status = 'DELIVERED'")
    suspend fun getCompletedCount(): Int

    @Query("SELECT COUNT(*) FROM delivery_jobs WHERE status IN ('ACCEPTED','PICKED_UP','IN_TRANSIT')")
    suspend fun getPendingCount(): Int

    @Query("SELECT SUM(deliveryPrice) FROM delivery_jobs WHERE status = 'DELIVERED'")
    suspend fun getTotalEarnings(): Double?
}