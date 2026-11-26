package com.aristide.arithmetic_calculator.domain

enum class Operation(val symbol: String) {
    ADDITION("+"),
    SUBTRACTION("−"),
    MULTIPLICATION("×"),
    DIVISION("÷"),
    REMAINDER("%");

    /** Vrai si l'opération interdit un second nombre égal à zéro. */
    val needsNonZeroDivisor: Boolean
        get() = this == DIVISION || this == REMAINDER
}
