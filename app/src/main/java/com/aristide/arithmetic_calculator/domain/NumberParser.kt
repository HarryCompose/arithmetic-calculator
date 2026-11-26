package com.aristide.arithmetic_calculator.domain

import java.math.BigDecimal

sealed interface ParseResult {
    data class Valid(val value: BigDecimal) : ParseResult
    data object Empty : ParseResult
    data object Invalid : ParseResult
}

object NumberParser {
    private val NUMBER = Regex("""-?(\d{1,15}([.,]\d{0,10})?|[.,]\d{1,10})""")

    fun parse(text: String): ParseResult {
        val input = text.trim()
        return when {
            input.isEmpty() -> ParseResult.Empty
            !NUMBER.matches(input) -> ParseResult.Invalid
            else -> ParseResult.Valid(BigDecimal(input.replace(',', '.')))
        }
    }
}
