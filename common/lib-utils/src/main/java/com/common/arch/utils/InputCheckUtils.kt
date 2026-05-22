package com.common.arch.utils

object InputCheckUtils {

    /**
     * 输入检测，
     */
    fun isActivated(vararg permissions: String?): Boolean {
        permissions.forEach {
            if (it.isNullOrEmpty()) {
                return false
            }
        }
        return true
    }
}