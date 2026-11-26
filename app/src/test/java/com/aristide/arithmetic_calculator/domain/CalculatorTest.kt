package com.aristide.arithmetic_calculator.domain


import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorTest {

    private fun calculate(first: String, second: String, operation: Operation) =
        Calculator.calculate(first.toBigDecimal(), second.toBigDecimal(), operation)

    private fun assertValue(expected: String, result: CalculationResult) {
        assertTrue("Résultat inattendu : $result", result is CalculationResult.Success)
        val value = (result as CalculationResult.Success).value
        assertEquals(expected, NumberFormatter.format(value))
    }

    @Test
    fun `addition of decimals stays exact`() {
        assertValue("0.3", calculate("0.1", "0.2", Operation.ADDITION))
    }

    @Test
    fun `subtraction can give a negative result`() {
        assertValue("-4", calculate("3", "7", Operation.SUBTRACTION))
    }

    @Test
    fun `multiplication of large numbers does not overflow`() {
        assertValue(
            "999999999999998000000000000001",
            calculate("999999999999999", "999999999999999", Operation.MULTIPLICATION),
        )
    }

    @Test
    fun `exact division is not marked as rounded`() {
        val result = calculate("10", "4", Operation.DIVISION)

        assertValue("2.5", result)
        assertFalse((result as CalculationResult.Success).isRounded)
    }

    @Test
    fun `endless division is rounded to ten decimals`() {
        val result = calculate("2", "3", Operation.DIVISION)

        assertValue("0.6666666667", result)
        assertTrue((result as CalculationResult.Success).isRounded)
    }

    @Test
    fun `division by any form of zero is rejected`() {
        listOf("0", "0.0", "-0.00").forEach { zero ->
            assertEquals(
                CalculationResult.DivisionByZero,
                calculate("5", zero, Operation.DIVISION),
            )
        }
    }

    @Test
    fun `remainder keeps the sign of the first number`() {
        assertValue("1", calculate("7", "3", Operation.REMAINDER))
        assertValue("-1", calculate("-7", "3", Operation.REMAINDER))
        assertValue("1", calculate("7", "-3", Operation.REMAINDER))
    }

    @Test
    fun `remainder by zero is rejected`() {
        assertEquals(
            CalculationResult.DivisionByZero,
            calculate("5", "0", Operation.REMAINDER),
        )
    }

    @Test
    fun `zero is accepted by the other operations`() {
        assertValue("5", calculate("5", "0", Operation.ADDITION))
        assertValue("0", calculate("5", "0", Operation.MULTIPLICATION))
        assertValue("0", calculate("0", "5", Operation.DIVISION))
    }
}
