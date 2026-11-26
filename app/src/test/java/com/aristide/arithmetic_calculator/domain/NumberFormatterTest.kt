package com.aristide.arithmetic_calculator.domain


import org.junit.Assert.assertEquals
import org.junit.Test

class NumberFormatterTest {

    @Test
    fun `removes useless zeros`() {
        assertEquals("2.5", NumberFormatter.format("2.5000".toBigDecimal()))
        assertEquals("0", NumberFormatter.format("0.000".toBigDecimal()))
    }

    @Test
    fun `never uses scientific notation`() {
        assertEquals("1000", NumberFormatter.format("1000".toBigDecimal()))
    }

    @Test
    fun `uses the requested decimal separator`() {
        assertEquals("2,5", NumberFormatter.format("2.5".toBigDecimal(), ','))
    }

    @Test
    fun `puts a negative second number in parentheses`() {
        val text = NumberFormatter.expression(
            "-5".toBigDecimal(),
            "-3".toBigDecimal(),
            Operation.ADDITION,
        )

        assertEquals("-5 + (-3)", text)
    }
}
