package com.driverpro.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.driverpro.app.data.Earning
import com.driverpro.app.data.Expense
import com.driverpro.app.data.Goals
import com.driverpro.app.data.WorkedHours
import com.driverpro.app.ui.components.AdBanner
import com.driverpro.app.ui.components.GoalBar
import com.driverpro.app.ui.components.SectionTitle
import com.driverpro.app.ui.components.SimpleBarChart
import com.driverpro.app.ui.components.StatCard
import com.driverpro.app.ui.theme.Green
import com.driverpro.app.ui.theme.Orange
import com.driverpro.app.ui.theme.Red
import com.driverpro.app.ui.theme.Yellow
import com.driverpro.app.util.*
import com.driverpro.app.util.PdfReportGenerator

@Composable
fun ReportsScreen(
earnings: List<Earning>,
expenses: List<Expense>,
goals: Goals,
workedHours: List<WorkedHours>
) {

var selectedTab by remember {
    mutableStateOf(0)
}

Column(
    modifier =
        Modifier.fillMaxSize()
) {

    Text(
        text = "Relatórios",
        style =
            MaterialTheme.typography.headlineSmall,
        modifier =
            Modifier.padding(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp
            )
    )

    Spacer(
        Modifier.height(12.dp)
    )

    ScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 16.dp
    ) {

        Tab(
            selected = selectedTab == 0,
            onClick = {
                selectedTab = 0
            },
            text = {
                Text("Resumo")
            }
        )

        Tab(
            selected = selectedTab == 1,
            onClick = {
                selectedTab = 1
            },
            text = {
                Text("Semanas")
            }
        )

        Tab(
            selected = selectedTab == 2,
            onClick = {
                selectedTab = 2
            },
            text = {
                Text("Meses")
            }
        )

        Tab(
            selected = selectedTab == 3,
            onClick = {
                selectedTab = 3
            },
            text = {
                Text("Ano")
            }
        )
    }

    when (selectedTab) {

        0 -> {

            ReportsSummary(
                earnings = earnings,
                expenses = expenses,
                goals = goals,
                workedHours = workedHours
            )
        }

        1 -> {

            ReportWeeks(
                earnings = earnings,
                expenses = expenses,
                workedHours = workedHours
            )
        }

        2 -> {

            ReportMonths(
                earnings = earnings,
                expenses = expenses,
                workedHours = workedHours
            )
        }

        3 -> {

            ReportYear(
                earnings = earnings,
                expenses = expenses,
                workedHours = workedHours
            )
        }
    }
}

}

/*

* =========================================================
* BOTÃO DE COMPARTILHAR PDF
* =========================================================
  */

@Composable
private fun SharePdfButton(
title: String,
lines: List<String>
) {

val context =
    LocalContext.current

Button(
    onClick = {

        PdfReportGenerator.sharePdf(
            context = context,
            title = title,
            lines = lines
        )
    },
    modifier =
        Modifier.fillMaxWidth()
) {

    Icon(
        imageVector =
            Icons.Default.PictureAsPdf,
        contentDescription =
            "Compartilhar relatório em PDF"
    )

    Spacer(
        Modifier.width(8.dp)
    )

    Text(
        "Compartilhar relatório em PDF"
    )
}

}

/*

* =========================================================
* RESUMO
* =========================================================
  */

