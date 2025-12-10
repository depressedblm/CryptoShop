    package com.crypto.shop.data.models

    import android.os.Parcelable
    import androidx.room.Entity
    import androidx.room.PrimaryKey
    import kotlinx.android.parcel.Parcelize

    @Parcelize
    @Entity(tableName = "user_cryptocurrencies", primaryKeys = ["username", "cryptoId"])
    data class UserCrypto(
        val username: String,
        val cryptoId: String,
        var amount: Double
    ) : Parcelable