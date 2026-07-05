package com.porterdemo.database

import androidx.room.*
import com.porterdemo.model.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentTransactions(limit: Int = 10): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY createdAt DESC")
    fun getTransactionsByType(type: String): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<Transaction>)

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'CREDIT' OR type = 'BONUS'")
    suspend fun getTotalCredits(): Double?

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'DEBIT' OR type = 'WITHDRAWAL'")
    suspend fun getTotalDebits(): Double?

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}