@Composable
private fun ReportsSummary(
earnings: List<Earning>,
expenses: List<Expense>,
goals: Goals,
workedHours: List<WorkedHours>
) {

val now =
    System.currentTimeMillis()

val today =
    startOfDay(now)

val weekStart =
    startOfWeek(now)

val weekEnd =
    weekStart +
            7L * 86_400_000L

val monthStart =
    startOfMonth(now)

val monthEnd =
    endOfMonth(now)

val day =
    statsFor(
        earnings,
        expenses,
        today,
        today + 86_400_000L
    )

val week =
    statsFor(
        earnings,
        expenses,
        weekStart,
        weekEnd
    )

val month =
    statsFor(
        earnings,
        expenses,
        monthStart,
        monthEnd
    )

fun workedMinutes(
    from: Long,
    until: Long
): Int {

    return workedHours
        .filter {
            it.dateMillis >= from &&
                    it.dateMillis < until
        }
        .sumOf {
            it.totalMinutes
        }
}

fun rideMinutes(
    from: Long,
    until: Long
): Int {

    return earnings
        .filter {
            it.dateMillis >= from &&
                    it.dateMillis < until
        }
        .sumOf {
            it.minutes
        }
}

fun idleMinutes(
    from: Long,
    until: Long
): Int {

    return (
        workedMinutes(
            from,
            until
        ) -
                rideMinutes(
                    from,
                    until
                )
        ).coerceAtLeast(0)
}

val dayWorked =
    workedMinutes(
        today,
        today + 86_400_000L
    )

val dayRide =
    rideMinutes(
        today,
        today + 86_400_000L
    )

val dayIdle =
    idleMinutes(
        today,
        today + 86_400_000L
    )

val weekWorked =
    workedMinutes(
        weekStart,
        weekEnd
    )

val weekRide =
    rideMinutes(
        weekStart,
        weekEnd
    )

val weekIdle =
    idleMinutes(
        weekStart,
        weekEnd
    )

val monthWorked =
    workedMinutes(
        monthStart,
        monthEnd
    )

val monthRide =
    rideMinutes(
        monthStart,
        monthEnd
    )

val monthIdle =
    idleMinutes(
        monthStart,
        monthEnd
    )

Column(
    modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp)
) {

    /*
     * =====================================================
     * HOJE
     * =====================================================
     */

    SectionTitle(
        "Hoje"
    )

    Row(
        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Bruto",
            money(day.gross),
            Green,
            Modifier.weight(1f)
        )

        StatCard(
            "Lucro",
            money(day.net),
            if (day.net >= 0)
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
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Corridas",
            "${day.rides}",
            Green,
            Modifier.weight(1f)
        )

        StatCard(
            "KM",
            dec(day.km, 1),
            Yellow,
            Modifier.weight(1f)
        )
    }

    Spacer(
        Modifier.height(8.dp)
    )

    Row(
        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Trabalhadas",
            formatReportMinutes(dayWorked),
            Yellow,
            Modifier.weight(1f)
        )

        StatCard(
            "Ociosas",
            formatReportMinutes(dayIdle),
            Orange,
            Modifier.weight(1f)
        )
    }

    Spacer(
        Modifier.height(8.dp)
    )

    StatCard(
        "Horas das corridas",
        formatReportMinutes(dayRide),
        Green,
        Modifier.fillMaxWidth()
    )

    Spacer(
        Modifier.height(16.dp)
    )

    /*
     * =====================================================
     * SEMANA ATUAL
     * =====================================================
     */

    SectionTitle(
        "Semana atual"
    )

    Row(
        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Ganhos",
            money(week.gross),
            Green,
            Modifier.weight(1f)
        )

        StatCard(
            "Lucro",
            money(week.net),
            if (week.net >= 0)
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
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Corridas",
            "${week.rides}",
            Green,
            Modifier.weight(1f)
        )

        StatCard(
            "Horas",
            formatReportMinutes(
                weekWorked
            ),
            Yellow,
            Modifier.weight(1f)
        )
    }

    Spacer(
        Modifier.height(8.dp)
    )

    StatCard(
        "Tempo ocioso",
        formatReportMinutes(
            weekIdle
        ),
        Orange,
        Modifier.fillMaxWidth()
    )

    Spacer(
        Modifier.height(16.dp)
    )

    /*
     * =====================================================
     * MÊS ATUAL
     * =====================================================
     */

    SectionTitle(
        "Mês atual"
    )

    Row(
        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Ganhos",
            money(month.gross),
            Green,
            Modifier.weight(1f)
        )

        StatCard(
            "Lucro",
            money(month.net),
            if (month.net >= 0)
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
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Corridas",
            "${month.rides}",
            Green,
            Modifier.weight(1f)
        )

        StatCard(
            "Horas",
            formatReportMinutes(
                monthWorked
            ),
            Yellow,
            Modifier.weight(1f)
        )
    }

    Spacer(
        Modifier.height(8.dp)
    )

    StatCard(
        "Tempo ocioso",
        formatReportMinutes(
            monthIdle
        ),
        Orange,
        Modifier.fillMaxWidth()
    )

    Spacer(
        Modifier.height(10.dp)
    )

    GoalBar(
        "Meta mensal",
        month.gross,
        goals.monthly
    )

    Spacer(
        Modifier.height(16.dp)
    )

    /*
     * =====================================================
     * MANUTENÇÃO
     * =====================================================
     */

    SectionTitle(
        "Manutenção"
    )

    StatCard(
        "Reserva de manutenção no mês",
        money(month.maintenance),
        Orange,
        Modifier.fillMaxWidth()
    )

    Spacer(
        Modifier.height(16.dp)
    )

    /*
     * =====================================================
     * PDF DO RESUMO
     * =====================================================
     */

    SharePdfButton(

        title =
            "Resumo DriverPro",

        lines =
            listOf(

                "RESUMO DO MOTORISTA",

                "",

                "HOJE",

                "Ganhos brutos: ${
                    money(day.gross)
                }",

                "Lucro líquido: ${
                    money(day.net)
                }",

                "Corridas: ${
                    day.rides
                }",

                "KM: ${
                    dec(day.km, 1)
                }",

                "Horas trabalhadas: ${
                    formatReportMinutes(dayWorked)
                }",

                "Tempo ocioso: ${
                    formatReportMinutes(dayIdle)
                }",

                "Horas em corridas: ${
                    formatReportMinutes(dayRide)
                }",

                "",

                "SEMANA ATUAL",

                "Ganhos: ${
                    money(week.gross)
                }",

                "Lucro: ${
                    money(week.net)
                }",

                "Corridas: ${
                    week.rides
                }",

                "Horas trabalhadas: ${
                    formatReportMinutes(weekWorked)
                }",

                "Tempo ocioso: ${
                    formatReportMinutes(weekIdle)
                }",

                "",

                "MÊS ATUAL",

                "Ganhos: ${
                    money(month.gross)
                }",

                "Lucro: ${
                    money(month.net)
                }",

                "Corridas: ${
                    month.rides
                }",

                "KM: ${
                    dec(month.km, 1)
                }",

                "Horas trabalhadas: ${
                    formatReportMinutes(monthWorked)
                }",

                "Tempo ocioso: ${
                    formatReportMinutes(monthIdle)
                }",

                "Manutenção: ${
                    money(month.maintenance)
                }",

                "Outros gastos: ${
                    money(month.expenses)
                }",

                "Custos totais: ${
                    money(month.totalCosts)
                }",

                "Ganho por KM: ${
                    money(month.perKm)
                }",

                "Ganho por hora: ${
                    money(month.perHour)
                }"
            )
    )

    Spacer(
        Modifier.height(16.dp)
    )

    AdBanner()

    Spacer(
        Modifier.height(70.dp)
    )
}

}

