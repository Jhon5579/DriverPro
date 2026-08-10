package com.driverpro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.driverpro.app.data.Earning
import com.driverpro.app.data.Expense
import com.driverpro.app.data.Goals
import com.driverpro.app.data.WorkedHours
import com.driverpro.app.ui.theme.Green
import com.driverpro.app.ui.theme.Red
import com.driverpro.app.ui.theme.Yellow
import com.driverpro.app.util.*
import java.util.Calendar

@Composable
fun CalendarScreen(
earnings: List<Earning>,
expenses: List<Expense>,
goals: Goals,
workedHours: List<WorkedHours>,
onSaveWorkedHours: (Long, Int) -> Unit
) {

var monthAnchor by remember {
    mutableStateOf(startOfMonth())
}

var selected by remember {
    mutableStateOf<Long?>(null)
}

var showHoursDialog by remember {
    mutableStateOf(false)
}

val cal = Calendar.getInstance().apply {
    timeInMillis = monthAnchor
}

val daysInMonth =
    cal.getActualMaximum(Calendar.DAY_OF_MONTH)

val days =
    (0 until daysInMonth)
        .map {
            monthAnchor + it * 86_400_000L
        }
        .map {
            startOfDay(it)
        }

val selectedDay =
    selected ?: startOfDay()

val selectedWorkedHours =
    workedHours.firstOrNull {
        startOfDay(it.dateMillis) == selectedDay
    }

val selectedStats =
    statsFor(
        earnings = earnings,
        expenses = expenses,
        from = selectedDay,
        until = selectedDay + 86_400_000L
    )

Column(
    modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
) {

    /*
     * =====================================================
     * TÍTULO
     * =====================================================
     */

    Text(
        text = "Agenda de trabalho",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold
    )

    Spacer(
        Modifier.height(6.dp)
    )

    Text(
        text =
            "Toque em um dia do calendário para consultar os resultados e registrar as horas que você trabalhou. Essas horas serão usadas nos cálculos do aplicativo.",

        style =
            MaterialTheme.typography.bodyMedium,

        color =
            MaterialTheme.colorScheme.onSurfaceVariant
    )

    Spacer(
        Modifier.height(16.dp)
    )


    /*
     * =====================================================
     * NAVEGAÇÃO DO MÊS
     * =====================================================
     */

    Row(
        modifier =
            Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        IconButton(
            onClick = {

                val c =
                    Calendar.getInstance().apply {
                        timeInMillis =
                            monthAnchor
                    }

                c.add(
                    Calendar.MONTH,
                    -1
                )

                monthAnchor =
                    startOfMonth(
                        c.timeInMillis
                    )
            }
        ) {

            Icon(
                Icons.Default.ChevronLeft,
                contentDescription =
                    "Mês anterior"
            )
        }


        Text(
            text =
                monthLabel(monthAnchor),

            style =
                MaterialTheme
                    .typography
                    .titleLarge,

            fontWeight =
                FontWeight.Bold
        )


        IconButton(
            onClick = {

                val c =
                    Calendar.getInstance().apply {
                        timeInMillis =
                            monthAnchor
                    }

                c.add(
                    Calendar.MONTH,
                    1
                )

                monthAnchor =
                    startOfMonth(
                        c.timeInMillis
                    )
            }
        ) {

            Icon(
                Icons.Default.ChevronRight,
                contentDescription =
                    "Próximo mês"
            )
        }
    }


    Spacer(
        Modifier.height(10.dp)
    )


    /*
     * =====================================================
     * CALENDÁRIO
     * =====================================================
     */

    LazyVerticalGrid(
        columns =
            GridCells.Fixed(7),

        horizontalArrangement =
            Arrangement.spacedBy(6.dp),

        verticalArrangement =
            Arrangement.spacedBy(6.dp),

        modifier =
            Modifier.weight(
                1f,
                fill = false
            )
    ) {

        items(days) { dayMillis ->

            val dayStats =
                statsFor(
                    earnings,
                    expenses,
                    dayMillis,
                    dayMillis +
                            86_400_000L
                )

            val ratio =
                if (goals.daily > 0) {
                    dayStats.gross /
                            goals.daily
                } else {
                    0.0
                }

            val color =
                when {

                    dayStats.gross <= 0.0 ->
                        MaterialTheme
                            .colorScheme
                            .surfaceVariant

                    ratio >= 1.0 ->
                        Green

                    ratio >= 0.6 ->
                        Yellow

                    else ->
                        Red
                }

            val isSelected =
                selectedDay == dayMillis

            Box(
                modifier =
                    Modifier
                        .aspectRatio(1f)
                        .clip(
                            RoundedCornerShape(10.dp)
                        )
                        .background(
                            if (isSelected)
                                Green.copy(
                                    alpha = 0.35f
                                )
                            else
                                color.copy(
                                    alpha =
                                        if (
                                            dayStats.gross > 0
                                        )
                                            0.28f
                                        else
                                            1f
                                )
                        )
                        .clickable {

                            selected =
                                dayMillis
                        },

                contentAlignment =
                    Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text =
                            formatDate(
                                dayMillis,
                                "d"
                            ),

                        fontWeight =
                            if (isSelected)
                                FontWeight.Bold
                            else
                                FontWeight.Normal,

                        color =
                            if (
                                dayStats.gross > 0
                            )
                                color
                            else
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant,

                        textAlign =
                            TextAlign.Center
                    )


                    if (
                        workedHours.any {
                            startOfDay(
                                it.dateMillis
                            ) == dayMillis
                        }
                    ) {

                        Spacer(
                            Modifier.height(2.dp)
                        )

                        Icon(
                            imageVector =
                                Icons.Default.AccessTime,

                            contentDescription =
                                "Horas registradas",

                            modifier =
                                Modifier.size(11.dp),

                            tint = Green
                        )
                    }
                }
            }
        }
    }


    Spacer(
        Modifier.height(12.dp)
    )


    /*
     * =====================================================
     * RESUMO DO DIA
     * =====================================================
     */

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
                    formatDate(selectedDay),

                style =
                    MaterialTheme
                        .typography
                        .titleMedium,

                fontWeight =
                    FontWeight.Bold
            )


            Spacer(
                Modifier.height(8.dp)
            )


            Text(
                text =
                    "Ganho: ${money(selectedStats.gross)}",

                color = Green
            )


            Text(
                text =
                    "Gastos: ${money(selectedStats.expenses)}",

                color = Red
            )


            Text(
                text =
                    "Lucro líquido: ${money(selectedStats.net)}",

                color =
                    if (selectedStats.net >= 0)
                        Green
                    else
                        Red
            )


            Text(
                text =
                    "KM rodados: ${
                        dec(
                            selectedStats.km,
                            1
                        )
                    } km",

                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )


            Text(
                text =
                    "Horas das corridas: ${
                        dec(
                            selectedStats.hours,
                            1
                        )
                    } h",

                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )


            if (
                selectedWorkedHours != null
            ) {

                Spacer(
                    Modifier.height(6.dp)
                )

                val total =
                    selectedWorkedHours.totalMinutes

                val h =
                    total / 60

                val m =
                    total % 60

                Text(
                    text =
                        "Horas trabalhadas: ${
                            if (m > 0)
                                "${h}h ${m}min"
                            else
                                "${h}h"
                        }",

                    color = Green,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                Modifier.height(14.dp)
            )


            /*
             * =================================================
             * BOTÃO
             * =================================================
             */

            Button(
                onClick = {
                    showHoursDialog = true
                },

                modifier =
                    Modifier.fillMaxWidth(),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            Green,

                        contentColor =
                            MaterialTheme
                                .colorScheme
                                .background
                    )
            ) {

                Icon(
                    imageVector =
                        Icons.Default.AccessTime,

                    contentDescription =
                        null
                )

                Spacer(
                    Modifier.width(8.dp)
                )

                Text(
                    text =
                        if (
                            selectedWorkedHours == null
                        )
                            "Registrar horas trabalhadas"
                        else
                            "Alterar horas trabalhadas",

                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    }


    Spacer(
        Modifier.height(70.dp)
    )
}


