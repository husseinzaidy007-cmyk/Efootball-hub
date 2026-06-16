package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.NumberFormat
import java.util.Locale

@Entity(tableName = "marketplace_accounts")
data class MarketplaceAccount(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sellerName: String,
    val sellerContact: String, // WhatsApp number or handle
    val accountLevel: Int,
    val squadStrength: Int,
    val epicPlayersCount: Int,
    val platform: String, // Android, iOS, or Both
    val description: String,
    val sellerAmount: Double,
    val adminTax: Double = 6000.0, // Admin constant tax 6,000 TSh
    val displayedPrice: Double, // Calculated as sellerAmount + adminTax
    val isPublished: Boolean = false, // Must be reviewed by admin unless admin posted it
    val isSold: Boolean = false,
    val appliedAt: Long = System.currentTimeMillis(),
    val screenshotName: String = "ic_launcher_foreground" // Representing local visual asset placeholder/avatar
) {
    fun formatPrice(): String {
        return try {
            val formatter = NumberFormat.getNumberInstance(Locale.US)
            "${formatter.format(displayedPrice.toLong())} TSh"
        } catch (e: Exception) {
            "${displayedPrice.toLong()} TSh"
        }
    }

    fun formatSellerAmount(): String {
        return try {
            val formatter = NumberFormat.getNumberInstance(Locale.US)
            "${formatter.format(sellerAmount.toLong())} TSh"
        } catch (e: Exception) {
            "${sellerAmount.toLong()} TSh"
        }
    }
}
