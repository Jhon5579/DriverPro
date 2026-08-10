package com.driverpro.app

import android.app.Application
import com.driverpro.app.monetization.AdsManager

class DriverProApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AdsManager.initialize(this)
    }
}
