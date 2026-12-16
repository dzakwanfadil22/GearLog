package com.example.gearlog.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WorkScheduler {

    // Pengingat otomatis setiap 24 jam
    fun scheduleDaily(context: Context) {

        val workRequest =
            PeriodicWorkRequestBuilder<OverdueReminderWorker>(
                24,
                TimeUnit.HOURS
            ).build()

        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(
                "gearlog_daily_overdue_check",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
    }

    // Pengujian pekerjaan background
    fun runTest(context: Context) {

        val testRequest =
            OneTimeWorkRequestBuilder<OverdueReminderWorker>()
                .setInitialDelay(10, TimeUnit.SECONDS)
                .build()

        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(
                "gearlog_test_overdue_check",
                ExistingWorkPolicy.REPLACE,
                testRequest
            )
    }
}
