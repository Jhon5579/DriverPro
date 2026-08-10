package com.driverpro.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.driverpro.app.data.Earning
import com.driverpro.app.data.Expense
import com.driverpro.app.data.Goals
import com.driverpro.app.data.WorkedHours
import com.driverpro.app.ui.theme.Green
import com.driverpro.app.ui.theme.Orange
import com.driverpro.app.ui.theme.Red
import com.driverpro.app.ui.theme.Yellow
import com.driverpro.app.util.*
import java.util.Calendar

private data class HistoricalWeek(
val number: Int,
val start: Long,
val end: Long,
val stats: PeriodStats,
val workedMinutes: Int,
val rideMinutes: Int
) {
val idleMinutes: Int
get() = (workedMinutes - rideMinutes).coerceAtLeast(0)
}

@Composable
fun ReportHistoryScreen(
earnings: List<Earning>,
expenses: List<Expense>,
goals: Goals,
workedHours: List<WorkedHours>
) {

val now = System.currentTimeMillis()

/*
 * =========================================================
 * SEMANAS DO ANO ATUAL
 * =========================================================
 *
 * As semanas são calculadas diretamente pelas datas
 * existentes no banco.
 *
 * Não criamos uma tabela nova no Room.
 */

val weeks = remember(
    earnings,
    expenses,
    workedHours,
    goals
) {

    val calendar =
        Calendar.getInstance().apply {
            timeInMillis = now
        }

    calendar.set(
        Calendar.MONTH,
        Calendar.JANUARY
    )

    calendar.set(
        Calendar.DAY_OF_MONTH,
        1
    )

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

    val yearStart =
        calendar.timeInMillis

    val result =
        mutableListOf<HistoricalWeek>()

    var weekStart =
        startOfWeek(yearStart)

    var weekNumber = 1

    while (weekStart < now) {

        val weekEnd =
            weekStart +
                    7L * 24L * 60L * 60L * 1000L

        val stats =
            statsFor(
                earnings = earnings,
                expenses = expenses,
                from = weekStart,
                until = weekEnd
            )

        val workedMinutes =
            workedHours
                .filter {
                    it.dateMillis >= weekStart &&
                            it.dateMillis < weekEnd
                }
                .sumOf {
                    it.totalMinutes
                }

        val rideMinutes =
            earnings
                .filter {
                    it.dateMillis >= weekStart &&
                            it.dateMillis < weekEnd
                }
                .sumOf {
                    it.minutes
                }

        result +=
            HistoricalWeek(
                number = weekNumber,
                start = weekStart,
                end = weekEnd,
                stats = stats,
                workedMinutes = workedMinutes,
                rideMinutes = rideMinutes
            )

        weekStart =
            weekEnd

        weekNumber++
    }

    result
}

/*
 * Mostramos primeiro as semanas mais recentes.
 */

val orderedWeeks =
    weeks.reversed()

val bestWeek =
    weeks.maxByOrNull {
        it.stats.gross
    }

val worstWeek =
    weeks
        .filter {
            it.stats.gross > 0
        }
        .minByOrNull {
            it.stats.gross
        }

Column(
    modifier =
        Modifier
            .fillMaxSize()
            .padding(16.dp)
) {

    Text(
        text = "Histórico semanal",
        style =
            MaterialTheme
                .typography
                .headlineSmall
    )

    Spacer(
        Modifier.height(6.dp)
    )

    Text(
        text =
            "Veja quanto você ganhou, trabalhou e ficou ocioso em cada semana.",
        style =
            MaterialTheme
                .typography
                .bodyMedium,
        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
    )

    Spacer(
        Modifier.height(16.dp)
    )

    /*
     * =====================================================
     * MELHOR E PIOR SEMANA
     * =====================================================
     */

    if (bestWeek != null) {

        Card(
            modifier =
                Modifier.fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        Green.copy(
                            alpha = 0.12f
                        )
                )
        ) {

            Column(
                Modifier.padding(14.dp)
            ) {

                Text(
                    "🏆 Melhor semana",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    color = Green
                )

                Spacer(
                    Modifier.height(4.dp)
                )

                Text(
                    "Semana ${bestWeek.number} • " +
                            "${money(bestWeek.stats.gross)}"
                )

                Text(
                    "${bestWeek.stats.rides} corridas • " +
                            "${formatMinutes(bestWeek.workedMinutes)} trabalhadas"
                )
            }
        }

        Spacer(
            Modifier.height(10.dp)
        )
    }

    if (worstWeek != null) {

        Card(
            modifier =
                Modifier.fillMaxWidth(),
            colors =
                CardDefaults.cardColors(
                    containerColor =
                        Red.copy(
                            alpha = 0.10f
                        )
                )
        ) {

            Column(
                Modifier.padding(14.dp)
            ) {

                Text(
                    "📉 Semana de menor faturamento",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    color = Red
                )

                Spacer(
                    Modifier.height(4.dp)
                )

                Text(
                    "Semana ${worstWeek.number} • " +
                            "${money(worstWeek.stats.gross)}"
                )
            }
        }

        Spacer(
            Modifier.height(16.dp)
        )
    }

    /*
     * =====================================================
     * LISTA DE SEMANAS
     * =====================================================
     */

    LazyColumn(
        verticalArrangement =
            Arrangement.spacedBy(10.dp),
        modifier =
            Modifier.fillMaxSize()
    ) {

        items(
            items = orderedWeeks,
            key = {
                it.number
            }
        ) { week ->

            WeekCard(
                week = week,
                previous =
                    weeks
                        .firstOrNull {
                            it.number ==
                                    week.number - 1
                        }
            )
        }
    }
}

}

