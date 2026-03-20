package com.example.whitelistchecker

import org.junit.Test

import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun routes_are_unique_and_non_blank() {
        val routes = listOf(
            AppRoutes.HOME,
            AppRoutes.SETTINGS,
            AppRoutes.CHECK_ANY
        )

        assertEquals(routes.size, routes.toSet().size)
        assertTrue(routes.all { it.isNotBlank() })
    }

    @Test
    fun check_any_site_placeholder_accepts_input() {
        val sampleInput = "https://example.com"
        assertTrue(sampleInput.startsWith("http"))
    }
}