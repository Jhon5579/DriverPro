package com.driverpro.app.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.driverpro.app.ui.screens.*
import com.driverpro.app.viewmodel.MainViewModel
import com.driverpro.app.ui.theme.Green


private data class Tab(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)


private val TABS = listOf(

    Tab(
        "dashboard",
        "Painel",
        Icons.Default.Speed
    ),

    Tab(
        "earnings",
        "Ganhos",
        Icons.Default.Payments
    ),

    Tab(
        "expenses",
        "Gastos",
        Icons.Default.TrendingDown
    ),

    Tab(
        "calendar",
        "Agenda",
        Icons.Default.CalendarMonth
    ),

    Tab(
        "reports",
        "Relatórios",
        Icons.Default.BarChart
    ),

    Tab(
        "settings",
        "Config",
        Icons.Default.Settings
    )
)


@Composable
fun AppNavigation(
    vm: MainViewModel
) {

    val navController =
        rememberNavController()


    val currentRoute =
        navController
            .currentBackStackEntryAsState()
            .value
            ?.destination
            ?.route


    /*
     * ==========================================
     * DADOS DO VIEWMODEL
     * ==========================================
     */

    val profile by vm.profile.collectAsState()

    val goals by vm.goals.collectAsState()

    val earnings by vm.earnings.collectAsState()

    val expenses by vm.expenses.collectAsState()
	
	val workedHours by vm.workedHours.collectAsState()

    /*
     * Horas trabalhadas manualmente.
     *
     * Cada registro representa um dia.
     *
     * Exemplo:
     * 08/08 = 8h
     * 09/08 = 7h30
     */
   


    Scaffold(

        bottomBar = {

            NavigationBar(

                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surface,

                contentColor =
                    MaterialTheme
                        .colorScheme
                        .onSurface

            ) {

                TABS.forEach { tab ->

                    NavigationBarItem(

                        selected =
                            currentRoute ==
                                    tab.route,

                        onClick = {

                            navController.navigate(
                                tab.route
                            ) {

                                popUpTo(
                                    navController
                                        .graph
                                        .findStartDestination()
                                        .id
                                ) {

                                    saveState = true
                                }


                                launchSingleTop = true

                                restoreState = true
                            }
                        },


                        colors =
                            NavigationBarItemDefaults.colors(

                                selectedIconColor =
                                    Green,

                                selectedTextColor =
                                    Green,

                                indicatorColor =
                                    MaterialTheme
                                        .colorScheme
                                        .background,

                                unselectedIconColor =
                                    MaterialTheme
                                        .colorScheme
                                        .onSurfaceVariant,

                                unselectedTextColor =
                                    MaterialTheme
                                        .colorScheme
                                        .onSurfaceVariant
                            ),


                        icon = {

                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },


                        label = {

                            Text(
                                text = tab.label
                            )
                        }
                    )
                }
            }
        }

    ) { padding ->

        NavHost(

            navController = navController,

            startDestination = "dashboard",

            modifier =
                Modifier.padding(padding)

        ) {


            /*
             * ==========================================
             * DASHBOARD
             * ==========================================
             */

            composable("dashboard") {

                DashboardScreen(

                    profile = profile,

                    goals = goals,

                    earnings = earnings,

                    expenses = expenses,

                    workedHours = workedHours
                )
            }


            /*
             * ==========================================
             * GANHOS
             * ==========================================
             */

            composable("earnings") {

                EarningsScreen(

                    earnings = earnings,

                    onAdd = {

                        vm.addEarning(it)
                    },

                    onDelete = {

                        vm.deleteEarning(it)
                    }
                )
            }


            /*
             * ==========================================
             * GASTOS
             * ==========================================
             */

            composable("expenses") {

                ExpensesScreen(

                    earnings = earnings,

                    expenses = expenses,

                    onAdd = {

                        vm.addExpense(it)
                    },

                    onDelete = {

                        vm.deleteExpense(it)
                    }
                )
            }


            /*
             * ==========================================
             * CALENDÁRIO
             * ==========================================
             */

            composable("calendar") {

    CalendarScreen(
        earnings = earnings,
        expenses = expenses,
        goals = goals,
        workedHours = workedHours,
        onSaveWorkedHours = { dateMillis, totalMinutes ->

            vm.saveWorkedHours(
                dateMillis = dateMillis,
                totalMinutes = totalMinutes
            )
        }
    )
}


            /*
             * ==========================================
             * RELATÓRIOS
             * ==========================================
             */

            composable("reports") {

                ReportsScreen(

                    earnings = earnings,

                    expenses = expenses,

                    goals = goals,

                    workedHours = workedHours
                )
            }


            /*
             * ==========================================
             * CONFIGURAÇÕES
             * ==========================================
             */

            composable("settings") {

                SettingsScreen(

                    onOpenProfile = {

                        navController.navigate(
                            "profile"
                        )
                    }
                )
            }


            /*
             * ==========================================
             * PERFIL
             * ==========================================
             */

            composable("profile") {

                ProfileScreen(

                    profile = profile,

                    goals = goals,

                    onSaveProfile = {

                        vm.saveProfile(it)
                    },

                    onSaveGoals = {

                        vm.saveGoals(it)
                    },

                    saveLabel =
                        "Salvar alterações",

                    onSaved = {

                        navController.popBackStack()
                    }
                )
            }


            /*
             * ==========================================
             * OCR
             * ==========================================
             *
             * Desativado temporariamente.
             */

            // composable("importPrint") {
            //     ImportPrintScreen()
            // }
        }
    }
}