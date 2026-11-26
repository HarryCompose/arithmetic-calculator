package com.aristide.arithmetic_calculator.ui



import com.aristide.arithmetic_calculator.domain.CalculationResult
import com.aristide.arithmetic_calculator.domain.Operation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorUiStateTest {

    private val filled = CalculatorUiState(firstInput = "6", secondInput = "3")

    @Test
    fun `calculating valid inputs produces a computation`() {
        val state = filled.withOperation(Operation.MULTIPLICATION).calculated()

        val result = state.computation?.result as CalculationResult.Success
        assertEquals("18".toBigDecimal(), result.value)
    }

    @Test
    fun `each invalid field gets its own error`() {
        val state = CalculatorUiState(firstInput = "", secondInput = "abc").calculated()

        assertEquals(InputError.EMPTY, state.firstError)
        assertEquals(InputError.INVALID, state.secondError)
        assertNull(state.computation)
    }

    @Test
    fun `editing an input clears its error and the old result`() {
        val calculated = filled.calculated()
        assertNotNull(calculated.computation)

        assertNull(calculated.withFirstInput("7").computation)
        assertNull(calculated.withSecondInput("7").computation)
        assertNull(CalculatorUiState().calculated().withFirstInput("1").firstError)
    }

    @Test
    fun `changing the operation clears the old result`() {
        val state = filled.calculated().withOperation(Operation.DIVISION)

        assertNull(state.computation)
    }

    @Test
    fun `toggle sign adds then removes the minus`() {
        assertEquals("-4", toggleSign("4"))
        assertEquals("4", toggleSign("-4"))
        assertEquals("-", toggleSign(""))
    }
}
