package com.driverpro.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.driverpro.app.data.DriverProfile
import com.driverpro.app.data.Earning
import com.driverpro.app.data.Expense
import com.driverpro.app.data.Goals
import com.driverpro.app.data.WorkedHours
import com.driverpro.app.ui.components.AdBanner
import com.driverpro.app.ui.components.SectionTitle
import com.driverpro.app.ui.components.StatCard
import com.driverpro.app.ui.theme.Green
import com.driverpro.app.ui.theme.Orange
import com.driverpro.app.ui.theme.Red
import com.driverpro.app.ui.theme.Yellow
import com.driverpro.app.util.dec
import com.driverpro.app.util.endOfMonth
import com.driverpro.app.util.money
import com.driverpro.app.util.startOfDay
import com.driverpro.app.util.startOfMonth
import com.driverpro.app.util.startOfWeek
import com.driverpro.app.util.statsFor

@Composable
fun DashboardScreen(
    profile: DriverProfile,
    goals: Goals,
    earnings: List<Earning>,
    expenses: List<Expense>,
    workedHours: List<WorkedHours>
) {

    val now = System.currentTimeMillis()

    /*
     * =========================================================
     * PERÍODOS
     * =========================================================
     */

    val todayStart =
        startOfDay(now)

    val todayEnd =
        todayStart + 86_400_000L


    /*
     * =========================================================
     * RESUMO FINANCEIRO
     * =========================================================
     */

    val day = statsFor(
        earnings = earnings,
        expenses = expenses,
        from = todayStart,
        until = todayEnd,
        monthlyMaintenance =
            profile.monthlyMaintenance
    )


    val week = statsFor(
        earnings = earnings,
        expenses = expenses,
        from = startOfWeek(now),
        until = now + 1,
        monthlyMaintenance =
            profile.monthlyMaintenance
    )


    val month = statsFor(
        earnings = earnings,
        expenses = expenses,
        from = startOfMonth(now),
        until = endOfMonth(now),
        monthlyMaintenance =
            profile.monthlyMaintenance
    )


    /*
     * =========================================================
     * HORAS REGISTRADAS DO DIA
     * =========================================================
     *
     * Agora NÃO usamos mais day.hours para representar
     * as horas totais trabalhadas.
     *
     * O motorista informa manualmente quantas horas ficou
     * trabalhando naquele dia.
     */

    val todayWorkedHours =
        workedHours
            .firstOrNull {
                it.dateMillis == todayStart
            }


    val registeredMinutes =
        todayWorkedHours
            ?.totalMinutes
            ?: 0


    val registeredHours =
        registeredMinutes / 60.0


    /*
     * =========================================================
     * HORAS DAS CORRIDAS
     * =========================================================
     *
     * Calculadas automaticamente somando o tempo das
     * corridas registradas hoje.
     */

    val raceMinutes =
        earnings
            .filter {
                it.dateMillis >= todayStart &&
                        it.dateMillis < todayEnd
            }
            .sumOf {
                it.minutes
            }


    val raceHours =
        raceMinutes / 60.0


    /*
     * =========================================================
     * TEMPO OCIOSO
     * =========================================================
     *
     * Exemplo:
     *
     * Horas registradas = 8h
     * Horas das corridas = 5h30
     *
     * Ocioso = 2h30
     *
     * Nunca deixamos o valor negativo.
     */

    val idleMinutes =
        (
            registeredMinutes -
                    raceMinutes
            ).coerceAtLeast(0)


    val idleHours =
        idleMinutes / 60.0


    /*
     * =========================================================
     * MÉDIA POR CORRIDA
     * =========================================================
     */

    val averageRide =
        if (day.rides > 0) {

            day.gross /
                    day.rides

        } else {

            0.0
        }


    /*
     * =========================================================
     * LUCRO REAL
     * =========================================================
     *
     * GANHOS
     * - GASTOS LANÇADOS
     * - MANUTENÇÃO AUTOMÁTICA
     *
     * Combustível e Passe só entram quando lançados
     * manualmente na aba Gastos.
     */

    val realProfit =
        day.net


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme
                    .colorScheme
                    .background
            )
            .verticalScroll(
                rememberScrollState()
            )
            .padding(16.dp)
    ) {


        /*
         * =========================================================
         * PERFIL DO MOTORISTA
         * =========================================================
         */

        Card(
            modifier =
                Modifier.fillMaxWidth(),

            shape =
                RoundedCornerShape(20.dp),

            colors =
                CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surface
                ),

            elevation =
                CardDefaults
                    .cardElevation(4.dp)
        ) {

            Row(
                modifier =
                    Modifier.padding(16.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Box(
                    modifier =
                        Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                Green.copy(
                                    alpha = 0.15f
                                )
                            ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    if (
                        profile.photoUri != null
                    ) {

                        AsyncImage(
                            model =
                                profile.photoUri,

                            contentDescription =
                                null,

                            contentScale =
                                ContentScale.Crop,

                            modifier =
                                Modifier.fillMaxSize()
                        )

                    } else {

                        Text(
                            text =
                                profile.name
                                    .take(1)
                                    .uppercase()
                                    .ifBlank {
                                        "D"
                                    },

                            style =
                                MaterialTheme
                                    .typography
                                    .headlineLarge,

                            color =
                                Green
                        )
                    }
                }


                Spacer(
                    Modifier.width(14.dp)
                )


                Column {

                    Text(
                        text =
                            profile.name
                                .ifBlank {
                                    "Motorista"
                                },

                        style =
                            MaterialTheme
                                .typography
                                .titleLarge
                    )


                    Text(
                        text =
                            listOf(
                                profile.vehicleType,
                                profile.brand,
                                profile.model,
                                profile.year
                            )
                                .filter {
                                    it.isNotBlank()
                                }
                                .joinToString(" "),

                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }
            }
        }


        Spacer(
            Modifier.height(16.dp)
        )


        /*
         * =========================================================
         * METAS
         * =========================================================
         */

        SectionTitle("Metas")


        Row(
            modifier =
                Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            GoalCircle(
                title = "Dia",

                current =
                    day.gross,

                target =
                    goals.daily,

                modifier =
                    Modifier.weight(1f)
            )


            Spacer(
                Modifier.width(8.dp)
            )


            GoalCircle(
                title = "Semana",

                current =
                    week.gross,

                target =
                    goals.weekly,

                modifier =
                    Modifier.weight(1f)
            )


            Spacer(
                Modifier.width(8.dp)
            )


            GoalCircle(
                title = "Mês",

                current =
                    month.gross,

                target =
                    goals.monthly,

                modifier =
                    Modifier.weight(1f)
            )
        }


        Spacer(
            Modifier.height(20.dp)
        )


        /*
         * =========================================================
         * RESUMO DE HOJE
         * =========================================================
         */

        SectionTitle(
            "Resumo de hoje"
        )


        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                label =
                    "Ganho bruto",

                value =
                    money(day.gross),

                accent =
                    Green,

                modifier =
                    Modifier.weight(1f)
            )


            StatCard(
                label =
                    "Gastos",

                value =
                    money(day.expenses),

                accent =
                    Red,

                modifier =
                    Modifier.weight(1f)
            )
        }


        Spacer(
            Modifier.height(10.dp)
        )


        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                label =
                    "Ganho líquido",

                value =
                    money(day.net),

                accent =
                    if (day.net >= 0)
                        Green
                    else
                        Red,

                modifier =
                    Modifier.weight(1f)
            )


            StatCard(
                label =
                    "KM rodados",

                value =
                    "${dec(day.km, 1)} km",

                accent =
                    Yellow,

                modifier =
                    Modifier.weight(1f)
            )
        }


        Spacer(
            Modifier.height(10.dp)
        )


        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                label =
                    "R$/KM",

                value =
                    money(day.perKm),

                accent =
                    Green,

                modifier =
                    Modifier.weight(1f)
            )


            StatCard(
                label =
                    "Média por corrida",

                value =
                    money(averageRide),

                accent =
                    Green,

                modifier =
                    Modifier.weight(1f)
            )
        }


        Spacer(
            Modifier.height(10.dp)
        )


        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                label =
                    "Ganho por hora",

                value =
                    money(day.perHour),

                accent =
                    Yellow,

                modifier =
                    Modifier.weight(1f)
            )


            StatCard(
                label =
                    "Horas das corridas",

                value =
                    "${dec(raceHours, 1)} h",

                accent =
                    Yellow,

                modifier =
                    Modifier.weight(1f)
            )
        }


        Spacer(
            Modifier.height(10.dp)
        )


        /*
         * =========================================================
         * MANUTENÇÃO E LUCRO
         * =========================================================
         */

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                label =
                    "Manutenção",

                value =
                    money(day.maintenance),

                accent =
                    Orange,

                modifier =
                    Modifier.weight(1f)
            )


            StatCard(
                label =
                    "Lucro real",

                value =
                    money(realProfit),

                accent =
                    if (realProfit >= 0)
                        Green
                    else
                        Red,

                modifier =
                    Modifier.weight(1f)
            )
        }


        Spacer(
            Modifier.height(20.dp)
        )


        /*
         * =========================================================
         * RESUMO OPERACIONAL
         * =========================================================
         */

        SectionTitle(
            "Resumo operacional"
        )


        /*
         * CORRIDAS + HORAS REGISTRADAS
         */

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                label =
                    "Corridas",

                value =
                    "${day.rides}",

                accent =
                    Green,

                modifier =
                    Modifier.weight(1f)
            )


            StatCard(
                label =
                    "Horas registradas",

                value =
                    "${dec(registeredHours, 1)} h",

                accent =
                    Yellow,

                modifier =
                    Modifier.weight(1f)
            )
        }


        Spacer(
            Modifier.height(10.dp)
        )


        /*
         * HORAS DAS CORRIDAS + OCIOSO
         */

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            StatCard(
                label =
                    "Horas das corridas",

                value =
                    "${dec(raceHours, 1)} h",

                accent =
                    Green,

                modifier =
                    Modifier.weight(1f)
            )


            StatCard(
                label =
                    "Tempo ocioso",

                value =
                    "${dec(idleHours, 1)} h",

                accent =
                    if (idleHours > 0)
                        Orange
                    else
                        Green,

                modifier =
                    Modifier.weight(1f)
            )
        }


        Spacer(
            Modifier.height(20.dp)
        )


        /*
         * =========================================================
         * EXPLICAÇÃO OPERACIONAL
         * =========================================================
         */

        if (registeredMinutes > 0) {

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
                    )
            ) {

                Column(
                    modifier =
                        Modifier.padding(14.dp)
                ) {

                    Text(
                        text =
                            "Seu dia de trabalho",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,

                        fontWeight =
                            FontWeight.Bold
                    )


                    Spacer(
                        Modifier.height(6.dp)
                    )


                    Text(
                        text =
                            "Horas registradas: ${dec(registeredHours, 1)} h",

                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )


                    Text(
                        text =
                            "Tempo em corridas: ${dec(raceHours, 1)} h",

                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )


                    Text(
                        text =
                            "Tempo ocioso: ${dec(idleHours, 1)} h",

                        color =
                            if (idleHours > 0)
                                Orange
                            else
                                Green
                    )
                }
            }
        }


        Spacer(
            Modifier.height(20.dp)
        )


        AdBanner()


        Spacer(
            Modifier.height(80.dp)
        )
    }
}


