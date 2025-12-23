package com.example.myapplication.loan

import java.time.LocalDate

object LoanCalculatorReducer {

    fun initialState(
        amount: Int = LoanCalculatorDefaults.MIN_AMOUNT,
        periodDays: Int = LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.first(),
    ): LoanCalculatorState {
        val sanitizedAmount = amount.coerceIn(
            LoanCalculatorDefaults.MIN_AMOUNT,
            LoanCalculatorDefaults.MAX_AMOUNT
        )
        val sanitizedPeriod =
            if (periodDays in LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS) {
                periodDays
            } else {
                LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.first()
            }
        return recalculate(
            amount = sanitizedAmount,
            periodDays = sanitizedPeriod,
            isSubmitting = false,
            submitResult = null,
            validationError = null
        )
    }

    fun reduce(state: LoanCalculatorState, action: LoanCalculatorAction): LoanCalculatorState {
        return when (action) {
            is LoanCalculatorAction.AmountChanged -> {
                val newAmount = action.amount.coerceIn(
                    LoanCalculatorDefaults.MIN_AMOUNT,
                    LoanCalculatorDefaults.MAX_AMOUNT
                )
                recalculate(
                    amount = newAmount,
                    periodDays = state.periodDays,
                    isSubmitting = false,
                    submitResult = null,
                    validationError = null
                )
            }

            is LoanCalculatorAction.PeriodChanged -> {
                val newPeriod =
                    if (action.periodDays in LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS) {
                        action.periodDays
                    } else {
                        state.periodDays
                    }
                recalculate(
                    amount = state.amount,
                    periodDays = newPeriod,
                    isSubmitting = false,
                    submitResult = null,
                    validationError = null
                )
            }

            LoanCalculatorAction.SubmitClicked -> {
                // Валидация перед запуском сайд-эффекта.
                val validationError = validate(state)
                if (validationError != null) {
                    state.copy(
                        isSubmitting = false,
                        validationError = validationError,
                        submitResult = null
                    )
                } else {
                    state.copy(
                        isSubmitting = true,
                        validationError = null,
                        submitResult = null
                    )
                }
            }

            is LoanCalculatorAction.SubmitStarted -> {
                state.copy(isSubmitting = true, submitResult = null, validationError = null)
            }

            is LoanCalculatorAction.SubmitSucceeded -> {
                state.copy(
                    isSubmitting = false,
                    submitResult = SubmitResult.Success,
                    validationError = null
                )
            }

            is LoanCalculatorAction.SubmitFailed -> {
                state.copy(
                    isSubmitting = false,
                    submitResult = SubmitResult.Error(action.errorMessage),
                    validationError = null
                )
            }

            is LoanCalculatorAction.ValidationFailed -> {
                state.copy(
                    isSubmitting = false,
                    validationError = action.message,
                    submitResult = null
                )
            }

            LoanCalculatorAction.SubmitResultConsumed -> {
                state.copy(submitResult = null)
            }
        }
    }

    private fun validate(state: LoanCalculatorState): String? {
        if (state.amount < LoanCalculatorDefaults.MIN_AMOUNT) {
            return "Minimum amount is ${LoanCalculatorDefaults.MIN_AMOUNT}"
        }
        if (state.amount > LoanCalculatorDefaults.MAX_AMOUNT) {
            return "Maximum amount is ${LoanCalculatorDefaults.MAX_AMOUNT}"
        }
        if (state.periodDays !in LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS) {
            return "Invalid period"
        }
        return null
    }

    private fun recalculate(
        amount: Int,
        periodDays: Int,
        isSubmitting: Boolean,
        submitResult: SubmitResult?,
        validationError: String?
    ): LoanCalculatorState {
        val rate = LoanCalculatorDefaults.INTEREST_RATE_PERCENT
        val interest = (amount * rate) / 100
        val total = amount + interest
        val dueDate = LocalDate.now().plusDays(periodDays.toLong())

        return LoanCalculatorState(
            amount = amount,
            periodDays = periodDays,
            interestRatePercent = rate,
            totalRepayment = total,
            dueDate = dueDate,
            isSubmitting = isSubmitting,
            submitResult = submitResult,
            validationError = validationError
        )
    }
}


