package com.aristide.arithmetic_calculator.domain

import java.math.BigDecimal

sealed interface CalculationResult {
    data class Success(
        val value: BigDecimal,
        val isRounded: Boolean = false,
    ) : CalculationResult

    data object DivisionByZero : CalculationResult
}