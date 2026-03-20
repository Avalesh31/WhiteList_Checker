package com.example.whitelistchecker

import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.*
import java.io.IOException
import java.net.SocketTimeoutException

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
    fun check_site_returns_available_for_2xx() = runTest {
        val engine = object : SiteProbeEngine {
            override suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse {
                return ProbeResponse(code = 200)
            }
        }

        val result = checkSite("example.com", engine = engine)

        assertEquals(CheckStatus.AVAILABLE, result.status)
        assertEquals(200, result.httpCode)
        assertTrue((result.latencyMs ?: 0L) >= 0L)
    }

    @Test
    fun check_site_returns_available_for_redirect() = runTest {
        val engine = object : SiteProbeEngine {
            override suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse {
                return ProbeResponse(code = 302)
            }
        }

        val result = checkSite("https://example.com", engine = engine)

        assertEquals(CheckStatus.AVAILABLE, result.status)
        assertEquals(302, result.httpCode)
    }

    @Test
    fun check_site_returns_available_for_http_error_when_server_responds() = runTest {
        val engine = object : SiteProbeEngine {
            override suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse {
                return ProbeResponse(code = 403)
            }
        }

        val result = checkSite("https://example.com", engine = engine)

        assertEquals(CheckStatus.AVAILABLE, result.status)
        assertEquals(403, result.httpCode)
        assertTrue(result.detail?.contains("403") == true)
    }

    @Test
    fun check_site_returns_timeout_for_socket_timeout_exception() = runTest {
        val engine = object : SiteProbeEngine {
            override suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse {
                throw SocketTimeoutException("timeout")
            }
        }

        val result = checkSite("example.com", engine = engine)

        assertEquals(CheckStatus.TIMEOUT, result.status)
        assertNull(result.httpCode)
    }

    @Test
    fun check_site_returns_blocked_for_io_exception() = runTest {
        val engine = object : SiteProbeEngine {
            override suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse {
                throw IOException("connection failed")
            }
        }

        val result = checkSite("example.com", engine = engine)

        assertEquals(CheckStatus.BLOCKED, result.status)
        assertNull(result.httpCode)
    }
}