/*

* =========================================================
* SEMANAS
* =========================================================
  */

@Composable
private fun ReportWeeks(
earnings: List<Earning>,
expenses: List<Expense>,
workedHours: List<WorkedHours>
) {

val weeks =
    remember(
        earnings,
        expenses,
        workedHours
    ) {

        buildHistoricalWeeks(
            earnings,
            expenses,
            workedHours
        )
    }

val expandedWeeks =
    remember {
        mutableStateMapOf<String, Boolean>()
    }

Column(
    modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp)
) {

    SectionTitle(
        "Histórico das semanas"
    )

    Text(
        "Toque em uma semana para ver os detalhes.",
        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
    )

    Spacer(
        Modifier.height(12.dp)
    )

    val best =
        weeks.maxByOrNull {
            it.stats.gross
        }

    if (best != null) {

        InfoCard(
            "🏆 Melhor semana\n" +
                    "Semana ${best.number}: " +
                    "${money(best.stats.gross)}"
        )

        Spacer(
            Modifier.height(12.dp)
        )
    }

    weeks
        .reversed()
        .forEach { week ->

            val key =
                "week_${week.number}_${week.start}"

            val expanded =
                expandedWeeks[key] == true

            WeeklyHistoryCard(
                week = week,
                expanded = expanded,
                onClick = {

                    expandedWeeks[key] =
                        !expanded
                }
            )

            Spacer(
                Modifier.height(10.dp)
            )
        }

    Spacer(
        Modifier.height(70.dp)
    )
}

}

/*

* =========================================================
* CARD EXPANSÍVEL DA SEMANA
* =========================================================
  */

@Composable
private fun WeeklyHistoryCard(
week: HistoricalWeekData,
expanded: Boolean,
onClick: () -> Unit
) {

Card(
    modifier =
        Modifier.fillMaxWidth(),

    shape =
        RoundedCornerShape(16.dp),

    colors =
        CardDefaults.cardColors(
            containerColor =
                MaterialTheme
                    .colorScheme
                    .surface
        ),

    onClick = onClick
) {

    Column(
        modifier =
            Modifier.padding(16.dp)
    ) {

        Row(
            modifier =
                Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        "Semana ${week.number}",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )

                Spacer(
                    Modifier.height(2.dp)
                )

                Text(
                    text =
                        "${formatDate(week.start)} até " +
                                "${formatDate(week.end - 1)}",

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                Text(
                    text =
                        "${week.weekLabel} • " +
                                "${week.weekYear}",

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }

            Text(
                text =
                    if (expanded)
                        "▲"
                    else
                        "▼",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )
        }

        Spacer(
            Modifier.height(12.dp)
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            WeeklyMiniStat(
                title = "Ganhos",

                value =
                    money(
                        week.stats.gross
                    ),

                modifier =
                    Modifier.weight(1f)
            )

            WeeklyMiniStat(
                title = "Lucro",

                value =
                    money(
                        week.stats.net
                    ),

                modifier =
                    Modifier.weight(1f)
            )
        }

        if (expanded) {

            Spacer(
                Modifier.height(12.dp)
            )

            HorizontalDivider()

            Spacer(
                Modifier.height(12.dp)
            )

            WeeklyDetailRow(
                "🚗 Corridas",
                "${week.stats.rides}"
            )

            WeeklyDetailRow(
                "🛣️ KM",
                dec(
                    week.stats.km,
                    1
                )
            )

            WeeklyDetailRow(
                "⏱️ Trabalhadas",
                formatReportMinutes(
                    week.workedMinutes
                )
            )

            WeeklyDetailRow(
                "🟠 Ociosas",
                formatReportMinutes(
                    week.idleMinutes
                )
            )

            WeeklyDetailRow(
                "🔧 Manutenção",
                money(
                    week.stats.maintenance
                )
            )

            WeeklyDetailRow(
                "💳 Outros gastos",
                money(
                    week.stats.expenses
                )
            )

            WeeklyDetailRow(
                "💸 Custos totais",
                money(
                    week.stats.totalCosts
                )
            )

            WeeklyDetailRow(
                "📈 Ganho por KM",
                money(
                    week.stats.perKm
                )
            )

            WeeklyDetailRow(
                "⏰ Ganho por hora",
                money(
                    week.stats.perHour
                )
            )

            Spacer(
                Modifier.height(14.dp)
            )

            SharePdfButton(

                title =
                    "Relatorio Semana ${week.number}",

                lines =
                    listOf(

                        "RELATÓRIO SEMANAL",

                        "Semana ${week.number}",

                        "Período: ${
                            formatDate(week.start)
                        } até ${
                            formatDate(week.end - 1)
                        }",

                        "",

                        "Ganhos: ${
                            money(week.stats.gross)
                        }",

                        "Lucro líquido: ${
                            money(week.stats.net)
                        }",

                        "Corridas: ${
                            week.stats.rides
                        }",

                        "KM: ${
                            dec(week.stats.km, 1)
                        }",

                        "Horas trabalhadas: ${
                            formatReportMinutes(
                                week.workedMinutes
                            )
                        }",

                        "Tempo ocioso: ${
                            formatReportMinutes(
                                week.idleMinutes
                            )
                        }",

                        "Manutenção: ${
                            money(
                                week.stats.maintenance
                            )
                        }",

                        "Outros gastos: ${
                            money(
                                week.stats.expenses
                            )
                        }",

                        "Custos totais: ${
                            money(
                                week.stats.totalCosts
                            )
                        }",

                        "Ganho por KM: ${
                            money(
                                week.stats.perKm
                            )
                        }",

                        "Ganho por hora: ${
                            money(
                                week.stats.perHour
                            )
                        }"
                    )
            )
        }
    }
}

}

