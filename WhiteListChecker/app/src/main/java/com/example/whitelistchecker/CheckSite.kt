package com.example.whitelistchecker

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException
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
    val latencyMs: Long? = null,
    /** Кратко для UI: код HTTP, timeout, dns, ssl и т.д. */
    val detail: String? = null
)

data class ProbeResponse(
    val code: Int
)

interface SiteProbeEngine {
    suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse
}

private const val BROWSER_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/120.0.0.0 Mobile Safari/537.36"

class OkHttpSiteProbeEngine : SiteProbeEngine {

    override suspend fun probe(targetUrl: String, timeoutSec: Int): ProbeResponse = withContext(Dispatchers.IO) {
        val safeTimeoutSec = max(1, timeoutSec)
        val client = OkHttpClient.Builder()
            .connectTimeout(safeTimeoutSec.toLong(), TimeUnit.SECONDS)
            .readTimeout(safeTimeoutSec.toLong(), TimeUnit.SECONDS)
            .callTimeout((safeTimeoutSec + 2).toLong(), TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
        val request = Request.Builder()
            .url(targetUrl)
            .header("User-Agent", BROWSER_USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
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
        return CheckResult(target = urlOrIp, status = CheckStatus.BLOCKED, detail = "пусто")
    }

    val startedAt = System.nanoTime()
    return try {
        val response = engine.probe(normalizedTarget, timeoutSec)
        val latencyMs = (System.nanoTime() - startedAt) / 1_000_000
        // Любой валидный HTTP-ответ = соединение с сервером установлено (спека: редиректы и т.д.)
        val status = if (response.code in 100..599) {
            CheckStatus.AVAILABLE
        } else {
            CheckStatus.BLOCKED
        }
        val detail = if (response.code in 200..299) {
            "${response.code}"
        } else {
            "HTTP ${response.code}"
        }
        CheckResult(
            target = urlOrIp,
            status = status,
            httpCode = response.code,
            latencyMs = latencyMs,
            detail = detail
        )
    } catch (e: SocketTimeoutException) {
        CheckResult(target = urlOrIp, status = CheckStatus.TIMEOUT, detail = "timeout")
    } catch (_: UnknownHostException) {
        CheckResult(target = urlOrIp, status = CheckStatus.BLOCKED, detail = "dns")
    } catch (_: SSLException) {
        CheckResult(target = urlOrIp, status = CheckStatus.BLOCKED, detail = "ssl")
    } catch (_: ConnectException) {
        CheckResult(target = urlOrIp, status = CheckStatus.BLOCKED, detail = "connect")
    } catch (_: IOException) {
        CheckResult(target = urlOrIp, status = CheckStatus.BLOCKED, detail = "io")
    } catch (_: Exception) {
        CheckResult(target = urlOrIp, status = CheckStatus.BLOCKED, detail = "error")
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
