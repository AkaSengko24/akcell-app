package com.pab.akcell.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pab.akcell.data.local.entity.ProductEntity

@Dao
interface ProductDao {

    // INSERT
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: ProductEntity)

    // GET ALL
    @Query("SELECT * FROM products")
    suspend fun getAll(): List<ProductEntity>

    // DELETE
    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Int)

    // UPDATE
    @Update
    suspend fun update(product: ProductEntity)

    @Query("UPDATE products SET name = :name, price = :price, category = :category, provider = :provider WHERE id = :id")
    suspend fun update(id: Int, name: String, price: Int, category: String, provider: String)
}