/*

* =========================================================
* MESES
* =========================================================
  */

@Composable
private fun ReportMonths(
earnings: List<Earning>,
expenses: List<Expense>,
workedHours: List<WorkedHours>
) {

val now =
    System.currentTimeMillis()

val months =
    remember(
        earnings,
        expenses,
        workedHours,
        now
    ) {

        buildHistoricalMonths(
            earnings,
            expenses,
            workedHours,
            now
        )
    }

val expandedMonths =
    remember {
        mutableStateMapOf<String, Boolean>()
    }

Column(
    modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp)
) {

    SectionTitle(
        "Histórico mensal"
    )

    Text(
        "Toque em um mês para ver os detalhes.",
        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
    )

    Spacer(
        Modifier.height(12.dp)
    )

    val best =
        months.maxByOrNull {
            it.stats.gross
        }

    if (best != null) {

        InfoCard(
            "🏆 Melhor mês\n" +
                    "${best.label}: " +
                    "${money(best.stats.gross)}"
        )

        Spacer(
            Modifier.height(12.dp)
        )
    }

    months
        .reversed()
        .forEach { month ->

            val key =
                "month_${month.start}"

            val expanded =
                expandedMonths[key] == true

            MonthlyHistoryCard(
                month = month,
                expanded = expanded,
                onClick = {

                    expandedMonths[key] =
                        !expanded
                }
            )

            Spacer(
                Modifier.height(10.dp)
            )
        }

    Spacer(
        Modifier.height(70.dp)
    )
}

}

/*

* =========================================================
* CARD EXPANSÍVEL DO MÊS
* =========================================================
  */

