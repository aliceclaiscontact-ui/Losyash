package com.losyash.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MoneyEngineTest {
    @Test
    fun freeMoneyIsTotalMinusAllocated() {
        assertEquals(500_000L, MoneyEngine.freeKopecks(2_000_000L, 1_500_000L))
    }

    @Test
    fun freeMoneyCanBeZero() {
        assertEquals(0L, MoneyEngine.freeKopecks(700L, 700L))
    }

    @Test
    fun allocatingMoreThanTotalIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            MoneyEngine.freeKopecks(1_000L, 1_001L)
        }
    }

    @Test
    fun zeroAndNegativeAmountsAreRejected() {
        assertThrows(IllegalArgumentException::class.java) { MoneyEngine.requirePositive(0L) }
        assertThrows(IllegalArgumentException::class.java) { MoneyEngine.requirePositive(-1L) }
    }

    @Test
    fun depositCannotExceedFreeMoney() {
        assertThrows(IllegalArgumentException::class.java) {
            MoneyEngine.requireEnoughFree(1_001L, 1_000L)
        }
    }

    @Test
    fun withdrawalCannotExceedGoalBalance() {
        assertThrows(IllegalArgumentException::class.java) {
            MoneyEngine.requireEnoughGoal(1_001L, 1_000L)
        }
    }
}
