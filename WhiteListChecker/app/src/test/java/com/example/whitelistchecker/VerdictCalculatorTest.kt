package com.example.whitelistchecker

import org.junit.Assert.assertEquals
import org.junit.Test

class VerdictCalculatorTest {

    @Test
    fun green_when_thresholds_met_and_key_white_is_6_of_7() {
        val result = calculateVerdict(
            VerdictInput(
                whiteAvailablePercent = 88,
                blackBlockedPercent = 85,
                keyWhiteAvailable = 6,
                keyWhiteTotal = 7
            )
        )

        assertEquals(VerdictColor.GREEN, result.verdict)
    }

    @Test
    fun yellow_on_boundary_when_white_is_87() {
        val result = calculateVerdict(
            VerdictInput(
                whiteAvailablePercent = 87,
                blackBlockedPercent = 85,
                keyWhiteAvailable = 7,
                keyWhiteTotal = 7
            )
        )

        assertEquals(VerdictColor.YELLOW, result.verdict)
    }

    @Test
    fun yellow_on_boundary_when_black_is_84() {
        val result = calculateVerdict(
            VerdictInput(
                whiteAvailablePercent = 88,
                blackBlockedPercent = 84,
                keyWhiteAvailable = 7,
                keyWhiteTotal = 7
            )
        )

        assertEquals(VerdictColor.YELLOW, result.verdict)
    }

    @Test
    fun red_on_boundary_when_white_below_65() {
        val result = calculateVerdict(
            VerdictInput(
                whiteAvailablePercent = 64,
                blackBlockedPercent = 90,
                keyWhiteAvailable = 7,
                keyWhiteTotal = 7
            )
        )

        assertEquals(VerdictColor.RED, result.verdict)
    }

    @Test
    fun red_on_boundary_when_black_below_60() {
        val result = calculateVerdict(
            VerdictInput(
                whiteAvailablePercent = 90,
                blackBlockedPercent = 59,
                keyWhiteAvailable = 7,
                keyWhiteTotal = 7
            )
        )

        assertEquals(VerdictColor.RED, result.verdict)
    }

    @Test
    fun red_when_three_or_more_key_sites_fail() {
        val result = calculateVerdict(
            VerdictInput(
                whiteAvailablePercent = 90,
                blackBlockedPercent = 90,
                keyWhiteAvailable = 4,
                keyWhiteTotal = 7
            )
        )

        assertEquals(VerdictColor.RED, result.verdict)
    }
}
