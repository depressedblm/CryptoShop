package com.crypto.shop.data.dao

import androidx.room.*
import com.crypto.shop.data.models.Cryptocurrency
import kotlinx.coroutines.flow.Flow

@Dao
interface CryptocurrencyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrypto(crypto: Cryptocurrency)

    @Query("SELECT * FROM cryptocurrencies")
    fun getAllCryptos(): Flow<List<Cryptocurrency>>

    @Query("SELECT * FROM cryptocurrencies WHERE id = :id")
    suspend fun getCryptoById(id: String): Cryptocurrency?

    @Update
    suspend fun updateCrypto(crypto: Cryptocurrency)
}