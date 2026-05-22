package com.common.arch.utils.langauge

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import java.util.*

fun Locale?.isSameLocale(other: Locale?): Boolean {
    if (this == null || other == null) return false
    return other.language == language && other.country == country
}

fun Locale?.isSameLanguage(other: Locale?): Boolean {
    if (this == null || other == null) return false
    return other.language == this.language
}

fun Context.getLocale(): Locale {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        resources.configuration.locales[0]
    } else {
        resources.configuration.locale
    }
}


fun getResourcesByLocale(context: Context, locale: Locale): Resources {
    val configuration = Configuration(context.resources.configuration)
    configuration.setLocale(locale)
    return context.createConfigurationContext(configuration).resources
}
