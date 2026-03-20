package com.example.whitelistchecker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.whitelistchecker.data.ListsCache

class ListsUpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return if (ListsCache.fetchAndSave(applicationContext)) {
            Result.success()
        } else {
            Result.retry()
        }
    }
}
