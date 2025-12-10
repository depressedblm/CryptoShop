package com.crypto.shop.data.models

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "users")
data class User(
    @PrimaryKey val username: String,
    val password: String,
    val balance: Double = 10000000.0
) : Parcelable