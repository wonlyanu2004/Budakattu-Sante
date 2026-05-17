package com.example.budakattu_sante

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true)
    val saleId: Int = 0,
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val totalPrice: Int,
    val timestamp: Long = System.currentTimeMillis()
)
