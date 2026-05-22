package com.common.arch.utils.app

import android.app.Activity
import android.app.Application
import android.app.Application.ActivityLifecycleCallbacks
import android.content.ComponentCallbacks2
import android.content.res.Configuration
import android.os.Bundle
import com.common.arch.utils.Utils

/**
 * APP前后台切换监听
 */
object AppStatusManager : ComponentCallbacks2, ActivityLifecycleCallbacks {

    @Volatile
    private var isBackground = false
    private var appStatusListener: AppStatusListener? = null

    fun init(appStatusListener: AppStatusListener?) {
        this.appStatusListener = appStatusListener
        Utils.getApp().registerComponentCallbacks(this)
        Utils.getApp().registerActivityLifecycleCallbacks(this)
    }

    fun unregister() {
        Utils.getApp().unregisterComponentCallbacks(this)
        Utils.getApp().unregisterActivityLifecycleCallbacks(this)
    }

    override fun onTrimMemory(level: Int) {
        if (level == ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            isBackground = true
            appStatusListener?.switchToBackground()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {}
    override fun onLowMemory() {}
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityResumed(activity: Activity) {
        if (isBackground) {
            isBackground = false
            appStatusListener?.switchToForeground()
        }
    }

    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}