package com.example.whitelistchecker

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import kotlin.math.max

enum class CheckStatus {
    AVAILABLE,
    BLOCKED,
    TIMEOUT
}

data class CheckResult(
    val target: String,
    val status: CheckStatus,
    val httpCode: Int? = null,
    val latencyMs: Long? = null
)

data class ProbeResponse(
    val code: Int
)

interface SiteProbeEngine {
    suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse
}

class OkHttpSiteProbeEngine : SiteProbeEngine {
    override suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse = withContext(Dispatchers.IO) {
        val safeTimeoutSec = max(1, timeoutSec)
        val client = OkHttpClient.Builder()
            .connectTimeout(safeTimeoutSec.toLong(), TimeUnit.SECONDS)
            .readTimeout(safeTimeoutSec.toLong(), TimeUnit.SECONDS)
            .build()
        val request = Request.Builder()
            .url(targetUrl)
            .get()
            .build()
        client.newCall(request).execute().use { response ->
            ProbeResponse(code = response.code)
        }
    }
}

suspend fun checkSite(
    urlOrIp: String,
    timeoutSec: Int = 10,
    engine: SiteProbeEngine = OkHttpSiteProbeEngine()
): CheckResult {
    val normalizedTarget = normalizeTarget(urlOrIp)
    if (normalizedTarget == null) {
        return CheckResult(target = urlOrIp, status = CheckStatus.BLOCKED)
    }

    val startedAt = System.nanoTime()
    return try {
        val response = engine.probe(normalizedTarget, timeoutSec)
        val latencyMs = (System.nanoTime() - startedAt) / 1_000_000
        val status = if (response.code in 200..399) CheckStatus.AVAILABLE else CheckStatus.BLOCKED
        CheckResult(
            target = urlOrIp,
            status = status,
            httpCode = response.code,
            latencyMs = latencyMs
        )
    } catch (_: SocketTimeoutException) {
        CheckResult(target = urlOrIp, status = CheckStatus.TIMEOUT)
    } catch (_: IOException) {
        CheckResult(target = urlOrIp, status = CheckStatus.BLOCKED)
    }
}

private fun normalizeTarget(value: String): String? {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) return null
    return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        trimmed
    } else {
        "https://$trimmed"
    }
}
