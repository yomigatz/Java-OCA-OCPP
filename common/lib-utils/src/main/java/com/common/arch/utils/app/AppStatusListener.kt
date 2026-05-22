package com.common.arch.utils.app

interface AppStatusListener {
    /**
     * App切换至前台
     */
    fun switchToForeground()


    /**
     * APP切换至后台
     */
    fun switchToBackground()
}