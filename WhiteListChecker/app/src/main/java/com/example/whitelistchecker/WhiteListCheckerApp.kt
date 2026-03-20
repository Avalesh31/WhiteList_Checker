package com.example.whitelistchecker

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.whitelistchecker.work.ListsUpdateWorker
import java.util.concurrent.TimeUnit

class WhiteListCheckerApp : Application() {

    override fun onCreate() {
        super.onCreate()
        scheduleListsUpdate()
    }

    private fun scheduleListsUpdate() {
        val request = PeriodicWorkRequestBuilder<ListsUpdateWorker>(14, TimeUnit.DAYS)
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "lists_update",
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
