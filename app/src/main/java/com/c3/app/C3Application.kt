package com.c3.app

import android.app.Application
import com.c3.app.clock.NotificationHelper

class C3Application : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
    }
}
