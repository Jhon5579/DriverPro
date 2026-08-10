package com.driverpro.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.driverpro.app.ui.theme.*
import com.driverpro.app.util.Performance
import com.driverpro.app.util.dec

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier.padding(vertical = 12.dp)
    )
}

@Composable
fun StatCard(
    label: String,
    value: String,
    accent: Color = Green,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
        }
    }
}

@Composable
fun GoalBar(
    title: String,
    current: Double,
    target: Double,
    modifier: Modifier = Modifier
) {
    val ratio =
        if (target > 0)
            (current / target).coerceIn(0.0, 1.0)
        else
            0.0

    val animated by animateFloatAsState(
        targetValue = ratio.toFloat(),
        animationSpec = tween(800),
        label = "goal"
    )

    val color =
        when {
            ratio >= 1.0 -> Green
            ratio >= .6 -> Yellow
            ratio >= .3 -> Orange
            else -> Red
        }

    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                text = "${dec(ratio * 100,0)}%",
                color = color,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    MaterialTheme.colorScheme.outline.copy(alpha = .35f)
                )
        ) {
            Box(
                Modifier
                    .fillMaxWidth(animated)
                    .height(14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                color.copy(alpha = .6f),
                                color
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun TrafficScore(
    level: Performance,
    score: Int,
    modifier: Modifier = Modifier
) {
    val active = when (level) {
        Performance.RUIM -> Red
        Performance.ABAIXO -> Orange
        Performance.EVOLUINDO -> Yellow
        Performance.META -> Green
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(190.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                Red,
                                Orange,
                                Yellow,
                                Green,
                                Red
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 18.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )

                    drawArc(
                        color = active,
                        startAngle = -90f,
                        sweepAngle = score.coerceIn(0, 100) * 3.6f,
                        useCenter = false,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 18.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$score",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        color = active
                    )

                    Text(
                        text = "PONTOS",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Desempenho de hoje",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = com.driverpro.app.util.performanceLabel(level),
                style = MaterialTheme.typography.headlineSmall,
                color = active,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TrafficLight(
    level: Performance,
    score: Int,
    modifier: Modifier = Modifier
) {
    TrafficScore(
        level = level,
        score = score,
        modifier = modifier
    )
}
