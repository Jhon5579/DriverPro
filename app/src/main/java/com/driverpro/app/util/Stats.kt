package com.driverpro.app.util

import com.driverpro.app.data.Earning
import com.driverpro.app.data.Expense
import com.driverpro.app.data.Goals
import kotlin.math.abs

enum class Performance {
    RUIM,
    ABAIXO,
    EVOLUINDO,
    META
}

data class PeriodStats(
    val gross: Double = 0.0,

    /*
     * Gastos lançados manualmente:
     *
     * Combustível
     * Passe
     * Outros
     *
     * A manutenção automática NÃO fica aqui.
     */
    val expenses: Double = 0.0,

    /*
     * Reserva automática de manutenção.
     *
     * Só existe nos dias em que houve
     * pelo menos uma corrida.
     */
    val maintenance: Double = 0.0,

    val km: Double = 0.0,

    val minutes: Int = 0,

    val rides: Int = 0
) {

    /*
     * Total de despesas:
     *
     * gastos lançados manualmente
     * +
     * manutenção automática
     */
    val totalCosts: Double
        get() = expenses + maintenance


    /*
     * Lucro líquido real.
     */
    val net: Double
        get() = gross - totalCosts


    val hours: Double
        get() = minutes / 60.0


    val perKm: Double
        get() =
            if (km > 0)
                gross / km
            else
                0.0


    val perHour: Double
        get() =
            if (minutes > 0)
                gross / hours
            else
                0.0
}


/*
 * ==========================================
 * ESTATÍSTICAS DE UM PERÍODO
 * ==========================================
 *
 * REGRA DA MANUTENÇÃO
 *
 * monthlyMaintenance = valor mensal
 *
 * Exemplo:
 *
 * Manutenção mensal = R$ 300
 *
 * Reserva diária = R$ 300 / 30
 *                 = R$ 10
 *
 * Porém:
 *
 * Dia sem corrida:
 * manutenção = R$ 0
 *
 * Dia com pelo menos uma corrida:
 * manutenção = R$ 10
 *
 * Assim não existe cobrança de manutenção
 * nos dias em que o motorista não trabalhou.
 */

fun statsFor(
    earnings: List<Earning>,
    expenses: List<Expense>,
    from: Long,
    until: Long,
    monthlyMaintenance: Double = 0.0
): PeriodStats {

    /*
     * Corridas pertencentes ao período.
     */

    val periodEarnings =
        earnings.filter {
            it.dateMillis in from until until
        }


    /*
     * Gastos lançados manualmente
     *
     * Combustível
     * Passe
     * Outros
     */

    val periodExpenses =
        expenses.filter {
            it.dateMillis in from until until
        }


    /*
     * Soma dos ganhos.
     */

    val gross =
        periodEarnings.sumOf {
            it.amount
        }


    /*
     * Soma dos gastos lançados.
     */

    val manualExpenses =
        periodExpenses.sumOf {
            it.amount
        }


    /*
     * ==========================================
     * MANUTENÇÃO AUTOMÁTICA
     * ==========================================
     *
     * Primeiro descobrimos quantos DIAS
     * diferentes tiveram pelo menos uma corrida.
     *
     * Não contamos quantidade de corridas.
     *
     * Exemplo:
     *
     * 5 corridas no mesmo dia
     *
     * continua sendo apenas 1 manutenção.
     */

    val workedDays =
        periodEarnings
            .map {
                startOfDay(it.dateMillis)
            }
            .distinct()
            .size


    /*
     * Reserva diária.
     */

    val dailyMaintenance =
        if (monthlyMaintenance > 0)
            monthlyMaintenance / 30.0
        else
            0.0


    /*
     * Manutenção total do período.
     *
     * Se workedDays = 0:
     *
     * maintenance = 0
     *
     * Se trabalhou 1 dia:
     *
     * maintenance = mensal / 30
     *
     * Se trabalhou 5 dias:
     *
     * maintenance = mensal / 30 * 5
     */

    val maintenance =
        dailyMaintenance * workedDays


    return PeriodStats(

        gross = gross,

        expenses = manualExpenses,

        maintenance = maintenance,

        km =
            periodEarnings.sumOf {
                it.km
            },

        minutes =
            periodEarnings.sumOf {
                it.minutes
            },

        rides =
            periodEarnings.size
    )
}


/*
 * ==========================================
 * DESEMPENHO
 * ==========================================
 *
 * Mantido para compatibilidade com
 * outras partes do aplicativo.
 */