@Composable
private fun MonthlyHistoryCard(
month: HistoricalMonthData,
expanded: Boolean,
onClick: () -> Unit
) {

Card(
    modifier =
        Modifier.fillMaxWidth(),

    shape =
        RoundedCornerShape(16.dp),

    colors =
        CardDefaults.cardColors(
            containerColor =
                MaterialTheme
                    .colorScheme
                    .surface
        ),

    onClick = onClick
) {

    Column(
        modifier =
            Modifier.padding(16.dp)
    ) {

        Row(
            modifier =
                Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        month.label,

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )

                Spacer(
                    Modifier.height(2.dp)
                )

                Text(
                    text =
                        "${formatDate(month.start)} até " +
                                "${formatDate(month.end - 1)}",

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }

            Text(
                text =
                    if (expanded)
                        "▲"
                    else
                        "▼",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )
        }

        Spacer(
            Modifier.height(12.dp)
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            WeeklyMiniStat(
                title = "Ganhos",

                value =
                    money(
                        month.stats.gross
                    ),

                modifier =
                    Modifier.weight(1f)
            )

            WeeklyMiniStat(
                title = "Lucro",

                value =
                    money(
                        month.stats.net
                    ),

                modifier =
                    Modifier.weight(1f)
            )
        }

        if (expanded) {

            Spacer(
                Modifier.height(12.dp)
            )

            HorizontalDivider()

            Spacer(
                Modifier.height(12.dp)
            )

            WeeklyDetailRow(
                "🚗 Corridas",
                "${month.stats.rides}"
            )

            WeeklyDetailRow(
                "🛣️ KM",
                dec(
                    month.stats.km,
                    1
                )
            )

            WeeklyDetailRow(
                "⏱️ Trabalhadas",
                formatReportMinutes(
                    month.workedMinutes
                )
            )

            WeeklyDetailRow(
                "🟠 Ociosas",
                formatReportMinutes(
                    month.idleMinutes
                )
            )

            WeeklyDetailRow(
                "🔧 Manutenção",
                money(
                    month.stats.maintenance
                )
            )

            WeeklyDetailRow(
                "💳 Outros gastos",
                money(
                    month.stats.expenses
                )
            )

            WeeklyDetailRow(
                "💸 Custos totais",
                money(
                    month.stats.totalCosts
                )
            )

            WeeklyDetailRow(
                "📈 Ganho por KM",
                money(
                    month.stats.perKm
                )
            )

            WeeklyDetailRow(
                "⏰ Ganho por hora",
                money(
                    month.stats.perHour
                )
            )

            Spacer(
                Modifier.height(14.dp)
            )

            SharePdfButton(

                title =
                    "Relatorio ${month.label}",

                lines =
                    listOf(

                        "RELATÓRIO MENSAL",

                        "Período: ${
                            formatDate(month.start)
                        } até ${
                            formatDate(month.end - 1)
                        }",

                        "",

                        "Ganhos: ${
                            money(
                                month.stats.gross
                            )
                        }",

                        "Lucro líquido: ${
                            money(
                                month.stats.net
                            )
                        }",

                        "Corridas: ${
                            month.stats.rides
                        }",

                        "KM: ${
                            dec(
                                month.stats.km,
                                1
                            )
                        }",

                        "Horas trabalhadas: ${
                            formatReportMinutes(
                                month.workedMinutes
                            )
                        }",

                        "Tempo ocioso: ${
                            formatReportMinutes(
                                month.idleMinutes
                            )
                        }",

                        "Manutenção: ${
                            money(
                                month.stats.maintenance
                            )
                        }",

                        "Outros gastos: ${
                            money(
                                month.stats.expenses
                            )
                        }",

                        "Custos totais: ${
                            money(
                                month.stats.totalCosts
                            )
                        }",

                        "Ganho por KM: ${
                            money(
                                month.stats.perKm
                            )
                        }",

                        "Ganho por hora: ${
                            money(
                                month.stats.perHour
                            )
                        }"
                    )
            )
        }
    }
}

}

/*

* =========================================================
* CARD DO MÊS DENTRO DO ANO
* =========================================================
  */

@Composable
private fun AnnualMonthCard(
month: HistoricalMonthData,
expanded: Boolean,
onClick: () -> Unit
) {

Card(
    modifier =
        Modifier.fillMaxWidth(),

    shape =
        RoundedCornerShape(16.dp),

    colors =
        CardDefaults.cardColors(
            containerColor =
                MaterialTheme
                    .colorScheme
                    .surface
        ),

    onClick = onClick
) {

    Column(
        modifier =
            Modifier.padding(16.dp)
    ) {

        Row(
            modifier =
                Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        month.label,

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )

                Spacer(
                    Modifier.height(2.dp)
                )

                Text(
                    text =
                        "${formatDate(month.start)} até " +
                                "${formatDate(month.end - 1)}",

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }

            Text(
                text =
                    if (expanded)
                        "▲"
                    else
                        "▼",

                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )
        }

        Spacer(
            Modifier.height(12.dp)
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            WeeklyMiniStat(
                title = "Ganhos",

                value =
                    money(
                        month.stats.gross
                    ),

                modifier =
                    Modifier.weight(1f)
            )

            WeeklyMiniStat(
                title = "Lucro",

                value =
                    money(
                        month.stats.net
                    ),

                modifier =
                    Modifier.weight(1f)
            )
        }

        if (expanded) {

            Spacer(
                Modifier.height(12.dp)
            )

            HorizontalDivider()

            Spacer(
                Modifier.height(12.dp)
            )

            WeeklyDetailRow(
                "🚗 Corridas",
                "${month.stats.rides}"
            )

            WeeklyDetailRow(
                "🛣️ KM",
                dec(
                    month.stats.km,
                    1
                )
            )

            WeeklyDetailRow(
                "⏱️ Trabalhadas",
                formatReportMinutes(
                    month.workedMinutes
                )
            )

            WeeklyDetailRow(
                "🟠 Ociosas",
                formatReportMinutes(
                    month.idleMinutes
                )
            )

            WeeklyDetailRow(
                "🔧 Manutenção",
                money(
                    month.stats.maintenance
                )
            )

            WeeklyDetailRow(
                "💳 Outros gastos",
                money(
                    month.stats.expenses
                )
            )

            WeeklyDetailRow(
                "💸 Custos totais",
                money(
                    month.stats.totalCosts
                )
            )

            WeeklyDetailRow(
                "📈 Ganho por KM",
                money(
                    month.stats.perKm
                )
            )

            WeeklyDetailRow(
                "⏰ Ganho por hora",
                money(
                    month.stats.perHour
                )
            )

            Spacer(
                Modifier.height(14.dp)
            )

            SharePdfButton(

                title =
                    "Relatorio ${month.label}",

                lines =
                    listOf(

                        "RELATÓRIO MENSAL",

                        "Período: ${
                            formatDate(month.start)
                        } até ${
                            formatDate(month.end - 1)
                        }",

                        "",

                        "Ganhos: ${
                            money(
                                month.stats.gross
                            )
                        }",

                        "Lucro líquido: ${
                            money(
                                month.stats.net
                            )
                        }",

                        "Corridas: ${
                            month.stats.rides
                        }",

                        "KM: ${
                            dec(
                                month.stats.km,
                                1
                            )
                        }",

                        "Horas trabalhadas: ${
                            formatReportMinutes(
                                month.workedMinutes
                            )
                        }",

                        "Tempo ocioso: ${
                            formatReportMinutes(
                                month.idleMinutes
                            )
                        }",

                        "Manutenção: ${
                            money(
                                month.stats.maintenance
                            )
                        }",

                        "Outros gastos: ${
                            money(
                                month.stats.expenses
                            )
                        }",

                        "Custos totais: ${
                            money(
                                month.stats.totalCosts
                            )
                        }",

                        "Ganho por KM: ${
                            money(
                                month.stats.perKm
                            )
                        }",

                        "Ganho por hora: ${
                            money(
                                month.stats.perHour
                            )
                        }"
                    )
            )
        }
    }
}

}

