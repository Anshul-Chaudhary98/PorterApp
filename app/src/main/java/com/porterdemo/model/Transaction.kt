package com.porterdemo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey
    val id: String,
    val type: TransactionType,
    val amount: Double,
    val description: String,
    val jobId: String? = null,
    val jobNumber: String? = null,
    val status: TransactionStatus = TransactionStatus.COMPLETED,
    val paymentMethod: String = "Cash",
    val createdAt: Long = System.currentTimeMillis(),
    val referenceNumber: String = ""
)

enum class TransactionType {
    CREDIT,
    DEBIT,
    WITHDRAWAL,
    BONUS,
    PENALTY,
    REFUND
}

enum class TransactionStatus {
    PENDING,
    COMPLETED,
    FAILED,
    REVERSED
}