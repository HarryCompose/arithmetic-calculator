package com.aristide.arithmetic_calculator.ui

import com.aristide.arithmetic_calculator.domain.CalculationResult
import com.aristide.arithmetic_calculator.domain.Calculator
import com.aristide.arithmetic_calculator.domain.NumberParser
import com.aristide.arithmetic_calculator.domain.Operation
import com.aristide.arithmetic_calculator.domain.ParseResult
import java.math.BigDecimal

enum class InputError { EMPTY, INVALID }

data class Computation(
    val first: BigDecimal,
    val second: BigDecimal,
    val operation: Operation,
    val result: CalculationResult,
)
data class CalculatorUiState(
    val firstInput: String = "",
    val secondInput: String = "",
    val operation: Operation = Operation.ADDITION,
    val firstError: InputError? = null,
    val secondError: InputError? = null,
    val computation: Computation? = null,
) {
    fun withFirstInput(text: String) =
        copy(firstInput = text, firstError = null, computation = null)

    fun withSecondInput(text: String) =
        copy(secondInput = text, secondError = null, computation = null)

    fun withOperation(newOperation: Operation) =
        copy(operation = newOperation, computation = null)

    fun calculated(): CalculatorUiState {
        val first = NumberParser.parse(firstInput)
        val second = NumberParser.parse(secondInput)

        if (first !is ParseResult.Valid || second !is ParseResult.Valid) {
            return copy(
                firstError = first.toError(),
                secondError = second.toError(),
                computation = null,
            )
        }

        return copy(
            firstError = null,
            secondError = null,
            computation = Computation(
                first = first.value,
                second = second.value,
                operation = operation,
                result = Calculator.calculate(first.value, second.value, operation),
            ),
        )
    }

    private fun ParseResult.toError(): InputError? = when (this) {
        is ParseResult.Valid -> null
        ParseResult.Empty -> InputError.EMPTY
        ParseResult.Invalid -> InputError.INVALID
    }
}

fun toggleSign(text: String): String =
    if (text.startsWith("-")) text.removePrefix("-") else "-$text"
