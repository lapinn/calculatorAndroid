package com.example.myapplication.loan

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoanCalculatorStore(
    private val appContext: Context,
    private val scope: CoroutineScope,
    private val apiClient: LoanApiClient = LoanApiClient(),
    private val preferences: LoanPreferences = LoanPreferences(appContext)
) {

    private val _state: MutableStateFlow<LoanCalculatorState>

    val state: StateFlow<LoanCalculatorState>
        get() = _state

    private var submitJob: Job? = null

    init {
        val initial = LoanCalculatorReducer.initialState(
            amount = preferences.loadAmount(LoanCalculatorDefaults.MIN_AMOUNT),
            periodDays = preferences.loadPeriodDays(LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.first())
        )
        _state = MutableStateFlow(initial)
    }

    fun dispatch(action: LoanCalculatorAction) {
        when (action) {
            LoanCalculatorAction.SubmitClicked -> handleSubmitClicked()
            else -> reduceAndPersist(action)
        }
    }

    private fun handleSubmitClicked() {
        val current = _state.value
        val validationError = validateForSubmit(current)
        if (validationError != null) {
            reduceAndPersist(LoanCalculatorAction.ValidationFailed(validationError))
            return
        }

        val snapshot = LoanRequestSnapshot(
            amount = current.amount,
            periodDays = current.periodDays,
            totalRepayment = current.totalRepayment
        )

        reduceAndPersist(LoanCalculatorAction.SubmitStarted(snapshot))

        submitJob?.cancel()
        submitJob = scope.launch {
            try {
                apiClient.submitLoan(snapshot)
                reduceAndPersist(LoanCalculatorAction.SubmitSucceeded(snapshot))
            } catch (t: Throwable) {
                reduceAndPersist(
                    LoanCalculatorAction.SubmitFailed(
                        t.message ?: "Unknown error"
                    )
                )
            }
        }
    }

    private fun validateForSubmit(state: LoanCalculatorState): String? {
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

    private fun reduceAndPersist(action: LoanCalculatorAction) {
        val newState = LoanCalculatorReducer.reduce(_state.value, action)
        _state.value = newState

        preferences.saveSelection(
            amount = newState.amount,
            periodDays = newState.periodDays
        )
    }
}


