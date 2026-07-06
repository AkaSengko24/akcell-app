package com.pab.akcell.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val productName: String,
    val price: Int, // Harga Jual
    val originalPrice: Int = 0, // Harga Modal (untuk hitung keuntungan)
    val phone: String,
    val paymentMethod: String,
    val status: String = "PENDING",
    val date: Long = System.currentTimeMillis()
)
