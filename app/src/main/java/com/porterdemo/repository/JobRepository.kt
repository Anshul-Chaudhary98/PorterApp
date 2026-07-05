package com.porterdemo.repository

import com.porterdemo.database.DeliveryJobDao
import com.porterdemo.model.DeliveryJob
import com.porterdemo.model.JobStatus
import com.porterdemo.utils.DemoDataGenerator
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JobRepository @Inject constructor(
    private val jobDao: DeliveryJobDao
) {
    fun getAllJobs(): Flow<List<DeliveryJob>> = jobDao.getAllJobs()

    fun getAvailableJobs(): Flow<List<DeliveryJob>> = jobDao.getAvailableJobs()

    fun getActiveJob(): Flow<DeliveryJob?> = jobDao.getActiveJob()

    fun getJobById(jobId: String): Flow<DeliveryJob?> = jobDao.getJobById(jobId)

    fun getCompletedJobs(): Flow<List<DeliveryJob>> = jobDao.getCompletedJobs()

    fun getCancelledJobs(): Flow<List<DeliveryJob>> = jobDao.getCancelledJobs()

    suspend fun acceptJob(job: DeliveryJob): Result<DeliveryJob> {
        return try {
            val updated = job.copy(
                status = JobStatus.ACCEPTED,
                acceptedAt = System.currentTimeMillis()
            )
            jobDao.updateJob(updated)
            Result.success(updated)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markPickedUp(jobId: String): Result<Unit> {
        return try {
            val job = jobDao.getJobByIdOnce(jobId)
                ?: return Result.failure(Exception("Job not found"))
            jobDao.updateJob(
                job.copy(
                    status = JobStatus.PICKED_UP,
                    pickedUpAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun markDelivered(jobId: String): Result<Unit> {
        return try {
            val job = jobDao.getJobByIdOnce(jobId)
                ?: return Result.failure(Exception("Job not found"))
            jobDao.updateJob(
                job.copy(
                    status = JobStatus.DELIVERED,
                    deliveredAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun cancelJob(jobId: String): Result<Unit> {
        return try {
            jobDao.updateJobStatus(jobId, JobStatus.CANCELLED.name)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun seedDemoJobs() {
        val jobs = DemoDataGenerator.generateJobs(50)
        jobDao.insertJobs(jobs)
    }

    suspend fun getTotalEarnings(): Double = jobDao.getTotalEarnings() ?: 0.0
    suspend fun getCompletedCount(): Int = jobDao.getCompletedCount()
    suspend fun getPendingCount(): Int = jobDao.getPendingCount()
}