/*

* =========================================================
* ANO
* =========================================================
  */

@Composable
private fun ReportYear(
earnings: List<Earning>,
expenses: List<Expense>,
workedHours: List<WorkedHours>
) {

val now =
    System.currentTimeMillis()

val yearStart =
    startOfYear(now)

val yearEnd =
    endOfYear(now)

val stats =
    statsFor(
        earnings,
        expenses,
        yearStart,
        yearEnd
    )

val worked =
    workedHours
        .filter {
            it.dateMillis >= yearStart &&
                    it.dateMillis < yearEnd
        }
        .sumOf {
            it.totalMinutes
        }

val ridesMinutes =
    earnings
        .filter {
            it.dateMillis >= yearStart &&
                    it.dateMillis < yearEnd
        }
        .sumOf {
            it.minutes
        }

val idle =
    (worked - ridesMinutes)
        .coerceAtLeast(0)

val months =
    remember(
        earnings,
        expenses,
        workedHours,
        now
    ) {

        buildHistoricalMonths(
            earnings,
            expenses,
            workedHours,
            now
        )
    }

val expandedMonths =
    remember {
        mutableStateMapOf<String, Boolean>()
    }

val bestMonth =
    months.maxByOrNull {
        it.stats.gross
    }

val yearLabel =
    java.text.SimpleDateFormat(
        "yyyy",
        java.util.Locale("pt", "BR")
    ).format(now)

Column(
    modifier =
        Modifier
            .fillMaxSize()
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp)
) {

    SectionTitle(
        "Relatório anual $yearLabel"
    )

    Text(
        "Visão geral de todos os seus resultados neste ano.",
        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
    )

    Spacer(
        Modifier.height(12.dp)
    )

    Row(
        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Ganhos",
            money(stats.gross),
            Green,
            Modifier.weight(1f)
        )

        StatCard(
            "Lucro",
            money(stats.net),
            if (stats.net >= 0)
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
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Corridas",
            "${stats.rides}",
            Green,
            Modifier.weight(1f)
        )

        StatCard(
            "KM",
            dec(stats.km, 1),
            Yellow,
            Modifier.weight(1f)
        )
    }

    Spacer(
        Modifier.height(8.dp)
    )

    Row(
        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        StatCard(
            "Trabalhadas",
            formatReportMinutes(worked),
            Yellow,
            Modifier.weight(1f)
        )

        StatCard(
            "Ociosas",
            formatReportMinutes(idle),
            Orange,
            Modifier.weight(1f)
        )
    }

    Spacer(
        Modifier.height(8.dp)
    )

    StatCard(
        "Manutenção",
        money(stats.maintenance),
        Orange,
        Modifier.fillMaxWidth()
    )

    Spacer(
        Modifier.height(14.dp)
    )

    /*
     * =====================================================
     * PDF ANUAL
     * =====================================================
     */

    SharePdfButton(

        title =
            "Relatorio Anual DriverPro",

        lines =
            buildList {

                add(
                    "RELATÓRIO ANUAL"
                )

                add(
                    "Ano: $yearLabel"
                )

                add("")

                add(
                    "Ganhos: ${
                        money(stats.gross)
                    }"
                )

                add(
                    "Lucro líquido: ${
                        money(stats.net)
                    }"
                )

                add(
                    "Corridas: ${
                        stats.rides
                    }"
                )

                add(
                    "KM: ${
                        dec(stats.km, 1)
                    }"
                )

                add(
                    "Horas trabalhadas: ${
                        formatReportMinutes(worked)
                    }"
                )

                add(
                    "Tempo ocioso: ${
                        formatReportMinutes(idle)
                    }"
                )

                add(
                    "Manutenção: ${
                        money(stats.maintenance)
                    }"
                )

                add(
                    "Outros gastos: ${
                        money(stats.expenses)
                    }"
                )

                add(
                    "Custos totais: ${
                        money(stats.totalCosts)
                    }"
                )

                add(
                    "Ganho por KM: ${
                        money(stats.perKm)
                    }"
                )

                add(
                    "Ganho por hora: ${
                        money(stats.perHour)
                    }"
                )

                add("")

                add(
                    "EVOLUÇÃO MENSAL"
                )

                months.forEach { month ->

                    add(
                        "${month.label}: " +
                                "Ganhos ${
                                    money(
                                        month.stats.gross
                                    )
                                } | " +
                                "Lucro ${
                                    money(
                                        month.stats.net
                                    )
                                }"
                    )
                }
            }
    )

    Spacer(
        Modifier.height(16.dp)
    )

    if (bestMonth != null) {

        InfoCard(
            "🏆 Melhor mês\n" +
                    "${bestMonth.label}\n\n" +
                    "💰 Ganhos: " +
                    money(
                        bestMonth.stats.gross
                    ) +
                    "\n" +
                    "💵 Lucro: " +
                    money(
                        bestMonth.stats.net
                    )
        )

        Spacer(
            Modifier.height(16.dp)
        )
    }

    SectionTitle(
        "Evolução por mês"
    )

    Text(
        "Ganhos brutos de cada mês.",
        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
    )

    Spacer(
        Modifier.height(8.dp)
    )

    if (months.isNotEmpty()) {

        SimpleBarChart(

            values =
                months.map {
                    it.stats.gross
                },

            labels =
                months.map {
                    it.label
                        .substringBefore(" ")
                        .take(3)
                }
        )
    }

    Spacer(
        Modifier.height(20.dp)
    )

    SectionTitle(
        "Meses do ano"
    )

    Text(
        "Toque em um mês para ver todos os detalhes.",
        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
    )

    Spacer(
        Modifier.height(12.dp)
    )

    months
        .reversed()
        .forEach { month ->

            val key =
                "year_month_${month.start}"

            val expanded =
                expandedMonths[key] == true

            AnnualMonthCard(
                month = month,
                expanded = expanded,
                onClick = {

                    expandedMonths[key] =
                        !expanded
                }
            )

            Spacer(
                Modifier.height(10.dp)
            )
        }

    Spacer(
        Modifier.height(70.dp)
    )
}

}

