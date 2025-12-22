package com.example.bitechecktest.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bitechecktest.R
import com.example.bitechecktest.data.BiteCheckDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DailyCalorieWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val dao = BiteCheckDatabase.getDatabase(context).foodLogDao()

    override suspend fun doWork(): Result {
        val today = normalizeDate(System.currentTimeMillis())

        val logsToday = dao.getLogsByDateLive(today).value ?: emptyList()
        val finalLogsToday = dao.getFinalLogsByDateLive(today).value ?: emptyList()

        val totalCalories = (logsToday + finalLogsToday).sumOf { it.calories }

        sendNotification("You consumed $totalCalories calories today.")
        return Result.success()
    }

    private fun normalizeDate(time: Long): Long {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return sdf.format(Date(time)).toLong()
    }

    private fun sendNotification(message: String) {
        val channelId = "bitecheck_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "BiteCheck Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            val systemManager =
                applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            systemManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("BiteCheck")
            .setContentText(message)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            applicationContext.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        NotificationManagerCompat.from(applicationContext).notify(456, notification)
    }
}