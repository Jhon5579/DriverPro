package com.driverpro.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.driverpro.app.data.Prefs
import java.util.Calendar

object NotificationScheduler {

    private const val RECORD_REQUEST_CODE = 5001

    fun scheduleRecordNotification(
        context: Context
    ) {

        val prefs = Prefs(context)

        if (!prefs.notificationsEnabled ||
            !prefs.recordNotificationsEnabled
        ) {
            cancelRecordNotification(context)
            return
        }

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        val intent =
            Intent(
                context,
                NotificationReceiver::class.java
            ).apply {

                putExtra(
                    "type",
                    NotificationReceiver.TYPE_RECORD
                )
            }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                RECORD_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        /*
         * Remove qualquer agendamento anterior.
         */

        alarmManager.cancel(
            pendingIntent
        )

        /*
         * Calcula o próximo horário escolhido
         * pelo usuário.
         */

        val calendar =
            Calendar.getInstance().apply {

                set(
                    Calendar.HOUR_OF_DAY,
                    prefs.recordNotificationHour
                )

                set(
                    Calendar.MINUTE,
                    prefs.recordNotificationMinute
                )

                set(
                    Calendar.SECOND,
                    0
                )

                set(
                    Calendar.MILLISECOND,
                    0
                )

                /*
                 * Se o horário já passou hoje,
                 * agenda para amanhã.
                 */

                if (
                    timeInMillis <=
                    System.currentTimeMillis()
                ) {

                    add(
                        Calendar.DAY_OF_YEAR,
                        1
                    )
                }
            }

        /*
         * Agendamento mais confiável para o lembrete.
         *
         * Não exige SCHEDULE_EXACT_ALARM,
         * porque não estamos usando setExact().
         */

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }


    fun cancelRecordNotification(
        context: Context
    ) {

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager

        val intent =
            Intent(
                context,
                NotificationReceiver::class.java
            )

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                RECORD_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        alarmManager.cancel(
            pendingIntent
        )
    }
}