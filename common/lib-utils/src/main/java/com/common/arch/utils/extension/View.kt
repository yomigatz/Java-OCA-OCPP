package com.common.arch.utils.extension

import android.content.Context
import android.os.IBinder
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat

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

fun EditText.setTextAndSelection(text: CharSequence) {
    setText(text)
    setSelection(length())
}

fun TextView.setTextColorByRes(@ColorRes res: Int) {
    setTextColor(ContextCompat.getColor(context, res))
}