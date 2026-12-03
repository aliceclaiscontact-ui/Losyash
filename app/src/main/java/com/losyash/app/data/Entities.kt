package com.losyash.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wallet")
data class WalletEntity(
    @PrimaryKey val id: Int = 1,
    val balanceKopecks: Long = 0L
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val emoji: String,
    val colorHex: String,
    val savedKopecks: Long = 0L,
    val targetKopecks: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val photoBase64: String? = null
)

@Entity(tableName = "money_operations")
data class MoneyOperationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val kind: String,
    val amountKopecks: Long,
    val goalId: Long? = null,
    val goalName: String? = null,
    val details: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
