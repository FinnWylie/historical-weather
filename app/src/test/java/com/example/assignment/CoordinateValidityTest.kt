package com.example.assignment

import com.example.assignment.ui.screens.parseCoordinate
import com.example.assignment.ui.screens.validLatitude
import com.example.assignment.ui.screens.validLongitude
import junit.framework.TestCase.assertEquals
import org.junit.Test

class CoordinateValidityTest {

    // Latitude Verification -----------------------------------------------------------------------
    @Test
    fun testValidLatitudeInvalidCharacters() {
        val result = validLatitude("aaaa")
        assertEquals(false, result)
    }

    @Test
    fun testValidLatitudeInvalidWhitespace() {
        val result = validLatitude("    ")
        assertEquals(false, result)
    }

    @Test
    fun testValidLatitudeInvalidEmpty() {
        val result = validLatitude("")
        assertEquals(false, result)
    }

    @Test
    fun testValidLatitudeInvalidDoubleDecimal() {
        val result = validLatitude("2.4.5")
        assertEquals(false, result)
    }

    @Test
    fun testValidLatitudeValidPositive() {
        val result = validLatitude("49.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLatitudeValidNegative() {
        val result = validLatitude("-49.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLatitudeValidZero() {
        val result = validLatitude("0.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLatitudeValidNoDecimal() {
        val result = validLatitude("20")
        assertEquals(true, result)
    }

    @Test
    fun testValidLatitudeValidZeroNoDecimal() {
        val result = validLatitude("0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLatitudeInvalidAboveUpperBound() {
        val result = validLatitude("9991.0")
        assertEquals(false, result)
    }

    @Test
    fun testValidLatitudeInvalidBelowLowerBound() {
        val result = validLatitude("-911.0")
        assertEquals(false, result)
    }

    @Test
    fun testValidLatitudeValidOnLowerBound() {
        val result = validLatitude("-90.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLatitudeValidOnUpperBound() {
        val result = validLatitude("90.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLatitudeValidNumberWithPadding() {
        val result = validLatitude("   30.0   ")
        assertEquals(true, result)
    }


    // Longitude Verification ----------------------------------------------------------------------

    @Test
    fun testValidLongitudeInvalidCharacters() {
        val result = validLongitude("aaaa")
        assertEquals(false, result)
    }

    @Test
    fun testValidLongitudeInvalidWhitespace() {
        val result = validLongitude("    ")
        assertEquals(false, result)
    }

    @Test
    fun testValidLongitudeInvalidEmpty() {
        val result = validLongitude("")
        assertEquals(false, result)
    }

    @Test
    fun testValidLongitudeInvalidDoubleDecimal() {
        val result = validLongitude("2.4.5")
        assertEquals(false, result)
    }

    @Test
    fun testValidLongitudeValidPositive() {
        val result = validLongitude("49.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLongitudeValidNegative() {
        val result = validLongitude("-49.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLongitudeValidZero() {
        val result = validLongitude("0.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLongitudeValidNoDecimal() {
        val result = validLongitude("20")
        assertEquals(true, result)
    }

    @Test
    fun testValidLongitudeValidZeroNoDecimal() {
        val result = validLongitude("0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLongitudeInvalidAboveUpperBound() {
        val result = validLongitude("300.0")
        assertEquals(false, result)
    }

    @Test
    fun testValidLongitudeInvalidBelowLowerBound() {
        val result = validLongitude("-1991.0")
        assertEquals(false, result)
    }

    @Test
    fun testValidLongitudeValidOnLowerBound() {
        val result = validLongitude("-180.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLongitudeValidOnUpperBound() {
        val result = validLongitude("180.0")
        assertEquals(true, result)
    }

    @Test
    fun testValidLongitudeValidNumberWithPadding() {
        val result = validLongitude("   30.0   ")
        assertEquals(true, result)
    }


    // Parse Verification --------------------------------------------------------------------------

    @Test
    fun testParseCoordinateRoundDownToTenths() {
        val result = parseCoordinate("1.0333")
        assertEquals(1.0, result)
    }

    @Test
    fun testParseCoordinateRoundUpToTenths() {
        val result = parseCoordinate("1.0888")
        assertEquals(1.1, result)
    }

    @Test
    fun testParseCoordinateRoundUpToTenthsOn5() {
        val result = parseCoordinate("1.05")
        assertEquals(1.1, result)
    }

    @Test
    fun testParseCoordinatePositive() {
        val result = parseCoordinate("49.0")
        assertEquals(49.0, result)
    }

    @Test
    fun testParseCoordinateNegative() {
        val result = parseCoordinate("-49.0")
        assertEquals(-49.0, result)
    }

    @Test
    fun testParseCoordinateZero() {
        val result = parseCoordinate("0.0")
        assertEquals(0.0, result)
    }

    @Test
    fun testParseCoordinateNoDecimal() {
        val result = parseCoordinate("20")
        assertEquals(20.0, result)
    }

    @Test
    fun testParseCoordinateZeroNoDecimal() {
        val result = parseCoordinate("0")
        assertEquals(0.0, result)
    }

    @Test
    fun testParseCoordinateVeryHigh() {
        val result = parseCoordinate("9000000000.0")
        assertEquals(9000000000.0, result)
    }

    @Test
    fun testParseCoordinateVeryLow() {
        val result = parseCoordinate("-9000000000.0")
        assertEquals(-9000000000.0, result)
    }

    @Test
    fun testParseCoordinateValidNumberWithPadding() {
        val result = parseCoordinate("   30.0   ")
        assertEquals(   30.0   , result)
    }

}
