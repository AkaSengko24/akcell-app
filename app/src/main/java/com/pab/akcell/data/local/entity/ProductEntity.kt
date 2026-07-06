package com.pab.akcell.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val price: Int, // Harga Jual
    val originalPrice: Int = 0, // Harga Modal
    val category: String = "Lainnya",
    val provider: String = ""
)
