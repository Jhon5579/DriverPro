package com.driverpro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ==============================
// DriverPro 2.0
// Nova identidade visual
// ==============================

// Verde
val Green = Color(0xFF28E06A)
val GreenDark = Color(0xFF1DB954)

// Amarelo
val Yellow = Color(0xFFF7A51A)
val Orange = Color(0xFFFF9800)

// Vermelho
val Red = Color(0xFFF44336)

// Azul
val Blue = Color(0xFF29D8E8)

// Fundo principal
val Background = Color(0xFF0F2344)

// Cards
val CardWhite = Color(0xFF3F4C67)

// Texto
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFC7D1DD)

// Bordas
val Border = Color(0xFF55657F)

private val DriverColors = lightColorScheme(

    primary = Green,
    onPrimary = Color.White,

    secondary = Yellow,
    onSecondary = Color.Black,

    error = Red,
    onError = Color.White,

    background = Background,
    onBackground = TextPrimary,

    surface = CardWhite,
    onSurface = TextPrimary,

    surfaceVariant = CardWhite,
    onSurfaceVariant = TextSecondary,

    outline = Border

)

val DriverTypography = Typography(

    headlineLarge = TextStyle(
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),

    titleLarge = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),

    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),

    bodyMedium = TextStyle(
        fontSize = 14.sp,
        color = TextPrimary
    ),

    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = TextSecondary
    )

)

@Composable
fun DriverProTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {

    MaterialTheme(

        colorScheme = DriverColors,

        typography = DriverTypography,

        content = content

    )

}