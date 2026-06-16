package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale

@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String,
    val username: String,
    val email: String,
    val whatsappNumber: String,
    val isVerified: Boolean = false,
    val isAdmin: Boolean = false,
    val walletBalanceTsh: Double = 0.0,
    val joinedAt: Long = System.currentTimeMillis()
) {
    fun formatBalance(): String {
        return try {
            val formatter = NumberFormat.getNumberInstance(Locale.US)
            "${formatter.format(walletBalanceTsh.toLong())} TSh"
        } catch (e: Exception) {
            "${walletBalanceTsh.toLong()} TSh"
        }
    }
}