/*

* =========================================================
* MINI ESTATÍSTICA
* =========================================================
  */

@Composable
private fun WeeklyMiniStat(
title: String,
value: String,
modifier: Modifier = Modifier
) {

Surface(
    modifier = modifier,

    shape =
        RoundedCornerShape(12.dp),

    color =
        MaterialTheme
            .colorScheme
            .surfaceVariant
) {

    Column(
        modifier =
            Modifier.padding(10.dp)
    ) {

        Text(
            text = title,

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
            Modifier.height(2.dp)
        )

        Text(
            text = value,

            style =
                MaterialTheme
                    .typography
                    .titleSmall
        )
    }
}

}

/*

* =========================================================
* LINHA DE DETALHE
* =========================================================
  */

@Composable
private fun WeeklyDetailRow(
label: String,
value: String
) {

Row(
    modifier =
        Modifier
            .fillMaxWidth()
            .padding(
                vertical = 5.dp
            ),

    horizontalArrangement =
        Arrangement.SpaceBetween
) {

    Text(
        text = label,

        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
    )

    Text(
        text = value,

        style =
            MaterialTheme
                .typography
                .bodyMedium
    )
}

}

/*

* =========================================================
* MODELOS INTERNOS
* =========================================================
  */

private data class HistoricalWeekData(
val number: Int,
val weekYear: Int,
val weekNumber: Int,
val weekLabel: String,
val start: Long,
val end: Long,
val stats: PeriodStats,
val workedMinutes: Int
) {

val idleMinutes: Int
    get() {

        val rideMinutes =
            stats.minutes

        return (
            workedMinutes -
                    rideMinutes
            ).coerceAtLeast(0)
    }

}

private data class HistoricalMonthData(
val label: String,
val start: Long,
val end: Long,
val stats: PeriodStats,
val workedMinutes: Int
) {

val idleMinutes: Int
    get() {

        val rideMinutes =
            stats.minutes

        return (
            workedMinutes -
                    rideMinutes
            ).coerceAtLeast(0)
    }

}

/*

* =========================================================
* CONSTRUIR SEMANAS
* =========================================================
  */

private fun buildHistoricalWeeks(
earnings: List<Earning>,
expenses: List<Expense>,
workedHours: List<WorkedHours>
): List<HistoricalWeekData> {

val now =
    System.currentTimeMillis()

val firstDate =
    listOfNotNull(

        earnings.minOfOrNull {
            it.dateMillis
        },

        expenses.minOfOrNull {
            it.dateMillis
        },

        workedHours.minOfOrNull {
            it.dateMillis
        }

    ).minOrNull()
        ?: now

var currentWeek =
    weekInfo(
        firstDate
    )

val latestWeek =
    weekInfo(
        now
    )

val result =
    mutableListOf<HistoricalWeekData>()

var number = 1

while (
    currentWeek.start <= latestWeek.start
) {

    val stats =
        statsFor(
            earnings = earnings,
            expenses = expenses,
            from = currentWeek.start,
            until = currentWeek.end
        )

    val worked =
        workedHours
            .filter {

                it.dateMillis >=
                        currentWeek.start &&

                        it.dateMillis <
                        currentWeek.end
            }
            .sumOf {
                it.totalMinutes
            }

    result +=
        HistoricalWeekData(

            number = number,

            weekYear =
                currentWeek.weekYear,

            weekNumber =
                currentWeek.week,

            weekLabel =
                "Semana ${currentWeek.week}",

            start =
                currentWeek.start,

            end =
                currentWeek.end,

            stats =
                stats,

            workedMinutes =
                worked
        )

    currentWeek =
        nextWeek(
            currentWeek
        )

    number++
}

return result

}

