package com.crypto.shop.data.models

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "cryptocurrencies")
data class Cryptocurrency(
    @PrimaryKey val id: String,
    val name: String,
    val symbol: String,
    var price: Double,
    val icon: String = ""
) : Parcelable