package com.driverpro.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.driverpro.app.R
import com.driverpro.app.data.Prefs

class NotificationReceiver : BroadcastReceiver() {

    companion object {

        const val TYPE_RECORD = "record"

        private const val CHANNEL_ID =
            "driverpro_notifications"

        private const val CHANNEL_NAME =
            "DriverPro"

        private const val RECORD_NOTIFICATION_ID =
            3001


        /*
         * =====================================================
         * CRIA CANAL
         * =====================================================
         */

        private fun createChannel(
            context: Context
        ) {

            if (
                Build.VERSION.SDK_INT <
                Build.VERSION_CODES.O
            ) {
                return
            }

            val manager =
                context.getSystemService(
                    Context.NOTIFICATION_SERVICE
                ) as NotificationManager

            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                )

            channel.description =
                "Lembretes e notificações do DriverPro"

            channel.enableVibration(true)

            manager.createNotificationChannel(
                channel
            )
        }


        /*
         * =====================================================
         * MOSTRAR NOTIFICAÇÃO
         * =====================================================
         */

        private fun showRecordNotification(
            context: Context
        ) {

            val prefs =
                Prefs(context)


            /*
             * Notificações gerais desligadas.
             */

            if (
                !prefs.notificationsEnabled
            ) {
                return
            }


            /*
             * Lembrete de registro desligado.
             */

            if (
                !prefs.recordNotificationsEnabled
            ) {
                return
            }


            /*
             * Android 13+
             *
             * Verifica permissão.
             */

            if (
                Build.VERSION.SDK_INT >=
                Build.VERSION_CODES.TIRAMISU
            ) {

                val permission =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    )

                if (
                    permission !=
                    PackageManager.PERMISSION_GRANTED
                ) {
                    return
                }
            }


            /*
             * Cria o canal.
             */

            createChannel(
                context
            )


            /*
             * Monta a notificação.
             */

            val notification =
                NotificationCompat.Builder(
                    context,
                    CHANNEL_ID
                )
                    .setSmallIcon(
                       R.drawable.ic_notification
                    )
                    .setContentTitle(
                        "Hora de registrar"
                    )
                    .setContentText(
                        "Não esqueça de registrar seus ganhos e gastos de hoje."
                    )
                    .setPriority(
                        NotificationCompat.PRIORITY_HIGH
                    )
                    .setAutoCancel(
                        true
                    )
                    .setCategory(
                        NotificationCompat.CATEGORY_REMINDER
                    )
                    .build()


            val manager =
                context.getSystemService(
                    Context.NOTIFICATION_SERVICE
                ) as NotificationManager


            manager.notify(
                RECORD_NOTIFICATION_ID,
                notification
            )
        }
    }


    /*
     * =====================================================
     * RECEBE O ALARME
     * =====================================================
     */

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        val type =
            intent.getStringExtra(
                "type"
            )

        if (
            type ==
            TYPE_RECORD
        ) {

            showRecordNotification(
                context
            )


            /*
             * Depois que a notificação foi disparada,
             * agenda novamente para o próximo dia.
             */

            NotificationScheduler
                .scheduleRecordNotification(
                    context
                )
        }
    }
}