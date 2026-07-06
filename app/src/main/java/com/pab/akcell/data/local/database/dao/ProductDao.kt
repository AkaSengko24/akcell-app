package com.pab.akcell.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pab.akcell.data.local.entity.ProductEntity

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    @Query("SELECT * FROM products")
    suspend fun getAll(): List<ProductEntity>

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Update
    suspend fun update(product: ProductEntity)

    // Ubah nama menjadi updateProductFields untuk menghindari konflik dengan @Update bawaan
    @Query("UPDATE products SET name = :name, price = :price, originalPrice = :originalPrice, category = :category, provider = :provider WHERE id = :id")
    suspend fun updateProductFields(id: Int, name: String, price: Int, originalPrice: Int, category: String, provider: String)
}
