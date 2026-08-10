package com.driverpro.app.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val BR = Locale("pt", "BR")

fun money(value: Double): String = NumberFormat.getCurrencyInstance(BR).format(value)

fun dec(value: Double, digits: Int = 2): String = String.format(BR, "%.${digits}f", value)

fun formatDate(millis: Long, pattern: String = "dd/MM/yyyy"): String =
    SimpleDateFormat(pattern, BR).format(millis)

fun startOfDay(millis: Long = System.currentTimeMillis()): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = millis
    c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
    c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
    return c.timeInMillis
}

fun startOfWeek(millis: Long = System.currentTimeMillis()): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = startOfDay(millis)
    c.set(Calendar.DAY_OF_WEEK, c.firstDayOfWeek)
    return c.timeInMillis
}

fun startOfMonth(millis: Long = System.currentTimeMillis()): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = startOfDay(millis)
    c.set(Calendar.DAY_OF_MONTH, 1)
    return c.timeInMillis
}

fun endOfMonth(millis: Long = System.currentTimeMillis()): Long {
    val c = Calendar.getInstance()
    c.timeInMillis = startOfMonth(millis)
    c.add(Calendar.MONTH, 1)
    return c.timeInMillis
}

fun monthLabel(millis: Long): String =
    SimpleDateFormat("MMMM 'de' yyyy", BR).format(millis).replaceFirstChar { it.uppercase() }
