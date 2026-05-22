package com.common.arch.utils

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

object DeviceUtils {

    fun getVersionCode(context: Context): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode.toString()
        } else {
            context.packageManager.getPackageInfo(context.packageName, 0).versionCode.toString()
        }

    fun getAppVersionName(context: Context): String? {
        var versionName: String? = null
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            versionName = packageInfo.versionName
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return versionName
    }
}