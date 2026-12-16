package com.example.gearlog.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.gearlog.MainActivity
import com.example.gearlog.R
import com.example.gearlog.data.RentalRepository
import com.example.gearlog.data.local.RentalDatabase

class OverdueReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {

        return try {

            val database = RentalDatabase.getDatabase(applicationContext)
            val repository = RentalRepository(
                database.rentalDao(),
                database.gearItemDao()
            )

            val overdueCount = repository.countOverdue(
                System.currentTimeMillis()
            )

            if (overdueCount > 0) {
                showNotification(overdueCount)
            }

            Result.success()

        } catch (e: Exception) {

            Result.retry()
        }
    }

    private fun showNotification(count: Int) {

        val channelId = "gearlog_reminder"

        val notificationManager =
            applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Pengingat Pengembalian",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(
            applicationContext,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            applicationContext,
            channelId
        )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Pengembalian Barang Terlambat")
            .setContentText(
                "Ada $count transaksi yang belum dikembalikan."
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat
            .from(applicationContext)
            .notify(1001, notification)
    }
}
