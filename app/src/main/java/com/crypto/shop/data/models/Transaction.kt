package com.crypto.shop.data.models

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.android.parcel.Parcelize
import java.util.Date

@Parcelize
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val type: String,
    val cryptocurrency: String,
    val amount: Double,
    val price: Double,
    val total: Double,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable