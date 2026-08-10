package com.driverpro.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.driverpro.app.data.DriverProfile
import com.driverpro.app.data.DriverRepository
import com.driverpro.app.data.Earning
import com.driverpro.app.data.Expense
import com.driverpro.app.data.Goals
import com.driverpro.app.data.Prefs
import com.driverpro.app.data.WorkedHours
import com.driverpro.app.notifications.GoalNotificationChecker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
app: Application
) : AndroidViewModel(app) {

private val repo =
    DriverRepository(app)

private val prefs =
    Prefs(app)


/*
 * =========================================================
 * DADOS PRINCIPAIS
 * =========================================================
 */

val profile: StateFlow<DriverProfile> =
    repo.profile.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        DriverProfile()
    )


val goals: StateFlow<Goals> =
    repo.goals.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        Goals()
    )


val earnings: StateFlow<List<Earning>> =
    repo.earnings.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        emptyList()
    )


val expenses: StateFlow<List<Expense>> =
    repo.expenses.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        emptyList()
    )


/*
 * =========================================================
 * HORAS TRABALHADAS
 * =========================================================
 */

val workedHours: StateFlow<List<WorkedHours>> =
    repo.workedHours.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        emptyList()
    )


/*
 * =========================================================
 * PREFERÊNCIAS
 * =========================================================
 */

private val _darkTheme =
    MutableStateFlow(
        prefs.darkTheme
    )

val darkTheme: StateFlow<Boolean> =
    _darkTheme


private val _onboardingDone =
    MutableStateFlow(
        prefs.onboardingDone
    )

val onboardingDone: StateFlow<Boolean> =
    _onboardingDone


private val _premium =
    MutableStateFlow(
        prefs.premium
    )

val premium: StateFlow<Boolean> =
    _premium


/*
 * =========================================================
 * CONFIGURAÇÕES
 * =========================================================
 */

fun setDarkTheme(
    value: Boolean
) {

    prefs.darkTheme =
        value

    _darkTheme.value =
        value
}


fun completeOnboarding() {

    prefs.onboardingDone =
        true

    _onboardingDone.value =
        true
}


fun setPremium(
    value: Boolean
) {

    prefs.premium =
        value

    _premium.value =
        value
}


/*
 * =========================================================
 * PERFIL / METAS
 * =========================================================
 */

fun saveProfile(
    profile: DriverProfile
) =
    viewModelScope.launch {

        repo.saveProfile(
            profile
        )
    }


fun saveGoals(
    goals: Goals
) =
    viewModelScope.launch {

        repo.saveGoals(
            goals
        )
    }


/*
 * =========================================================
 * GANHOS
 * =========================================================
 *
 * Sempre que um novo ganho é adicionado:
 *
 * 1. Verificamos se é duplicado.
 * 2. Salvamos no banco.
 * 3. Verificamos a meta diária.
 * 4. Se atingir 50%, envia a notificação.
 * 5. Se atingir 100%, envia a notificação.
 *
 * Cada notificação possui seu próprio controle
 * para não repetir várias vezes no mesmo dia.
 */

fun addEarning(
    earning: Earning
) =
    viewModelScope.launch {

        val inserted =
            repo.addEarning(
                earning
            )


        /*
         * Se o ganho já existir,
         * não verificamos a meta novamente.
         */

        if (!inserted) {
            return@launch
        }


        /*
         * O Flow do Room pode ainda não ter
         * recebido o novo registro neste exato
         * momento.
         *
         * Por isso adicionamos manualmente
         * o ganho recém-inserido à lista atual.
         */

        val currentEarnings =
            earnings.value


        val earningsForCheck =
            currentEarnings + earning


        /*
         * Verifica se a meta de 50% ou 100%
         * foi atingida.
         */

        GoalNotificationChecker.check(
            context =
                getApplication<Application>(),

            earnings =
                earningsForCheck,

            goals =
                goals.value
        )
    }


/*
 * =========================================================
 * EXCLUIR GANHO
 * =========================================================
 */

fun deleteEarning(
    earning: Earning
) =
    viewModelScope.launch {

        repo.deleteEarning(
            earning
        )
    }


/*
 * =========================================================
 * GASTOS
 * =========================================================
 */

fun addExpense(
    expense: Expense
) =
    viewModelScope.launch {

        repo.addExpense(
            expense
        )
    }


fun deleteExpense(
    expense: Expense
) =
    viewModelScope.launch {

        repo.deleteExpense(
            expense
        )
    }


/*
 * =========================================================
 * HORAS TRABALHADAS
 * =========================================================
 */

fun saveWorkedHours(
    dateMillis: Long,
    totalMinutes: Int
) =
    viewModelScope.launch {

        if (totalMinutes > 0) {

            repo.saveWorkedHours(
                dateMillis =
                    dateMillis,

                totalMinutes =
                    totalMinutes
            )

        } else {

            repo.deleteWorkedHours(
                dateMillis
            )
        }
    }


/*
 * =========================================================
 * EXCLUIR HORAS TRABALHADAS
 * =========================================================
 */

fun deleteWorkedHours(
    dateMillis: Long
) =
    viewModelScope.launch {

        repo.deleteWorkedHours(
            dateMillis
        )
    }

}