@Composable
private fun WeekCard(
week: HistoricalWeek,
previous: HistoricalWeek?
) {

val comparisonText =
    if (
        previous != null &&
        previous.stats.gross > 0
    ) {

        val difference =
            (
                (
                    week.stats.gross -
                            previous.stats.gross
                ) /
                        previous.stats.gross
                ) * 100.0

        if (difference >= 0) {

            "▲ ${dec(difference, 1)}% acima da semana anterior"

        } else {

            "▼ ${dec(-difference, 1)}% abaixo da semana anterior"
        }

    } else {

        "Sem comparação disponível"
    }

val comparisonColor =
    if (
        previous != null &&
        week.stats.gross >=
                previous.stats.gross
    ) {
        Green
    } else {
        Red
    }

Card(
    modifier =
        Modifier.fillMaxWidth(),
    shape =
        MaterialTheme
            .shapes
            .large
) {

    Column(
        Modifier.padding(16.dp)
    ) {

        Text(
            "Semana ${week.number}",
            style =
                MaterialTheme
                    .typography
                    .titleLarge
        )

        Spacer(
            Modifier.height(4.dp)
        )

        Text(
            "${formatDate(week.start)} até " +
                    "${formatDate(week.end - 1)}",
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        Spacer(
            Modifier.height(14.dp)
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            MiniStat(
                "Ganhos",
                money(week.stats.gross),
                Green,
                Modifier.weight(1f)
            )

            MiniStat(
                "Lucro",
                money(week.stats.net),
                if (week.stats.net >= 0)
                    Green
                else
                    Red,
                Modifier.weight(1f)
            )
        }

        Spacer(
            Modifier.height(8.dp)
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            MiniStat(
                "Corridas",
                "${week.stats.rides}",
                Green,
                Modifier.weight(1f)
            )

            MiniStat(
                "KM",
                dec(week.stats.km, 1),
                Yellow,
                Modifier.weight(1f)
            )
        }

        Spacer(
            Modifier.height(8.dp)
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            MiniStat(
                "Trabalhadas",
                formatMinutes(
                    week.workedMinutes
                ),
                Yellow,
                Modifier.weight(1f)
            )

            MiniStat(
                "Ociosas",
                formatMinutes(
                    week.idleMinutes
                ),
                Orange,
                Modifier.weight(1f)
            )
        }

        Spacer(
            Modifier.height(10.dp)
        )

        Text(
            comparisonText,
            color = comparisonColor,
            style =
                MaterialTheme
                    .typography
                    .bodyMedium
        )
    }
}

}

@Composable
private fun MiniStat(
label: String,
value: String,
color: androidx.compose.ui.graphics.Color,
modifier: Modifier
) {

Card(
    modifier = modifier,
    colors =
        CardDefaults.cardColors(
            containerColor =
                color.copy(
                    alpha = 0.10f
                )
        )
) {

    Column(
        Modifier.padding(10.dp)
    ) {

        Text(
            label,
            style =
                MaterialTheme
                    .typography
                    .labelMedium,
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        Spacer(
            Modifier.height(3.dp)
        )

        Text(
            value,
            style =
                MaterialTheme
                    .typography
                    .titleMedium,
            color = color
        )
    }
}

}

/*

* =========================================================
* FORMATAÇÃO
* =========================================================
  */

private fun formatMinutes(
totalMinutes: Int
): String {

val hours =
    totalMinutes / 60

val minutes =
    totalMinutes % 60

return when {

    hours > 0 &&
            minutes > 0 ->
        "${hours}h ${minutes}min"

    hours > 0 ->
        "${hours}h"

    else ->
        "${minutes}min"
}

}