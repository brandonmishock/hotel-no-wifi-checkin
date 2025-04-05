package com.example.hotel.sync

import android.app.Application
import android.util.Log

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdk.start(this) { ok, message -> Log.i("hotel-no-wifi-checkin", "engine ready=$ok ($message)") }
    }
}
