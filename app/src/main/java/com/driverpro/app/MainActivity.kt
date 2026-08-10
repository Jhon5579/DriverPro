package com.driverpro.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.driverpro.app.ui.nav.AppNavigation
import com.driverpro.app.ui.screens.ProfileScreen
import com.driverpro.app.ui.screens.SplashScreen
import com.driverpro.app.ui.theme.DriverProTheme
import com.driverpro.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

private val vm: MainViewModel by viewModels()

/*
 * =========================================================
 * PERMISSÃO DE NOTIFICAÇÕES
 * =========================================================
 */

private val notificationPermissionLauncher =
    registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // O usuário escolheu permitir ou negar.
        // O aplicativo continua funcionando normalmente.
    }


private fun requestNotificationPermission() {

    /*
     * POST_NOTIFICATIONS só existe a partir
     * do Android 13.
     */

    if (
        Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.TIRAMISU
    ) {

        val permission =
            Manifest.permission.POST_NOTIFICATIONS

        val alreadyGranted =
            ContextCompat.checkSelfPermission(
                this,
                permission
            ) == PackageManager.PERMISSION_GRANTED

        if (!alreadyGranted) {

            notificationPermissionLauncher
                .launch(permission)
        }
    }
}


override fun onCreate(
    savedInstanceState: Bundle?
) {

    super.onCreate(
        savedInstanceState
    )

    enableEdgeToEdge()


    setContent {

        val darkTheme by
            vm.darkTheme.collectAsState()

        val onboardingDone by
            vm.onboardingDone.collectAsState()

        val profile by
            vm.profile.collectAsState()

        val goals by
            vm.goals.collectAsState()


        var splashVisible by remember {
            mutableStateOf(true)
        }


        /*
         * =================================================
         * TEMA
         * =================================================
         */

        DriverProTheme(
            darkTheme = darkTheme
        ) {

            Surface(

                modifier =
                    Modifier.fillMaxSize(),

                color =
                    MaterialTheme
                        .colorScheme
                        .background

            ) {


                /*
                 * =================================================
                 * FLUXO PRINCIPAL
                 * =================================================
                 */

                when {


                    /*
                     * =============================================
                     * SPLASH
                     * =============================================
                     */

                    splashVisible -> {

                        SplashScreen(

                            onFinished = {

                                splashVisible =
                                    false

                                /*
                                 * Depois do Splash,
                                 * solicita a permissão.
                                 */

                                requestNotificationPermission()
                            }
                        )
                    }


                    /*
                     * =============================================
                     * PRIMEIRO ACESSO
                     * =============================================
                     */

                    !onboardingDone -> {

                        ProfileScreen(

                            profile =
                                profile,

                            goals =
                                goals,

                            onSaveProfile = {

                                vm.saveProfile(
                                    it
                                )
                            },

                            onSaveGoals = {

                                vm.saveGoals(
                                    it
                                )
                            },

                            saveLabel =
                                "Comecar a usar",

                            onSaved = {

                                vm.completeOnboarding()
                            }
                        )
                    }


                    /*
                     * =============================================
                     * APLICATIVO
                     * =============================================
                     */

                    else -> {

                        AppNavigation(
                            vm
                        )
                    }
                }
            }
        }
    }
}

}