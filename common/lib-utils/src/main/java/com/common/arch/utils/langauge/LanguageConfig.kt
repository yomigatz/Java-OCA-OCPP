package com.common.arch.utils.langauge

import timber.log.Timber
import java.util.Locale

/**
 * Time: 2023/6/21
 */
object LanguageConfig {

    // 英语
    val US = LanguageLocaleBean(Locale("en", "US", ""), "en")

    // 德语
    val GERMAN = LanguageLocaleBean(Locale("de", "DE", ""), "de")

    // 西班牙语
    val SPANISH = LanguageLocaleBean(Locale("es", "ES", ""), "es")

    // 挪威语
    val NORSK = LanguageLocaleBean(Locale("no", "NO", ""), "nb")

    // 荷兰语
    val NEDERLANDS = LanguageLocaleBean(Locale("nl", "NL", ""), "nl")

    // 法语
    val FRANCE = LanguageLocaleBean(Locale("fr", "FR", ""), "fr")

    // 意大利语
    val ITALIAN = LanguageLocaleBean(Locale("it", "IT", ""), "it")

    // 中文
    val ZH = LanguageLocaleBean(Locale("zh", "CN", ""), "zh")


    val languageList = mutableListOf<LanguageLocaleBean>()

    fun initConfigLocales(list: MutableList<LanguageLocaleBean>) {
        languageList.clear()
        languageList.addAll(list)
    }

//    fun initLanguageList

    /**
     * 获取本地Locale配置
     */
    fun getConfigLocales(): MutableList<LanguageLocaleBean> {
        return languageList
    }

    /**
     * 获取默认语言
     */
    fun getDefaultLocale(locale: Locale): Locale {
        Timber.d("getDefaultLocale >> language = " + locale.language)
        // 判断当前语言配置是否在当前配置Locales中
        // 如果不存在就返回配置第一个Locale
        getConfigLocales().forEach {
            Timber.d("getDefaultLocale forEach >> language = " + it.local.language)
            if (locale?.isSameLanguage(it.local) == true) {
                return it.local
            }
        }
//        return getConfigLocales().first().local
//        return US.local
        return locale
    }
}