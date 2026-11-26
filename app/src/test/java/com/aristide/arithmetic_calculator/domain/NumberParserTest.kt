package com.aristide.arithmetic_calculator.domain


import org.junit.Assert.assertEquals
import org.junit.Test

class NumberParserTest {

    private fun assertParsed(expected: String, input: String) {
        val result = NumberParser.parse(input)
        assertEquals("Saisie : $input", ParseResult.Valid(expected.toBigDecimal()), result)
    }

    @Test
    fun `accepts integers and decimals`() {
        assertParsed("42", "42")
        assertParsed("-3.5", "-3.5")
        assertParsed("0.5", ".5")
        assertParsed("5", "5.")
    }

    @Test
    fun `accepts a comma as decimal separator`() {
        assertParsed("2.75", "2,75")
    }

    @Test
    fun `ignores surrounding spaces`() {
        assertParsed("8", "  8 ")
    }

    @Test
    fun `detects an empty input`() {
        assertEquals(ParseResult.Empty, NumberParser.parse(""))
        assertEquals(ParseResult.Empty, NumberParser.parse("   "))
    }

    @Test
    fun `rejects text that is not a number`() {
        listOf("abc", "-", ".", "1.2.3", "1,2,3", "1 000", "1e9", "--2", "+2").forEach {
            assertEquals("Saisie : $it", ParseResult.Invalid, NumberParser.parse(it))
        }
    }

    @Test
    fun `rejects numbers that are too long`() {
        assertEquals(ParseResult.Invalid, NumberParser.parse("1".repeat(16)))
        assertEquals(ParseResult.Invalid, NumberParser.parse("0." + "1".repeat(11)))
    }
}