/*
 * =========================================================
 * DIÁLOGO DE HORAS
 * =========================================================
 */

if (showHoursDialog) {

    var hoursText by remember(
        selectedWorkedHours
    ) {

        mutableStateOf(
            selectedWorkedHours
                ?.totalMinutes
                ?.div(60)
                ?.toString()
                ?: ""
        )
    }


    var minutesText by remember(
        selectedWorkedHours
    ) {

        mutableStateOf(
            selectedWorkedHours
                ?.totalMinutes
                ?.rem(60)
                ?.toString()
                ?: ""
        )
    }


    AlertDialog(

        onDismissRequest = {
            showHoursDialog = false
        },

        /*
         * CORREÇÃO DO FUNDO BRANCO
         */

        containerColor =
            MaterialTheme.colorScheme.surface,

        titleContentColor =
            MaterialTheme.colorScheme.onSurface,

        textContentColor =
            MaterialTheme.colorScheme.onSurface,

        title = {

            Text(
                text =
                    "Horas trabalhadas",

                color =
                    MaterialTheme
                        .colorScheme
                        .onSurface,

                fontWeight =
                    FontWeight.Bold
            )
        },

        text = {

            Column {

                Text(
                    text =
                        "Informe quanto tempo você realmente trabalhou em ${formatDate(selectedDay)}.",

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )


                Spacer(
                    Modifier.height(16.dp)
                )


                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    OutlinedTextField(

                        value =
                            hoursText,

                        onValueChange = {

                            hoursText =
                                it.filter(
                                    Char::isDigit
                                )
                        },

                        label = {

                            Text(
                                "Horas"
                            )
                        },

                        singleLine = true,

                        modifier =
                            Modifier.weight(1f),

                        colors =
                            OutlinedTextFieldDefaults
                                .colors(

                                    focusedTextColor =
                                        MaterialTheme
                                            .colorScheme
                                            .onSurface,

                                    unfocusedTextColor =
                                        MaterialTheme
                                            .colorScheme
                                            .onSurface,

                                    focusedBorderColor =
                                        Green,

                                    unfocusedBorderColor =
                                        MaterialTheme
                                            .colorScheme
                                            .outline,

                                    focusedLabelColor =
                                        Green,

                                    unfocusedLabelColor =
                                        MaterialTheme
                                            .colorScheme
                                            .onSurfaceVariant,

                                    cursorColor =
                                        Green
                                )
                    )


                    OutlinedTextField(

                        value =
                            minutesText,

                        onValueChange = {

                            minutesText =
                                it.filter(
                                    Char::isDigit
                                )
                        },

                        label = {

                            Text(
                                "Minutos"
                            )
                        },

                        singleLine = true,

                        modifier =
                            Modifier.weight(1f),

                        colors =
                            OutlinedTextFieldDefaults
                                .colors(

                                    focusedTextColor =
                                        MaterialTheme
                                            .colorScheme
                                            .onSurface,

                                    unfocusedTextColor =
                                        MaterialTheme
                                            .colorScheme
                                            .onSurface,

                                    focusedBorderColor =
                                        Green,

                                    unfocusedBorderColor =
                                        MaterialTheme
                                            .colorScheme
                                            .outline,

                                    focusedLabelColor =
                                        Green,

                                    unfocusedLabelColor =
                                        MaterialTheme
                                            .colorScheme
                                            .onSurfaceVariant,

                                    cursorColor =
                                        Green
                                )
                    )
                }


                Spacer(
                    Modifier.height(10.dp)
                )


                Text(
                    text =
                        "Exemplo: 8 horas e 30 minutos",

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }
        },

        confirmButton = {

            TextButton(

                onClick = {

                    val hours =
                        hoursText
                            .toIntOrNull()
                            ?: 0

                    val minutes =
                        minutesText
                            .toIntOrNull()
                            ?: 0

                    val safeMinutes =
                        minutes.coerceIn(
                            0,
                            59
                        )

                    val totalMinutes =
                        hours * 60 +
                                safeMinutes

                    onSaveWorkedHours(
                        selectedDay,
                        totalMinutes
                    )

                    showHoursDialog =
                        false
                }
            ) {

                Text(
                    text =
                        "Salvar",

                    color =
                        Green,

                    fontWeight =
                        FontWeight.Bold
                )
            }
        },

        dismissButton = {

            TextButton(

                onClick = {
                    showHoursDialog =
                        false
                }
            ) {

                Text(
                    text =
                        "Cancelar",

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }
        }
    )
}

}