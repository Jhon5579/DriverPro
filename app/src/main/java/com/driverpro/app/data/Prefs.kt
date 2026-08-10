package com.driverpro.app.data

import android.content.Context
import android.content.SharedPreferences

class Prefs(
context: Context
) {

private val prefs: SharedPreferences =
    context.getSharedPreferences(
        "driverpro_prefs",
        Context.MODE_PRIVATE
    )


/*
 * =========================================================
 * TEMA ESCURO
 * =========================================================
 */

var darkTheme: Boolean
    get() =
        prefs.getBoolean(
            "dark_theme",
            false
        )

    set(value) {
        prefs.edit()
            .putBoolean(
                "dark_theme",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * ONBOARDING
 * =========================================================
 */

var onboardingDone: Boolean
    get() =
        prefs.getBoolean(
            "onboarding_done",
            false
        )

    set(value) {
        prefs.edit()
            .putBoolean(
                "onboarding_done",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * PREMIUM
 * =========================================================
 */

var premium: Boolean
    get() =
        prefs.getBoolean(
            "premium",
            false
        )

    set(value) {
        prefs.edit()
            .putBoolean(
                "premium",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * NOTIFICAÇÕES GERAIS
 * =========================================================
 */

var notificationsEnabled: Boolean
    get() =
        prefs.getBoolean(
            "notifications_enabled",
            true
        )

    set(value) {
        prefs.edit()
            .putBoolean(
                "notifications_enabled",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * NOTIFICAÇÃO - 50% DA META
 * =========================================================
 */

var goal50NotificationsEnabled: Boolean
    get() =
        prefs.getBoolean(
            "goal_50_notifications_enabled",
            true
        )

    set(value) {
        prefs.edit()
            .putBoolean(
                "goal_50_notifications_enabled",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * NOTIFICAÇÃO - 100% DA META
 * =========================================================
 */

var goal100NotificationsEnabled: Boolean
    get() =
        prefs.getBoolean(
            "goal_100_notifications_enabled",
            true
        )

    set(value) {
        prefs.edit()
            .putBoolean(
                "goal_100_notifications_enabled",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * COMPATIBILIDADE
 * =========================================================
 *
 * Mantido para compatibilidade com versões anteriores
 * do DriverPro.
 */

var goalNotificationsEnabled: Boolean
    get() =
        goal50NotificationsEnabled ||
                goal100NotificationsEnabled

    set(value) {

        goal50NotificationsEnabled =
            value

        goal100NotificationsEnabled =
            value
    }


/*
 * =========================================================
 * LEMBRETE DE REGISTRO
 * =========================================================
 */

var recordNotificationsEnabled: Boolean
    get() =
        prefs.getBoolean(
            "record_notifications_enabled",
            true
        )

    set(value) {
        prefs.edit()
            .putBoolean(
                "record_notifications_enabled",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * CONTROLE DA NOTIFICAÇÃO DE 50%
 * =========================================================
 *
 * Guarda a data em que a notificação de 50% foi enviada.
 *
 * Isso impede que o aplicativo envie várias notificações
 * de 50% no mesmo dia.
 */

var last50NotificationDate: String
    get() =
        prefs.getString(
            "last_50_notification_date",
            ""
        ) ?: ""

    set(value) {
        prefs.edit()
            .putString(
                "last_50_notification_date",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * CONTROLE DA NOTIFICAÇÃO DE 100%
 * =========================================================
 *
 * Guarda a data em que a notificação de 100% foi enviada.
 *
 * Isso impede notificações repetidas no mesmo dia.
 */

var last100NotificationDate: String
    get() =
        prefs.getString(
            "last_100_notification_date",
            ""
        ) ?: ""

    set(value) {
        prefs.edit()
            .putString(
                "last_100_notification_date",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * HORÁRIO DO LEMBRETE DE REGISTRO
 * =========================================================
 *
 * Padrão: 20:00
 */

var recordNotificationHour: Int
    get() =
        prefs.getInt(
            "record_notification_hour",
            20
        )

    set(value) {
        prefs.edit()
            .putInt(
                "record_notification_hour",
                value
            )
            .apply()
    }


var recordNotificationMinute: Int
    get() =
        prefs.getInt(
            "record_notification_minute",
            0
        )

    set(value) {
        prefs.edit()
            .putInt(
                "record_notification_minute",
                value
            )
            .apply()
    }


/*
 * =========================================================
 * LIMPAR CONTROLE DAS NOTIFICAÇÕES DE META
 * =========================================================
 *
 * Útil para iniciar um novo dia ou para testes.
 */

fun resetGoalNotificationHistory() {

    prefs.edit()
        .remove(
            "last_50_notification_date"
        )
        .remove(
            "last_100_notification_date"
        )
        .apply()
}

}