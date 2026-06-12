package com.pab.akcell.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topup")
data class TopUpEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val amount: Int,
    val method: String,
    val proof: String?,
    val status: String = "PENDING",
    val date: Long = System.currentTimeMillis()
)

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