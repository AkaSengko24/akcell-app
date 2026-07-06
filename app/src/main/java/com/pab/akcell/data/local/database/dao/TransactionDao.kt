package com.pab.akcell.data.local.database.dao

import androidx.room.*
import com.pab.akcell.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

// 🔥 Data class untuk menampung hasil JOIN
data class TransactionWithUser(
    val id: Int,
    val userId: Int,
    val username: String?,
    val productName: String,
    val price: Int,
    val originalPrice: Int, // Tambahkan ini
    val phone: String,
    val paymentMethod: String,
    val status: String,
    val date: Long
)

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): TransactionEntity?

    // 🔥 Query JOIN dengan kolom originalPrice
    @Query("""
        SELECT t.id, t.userId, u.username, t.productName, t.price, t.originalPrice, t.phone, t.paymentMethod, t.status, t.date 
        FROM transactions t 
        LEFT JOIN users u ON t.userId = u.id 
        ORDER BY t.date DESC
    """)
    fun getAllWithUserFlow(): Flow<List<TransactionWithUser>>

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllFlow(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions")
    suspend fun getAll(): List<TransactionEntity>
}
