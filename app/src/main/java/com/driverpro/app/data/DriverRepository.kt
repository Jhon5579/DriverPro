package com.driverpro.app.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DriverRepository(context: Context) {

    private val db =
        AppDatabase.get(context)


    /*
     * =========================================================
     * PERFIL
     * =========================================================
     */

    val profile: Flow<DriverProfile> =
        db.profileDao()
            .observe()
            .map {
                it ?: DriverProfile()
            }


    /*
     * =========================================================
     * METAS
     * =========================================================
     */

    val goals: Flow<Goals> =
        db.goalsDao()
            .observe()
            .map {
                it ?: Goals()
            }


    /*
     * =========================================================
     * GANHOS
     * =========================================================
     */

    val earnings: Flow<List<Earning>> =
        db.earningDao()
            .observeAll()


    /*
     * =========================================================
     * GASTOS
     * =========================================================
     */

    val expenses: Flow<List<Expense>> =
        db.expenseDao()
            .observeAll()


    /*
     * =========================================================
     * HORAS TRABALHADAS
     * =========================================================
     */

    val workedHours: Flow<List<WorkedHours>> =
        db.workedHoursDao()
            .observeAll()


    /*
     * =========================================================
     * SALVAR PERFIL
     * =========================================================
     */

    suspend fun saveProfile(
        profile: DriverProfile
    ) =
        db.profileDao()
            .upsert(
                profile.copy(id = 1)
            )


    /*
     * =========================================================
     * SALVAR METAS
     * =========================================================
     */

    suspend fun saveGoals(
        goals: Goals
    ) =
        db.goalsDao()
            .upsert(
                goals.copy(id = 1)
            )


    /*
     * =========================================================
     * ADICIONAR GANHO
     * =========================================================
     *
     * Retorna:
     *
     * true  = ganho inserido
     * false = ganho duplicado
     */

    suspend fun addEarning(
        earning: Earning
    ): Boolean {

        val exists =
            db.earningDao()
                .existsDuplicate(

                    platform =
                        earning.platform,

                    amount =
                        earning.amount,

                    km =
                        earning.km,

                    minutes =
                        earning.minutes,

                    hour =
                        earning.hour,

                    minute =
                        earning.minute
                )


        if (exists) {
            return false
        }


        db.earningDao()
            .insert(
                earning
            )


        return true
    }


    /*
     * =========================================================
     * EXCLUIR GANHO
     * =========================================================
     */

    suspend fun deleteEarning(
        earning: Earning
    ) =
        db.earningDao()
            .delete(
                earning
            )


    /*
     * =========================================================
     * ADICIONAR GASTO
     * =========================================================
     */

    suspend fun addExpense(
        expense: Expense
    ) =
        db.expenseDao()
            .insert(
                expense
            )


    /*
     * =========================================================
     * EXCLUIR GASTO
     * =========================================================
     */

    suspend fun deleteExpense(
        expense: Expense
    ) =
        db.expenseDao()
            .delete(
                expense
            )


    /*
     * =========================================================
     * SALVAR HORAS DO DIA
     * =========================================================
     */

    suspend fun saveWorkedHours(
        dateMillis: Long,
        totalMinutes: Int
    ) {

        db.workedHoursDao()
            .upsert(
                WorkedHours(
                    dateMillis = dateMillis,
                    totalMinutes = totalMinutes
                )
            )
    }


    /*
     * =========================================================
     * BUSCAR HORAS DE UM DIA
     * =========================================================
     */

    suspend fun getWorkedHours(
        dateMillis: Long
    ): WorkedHours? =
        db.workedHoursDao()
            .getDay(
                dateMillis
            )


    /*
     * =========================================================
     * EXCLUIR HORAS DO DIA
     * =========================================================
     */

    suspend fun deleteWorkedHours(
        dateMillis: Long
    ) =
        db.workedHoursDao()
            .delete(
                dateMillis
            )


    /*
     * =========================================================
     * TOTAL DE HORAS EM UM PERÍODO
     * =========================================================
     */

    suspend fun totalWorkedMinutes(
        from: Long,
        until: Long
    ): Int =
        db.workedHoursDao()
            .totalMinutesBetween(
                from = from,
                until = until
            )
}