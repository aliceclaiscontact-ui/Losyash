package com.losyash.app.data

import androidx.room.withTransaction
import com.losyash.app.domain.MoneyEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class LosyashRepository(private val db: LosyashDatabase) {
    private val dao = db.dao()

    val wallet: Flow<WalletEntity?> = dao.observeWallet()
    val goals: Flow<List<GoalEntity>> = dao.observeGoals()
    val operations: Flow<List<MoneyOperationEntity>> = dao.observeOperations()

    val snapshot: Flow<RepositorySnapshot> = combine(wallet, goals, operations) { w, g, o ->
        RepositorySnapshot(w ?: WalletEntity(), g, o)
    }

    suspend fun initialize() {
        db.withTransaction {
            if (dao.getWallet() == null) dao.putWallet(WalletEntity())
        }
    }

    suspend fun createGoal(name: String, emoji: String, colorHex: String, targetKopecks: Long, photoBase64: String? = null) {
        require(name.isNotBlank()) { "Укажи название копилки" }
        MoneyEngine.requirePositive(targetKopecks)
        dao.insertGoal(
            GoalEntity(
                name = name.trim(), emoji = emoji.ifBlank { "🎯" },
                colorHex = colorHex, targetKopecks = targetKopecks, photoBase64 = photoBase64
            )
        )
    }

    suspend fun updateGoal(id: Long, name: String, emoji: String, colorHex: String, targetKopecks: Long, photoBase64: String? = null) {
        require(name.isNotBlank()) { "Укажи название копилки" }
        MoneyEngine.requirePositive(targetKopecks)
        db.withTransaction {
            val old = dao.getGoal(id) ?: error("Копилка не найдена")
            dao.updateGoal(
                old.copy(
                    name = name.trim(), emoji = emoji.ifBlank { old.emoji },
                    colorHex = colorHex, targetKopecks = targetKopecks, photoBase64 = photoBase64,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun depositToBalance(amount: Long, note: String = "") {
        MoneyEngine.requirePositive(amount)
        db.withTransaction {
            val wallet = dao.getWallet() ?: WalletEntity()
            val newBalance = Math.addExact(wallet.balanceKopecks, amount)
            dao.putWallet(wallet.copy(balanceKopecks = newBalance))
            dao.insertOperation(
                MoneyOperationEntity(
                    kind = BALANCE_DEPOSIT, amountKopecks = amount,
                    details = note.ifBlank { "Пополнение общего баланса" }
                )
            )
        }
    }

    /** Moves money from the free part of the wallet into a goal. Total balance is unchanged. */
    suspend fun depositToGoal(goalId: Long, amount: Long) {
        MoneyEngine.requirePositive(amount)
        db.withTransaction {
            val goal = dao.getGoal(goalId) ?: error("Копилка не найдена")
            val wallet = dao.getWallet() ?: WalletEntity()
            val free = MoneyEngine.freeKopecks(wallet.balanceKopecks, dao.getAllocatedKopecks())
            MoneyEngine.requireEnoughFree(amount, free)
            dao.updateGoal(goal.copy(savedKopecks = Math.addExact(goal.savedKopecks, amount), updatedAt = System.currentTimeMillis()))
            dao.insertOperation(
                MoneyOperationEntity(
                    kind = GOAL_DEPOSIT, amountKopecks = amount,
                    goalId = goal.id, goalName = goal.name, details = "Пополнение копилки"
                )
            )
        }
    }

    /** returnToFree=true moves funds back to free balance; false records money leaving the app. */
    suspend fun withdrawFromGoal(goalId: Long, amount: Long, returnToFree: Boolean) {
        MoneyEngine.requirePositive(amount)
        db.withTransaction {
            val goal = dao.getGoal(goalId) ?: error("Копилка не найдена")
            val wallet = dao.getWallet() ?: WalletEntity()
            MoneyEngine.requireEnoughGoal(amount, goal.savedKopecks)
            dao.updateGoal(goal.copy(savedKopecks = goal.savedKopecks - amount, updatedAt = System.currentTimeMillis()))
            if (!returnToFree) {
                check(wallet.balanceKopecks >= amount) { "Недостаточно средств на балансе" }
                dao.putWallet(wallet.copy(balanceKopecks = wallet.balanceKopecks - amount))
            }
            dao.insertOperation(
                MoneyOperationEntity(
                    kind = if (returnToFree) GOAL_WITHDRAW_RETURN else GOAL_WITHDRAW_SPEND,
                    amountKopecks = amount, goalId = goal.id, goalName = goal.name,
                    details = if (returnToFree) "Возврат в свободные средства" else "Вывод из приложения"
                )
            )
        }
    }

    /** Reallocates existing savings. Total balance is unchanged. */
    suspend fun transferBetweenGoals(fromId: Long, toId: Long, amount: Long) {
        require(fromId != toId) { "Выбери другую копилку" }
        MoneyEngine.requirePositive(amount)
        db.withTransaction {
            val from = dao.getGoal(fromId) ?: error("Исходная копилка не найдена")
            val to = dao.getGoal(toId) ?: error("Копилка назначения не найдена")
            MoneyEngine.requireEnoughGoal(amount, from.savedKopecks)
            dao.updateGoal(from.copy(savedKopecks = from.savedKopecks - amount, updatedAt = System.currentTimeMillis()))
            dao.updateGoal(to.copy(savedKopecks = Math.addExact(to.savedKopecks, amount), updatedAt = System.currentTimeMillis()))
            val now = System.currentTimeMillis()
            dao.insertOperation(
                MoneyOperationEntity(
                    kind = GOAL_TRANSFER, amountKopecks = amount, goalId = from.id,
                    goalName = from.name, details = "В копилку «${to.name}»", createdAt = now
                )
            )
            dao.insertOperation(
                MoneyOperationEntity(
                    kind = GOAL_TRANSFER_IN, amountKopecks = amount, goalId = to.id,
                    goalName = to.name, details = "Из копилки «${from.name}»", createdAt = now
                )
            )
        }
    }

    suspend fun spendFromFreeBalance(amount: Long, note: String) {
        MoneyEngine.requirePositive(amount)
        db.withTransaction {
            val wallet = dao.getWallet() ?: WalletEntity()
            val free = MoneyEngine.freeKopecks(wallet.balanceKopecks, dao.getAllocatedKopecks())
            MoneyEngine.requireEnoughFree(amount, free)
            dao.putWallet(wallet.copy(balanceKopecks = wallet.balanceKopecks - amount))
            dao.insertOperation(
                MoneyOperationEntity(
                    kind = BALANCE_EXPENSE, amountKopecks = amount,
                    details = note.ifBlank { "Покупка" }
                )
            )
        }
    }

    /** Removing a goal never destroys its funds: its amount becomes free automatically. */
    suspend fun deleteGoal(goalId: Long) {
        db.withTransaction {
            val goal = dao.getGoal(goalId) ?: return@withTransaction
            dao.deleteGoal(goalId)
            dao.insertOperation(
                MoneyOperationEntity(
                    kind = GOAL_DELETED, amountKopecks = goal.savedKopecks,
                    goalId = goal.id, goalName = goal.name,
                    details = "Остаток возвращён в свободные средства"
                )
            )
        }
    }

    suspend fun replaceAll(wallet: WalletEntity, goals: List<GoalEntity>, operations: List<MoneyOperationEntity>) {
        require(wallet.balanceKopecks >= 0L) { "Некорректный общий баланс в резервной копии" }
        require(goals.all { it.id > 0L && it.name.isNotBlank() && it.savedKopecks >= 0L && it.targetKopecks > 0L }) {
            "Некорректные данные копилок"
        }
        require(goals.map { it.id }.distinct().size == goals.size) { "В резервной копии повторяются идентификаторы копилок" }
        require(operations.all { it.amountKopecks >= 0L && it.id > 0L }) { "Некорректная история операций" }
        require(operations.map { it.id }.distinct().size == operations.size) { "В резервной копии повторяются операции" }
        val allocated = goals.fold(0L) { total, goal -> Math.addExact(total, goal.savedKopecks) }
        require(allocated <= wallet.balanceKopecks) { "В резервной копии копилки превышают общий баланс" }
        db.withTransaction {
            dao.clearGoals()
            dao.clearOperations()
            dao.putWallet(wallet.copy(id = 1))
            dao.insertGoals(goals)
            dao.insertOperations(operations)
        }
    }

    suspend fun clearAll() {
        db.withTransaction {
            dao.clearGoals()
            dao.clearOperations()
            dao.putWallet(WalletEntity())
        }
    }
}

data class RepositorySnapshot(
    val wallet: WalletEntity,
    val goals: List<GoalEntity>,
    val operations: List<MoneyOperationEntity>
) {
    val allocatedKopecks: Long get() = goals.sumOf { it.savedKopecks }
    val freeKopecks: Long get() = (wallet.balanceKopecks - allocatedKopecks).coerceAtLeast(0L)
}

const val BALANCE_DEPOSIT = "BALANCE_DEPOSIT"
const val GOAL_DEPOSIT = "GOAL_DEPOSIT"
const val GOAL_WITHDRAW_RETURN = "GOAL_WITHDRAW_RETURN"
const val GOAL_WITHDRAW_SPEND = "GOAL_WITHDRAW_SPEND"
const val GOAL_TRANSFER = "GOAL_TRANSFER"
const val GOAL_TRANSFER_IN = "GOAL_TRANSFER_IN"
const val BALANCE_EXPENSE = "BALANCE_EXPENSE"
const val GOAL_DELETED = "GOAL_DELETED"
