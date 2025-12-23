package com.example.myapplication.loan

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class LoanCalculatorReducerTest {

    @Test
    fun `initial state uses defaults and calculates totals`() {
        val state = LoanCalculatorReducer.initialState()

        assertEquals(LoanCalculatorDefaults.MIN_AMOUNT, state.amount)
        assertEquals(LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.first(), state.periodDays)
        assertEquals(LoanCalculatorDefaults.INTEREST_RATE_PERCENT, state.interestRatePercent)

        val expectedTotal =
            LoanCalculatorDefaults.MIN_AMOUNT +
                (LoanCalculatorDefaults.MIN_AMOUNT * LoanCalculatorDefaults.INTEREST_RATE_PERCENT) / 100
        assertEquals(expectedTotal, state.totalRepayment)
    }

    @Test
    fun `amount change is clamped and recalculates totals`() {
        val initial = LoanCalculatorReducer.initialState()

        val state = LoanCalculatorReducer.reduce(
            initial,
            LoanCalculatorAction.AmountChanged(1_000_000)
        )

        assertEquals(LoanCalculatorDefaults.MAX_AMOUNT, state.amount)

        val expectedTotal =
            LoanCalculatorDefaults.MAX_AMOUNT +
                (LoanCalculatorDefaults.MAX_AMOUNT * LoanCalculatorDefaults.INTEREST_RATE_PERCENT) / 100
        assertEquals(expectedTotal, state.totalRepayment)
    }

    @Test
    fun `period change updates due date`() {
        val today = LocalDate.now()
        val initial = LoanCalculatorReducer.initialState()

        val targetPeriod = LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.last()

        val state = LoanCalculatorReducer.reduce(
            initial,
            LoanCalculatorAction.PeriodChanged(targetPeriod)
        )

        val expectedDate = today.plusDays(targetPeriod.toLong())
        assertEquals(expectedDate, state.dueDate)
    }

    @Test
    fun `submit clicked with invalid amount sets validation error`() {
        val invalidState = LoanCalculatorReducer.initialState(amount = 1_000)

        val result = LoanCalculatorReducer.reduce(
            invalidState,
            LoanCalculatorAction.SubmitClicked
        )

        requireNotNull(result.validationError)
    }
}


