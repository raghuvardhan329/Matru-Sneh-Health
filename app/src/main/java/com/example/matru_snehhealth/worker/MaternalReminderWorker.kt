package com.example.matru_snehhealth.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlin.random.Random

class MaternalReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        sendReminderNotification()
        return Result.success()
    }

    private fun sendReminderNotification() {
        val context = applicationContext
        val channelId = "maternal_health_reminders"
        val notificationId = 1001

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Matru-Sneh Health Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily reminders for tracking nutrition, kick counts, and checkups."
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Curated, beautiful tips for expectant mothers
        val reminders = listOf(
            Pair("Baby Kick Time! 👶", "Take 10 minutes to sit comfortably and count your baby's kicks. It's a great way to connect!"),
            Pair("Stay Hydrated 💧", "Rural mothers need at least 3 liters of clean water daily. Let's log your water intake now!"),
            Pair("Healthy Nutrition 🥦", "Did you have your greens, iron, and calcium supplements today? Log your nutrition!"),
            Pair("Checkup Alert 📅", "Regular antenatal checkups help ensure a safe delivery. Don't forget your next doctor's visit!"),
            Pair("Rest Well 😴", "Lie on your left side to improve blood flow to your baby. Rest is vital for you!")
        )
        val selectedReminder = reminders[Random.nextInt(reminders.size)]

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // System default icon for robust compilation
            .setContentTitle(selectedReminder.first)
            .setContentText(selectedReminder.second)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        notificationManager.notify(notificationId, builder.build())
    }
}
