package com.pab.akcell.data.local.database.dao

import androidx.room.*
import com.pab.akcell.data.local.entity.TopUpEntity
import kotlinx.coroutines.flow.Flow

// 🔥 DATA CLASS JOIN USER
data class TopUpWithUser(
    val id: Int,
    val userId: Int,
    val username: String,
    val amount: Int,
    val method: String,
    val proof: String?,
    val status: String,
    val date: Long
)

@Dao
interface TopUpDao {

    // 🔥 INSERT REQUEST TOP UP - Sekarang mengembalikan Long (ID)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(topUp: TopUpEntity): Long

    // 🔥 GET SEMUA (OPTIONAL)
    @Query("SELECT * FROM topup ORDER BY date DESC")
    fun getAllTopUp(): Flow<List<TopUpEntity>>

    // 🔥 GET BY USER
    @Query("SELECT * FROM topup WHERE userId = :userId ORDER BY date DESC")
    fun getTopUpByUser(userId: Int): Flow<List<TopUpEntity>>

    // 🔥 UPDATE STATUS
    @Query("UPDATE topup SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Int, status: String)

    // 🔥 GET DETAIL
    @Query("SELECT * FROM topup WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): TopUpEntity?

    @Query("""
        SELECT t.id, t.userId, u.username, t.amount, t.method, t.proof, t.status, t.date
        FROM topup t
        INNER JOIN users u ON t.userId = u.id
        WHERE t.id = :id
        LIMIT 1
    """)
    suspend fun getTopUpWithUserById(id: Int): TopUpWithUser?

    @Query("""
        SELECT t.id, t.userId, u.username, t.amount, t.method, t.proof, t.status, t.date
        FROM topup t
        INNER JOIN users u ON t.userId = u.id
        WHERE t.status = 'PENDING'
        ORDER BY t.date DESC
    """)
    fun getPendingTopUpWithUser(): Flow<List<TopUpWithUser>>

    @Query("""
        SELECT t.id, t.userId, u.username, t.amount, t.method, t.proof, t.status, t.date
        FROM topup t
        INNER JOIN users u ON t.userId = u.id
        WHERE t.status != 'PENDING'
        ORDER BY t.date DESC
    """)
    fun getHistoryTopUpWithUser(): Flow<List<TopUpWithUser>>
}
