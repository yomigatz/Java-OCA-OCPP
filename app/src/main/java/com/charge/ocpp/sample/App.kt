package com.charge.ocpp.sample

import android.content.Context
import androidx.multidex.MultiDexApplication
import com.common.charge.data.DataManage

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
        DataManage.init(this)
    }
}