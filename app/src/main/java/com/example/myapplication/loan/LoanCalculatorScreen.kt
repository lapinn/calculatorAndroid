package com.example.myapplication.loan

import android.app.Application
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanCalculatorScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val scope = rememberCoroutineScope()

    val store = remember {
        LoanCalculatorStore(
            appContext = app,
            scope = scope
        )
    }

    val state by store.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.submitResult, state.validationError) {
        state.validationError?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
        when (val result = state.submitResult) {
            is SubmitResult.Success -> {
                val resultMessage = "Application sent successfully"
                val res = snackbarHostState.showSnackbar(resultMessage)
                if (res == SnackbarResult.Dismissed) {
                    store.dispatch(LoanCalculatorAction.SubmitResultConsumed)
                }
            }

            is SubmitResult.Error -> {
                val res = snackbarHostState.showSnackbar(result.message)
                if (res == SnackbarResult.Dismissed) {
                    store.dispatch(LoanCalculatorAction.SubmitResultConsumed)
                }
            }

            null -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Loan Calculator") }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        content = { padding ->
            LoanCalculatorContent(
                state = state,
                onAmountChanged = { store.dispatch(LoanCalculatorAction.AmountChanged(it)) },
                onPeriodChanged = { store.dispatch(LoanCalculatorAction.PeriodChanged(it)) },
                onApplyClick = { store.dispatch(LoanCalculatorAction.SubmitClicked) },
                contentPadding = padding
            )
        }
    )
}

@Composable
private fun LoanCalculatorContent(
    state: LoanCalculatorState,
    onAmountChanged: (Int) -> Unit,
    onPeriodChanged: (Int) -> Unit,
    onApplyClick: () -> Unit,
    contentPadding: PaddingValues
) {
    val scrollState = rememberScrollState()
    val amountFormatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd MMM yyyy") }

    val animatedTotal by animateFloatAsState(
        targetValue = state.totalRepayment.toFloat(),
        label = "totalRepaymentAnimation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Customize your loan",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )

            AmountSliderSection(
                amount = state.amount,
                onAmountChanged = onAmountChanged,
                formatter = amountFormatter
            )

            PeriodSliderSection(
                periodDays = state.periodDays,
                onPeriodChanged = onPeriodChanged
            )

            Spacer(modifier = Modifier.height(8.dp))

            Crossfade(
                targetState = animatedTotal,
                label = "summaryCrossfade"
            ) { value ->
                SummarySection(
                    state = state,
                    animatedTotal = value.toInt(),
                    amountFormatter = amountFormatter,
                    dateFormatter = dateFormatter
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        ApplyButton(
            state = state,
            onApplyClick = onApplyClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AmountSliderSection(
    amount: Int,
    onAmountChanged: (Int) -> Unit,
    formatter: NumberFormat
) {
    Text(
        text = "Amount",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium
    )

    Text(
        text = "$${formatter.format(amount)}",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold
    )

    val sliderPosition = (amount - LoanCalculatorDefaults.MIN_AMOUNT).toFloat() /
        (LoanCalculatorDefaults.MAX_AMOUNT - LoanCalculatorDefaults.MIN_AMOUNT).toFloat()

    Slider(
        value = sliderPosition,
        onValueChange = { fraction ->
            val raw = LoanCalculatorDefaults.MIN_AMOUNT +
                ((LoanCalculatorDefaults.MAX_AMOUNT - LoanCalculatorDefaults.MIN_AMOUNT) * fraction)
            val stepped = (raw / 500).toInt() * 500
            onAmountChanged(stepped)
        },
        modifier = Modifier.fillMaxWidth(),
        colors = SliderDefaults.colors()
    )

    Text(
        text = "${formatter.format(LoanCalculatorDefaults.MIN_AMOUNT)} - " +
            "${formatter.format(LoanCalculatorDefaults.MAX_AMOUNT)} USD",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun PeriodSliderSection(
    periodDays: Int,
    onPeriodChanged: (Int) -> Unit
) {
    Text(
        text = "Period",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium
    )

    Text(
        text = "$periodDays days",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.SemiBold
    )

    val selectedIndex = LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.indexOf(periodDays)
        .coerceAtLeast(0)
    val sliderValue = remember { mutableIntStateOf(selectedIndex) }
    sliderValue.intValue = selectedIndex

    Slider(
        value = sliderValue.intValue.toFloat(),
        onValueChange = { newValue ->
            val idx = newValue.toInt().coerceIn(
                0,
                LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.lastIndex
            )
            sliderValue.intValue = idx
            onPeriodChanged(LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS[idx])
        },
        valueRange = 0f..LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.lastIndex.toFloat(),
        steps = LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.size - 2,
        modifier = Modifier.fillMaxWidth()
    )

    Text(
        text = LoanCalculatorDefaults.AVAILABLE_PERIODS_DAYS.joinToString(
            separator = "   "
        ) { "$it d" },
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SummarySection(
    state: LoanCalculatorState,
    animatedTotal: Int,
    amountFormatter: NumberFormat,
    dateFormatter: DateTimeFormatter
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Summary",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = "Interest rate: ${state.interestRatePercent}%",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = "Total to repay: $${amountFormatter.format(animatedTotal)}",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = "Due date: ${dateFormatter.format(state.dueDate)}",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ApplyButton(
    state: LoanCalculatorState,
    onApplyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onApplyClick,
        enabled = !state.isSubmitting,
        modifier = modifier.height(56.dp)
    ) {
        if (state.isSubmitting) {
            CircularProgressIndicator(
                modifier = Modifier.height(24.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text(
                text = "Submit application",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}


