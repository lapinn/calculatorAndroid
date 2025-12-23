package com.example.myapplication.loan

import java.time.LocalDate

/**
 * Полное состояние экрана калькулятора займа.
 */
data class LoanCalculatorState(
    val amount: Int,
    val periodDays: Int,
    val interestRatePercent: Int,
    val totalRepayment: Int,
    val dueDate: LocalDate,
    val isSubmitting: Boolean,
    val submitResult: SubmitResult?,
    val validationError: String?
)

sealed interface SubmitResult {
    data object Success : SubmitResult
    data class Error(val message: String) : SubmitResult
}

sealed interface LoanCalculatorAction {
    data class AmountChanged(val amount: Int) : LoanCalculatorAction
    data class PeriodChanged(val periodDays: Int) : LoanCalculatorAction
    data object SubmitClicked : LoanCalculatorAction
    data class SubmitStarted(val snapshot: LoanRequestSnapshot) : LoanCalculatorAction
    data class SubmitSucceeded(val snapshot: LoanRequestSnapshot) : LoanCalculatorAction
    data class SubmitFailed(val errorMessage: String) : LoanCalculatorAction
    data class ValidationFailed(val message: String) : LoanCalculatorAction
    data object SubmitResultConsumed : LoanCalculatorAction
}

data class LoanRequestSnapshot(
    val amount: Int,
    val periodDays: Int,
    val totalRepayment: Int
)

object LoanCalculatorDefaults {
    const val MIN_AMOUNT: Int = 5_000
    const val MAX_AMOUNT: Int = 50_000
    const val INTEREST_RATE_PERCENT: Int = 15
    val AVAILABLE_PERIODS_DAYS: List<Int> = listOf(7, 14, 21, 28)
}


