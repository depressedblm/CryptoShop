package com.crypto.shop.data.dao

import androidx.room.*
import com.crypto.shop.data.models.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    suspend fun insertTransaction(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE username = :username ORDER BY timestamp DESC")
    fun getUserTransactions(username: String): Flow<List<Transaction>>
}