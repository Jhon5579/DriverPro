package com.driverpro.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.driverpro.app.data.Earning
import com.driverpro.app.data.Expense
import com.driverpro.app.ui.components.SectionTitle
import com.driverpro.app.ui.components.StatCard
import com.driverpro.app.ui.theme.Green
import com.driverpro.app.ui.theme.Red
import com.driverpro.app.util.formatDate
import com.driverpro.app.util.money
import com.driverpro.app.util.startOfDay

private val CATEGORIES = listOf(
    "Combustivel",
    "Passe",
    "Outros"
)

@Composable
fun ExpensesScreen(
    earnings: List<Earning>,
    expenses: List<Expense>,
    onAdd: (Expense) -> Unit,
    onDelete: (Expense) -> Unit
) {

    var category by remember {
        mutableStateOf(CATEGORIES.first())
    }

    var amount by remember {
        mutableStateOf("")
    }

    var note by remember {
        mutableStateOf("")
    }

    var dateMillis by remember {
        mutableStateOf(startOfDay())
    }

    val totalGross =
        earnings.sumOf { it.amount }

    val totalExpenses =
        expenses.sumOf { it.amount }

    val liquidProfit =
        totalGross - totalExpenses


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        /*
         * =========================
         * RESUMO
         * =========================
         */

        item {

            SectionTitle("Resumo")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                StatCard(
                    label = "Ganho bruto",
                    value = money(totalGross),
                    accent = Green,
                    modifier = Modifier.weight(1f)
                )

                StatCard(
                    label = "Gastos",
                    value = money(totalExpenses),
                    accent = Red,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            StatCard(
                label = "Lucro líquido",
                value = money(liquidProfit),
                accent = if (liquidProfit >= 0)
                    Green
                else
                    Red,
                modifier = Modifier.fillMaxWidth()
            )
        }


        /*
         * =========================
         * LANÇAR GASTO
         * =========================
         */

        item {

            SectionTitle("Lançar gasto")

            Text(
                text = "Tipo de gasto",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                CATEGORIES.forEach { item ->

                    FilterChip(
                        selected = category == item,
                        onClick = {
                            category = item
                        },
                        label = {
                            Text(item)
                        }
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(10.dp)
            )


            Field(
                "Valor (R$)",
                amount,
                KeyboardType.Decimal
            ) {
                amount = it
            }


            Field(
                "Observação",
                note
            ) {
                note = it
            }


            Row(
                modifier = Modifier.fillMaxWidth(),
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

            }


            Spacer(
                modifier = Modifier.height(6.dp)
            )


            Text(
                text = "Data: ${formatDate(dateMillis)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )


            Spacer(
                modifier = Modifier.height(10.dp)
            )


            Button(
                onClick = {

                    val value =
                        amount
                            .replace(",", ".")
                            .toDoubleOrNull()
                            ?: 0.0

                    if (value > 0) {

                        onAdd(
                            Expense(
                                category = category,
                                amount = value,
                                dateMillis = dateMillis,
                                note = note
                            )
                        )

                        amount = ""
                        note = ""
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {

                Text(
                    text = "Salvar gasto"
                )
            }
        }


        /*
         * =========================
         * HISTÓRICO
         * =========================
         */

        item {

            SectionTitle("Histórico de gastos")
        }


        items(
            items = expenses,
            key = {
                it.id
            }
        ) { expense ->

            ListItem(

                headlineContent = {

                    Text(
                        text =
                            "${expense.category} - ${
                                money(expense.amount)
                            }"
                    )
                },

                supportingContent = {

                    Text(
                        text = buildString {

                            append(
                                formatDate(
                                    expense.dateMillis
                                )
                            )

                            if (
                                expense.note.isNotBlank()
                            ) {

                                append(" • ")
                                append(expense.note)
                            }
                        }
                    )
                },

                trailingContent = {

                    IconButton(
                        onClick = {
                            onDelete(expense)
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Delete,
                            contentDescription =
                                "Excluir gasto"
                        )
                    }
                }
            )

            HorizontalDivider()
        }


        item {

            Spacer(
                modifier = Modifier.height(90.dp)
            )
        }
    }
}