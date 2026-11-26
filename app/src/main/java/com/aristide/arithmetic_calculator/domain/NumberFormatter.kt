package com.aristide.arithmetic_calculator.domain

import java.math.BigDecimal

object NumberFormatter {
    fun format(value: BigDecimal, decimalSeparator: Char = '.'): String {
        if (value.signum() == 0) return "0"
        return value.stripTrailingZeros()
            .toPlainString()
            .replace('.', decimalSeparator)
    }

    fun expression(
        first: BigDecimal,
        second: BigDecimal,
        operation: Operation,
        decimalSeparator: Char = '.',
    ): String {
        val left = format(first, decimalSeparator)
        val right = format(second, decimalSeparator)
        val safeRight = if (second.signum() < 0) "($right)" else right
        return "$left ${operation.symbol} $safeRight"
    }
}
