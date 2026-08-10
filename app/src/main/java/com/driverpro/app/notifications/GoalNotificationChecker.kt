package com.driverpro.app.notifications

import android.content.Context
import com.driverpro.app.data.Earning
import com.driverpro.app.data.Goals
import com.driverpro.app.data.Prefs
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object GoalNotificationChecker {

fun check(
    context: Context,
    earnings: List<Earning>,
    goals: Goals
) {

    val prefs =
        Prefs(context)


    /*
     * =====================================================
     * NOTIFICAÇÕES GERAIS
     * =====================================================
     */

    if (!prefs.notificationsEnabled) {
        return
    }


    /*
     * =====================================================
     * META DIÁRIA
     * =====================================================
     */

    if (goals.daily <= 0.0) {
        return
    }


    /*
     * =====================================================
     * DATA ATUAL
     * =====================================================
     */

    val today =
        SimpleDateFormat(
            "yyyyMMdd",
            Locale.getDefault()
        ).format(
            Date()
        )


    /*
     * =====================================================
     * INÍCIO E FIM DO DIA
     * =====================================================
     */

    val startOfDay =
        getStartOfDay()

    val endOfDay =
        startOfDay +
                24 * 60 * 60 * 1000L


    /*
     * =====================================================
     * GANHOS DE HOJE
     * =====================================================
     */

    val todayTotal =
        earnings
            .filter {

                it.dateMillis >= startOfDay &&
                        it.dateMillis < endOfDay
            }
            .sumOf {

                it.amount
            }


    /*
     * =====================================================
     * VALORES DAS METAS
     * =====================================================
     */

    val fiftyPercent =
        goals.daily * 0.50


    val reached50 =
        todayTotal >= fiftyPercent


    val reached100 =
        todayTotal >= goals.daily


    /*
     * =====================================================
     * NOTIFICAÇÃO DE 50%
     * =====================================================
     *
     * Só dispara se:
     *
     * - notificações gerais estiverem ligadas
     * - notificação de 50% estiver ligada
     * - motorista tiver atingido 50%
     * - notificação ainda não tiver sido enviada hoje
     */

    if (
        reached50 &&
        prefs.goal50NotificationsEnabled &&
        prefs.last50NotificationDate != today
    ) {

        NotificationHelper.show50PercentGoal(
            context = context,
            current = todayTotal,
            goal = goals.daily
        )


        /*
         * Marca como enviada somente depois
         * de solicitar a notificação.
         */

        prefs.last50NotificationDate =
            today
    }


    /*
     * =====================================================
     * NOTIFICAÇÃO DE 100%
     * =====================================================
     *
     * Só dispara se:
     *
     * - notificações gerais estiverem ligadas
     * - notificação de 100% estiver ligada
     * - motorista tiver atingido 100%
     * - notificação ainda não tiver sido enviada hoje
     */

    if (
        reached100 &&
        prefs.goal100NotificationsEnabled &&
        prefs.last100NotificationDate != today
    ) {

        NotificationHelper.show100PercentGoal(
            context = context,
            current = todayTotal,
            goal = goals.daily
        )


        prefs.last100NotificationDate =
            today
    }
}


/*
 * =========================================================
 * INÍCIO DO DIA
 * =========================================================
 */

private fun getStartOfDay(): Long {

    val calendar =
        Calendar.getInstance()


    calendar.set(
        Calendar.HOUR_OF_DAY,
        0
    )

    calendar.set(
        Calendar.MINUTE,
        0
    )

    calendar.set(
        Calendar.SECOND,
        0
    )

    calendar.set(
        Calendar.MILLISECOND,
        0
    )


    return calendar.timeInMillis
}

}