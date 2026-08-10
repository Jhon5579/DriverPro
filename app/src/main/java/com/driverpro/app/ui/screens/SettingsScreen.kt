package com.driverpro.app.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.driverpro.app.data.Prefs
import com.driverpro.app.notifications.NotificationScheduler
import com.driverpro.app.ui.components.SectionTitle
import java.util.Locale

@Composable
fun SettingsScreen(
    onOpenProfile: () -> Unit
) {

    val context =
        LocalContext.current


    val prefs =
        remember {
            Prefs(context)
        }


    /*
     * =========================================================
     * NOTIFICAÇÕES
     * =========================================================
     */

    var notificationsEnabled by remember {

        mutableStateOf(
            prefs.notificationsEnabled
        )
    }


    var goal50Enabled by remember {

        mutableStateOf(
            prefs.goal50NotificationsEnabled
        )
    }


    var goal100Enabled by remember {

        mutableStateOf(
            prefs.goal100NotificationsEnabled
        )
    }


    var recordNotificationsEnabled by remember {

        mutableStateOf(
            prefs.recordNotificationsEnabled
        )
    }


    /*
     * =========================================================
     * HORÁRIO DO LEMBRETE
     * =========================================================
     */

    var recordHour by remember {

        mutableIntStateOf(
            prefs.recordNotificationHour
        )
    }


    var recordMinute by remember {

        mutableIntStateOf(
            prefs.recordNotificationMinute
        )
    }


    val formattedRecordTime =
        String.format(
            Locale.getDefault(),
            "%02d:%02d",
            recordHour,
            recordMinute
        )


    /*
     * =========================================================
     * CORES
     * =========================================================
     */

    val notificationContainer =
        MaterialTheme
            .colorScheme
            .surfaceVariant


    val notificationDescription =
        MaterialTheme
            .colorScheme
            .onSurfaceVariant


    /*
     * =========================================================
     * TELA
     * =========================================================
     */

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(16.dp)
    ) {


        /*
         * =====================================================
         * CONTA
         * =====================================================
         */

        SectionTitle(
            "Conta"
        )


        OutlinedButton(
            onClick = onOpenProfile,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                "Editar cadastro e metas"
            )
        }


        /*
         * =====================================================
         * NOTIFICAÇÕES
         * =====================================================
         */

        Spacer(
            Modifier.height(12.dp)
        )


        SectionTitle(
            "Notificações"
        )


        Card(
            modifier =
                Modifier.fillMaxWidth(),

            colors =
                CardDefaults.cardColors(
                    containerColor =
                        notificationContainer
                ),

            shape =
                MaterialTheme
                    .shapes
                    .large
        ) {

            Column(
                modifier =
                    Modifier.padding(16.dp)
            ) {


                /*
                 * =================================================
                 * CONTROLE GERAL
                 * =================================================
                 */

                NotificationSwitchRow(
                    title = "Notificações",

                    description =
                        "Ativar ou desativar todas as notificações do DriverPro.",

                    checked =
                        notificationsEnabled,

                    enabled = true,

                    onCheckedChange = { enabled ->

                        notificationsEnabled =
                            enabled


                        prefs.notificationsEnabled =
                            enabled


                        /*
                         * Se desligou tudo,
                         * cancela o lembrete.
                         *
                         * Se ligou novamente,
                         * agenda o lembrete.
                         */

                        NotificationScheduler
                            .scheduleRecordNotification(
                                context
                            )
                    }
                )


                HorizontalDivider(
                    modifier =
                        Modifier.padding(
                            vertical = 12.dp
                        ),

                    color =
                        MaterialTheme
                            .colorScheme
                            .outlineVariant
                )


                /*
                 * =================================================
                 * META 50%
                 * =================================================
                 */

                NotificationSwitchRow(
                    title = "Meta em 50%",

                    description =
                        "Avisar quando você atingir 50% da meta diária.",

                    checked =
                        goal50Enabled &&
                                notificationsEnabled,

                    enabled =
                        notificationsEnabled,

                    onCheckedChange = { enabled ->

                        goal50Enabled =
                            enabled


                        prefs.goal50NotificationsEnabled =
                            enabled
                    }
                )


                Spacer(
                    Modifier.height(12.dp)
                )


                /*
                 * =================================================
                 * META 100%
                 * =================================================
                 */

                NotificationSwitchRow(
                    title = "Meta em 100%",

                    description =
                        "Avisar quando você atingir 100% da meta diária.",

                    checked =
                        goal100Enabled &&
                                notificationsEnabled,

                    enabled =
                        notificationsEnabled,

                    onCheckedChange = { enabled ->

                        goal100Enabled =
                            enabled


                        prefs.goal100NotificationsEnabled =
                            enabled
                    }
                )


                HorizontalDivider(
                    modifier =
                        Modifier.padding(
                            vertical = 12.dp
                        ),

                    color =
                        MaterialTheme
                            .colorScheme
                            .outlineVariant
                )


                /*
                 * =================================================
                 * LEMBRETE DE REGISTRO
                 * =================================================
                 */

                NotificationSwitchRow(
                    title = "Lembrete de registro",

                    description =
                        "Lembrar de registrar seus ganhos e gastos.",

                    checked =
                        recordNotificationsEnabled &&
                                notificationsEnabled,

                    enabled =
                        notificationsEnabled,

                    onCheckedChange = { enabled ->

                        recordNotificationsEnabled =
                            enabled


                        prefs.recordNotificationsEnabled =
                            enabled


                        /*
                         * Liga ou desliga imediatamente
                         * o alarme diário.
                         */

                        NotificationScheduler
                            .scheduleRecordNotification(
                                context
                            )
                    }
                )


                Spacer(
                    Modifier.height(12.dp)
                )


                /*
                 * =================================================
                 * ESCOLHER HORÁRIO
                 * =================================================
                 */

                OutlinedButton(

                    onClick = {

                        val dialog =
                            TimePickerDialog(

                                context,

                                { _, hour, minute ->

                                    /*
                                     * Atualiza a tela.
                                     */

                                    recordHour =
                                        hour

                                    recordMinute =
                                        minute


                                    /*
                                     * Salva o horário.
                                     */

                                    prefs.recordNotificationHour =
                                        hour

                                    prefs.recordNotificationMinute =
                                        minute


                                    /*
                                     * MUITO IMPORTANTE:
                                     *
                                     * Agenda o novo horário
                                     * imediatamente.
                                     */

                                    NotificationScheduler
                                        .scheduleRecordNotification(
                                            context
                                        )
                                },

                                recordHour,

                                recordMinute,

                                true
                            )


                        dialog.setTitle(
                            "Horário do lembrete"
                        )


                        dialog.show()
                    },

                    enabled =
                        notificationsEnabled &&
                                recordNotificationsEnabled,

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        "⏰  Horário do lembrete: $formattedRecordTime"
                    )
                }


                Spacer(
                    Modifier.height(4.dp)
                )


                Text(
                    "Escolha o horário em que o DriverPro deve lembrar você de registrar seus ganhos e gastos.",

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        notificationDescription
                )
            }
        }


        /*
         * =====================================================
         * BACKUP
         * =====================================================
         */

        Spacer(
            Modifier.height(12.dp)
        )


        SectionTitle(
            "Backup"
        )


        Text(
            "Todos os dados ficam salvos no próprio aparelho (Room). " +
                    "Backup em nuvem com Firebase está preparado para uma versão futura.",

            style =
                MaterialTheme
                    .typography
                    .bodyMedium,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )


        /*
         * =====================================================
         * POLÍTICA DE PRIVACIDADE
         * =====================================================
         */

        SectionTitle(
            "Política de privacidade"
        )


        Text(
            "O DriverPro não coleta nem envia seus dados para servidores externos. " +
                    "As informações de ganhos, gastos e cadastro ficam armazenadas apenas no seu celular.",

            style =
                MaterialTheme
                    .typography
                    .bodyMedium,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )


        /*
         * =====================================================
         * SOBRE
         * =====================================================
         */

        SectionTitle(
            "Sobre o aplicativo"
        )


        Text(
            "DriverPro - Controle de Ganhos - versão 1.0.0",

            style =
                MaterialTheme
                    .typography
                    .bodyMedium
        )


        Spacer(
            Modifier.height(6.dp)
        )


        Text(
            "O DriverPro não possui vínculo com Uber ou 99.",

            style =
                MaterialTheme
                    .typography
                    .bodyMedium,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )


        Spacer(
            Modifier.height(90.dp)
        )
    }
}


