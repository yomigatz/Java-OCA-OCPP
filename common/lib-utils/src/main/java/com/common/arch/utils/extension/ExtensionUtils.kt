package com.common.arch.utils.extension

import android.content.res.Resources
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.util.TypedValue


val screenWidth by lazy {
    Resources.getSystem().displayMetrics.widthPixels
}

val screenHeight by lazy {
    Resources.getSystem().displayMetrics.heightPixels
}

fun Boolean?.toInt(): Int? {
    return when (this) {
        true -> 1
        false -> 0
        null -> null
    }
}

fun Boolean.toInt(): Int {
    return when (this) {
        true -> 1
        false -> 0
    }
}

val Float.dp: Int
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this,
        Resources.getSystem().displayMetrics
    ).toInt()

val Int.dp: Int
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        this.toFloat(),
        Resources.getSystem().displayMetrics
    ).toInt()

val Int.sp: Float
    get() = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP,
        this.toFloat(),
        Resources.getSystem().displayMetrics
    )

fun dp2px(dpValue: Float): Float {
    val scale = Resources.getSystem().displayMetrics.density
    return (dpValue * scale + 0.5f)
}

fun sp2px(dpValue: Float): Float {
    val scale = Resources.getSystem().displayMetrics.scaledDensity
    return (dpValue * scale + 0.5f)
}

fun sp2dp(spValue: Float): Float {
    val scale = Resources.getSystem().displayMetrics.scaledDensity
    val tempPx = spValue * scale + 0.5f
    val dpScale = Resources.getSystem().displayMetrics.density
    return (tempPx - 0.5f) / dpScale
}

fun String.toSpannable(start: Int, end: Int, colorString: String = "#FA243C"): Spannable {
    if (start < 0) {
        return SpannableString(this)
    }
    if (start >= end) {
        return SpannableString(this)
    }
    if (end > length) {
        return SpannableString(this)
    }
    val colorSpan = ForegroundColorSpan(Color.parseColor(colorString))
    return SpannableString(this).also {
        it.setSpan(colorSpan, start, end, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
    }
}

fun Spannable.set(start: Int, end: Int, colorString: String = "#FA243C"): Spannable {
    if (start < 0) {
        return SpannableString(this)
    }
    if (start >= end) {
        return SpannableString(this)
    }
    if (end > length) {
        return SpannableString(this)
    }
    val sizeSpan = RelativeSizeSpan(1.1f)
    val colorSpan = ForegroundColorSpan(Color.parseColor(colorString))
    setSpan(colorSpan, start, end, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
    setSpan(sizeSpan, start, end, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
    return this
}