fun performanceOf(
    stats: PeriodStats,
    goals: Goals
): Pair<Performance, Int> {

    var score = 0

    val goalRatio =
        if (goals.daily > 0)
            stats.gross / goals.daily
        else
            0.0


    score += when {

        goalRatio >= 1.0 ->
            40

        goalRatio >= 0.7 ->
            28

        goalRatio >= 0.4 ->
            16

        goalRatio > 0.0 ->
            8

        else ->
            0
    }


    score += when {

        stats.net >= goals.daily * 0.6 ->
            25

        stats.net >= goals.daily * 0.35 ->
            16

        stats.net > 0 ->
            8

        else ->
            0
    }


    score += when {

        stats.perKm >= 2.0 ->
            20

        stats.perKm >= 1.5 ->
            14

        stats.perKm >= 1.0 ->
            8

        stats.perKm > 0 ->
            4

        else ->
            0
    }


    score += when {

        stats.perHour >= 40 ->
            15

        stats.perHour >= 30 ->
            11

        stats.perHour >= 20 ->
            6

        stats.perHour > 0 ->
            3

        else ->
            0
    }


    val level =
        when {

            score >= 80 ->
                Performance.META

            score >= 55 ->
                Performance.EVOLUINDO

            score >= 30 ->
                Performance.ABAIXO

            else ->
                Performance.RUIM
        }


    return level to score
}


fun performanceLabel(
    p: Performance
): String =
    when (p) {

        Performance.RUIM ->
            "Desempenho ruim"

        Performance.ABAIXO ->
            "Abaixo da media"

        Performance.EVOLUINDO ->
            "Evoluindo"

        Performance.META ->
            "Metas alcancadas"
    }


/*
 * ==========================================
 * CUSTO DE COMBUSTÍVEL
 * ==========================================
 *
 * Mantido somente para compatibilidade
 * com partes antigas do aplicativo.
 *
 * NÃO é usado para descontar combustível
 * automaticamente do lucro.
 *
 * O combustível real agora entra somente
 * quando o motorista lança um gasto na aba
 * "Gastos".
 */

fun fuelCostPerKm(
    fuelPrice: Double,
    consumption: Double
): Double =
    if (consumption > 0)
        fuelPrice / consumption
    else
        0.0


/*
 * ==========================================
 * INSIGHTS
 * ==========================================
 */

fun driverInsights(
    earnings: List<Earning>,
    expenses: List<Expense>
): List<String> {

    val out =
        mutableListOf<String>()


    if (earnings.isEmpty()) {

        out +=
            "Cadastre suas primeiras corridas para liberar a analise automatica."

        return out
    }


    /*
     * Melhor bloco de horário.
     */

    val byHour =
        earnings.groupBy {
            it.hour / 4
        }


    val bestBlock =
        byHour.maxByOrNull {
            entry ->
            entry.value.sumOf {
                it.amount
            }
        }


    if (bestBlock != null) {

        val start =
            bestBlock.key * 4

        out +=
            "Seu melhor horario de ganhos foi entre ${start}h e ${start + 4}h."
    }


    /*
     * ==========================================
     * COMPARAÇÃO SEMANAL
     * ==========================================
     *
     * Aqui não passamos manutenção porque os
     * insights antigos não têm acesso ao perfil.
     *
     * Portanto essa comparação continua usando
     * apenas os gastos lançados.
     */

    val thisWeek =
        statsFor(
            earnings = earnings,
            expenses = expenses,
            from = startOfWeek(),
            until = System.currentTimeMillis() + 1
        )


    val lastWeekStart =
        startOfWeek() -
                7L * 24L * 60L * 60L * 1000L


    val lastWeek =
        statsFor(
            earnings = earnings,
            expenses = expenses,
            from = lastWeekStart,
            until = startOfWeek()
        )


    if (lastWeek.gross > 0) {

        val diff =
            (
                (thisWeek.net - lastWeek.net) /
                        (
                            if (lastWeek.net != 0.0)
                                abs(lastWeek.net)
                            else
                                1.0
                            )
                ) * 100.0


        out +=
            if (diff >= 0)

                "Seu lucro aumentou ${dec(diff, 1)}% em relacao a semana passada."

            else

                "Seu lucro caiu ${dec(-diff, 1)}% em relacao a semana passada."


        if (
            thisWeek.perKm >
            lastWeek.perKm
        ) {

            out +=
                "Voce ganhou mais por KM nesta semana."

        } else {

            out +=
                "Sua media por KM caiu nesta semana. Avalie recusar corridas longas e baratas."
        }
    }


    /*
     * ==========================================
     * MELHOR PLATAFORMA
     * ==========================================
     */

    val byPlatform =
        earnings
            .groupBy {
                it.platform
            }
            .mapValues {
                entry ->
                entry.value.sumOf {
                    it.amount
                }
            }


    val bestPlatform =
        byPlatform.maxByOrNull {
            it.value
        }


    if (bestPlatform != null) {

        out +=
            "Plataforma que mais rendeu: ${bestPlatform.key} (${money(bestPlatform.value)})."
    }


    return out
}