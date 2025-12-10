package com.crypto.shop.data.dao

import androidx.room.*
import com.crypto.shop.data.models.UserCrypto
import kotlinx.coroutines.flow.Flow

@Dao
interface UserCryptoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserCrypto(userCrypto: UserCrypto)

    @Query("SELECT * FROM user_cryptocurrencies WHERE username = :username")
    fun getUserCryptos(username: String): Flow<List<UserCrypto>>

    @Query("SELECT * FROM user_cryptocurrencies WHERE username = :username AND cryptoId = :cryptoId")
    suspend fun getUserCrypto(username: String, cryptoId: String): UserCrypto?

    @Update
    suspend fun updateUserCrypto(userCrypto: UserCrypto)

    @Delete
    suspend fun deleteUserCrypto(userCrypto: UserCrypto)
}