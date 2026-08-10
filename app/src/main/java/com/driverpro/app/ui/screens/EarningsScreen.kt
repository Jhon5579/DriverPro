package com.driverpro.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.driverpro.app.data.Earning
import com.driverpro.app.ui.components.SectionTitle
import com.driverpro.app.ui.theme.Green
import com.driverpro.app.util.dec
import com.driverpro.app.util.formatDate
import com.driverpro.app.util.money
import com.driverpro.app.util.startOfDay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun EarningsScreen(
    earnings: List<Earning>,
    onAdd: (Earning) -> Unit,
    onDelete: (Earning) -> Unit
) {

    var platform by remember { mutableStateOf("Uber") }

    var rideType by remember {
        mutableStateOf("")
    }

    var amount by remember {
        mutableStateOf("")
    }

    var km by remember {
        mutableStateOf("")
    }

    var duration by remember {
        mutableStateOf("")
    }

    var raceTime by remember {
        mutableStateOf("")
    }

    var note by remember {
        mutableStateOf("")
    }


    var dateMillis by remember {
        mutableStateOf(startOfDay())
    }


    val value =
        amount.replace(',', '.')
            .toDoubleOrNull() ?: 0.0


    val kmValue =
        km.replace(',', '.')
            .toDoubleOrNull() ?: 0.0


    /*
        Tempo da corrida

        Exemplos:
        7       = 7 minutos
        59      = 59 minutos
        1,30    = 1 hora e 30 minutos
    */

    val durationParts =
        duration.replace(".", ",")
            .split(",")


    val durationHour =
        if (durationParts.size > 1)
            durationParts[0].toIntOrNull() ?: 0
        else
            0


    val durationMinute =
        if (durationParts.size > 1)
            durationParts[1].toIntOrNull() ?: 0
        else
            duration.toIntOrNull() ?: 0


    val totalMinutes =
        if (durationParts.size > 1)
            durationHour * 60 + durationMinute
        else
            durationMinute


    val perKm =
        if (kmValue > 0)
            value / kmValue
        else
            0.0


    val perHour =
        if (totalMinutes > 0)
            value / (totalMinutes / 60.0)
        else
            0.0


    val timeParts =
        raceTime.split(":")


    val raceHour =
        timeParts.getOrNull(0)
            ?.toIntOrNull() ?: 0


    val raceMinute =
        timeParts.getOrNull(1)
            ?.toIntOrNull() ?: 0
		    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        item {

            SectionTitle("Lançar ganho")


            Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
    ),
    border = BorderStroke(
        1.dp,
        Green.copy(alpha = 0.45f)
    ),
    elevation = CardDefaults.cardElevation(
        defaultElevation = 0.dp
    )
) {

                Column(
                    Modifier.padding(12.dp)
                ) {

Text(
    "Detalhes da corrida",
    style = MaterialTheme.typography.titleMedium,
    color = Green
)


                    Spacer(
                        Modifier.height(10.dp)
                    )


                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        listOf(
                            "Uber",
                            "99",
                            "Particular",
                            "Outro"
                        ).forEach {

                            FilterChip(
    selected = platform == it,
    onClick = {
        platform = it
    },
    label = {
        Text(it)
    },
    colors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = Green,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
        containerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurface
    ),
    border = FilterChipDefaults.filterChipBorder(
        enabled = true,
        selected = platform == it,
        borderColor = Green,
        selectedBorderColor = Green
    )
)

                        }

                    }


                    Spacer(
                        Modifier.height(10.dp)
                    )


                    Text(
    "Tipo de corrida",
    style = MaterialTheme.typography.labelMedium,
    color = Green
)


                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        listOf(
                            "Passageiro",
                            "Entrega",
                            "Frete",
                            "Outro"
                        ).forEach {

                            FilterChip(
                                selected = rideType == it,
                                onClick = {
                                    rideType = it
                                },
                                label = {
                                    Text(it)
                                }
                            )

                        }

                    }


                    Spacer(
                        Modifier.height(10.dp)
                    )


                    Field(
                        "Valor recebido (R$)",
                        amount,
                        KeyboardType.Decimal
                    ) {
                        amount = it
                    }


                    Field(
                        "KM da corrida",
                        km,
                        KeyboardType.Decimal
                    ) {
                        km = it
                    }


                    Field(
                        "Hora da corrida (HH:MM)",
                        raceTime
                    ) {
                        raceTime = it
                    }


                    AssistChip(
                        onClick = {

                            val sdf =
                                SimpleDateFormat(
                                    "HH:mm",
                                    Locale.getDefault()
                                )

                            raceTime =
                                sdf.format(Date())

                        },
                        label = {
                            Text("Agora")
                        }
                    )


                    Field(
                        "Tempo da corrida (ex: 7 ou 1,30)",
                        duration,
                        KeyboardType.Decimal
                    ) {
                        duration = it
                    }

                }

            }


            Spacer(
                Modifier.height(10.dp)
            )


            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                AssistChip(
                    onClick = {
                        dateMillis = startOfDay()
                    },
                    label = {
                        Text("Hoje")
                    }
                )


                AssistChip(
                    onClick = {
                        dateMillis =
                            startOfDay() - 86_400_000L
                    },
                    label = {
                        Text("Ontem")
                    }
                )


                Text(
                    formatDate(dateMillis),
                    modifier = Modifier.align(
                        Alignment.CenterVertically
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

            }
		            Spacer(
                Modifier.height(10.dp)
            )


            Field(
                "Observação",
                note
            ) {
                note = it
            }


            Spacer(
                Modifier.height(8.dp)
            )


            Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
    ),
    border = BorderStroke(
        1.dp,
        Green.copy(alpha = 0.45f)
    )
) {
                Column(
                    Modifier.padding(12.dp)
                ) {

                    Text(
                        "Cálculo automático",
                        style = MaterialTheme.typography.labelMedium
                    )


                    Text(
                        "R$/KM: ${money(perKm)}",
                        color = Green
                    )


                    Text(
                        "R$/hora: ${money(perHour)}",
                        color = Green
                    )


                    Text(
                        "Hora da corrida: ${if (raceHour > 0 || raceMinute > 0) String.format("%02d:%02d", raceHour, raceMinute) else "-"}",
                        color = Green
                    )


                    Text(
                        "Tempo: ${formatDuration(totalMinutes)}",
                        color = Green
                    )


                    Text(
                        "Total bruto informado: ${money(value)}",
                        color = Green
                    )

                }

            }


            Spacer(
                Modifier.height(10.dp)
            )


            Button(
                onClick = {

                    if (value > 0) {

                        onAdd(

                            Earning(

                                platform = platform,

                                rideType = rideType,

                                amount = value,

                                dateMillis = dateMillis,

                                hour = raceHour,

                                minute = raceMinute,

                                km = kmValue,

                                minutes = totalMinutes,

                                note = note

                            )

                        )


                        amount = ""
                        km = ""
                        duration = ""
                        raceTime = ""
                        rideType = ""
                        note = ""

                    }

                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {

                Text("Salvar ganho")

            }


            SectionTitle("Histórico de corridas")

        }


        items(
            earnings,
            key = { it.id }
        ) { e ->


            ListItem(

                headlineContent = {

                    Text(
                        "${e.platform} - ${money(e.amount)}"
                    )

                },


                supportingContent = {

                    Text(

                        buildString {

                            append(
                                formatDate(e.dateMillis)
                            )


                            if (e.hour > 0 || e.minute > 0) {

                                append(
                                    " às ${String.format("%02d:%02d", e.hour, e.minute)}"
                                )

                            }


                            if (e.rideType.isNotBlank()) {

                                append(
                                    " • ${e.rideType}"
                                )

                            }


                            append(
                                " - ${dec(e.km,1)} km"
                            )


                            if (e.minutes > 0) {

                                append(
                                    " - ${formatDuration(e.minutes)}"
                                )

                            }


                            append(
                                " - ${money(e.perKm)}/km"
                            )

                        }

                    )

                },


                trailingContent = {

                    IconButton(
                        onClick = {
                            onDelete(e)
                        }
                    ) {

                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Excluir"
                        )

                    }

                }

            )


            HorizontalDivider()

        }


        item {

            Spacer(
                Modifier.height(90.dp)
            )

        }

    }

}



private fun formatDuration(totalMinutes: Int): String {

    if (totalMinutes <= 0) {
        return "-"
    }


    val hours =
        totalMinutes / 60


    val minutes =
        totalMinutes % 60


    return when {

        hours > 0 && minutes > 0 ->
            "${hours}h ${minutes}min"


        hours > 0 ->
            "${hours}h"


        else ->
            "${minutes}min"

    }

}