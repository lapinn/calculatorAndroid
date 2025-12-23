package com.example.myapplication.loan

import android.content.Context
import androidx.core.content.edit

private const val PREFS_NAME = "loan_calculator_prefs"
private const val KEY_AMOUNT = "amount"
private const val KEY_PERIOD_DAYS = "period_days"

class LoanPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAmount(default: Int): Int =
        prefs.getInt(KEY_AMOUNT, default)

    fun loadPeriodDays(default: Int): Int =
        prefs.getInt(KEY_PERIOD_DAYS, default)

    fun saveSelection(amount: Int, periodDays: Int) {
        prefs.edit {
            putInt(KEY_AMOUNT, amount)
            putInt(KEY_PERIOD_DAYS, periodDays)
        }
    }
}


