package com.losyash.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LosyashDao {
    @Query("SELECT * FROM wallet WHERE id = 1 LIMIT 1")
    fun observeWallet(): Flow<WalletEntity?>

    @Query("SELECT * FROM wallet WHERE id = 1 LIMIT 1")
    suspend fun getWallet(): WalletEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putWallet(wallet: WalletEntity)

    @Query("SELECT * FROM goals ORDER BY createdAt DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals ORDER BY createdAt DESC")
    suspend fun getGoals(): List<GoalEntity>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    suspend fun getGoal(id: Long): GoalEntity?

    @Insert
    suspend fun insertGoal(goal: GoalEntity): Long

    @Insert
    suspend fun insertGoals(goals: List<GoalEntity>)

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteGoal(id: Long)

    @Query("SELECT COALESCE(SUM(savedKopecks), 0) FROM goals")
    suspend fun getAllocatedKopecks(): Long

    @Query("SELECT * FROM money_operations ORDER BY createdAt DESC")
    fun observeOperations(): Flow<List<MoneyOperationEntity>>

    @Query("SELECT * FROM money_operations ORDER BY createdAt DESC")
    suspend fun getOperations(): List<MoneyOperationEntity>

    @Insert
    suspend fun insertOperation(operation: MoneyOperationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOperations(operations: List<MoneyOperationEntity>)

    @Query("DELETE FROM money_operations")
    suspend fun clearOperations()

    @Query("DELETE FROM goals")
    suspend fun clearGoals()
}