/*
 * =========================================================
 * COMPONENTE DE LINHA
 * =========================================================
 */

@Composable
private fun NotificationSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        Column(
            modifier =
                Modifier.weight(1f)
        ) {

            Text(
                text = title,

                style =
                    MaterialTheme
                        .typography
                        .titleSmall,

                color =
                    if (enabled) {

                        MaterialTheme
                            .colorScheme
                            .onSurface

                    } else {

                        MaterialTheme
                            .colorScheme
                            .onSurface
                            .copy(
                                alpha = 0.45f
                            )
                    }
            )


            Spacer(
                Modifier.height(2.dp)
            )


            Text(
                text = description,

                style =
                    MaterialTheme
                        .typography
                        .bodySmall,

                color =
                    if (enabled) {

                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant

                    } else {

                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                            .copy(
                                alpha = 0.45f
                            )
                    }
            )
        }


        Spacer(
            Modifier.width(8.dp)
        )


        Switch(

            checked =
                checked,

            enabled =
                enabled,

            onCheckedChange =
                onCheckedChange,

            colors =
                SwitchDefaults.colors(

                    checkedThumbColor =
                        MaterialTheme
                            .colorScheme
                            .onPrimary,

                    checkedTrackColor =
                        MaterialTheme
                            .colorScheme
                            .primary,

                    checkedBorderColor =
                        MaterialTheme
                            .colorScheme
                            .primary,

                    uncheckedThumbColor =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant,

                    uncheckedTrackColor =
                        MaterialTheme
                            .colorScheme
                            .surface,

                    uncheckedBorderColor =
                        MaterialTheme
                            .colorScheme
                            .outline
                )
        )
    }
}