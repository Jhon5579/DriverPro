package com.driverpro.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "worked_hours")
data class WorkedHours(

    /*
     * Dia do registro.
     *
     * Sempre deve ser o início do dia:
     * startOfDay(...)
     *
     * Usamos como chave primária para existir
     * apenas um registro de horas por dia.
     */
    @PrimaryKey
    val dateMillis: Long = 0L,

    /*
     * Total de minutos que o motorista ficou
     * trabalhando naquele dia.
     *
     * Esse valor será INFORMADO MANUALMENTE.
     *
     * Exemplo:
     *
     * Trabalhou das 08:00 às 17:00
     * = 9 horas
     * = 540 minutos
     */
    val totalMinutes: Int = 0
)