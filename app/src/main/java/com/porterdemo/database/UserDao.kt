package com.porterdemo.database

import androidx.room.*
import com.porterdemo.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE id = 'user_001' LIMIT 1")
    fun getUser(): Flow<User?>

    @Query("SELECT * FROM users WHERE id = 'user_001' LIMIT 1")
    suspend fun getUserOnce(): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET isOnDuty = :isOnDuty WHERE id = 'user_001'")
    suspend fun updateDutyStatus(isOnDuty: Boolean)

    @Query("UPDATE users SET walletBalance = :balance WHERE id = 'user_001'")
    suspend fun updateWalletBalance(balance: Double)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}