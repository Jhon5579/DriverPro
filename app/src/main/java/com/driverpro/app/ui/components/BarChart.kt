package com.driverpro.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.driverpro.app.ui.theme.Green

/** Grafico de barras simples, sem bibliotecas externas. */
@Composable
fun SimpleBarChart(
    values: List<Double>,
    labels: List<String>,
    color: Color = Green,
    modifier: Modifier = Modifier
) {

    val max = (values.maxOrNull() ?: 0.0).coerceAtLeast(1.0)

    Column(
        modifier = modifier.fillMaxWidth()
    ) {

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(top = 8.dp)
        ) {

            if (values.isEmpty()) return@Canvas

            val totalBars = values.size

            val space = size.width / totalBars

            val barWidth = space * 0.45f


            values.forEachIndexed { index, value ->

                val height =
                    (value / max * size.height)
                        .toFloat()
                        .coerceAtLeast(2f)


                val x =
                    index * space + (space - barWidth) / 2


                drawRoundRect(

                    color = color.copy(
                        alpha = if (value > 0) 1f else 0.25f
                    ),

                    topLeft = Offset(
                        x,
                        size.height - height
                    ),

                    size = Size(
                        barWidth,
                        height
                    ),

                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
        }


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),

            horizontalArrangement = Arrangement.SpaceAround,

            verticalAlignment = Alignment.CenterVertically
        ) {

            labels.forEach { day ->

                Text(
                    text = day,

                    style = MaterialTheme.typography.labelMedium,

                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}