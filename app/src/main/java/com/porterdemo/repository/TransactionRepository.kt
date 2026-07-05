package com.porterdemo.repository

import com.porterdemo.database.TransactionDao
import com.porterdemo.model.Transaction
import com.porterdemo.model.TransactionType
import com.porterdemo.utils.DemoDataGenerator
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao
) {
    fun getAllTransactions(): Flow<List<Transaction>> = transactionDao.getAllTransactions()

    fun getRecentTransactions(limit: Int = 10): Flow<List<Transaction>> =
        transactionDao.getRecentTransactions(limit)

    suspend fun addTransaction(transaction: Transaction) =
        transactionDao.insertTransaction(transaction)

    suspend fun seedDemoTransactions() {
        val transactions = DemoDataGenerator.generateTransactions(30)
        transactionDao.insertTransactions(transactions)
    }

    suspend fun withdraw(amount: Double): Result<Transaction> {
        return try {
            val transaction = Transaction(
                id = "txn_${UUID.randomUUID().toString().take(8)}",
                type = TransactionType.WITHDRAWAL,
                amount = amount,
                description = "Wallet Withdrawal",
                status = com.porterdemo.model.TransactionStatus.COMPLETED,
                paymentMethod = "Bank Transfer",
                referenceNumber = "WDR${System.currentTimeMillis().toString().takeLast(8)}"
            )
            transactionDao.insertTransaction(transaction)
            Result.success(transaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTotalCredits(): Double = transactionDao.getTotalCredits() ?: 0.0
    suspend fun getTotalDebits(): Double = transactionDao.getTotalDebits() ?: 0.0
}