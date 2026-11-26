package com.aristide.arithmetic_calculator.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aristide.arithmetic_calculator.R
import com.aristide.arithmetic_calculator.domain.CalculationResult
import com.aristide.arithmetic_calculator.domain.Calculator
import com.aristide.arithmetic_calculator.domain.NumberFormatter
import com.aristide.arithmetic_calculator.domain.Operation
import com.aristide.arithmetic_calculator.ui.theme.ArithmeticcalculatorTheme
import java.text.DecimalFormatSymbols

@Composable
fun CalculatorRoute(viewModel: CalculatorViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CalculatorScreen(
        state = state,
        onFirstInputChange = viewModel::onFirstInputChange,
        onSecondInputChange = viewModel::onSecondInputChange,
        onOperationChange = viewModel::onOperationChange,
        onCalculate = { viewModel.onCalculate() },
        onReset = { viewModel.onReset() },
    )
}

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onFirstInputChange: (String) -> Unit,
    onSecondInputChange: (String) -> Unit,
    onOperationChange: (Operation) -> Unit,
    onCalculate: () -> Unit,
    onReset: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val submit = {
        focusManager.clearFocus()
        onCalculate()
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(text = stringResource(R.string.intro))

            NumberField(
                value = state.firstInput,
                label = R.string.first_number,
                error = state.firstError,
                imeAction = ImeAction.Next,
                onValueChange = onFirstInputChange,
            )
            NumberField(
                value = state.secondInput,
                label = R.string.second_number,
                error = state.secondError,
                imeAction = ImeAction.Done,
                onValueChange = onSecondInputChange,
                onDone = submit,
            )

            OperationSelector(selected = state.operation, onSelect = onOperationChange)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = submit, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.calculate))
                }
                OutlinedButton(onClick = onReset) {
                    Text(stringResource(R.string.reset))
                }
            }

            state.computation?.let { ResultCard(it) }
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    @StringRes label: Int,
    error: InputError?,
    imeAction: ImeAction,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit = {},
) {
    val toggleLabel = stringResource(R.string.toggle_sign)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(label)) },
        isError = error != null,
        supportingText = if (error != null) {
            { Text(stringResource(error.messageRes())) }
        } else {
            null
        },
        trailingIcon = {
            TextButton(
                onClick = { onValueChange(toggleSign(value)) },
                modifier = Modifier.semantics { contentDescription = toggleLabel },
            ) {
                Text("±")
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = imeAction,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun OperationSelector(selected: Operation, onSelect: (Operation) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.operation_title, stringResource(selected.labelRes())),
            style = MaterialTheme.typography.titleMedium,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Operation.entries.forEach { operation ->
                val name = stringResource(operation.labelRes())
                val isSelected = operation == selected
                val modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = name
                        this.selected = isSelected
                    }
                val content: @Composable () -> Unit = {
                    Text(operation.symbol, style = MaterialTheme.typography.titleLarge)
                }

                if (isSelected) {
                    Button(
                        onClick = { onSelect(operation) },
                        modifier = modifier,
                        contentPadding = PaddingValues(0.dp),
                    ) { content() }
                } else {
                    OutlinedButton(
                        onClick = { onSelect(operation) },
                        modifier = modifier,
                        contentPadding = PaddingValues(0.dp),
                    ) { content() }
                }
            }
        }
    }
}

@Composable
private fun ResultCard(computation: Computation) {
    val locale = LocalConfiguration.current.locales[0]
    val separator = DecimalFormatSymbols.getInstance(locale).decimalSeparator
    val expression = NumberFormatter.expression(
        computation.first,
        computation.second,
        computation.operation,
        separator,
    )
    val result = computation.result

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.result_title),
                style = MaterialTheme.typography.titleMedium,
            )

            when (result) {
                is CalculationResult.Success -> {
                    val sign = if (result.isRounded) "≈" else "="
                    Text(
                        text = "$expression $sign " +
                                NumberFormatter.format(result.value, separator),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }

                CalculationResult.DivisionByZero -> Text(
                    text = stringResource(R.string.division_by_zero),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.headlineSmall,
                )
            }

            Text(
                text = stringResource(R.string.steps_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(stringResource(R.string.step_validation))

            val condition = when {
                result == CalculationResult.DivisionByZero -> R.string.step_divisor_zero
                computation.operation.needsNonZeroDivisor -> R.string.step_divisor_ok
                else -> R.string.step_no_condition
            }
            Text(stringResource(condition))

            if (result is CalculationResult.Success) {
                Text(stringResource(R.string.step_computation, expression))
                if (result.isRounded) {
                    Text(stringResource(R.string.step_rounded, Calculator.DIVISION_SCALE))
                }
            }
        }
    }
}

@StringRes
private fun InputError.messageRes(): Int = when (this) {
    InputError.EMPTY -> R.string.error_empty
    InputError.INVALID -> R.string.error_invalid
}

@StringRes
private fun Operation.labelRes(): Int = when (this) {
    Operation.ADDITION -> R.string.operation_addition
    Operation.SUBTRACTION -> R.string.operation_subtraction
    Operation.MULTIPLICATION -> R.string.operation_multiplication
    Operation.DIVISION -> R.string.operation_division
    Operation.REMAINDER -> R.string.operation_remainder
}

@Preview(showBackground = true)
@Composable
private fun CalculatorScreenPreview() {
    val state = CalculatorUiState(
        firstInput = "10",
        secondInput = "3",
        operation = Operation.DIVISION,
    ).calculated()

    ArithmeticcalculatorTheme() {
        CalculatorScreen(
            state = state,
            onFirstInputChange = {},
            onSecondInputChange = {},
            onOperationChange = {},
            onCalculate = {},
            onReset = {},
        )
    }
}
