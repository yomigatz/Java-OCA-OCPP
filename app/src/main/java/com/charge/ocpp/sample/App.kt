package com.charge.ocpp.sample

import android.content.Context
import androidx.multidex.MultiDexApplication

class App : MultiDexApplication() {

    companion object {

        private lateinit var mApplication: App
        val instance: App
            get() = mApplication
    }

    val context: Context
        get() = applicationContext


    override fun onCreate() {
        super.onCreate()
        mApplication = this
    }
}