package com.losyash.app.domain

/** All monetary values in the domain layer are integer kopecks. */
object MoneyEngine {
    fun freeKopecks(totalBalance: Long, allocated: Long): Long {
        require(totalBalance >= 0L) { "Общий баланс не может быть отрицательным" }
        require(allocated >= 0L) { "Распределённая сумма не может быть отрицательной" }
        require(allocated <= totalBalance) { "Копилки не могут содержать больше общего баланса" }
        return totalBalance - allocated
    }

    fun requirePositive(amountKopecks: Long) {
        require(amountKopecks > 0L) { "Сумма должна быть больше нуля" }
    }

    fun requireEnoughFree(amountKopecks: Long, freeKopecks: Long) {
        requirePositive(amountKopecks)
        require(amountKopecks <= freeKopecks) { "Недостаточно свободных средств" }
    }

    fun requireEnoughGoal(amountKopecks: Long, goalKopecks: Long) {
        requirePositive(amountKopecks)
        require(amountKopecks <= goalKopecks) { "В копилке недостаточно средств" }
    }
}
