package com.driverpro.app.monetization

import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.driverpro.app.data.Prefs

/**
 * Controle de monetizacao do DriverPro.
 *
 * Google AdMob:
 * - ID do aplicativo configurado no AndroidManifest.xml
 * - Inicializacao feita no DriverProApp
 */
object AdsManager {

    var initialized: Boolean = false
        private set


    // ID DE TESTE - Banner AdMob Google
    const val BANNER_TEST_UNIT_ID =
        "ca-app-pub-1239347577608893/5129594207"


    fun initialize(context: Context) {

        if (!initialized) {

            MobileAds.initialize(context) {
                initialized = true
            }

        }

    }


    fun shouldShowAds(context: Context): Boolean {
        return !PremiumManager.isPremium(context)
    }

}


object PremiumManager {

    fun isPremium(context: Context): Boolean {
        return Prefs(context).premium
    }


    fun setPremium(
        context: Context,
        value: Boolean
    ) {
        Prefs(context).premium = value
    }

}