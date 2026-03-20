package com.example.whitelistchecker.data

import android.content.Context
import org.json.JSONObject
import java.io.File

/**
 * File-based storage for test results (JSON lines).
 * Replaces Room for PR-5 to avoid KSP/kapt issues.
 */
object TestHistoryStorage {

    private const val HISTORY_FILE = "test_history.jsonl"
    private const val MAX_ENTRIES = 100

    fun save(context: Context, timestamp: Long, operator: String, verdict: String, jsonResult: String) {
        val file = File(context.filesDir, HISTORY_FILE)
        val line = JSONObject().apply {
            put("timestamp", timestamp)
            put("operator", operator)
            put("verdict", verdict)
            put("jsonResult", jsonResult)
        }.toString()
        file.appendText("$line\n")
        trimIfNeeded(context)
    }

    fun getLast(context: Context): HistoryEntry? {
        val file = File(context.filesDir, HISTORY_FILE)
        if (!file.exists()) return null
        val lines = file.readLines().filter { it.isNotBlank() }
        val lastLine = lines.lastOrNull() ?: return null
        return try {
            val obj = JSONObject(lastLine)
            HistoryEntry(
                timestamp = obj.getLong("timestamp"),
                operator = obj.optString("operator", "Авто"),
                verdict = obj.optString("verdict", ""),
                jsonResult = obj.optString("jsonResult", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun trimIfNeeded(context: Context) {
        val file = File(context.filesDir, HISTORY_FILE)
        val lines = file.readLines()
        if (lines.size > MAX_ENTRIES) {
            file.writeText(lines.takeLast(MAX_ENTRIES).joinToString("\n") + "\n")
        }
    }

    data class HistoryEntry(
        val timestamp: Long,
        val operator: String,
        val verdict: String,
        val jsonResult: String
    )
}
