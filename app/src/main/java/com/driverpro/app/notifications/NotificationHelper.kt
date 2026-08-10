package com.driverpro.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.driverpro.app.R

object NotificationHelper {

    private const val CHANNEL_ID = "driverpro_notifications"

    private const val NOTIFICATION_50 = 5001
    private const val NOTIFICATION_100 = 5002
    private const val NOTIFICATION_RECORD = 5003

    fun createChannel(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Notificações do DriverPro",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {

                description =
                    "Alertas de metas e lembretes do DriverPro"

                enableVibration(true)
            }

            val manager =
                context.getSystemService(
                    Context.NOTIFICATION_SERVICE
                ) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }


    fun show50PercentGoal(
        context: Context,
        current: Double,
        goal: Double
    ) {

        if (!canNotify(context)) return

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(R.drawable.driverpro_logo)
                .setContentTitle("Você chegou a 50% da sua meta! 🎯")
                .setContentText(
                    "Você já fez R$ %.2f de R$ %.2f. Continue assim!"
                        .format(current, goal)
                )
                .setPriority(
                    NotificationCompat.PRIORITY_DEFAULT
                )
                .setAutoCancel(true)
                .build()

        NotificationManagerCompat
            .from(context)
            .notify(
                NOTIFICATION_50,
                notification
            )
    }


    fun show100PercentGoal(
        context: Context,
        current: Double,
        goal: Double
    ) {

        if (!canNotify(context)) return

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(R.drawable.driverpro_logo)
                .setContentTitle("Meta diária atingida! 🚀")
                .setContentText(
                    "Parabéns! Você fez R$ %.2f e bateu sua meta de R$ %.2f."
                        .format(current, goal)
                )
                .setPriority(
                    NotificationCompat.PRIORITY_HIGH
                )
                .setAutoCancel(true)
                .build()

        NotificationManagerCompat
            .from(context)
            .notify(
                NOTIFICATION_100,
                notification
            )
    }


    fun showRecordReminder(
        context: Context
    ) {

        if (!canNotify(context)) return

        val notification =
            NotificationCompat.Builder(
                context,
                CHANNEL_ID
            )
                .setSmallIcon(R.drawable.driverpro_logo)
                .setContentTitle("Hora de registrar seus dados 📝")
                .setContentText(
                    "Não esqueça de registrar seus ganhos e gastos de hoje."
                )
                .setPriority(
                    NotificationCompat.PRIORITY_DEFAULT
                )
                .setAutoCancel(true)
                .build()

        NotificationManagerCompat
            .from(context)
            .notify(
                NOTIFICATION_RECORD,
                notification
            )
    }


    private fun canNotify(
        context: Context
    ): Boolean {

        if (Build.VERSION.SDK_INT >= 33) {

            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        }

        return true
    }
}