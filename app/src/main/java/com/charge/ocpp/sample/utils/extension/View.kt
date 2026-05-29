package com.charge.ocpp.sample.utils.extension

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import androidx.annotation.ChecksSdkIntAtLeast
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun View.setDoubleClickListener(waitMillis: Long = 800, listener: View.OnClickListener) {
    var lastClickTime = 0L
    setOnClickListener {
        val currentTimeMillis = System.currentTimeMillis()
        if (currentTimeMillis > lastClickTime + waitMillis) {
            lastClickTime = currentTimeMillis
            listener.onClick(it)
        }
    }
}

fun View.setDoubleClickListener(listener: View.OnClickListener, waitMillis: Long = 800) {
    var lastClickTime = 0L
    setOnClickListener {
        val currentTimeMillis = System.currentTimeMillis()
        if (currentTimeMillis > lastClickTime + waitMillis) {
            lastClickTime = currentTimeMillis
            listener.onClick(this)
        }
    }
}

/**
 * 代码设置视图宽度
 */
fun View.setLay(width: Int? = null, height: Int? = null) {
    val params = layoutParams
    width?.let { params.width = it }
    height?.let { params.height = it }
    layoutParams = params
}

fun View.setMarginHorizontal(marginStart: Int? = null, marginEnd: Int? = null) {
    val layoutParams = layoutParams as ViewGroup.MarginLayoutParams
    marginStart?.let { layoutParams.marginStart = it }
    marginEnd?.let { layoutParams.marginEnd = it }
}

fun View.setMarginVertical(marginTop: Int? = null, marginBottom: Int? = null) {
    val layoutParams = layoutParams as ViewGroup.MarginLayoutParams
    marginTop?.let { layoutParams.topMargin = it }
    marginBottom?.let { layoutParams.bottomMargin = it }
}

fun View.showSoftInput() {
    requestFocus()
    val inputMethodManager =
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.showSoftInput(this, 0)
}

fun View.hideSoftInput() {
    clearFocus()
    val inputMethodManager =
        context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(this.windowToken, 0)
}

fun EditText.setTextAndSelection(text: CharSequence) {
    setText(text)
    setSelection(length())
}

fun TextView.setTextColorByRes(@ColorRes res: Int) {
    setTextColor(ContextCompat.getColor(context, res))
}

fun Activity.setNavigationState(rootLayout: View, listener: ((Int) -> Unit)? = null) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        window.isNavigationBarContrastEnforced = false
    }

    if (isAndroid15()) {
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, windowInsets ->
            val systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val bottom = systemBars.bottom
            rootLayout.setPadding(0, 0, 0, bottom)
            listener?.invoke(bottom)
            windowInsets
        }
    }
}

fun Dialog.setNavigationState(rootLayout: ViewGroup, listener: ((Int) -> Unit)? = null) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        this.window?.isNavigationBarContrastEnforced = false
    }

    if (isAndroid15()) {
        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { view, windowInsets ->
            val systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val bottom = systemBars.bottom
            rootLayout.setPadding(0, 0, 0, bottom)
            listener?.invoke(bottom)
            windowInsets
        }
    }
}

/** [Build.VERSION_CODES.VANILLA_ICE_CREAM]  */
const val ANDROID_15: Int = Build.VERSION_CODES.VANILLA_ICE_CREAM

/**
 * 是否是 Android 15 及以上版本
 */
@ChecksSdkIntAtLeast(api = ANDROID_15)
fun isAndroid15(): Boolean {
    return Build.VERSION.SDK_INT >= ANDROID_15
}