/*

* =========================================================
* CONSTRUIR MESES
* =========================================================
  */

private fun buildHistoricalMonths(
earnings: List<Earning>,
expenses: List<Expense>,
workedHours: List<WorkedHours>,
now: Long
): List<HistoricalMonthData> {

val firstDate =
    listOfNotNull(

        earnings.minOfOrNull {
            it.dateMillis
        },

        expenses.minOfOrNull {
            it.dateMillis
        },

        workedHours.minOfOrNull {
            it.dateMillis
        }

    ).minOrNull()
        ?: now

val result =
    mutableListOf<HistoricalMonthData>()

var start =
    startOfMonth(
        firstDate
    )

val current =
    startOfMonth(
        now
    )

while (
    start <= current
) {

    val end =
        endOfMonth(
            start
        )

    val stats =
        statsFor(
            earnings,
            expenses,
            start,
            end
        )

    val worked =
        workedHours
            .filter {

                it.dateMillis >=
                        start &&

                        it.dateMillis <
                        end
            }
            .sumOf {
                it.totalMinutes
            }

    result +=
        HistoricalMonthData(

            label =
                formatDate(
                    start,
                    "MMMM yyyy"
                ),

            start =
                start,

            end =
                end,

            stats =
                stats,

            workedMinutes =
                worked
        )

    val calendar =
        java.util.Calendar
            .getInstance()
            .apply {

                timeInMillis =
                    start

                add(
                    java.util.Calendar.MONTH,
                    1
                )
            }

    start =
        calendar.timeInMillis
}

return result

}

/*

* =========================================================
* CARD DE INFORMAÇÃO
* =========================================================
  */

@Composable
private fun InfoCard(
text: String
) {

Card(

    shape =
        RoundedCornerShape(14.dp),

    colors =
        CardDefaults.cardColors(
            containerColor =
                MaterialTheme
                    .colorScheme
                    .surface
        ),

    modifier =
        Modifier.fillMaxWidth()

) {

    Text(
        text = text,

        modifier =
            Modifier.padding(14.dp),

        style =
            MaterialTheme
                .typography
                .bodyMedium
    )
}

}

/*

* =========================================================
* DATA — SEMANA
* =========================================================
  */

private data class WeekInfo(
val start: Long,
val end: Long,
val week: Int,
val weekYear: Int
)

private fun weekInfo(
millis: Long
): WeekInfo {

val calendar =
    java.util.Calendar
        .getInstance()
        .apply {

            timeInMillis =
                startOfWeek(
                    millis
                )
        }

val start =
    calendar.timeInMillis

calendar.add(
    java.util.Calendar.DAY_OF_YEAR,
    7
)

val end =
    calendar.timeInMillis

val infoCalendar =
    java.util.Calendar
        .getInstance()
        .apply {

            timeInMillis =
                start
        }

return WeekInfo(

    start =
        start,

    end =
        end,

    week =
        infoCalendar.get(
            java.util.Calendar.WEEK_OF_YEAR
        ),

    weekYear =
        infoCalendar.get(
            java.util.Calendar.YEAR
        )
)

}

private fun nextWeek(
current: WeekInfo
): WeekInfo {

return weekInfo(
    current.end
)

}

/*

* =========================================================
* FORMATAÇÃO
* =========================================================
  */

private fun formatReportMinutes(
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

/*

* =========================================================
* DATA — ANO
* =========================================================
  */

private fun startOfYear(
millis: Long
): Long {

val calendar =
    java.util.Calendar
        .getInstance()
        .apply {

            timeInMillis =
                millis

            set(
                java.util.Calendar.MONTH,
                java.util.Calendar.JANUARY
            )

            set(
                java.util.Calendar.DAY_OF_MONTH,
                1
            )

            set(
                java.util.Calendar.HOUR_OF_DAY,
                0
            )

            set(
                java.util.Calendar.MINUTE,
                0
            )

            set(
                java.util.Calendar.SECOND,
                0
            )

            set(
                java.util.Calendar.MILLISECOND,
                0
            )
        }

return calendar.timeInMillis

}

private fun endOfYear(
millis: Long
): Long {

val calendar =
    java.util.Calendar
        .getInstance()
        .apply {

            timeInMillis =
                startOfYear(millis)

            add(
                java.util.Calendar.YEAR,
                1
            )
        }

return calendar.timeInMillis

}