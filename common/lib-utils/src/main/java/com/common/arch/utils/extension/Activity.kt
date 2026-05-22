package com.common.arch.utils.extension

import android.app.Activity
import androidx.annotation.ColorRes
import androidx.fragment.app.Fragment
import com.common.arch.utils.statusBar.darkMode
import com.common.arch.utils.statusBar.immersive
import com.common.arch.utils.statusBar.immersiveExit
import com.common.arch.utils.statusBar.statusBarColorRes

fun Activity.setStatusBar(dark: Boolean, fullScreen: Boolean) {
    if (fullScreen) {
        this.immersive(darkMode = dark)
    } else {
        this.immersiveExit()
        this.darkMode(dark)
    }
}

fun Activity.setStatusBarColor(@ColorRes colorRes: Int) {
    this.statusBarColorRes(colorRes)
}

fun Fragment.setStatusBar(dark: Boolean, fullScreen: Boolean) {
    if (fullScreen) {
        this.requireActivity().immersive(darkMode = dark)
    } else {
        this.requireActivity().immersiveExit()
        this.requireActivity().darkMode(dark)
    }
}

fun Fragment.setStatusBarColor(@ColorRes colorRes: Int) {
    this.requireActivity().statusBarColorRes(colorRes)
}