package com.aristide.arithmetic_calculator.domain


import java.math.BigDecimal
import java.math.RoundingMode

object Calculator {

    const val DIVISION_SCALE = 10

    fun calculate(
        first: BigDecimal,
        second: BigDecimal,
        operation: Operation,
    ): CalculationResult {
        // compareTo ignore l'échelle : 0, 0.0 et 0.00 sont tous égaux à zéro.
        if (operation.needsNonZeroDivisor && second.compareTo(BigDecimal.ZERO) == 0) {
            return CalculationResult.DivisionByZero
        }

        return when (operation) {
            Operation.ADDITION -> CalculationResult.Success(first.add(second))
            Operation.SUBTRACTION -> CalculationResult.Success(first.subtract(second))
            Operation.MULTIPLICATION -> CalculationResult.Success(first.multiply(second))
            Operation.DIVISION -> divide(first, second)
            // Le reste prend le signe du premier nombre.
            Operation.REMAINDER -> CalculationResult.Success(first.remainder(second))
        }
    }

    private fun divide(first: BigDecimal, second: BigDecimal): CalculationResult.Success {
        val quotient = first.divide(second, DIVISION_SCALE, RoundingMode.HALF_UP)
        // Si quotient × diviseur ne redonne pas le dividende, il y a eu un arrondi.
        val isRounded = quotient.multiply(second).compareTo(first) != 0
        return CalculationResult.Success(quotient, isRounded)
    }
}
