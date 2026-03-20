package com.example.whitelistchecker.data

import android.content.Context
import com.example.whitelistchecker.SiteLists
import org.json.JSONObject
import java.io.File

/**
 * File-based cache for site lists (expressWhite, expressBlack).
 * Fallback to bundled SiteLists when cache empty or invalid.
 */
object ListsCache {

    private const val CACHE_FILE = "site_lists_cache.json"
    private const val URL_LISTS_JSON =
        "https://raw.githubusercontent.com/example/whitelist-checker-lists/main/site_lists.json"

    fun getExpressWhite(context: Context): List<String> =
        readCache(context)?.expressWhite ?: SiteLists.expressWhite

    fun getExpressBlack(context: Context): List<String> =
        readCache(context)?.expressBlack ?: SiteLists.expressBlack

    fun save(context: Context, expressWhite: List<String>, expressBlack: List<String>) {
        val obj = JSONObject().apply {
            put("expressWhite", org.json.JSONArray(expressWhite))
            put("expressBlack", org.json.JSONArray(expressBlack))
            put("timestamp", System.currentTimeMillis())
        }
        File(context.filesDir, CACHE_FILE).writeText(obj.toString(2))
    }

    fun fetchAndSave(context: Context): Boolean {
        return try {
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            val req = okhttp3.Request.Builder().url(URL_LISTS_JSON).build()
            val resp = client.newCall(req).execute()
            if (resp.isSuccessful) {
                val body = resp.body?.string() ?: return false
                val obj = JSONObject(body)
                val white = obj.optJSONArray("expressWhite")?.let { arr ->
                    (0 until arr.length()).map { arr.getString(it) }
                } ?: return false
                val black = obj.optJSONArray("expressBlack")?.let { arr ->
                    (0 until arr.length()).map { arr.getString(it) }
                } ?: return false
                save(context, white, black)
                true
            } else false
        } catch (_: Exception) {
            false
        }
    }

    private fun readCache(context: Context): CachedLists? {
        val file = File(context.filesDir, CACHE_FILE)
        if (!file.exists()) return null
        return try {
            val obj = JSONObject(file.readText())
            val white = obj.optJSONArray("expressWhite")?.let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            } ?: return null
            val black = obj.optJSONArray("expressBlack")?.let { arr ->
                (0 until arr.length()).map { arr.getString(it) }
            } ?: return null
            CachedLists(white, black)
        } catch (_: Exception) {
            null
        }
    }

    private data class CachedLists(val expressWhite: List<String>, val expressBlack: List<String>)
}
