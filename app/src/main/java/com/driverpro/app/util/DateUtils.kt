package com.driverpro.app.util

import java.util.Calendar
import java.util.Locale

/*
 * ==========================================
 * UTILITÁRIOS DE DATAS
 * ==========================================
 *
 * Usado pelo histórico semanal do DriverPro.
 *
 * IMPORTANTE:
 * Não substitui as funções existentes em
 * Format.kt. Este arquivo contém apenas as
 * funções necessárias para identificar e
 * organizar semanas.
 */


/*
 * Representa uma semana do calendário.
 *
 * weekYear:
 * Ano ao qual a semana pertence.
 *
 * week:
 * Número da semana dentro daquele ano.
 *
 * start:
 * Primeiro instante da semana.
 *
 * end:
 * Primeiro instante da semana seguinte.
 */
data class WeekInfo(
    val weekYear: Int,
    val week: Int,
    val start: Long,
    val end: Long
)


/*
 * ==========================================
 * INFORMAÇÕES DE UMA SEMANA
 * ==========================================
 *
 * Usa a mesma regra de início de semana
 * já utilizada pelo Format.kt:
 *
 * Calendar.firstDayOfWeek
 *
 * Dessa forma não criamos uma segunda regra
 * diferente dentro do aplicativo.
 */
fun weekInfo(millis: Long = System.currentTimeMillis()): WeekInfo {

    val calendar = Calendar.getInstance(Locale.getDefault())

    calendar.timeInMillis = millis

    /*
     * Primeiro dia da semana.
     */
    calendar.set(
        Calendar.DAY_OF_WEEK,
        calendar.firstDayOfWeek
    )

    /*
     * Zera o horário.
     */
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

    val start = calendar.timeInMillis

    /*
     * A semana seguinte começa exatamente
     * 7 dias depois.
     */
    calendar.add(
        Calendar.DAY_OF_YEAR,
        7
    )

    val end = calendar.timeInMillis

    /*
     * Depois de avançar 7 dias, voltamos para
     * o início da semana atual para descobrir
     * corretamente o ano e o número da semana.
     */
    calendar.timeInMillis = start

    val week =
        calendar.get(Calendar.WEEK_OF_YEAR)

    val weekYear =
        calendar.get(Calendar.YEAR)

    return WeekInfo(
        weekYear = weekYear,
        week = week,
        start = start,
        end = end
    )
}


/*
 * ==========================================
 * SEMANA ANTERIOR
 * ==========================================
 */
fun previousWeek(
    millis: Long = System.currentTimeMillis()
): WeekInfo {

    val calendar = Calendar.getInstance(Locale.getDefault())

    calendar.timeInMillis = millis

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

    /*
     * Volta exatamente 7 dias.
     */
    calendar.add(
        Calendar.DAY_OF_YEAR,
        -7
    )

    return weekInfo(
        calendar.timeInMillis
    )
}


/*
 * ==========================================
 * SEMANA ANTERIOR A UMA SEMANA ESPECÍFICA
 * ==========================================
 *
 * Útil para montar:
 *
 * Semana 1
 * Semana 2
 * Semana 3
 * ...
 */
fun previousWeek(
    week: WeekInfo
): WeekInfo {

    return weekInfo(
        week.start - 1L
    )
}


/*
 * ==========================================
 * SEMANA SEGUINTE
 * ==========================================
 */
fun nextWeek(
    millis: Long = System.currentTimeMillis()
): WeekInfo {

    val calendar = Calendar.getInstance(Locale.getDefault())

    calendar.timeInMillis = millis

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

    /*
     * Avança exatamente 7 dias.
     */
    calendar.add(
        Calendar.DAY_OF_YEAR,
        7
    )

    return weekInfo(
        calendar.timeInMillis
    )
}


/*
 * ==========================================
 * SEMANA SEGUINTE A UMA SEMANA ESPECÍFICA
 * ==========================================
 */
fun nextWeek(
    week: WeekInfo
): WeekInfo {

    return weekInfo(
        week.end
    )
}


/*
 * ==========================================
 * IDENTIFICAÇÃO DA SEMANA
 * ==========================================
 *
 * Retorna uma chave única.
 *
 * Exemplo:
 *
 * 2026-W32
 *
 * Isso é importante para que:
 *
 * Semana 1 de 2026
 *
 * não seja confundida com:
 *
 * Semana 1 de 2027.
 */
fun weekKey(
    millis: Long = System.currentTimeMillis()
): String {

    val info = weekInfo(millis)

    return "${info.weekYear}-W${info.week.toString().padStart(2, '0')}"
}


/*
 * Versão para WeekInfo.
 */
fun weekKey(
    week: WeekInfo
): String {

    return "${week.weekYear}-W${week.week.toString().padStart(2, '0')}"
}


/*
 * ==========================================
 * NOME DA SEMANA
 * ==========================================
 *
 * Exemplo:
 *
 * Semana 32
 *
 * Ou:
 *
 * Semana 1
 */
fun weekLabel(
    millis: Long = System.currentTimeMillis()
): String {

    val info = weekInfo(millis)

    return "Semana ${info.week}"
}


/*
 * Versão para WeekInfo.
 */
fun weekLabel(
    week: WeekInfo
): String {

    return "Semana ${week.week}"
}


/*
 * ==========================================
 * IDENTIFICAÇÃO COMPLETA
 * ==========================================
 *
 * Exemplo:
 *
 * Semana 32 • 2026
 */
fun weekLabelWithYear(
    week: WeekInfo
): String {

    return "Semana ${week.week} • ${week.weekYear}"
}


/*
 * ==========================================
 * LISTA DE SEMANAS
 * ==========================================
 *
 * Cria uma sequência começando pela semana
 * atual e voltando no tempo.
 *
 * Exemplo com quantidade = 4:
 *
 * Semana atual
 * Semana anterior
 * Semana anterior
 * Semana anterior
 *
 * A função não acessa banco.
 * Apenas trabalha com datas.
 */
fun previousWeeks(
    count: Int,
    millis: Long = System.currentTimeMillis()
): List<WeekInfo> {

    if (count <= 0) {
        return emptyList()
    }

    val result = mutableListOf<WeekInfo>()

    var current = weekInfo(millis)

    repeat(count) {

        result += current

        current = previousWeek(current)
    }

    return result
}