/*
 * =========================================================
 * CÍRCULO DE META
 * =========================================================
 */

@Composable
private fun GoalCircle(
    title: String,
    current: Double,
    target: Double,
    modifier: Modifier = Modifier
) {

    val ratio =
        if (target > 0) {

            (current / target)
                .coerceIn(
                    0.0,
                    1.0
                )

        } else {

            0.0
        }


    val progress by
        animateFloatAsState(
            targetValue =
                ratio.toFloat(),

            animationSpec =
                tween(900),

            label =
                "goalProgress"
        )


    val progressColor =
        when {

            ratio >= 1.0 ->
                Green

            ratio >= 0.70 ->
                Yellow

            ratio >= 0.35 ->
                Orange

            else ->
                Red
        }


    val trackColor =
        MaterialTheme
            .colorScheme
            .outline
            .copy(
                alpha = 0.25f
            )


    Card(
        modifier =
            modifier,

        shape =
            RoundedCornerShape(20.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surface
            ),

        elevation =
            CardDefaults
                .cardElevation(3.dp)
    ) {

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 12.dp
                    ),

            contentAlignment =
                Alignment.Center
        ) {

            Canvas(
                modifier =
                    Modifier.size(88.dp)
            ) {

                drawArc(
                    color =
                        trackColor,

                    startAngle =
                        -90f,

                    sweepAngle =
                        360f,

                    useCenter =
                        false,

                    style =
                        androidx.compose.ui
                            .graphics
                            .drawscope
                            .Stroke(
                                width =
                                    9.dp.toPx(),

                                cap =
                                    StrokeCap.Round
                            )
                )


                drawArc(
                    color =
                        progressColor,

                    startAngle =
                        -90f,

                    sweepAngle =
                        progress * 360f,

                    useCenter =
                        false,

                    style =
                        androidx.compose.ui
                            .graphics
                            .drawscope
                            .Stroke(
                                width =
                                    9.dp.toPx(),

                                cap =
                                    StrokeCap.Round
                            )
                )
            }


            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Text(
                    text =
                        "${dec(ratio * 100, 0)}%",

                    fontSize =
                        17.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        progressColor
                )


                Text(
                    text =
                        money(current),

                    fontSize =
                        10.sp,

                    fontWeight =
                        FontWeight.Bold
                )


                Text(
                    text =
                        title,

                    fontSize =
                        10.sp,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }
        }
    }
}