package com.shahacademy.app

import android.app.Application
import com.shahacademy.app.utils.AppPrefs

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        instance = this
        AppPrefs.init(this)
    }

    companion object {
        lateinit var instance: MyApp
            private set
    }
}
