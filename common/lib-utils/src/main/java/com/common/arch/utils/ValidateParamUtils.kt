package com.common.arch.utils

import android.text.TextUtils
import java.util.regex.Pattern

/**
 * Time: 2022/11/11
 */
object ValidateParamUtils {

    /**
     * 校验用户名判断：头部尾部不能使空格，不能是中文，不能使全角，不能有星号，长度6-16 其实 中文 和 全角 的 new
     * String(charStr.getBytes("UTF-8"),"8859_1").getBytes().length=6
     * 字母、数字、特殊符号new
     * String(charStr.getBytes("UTF-8"),"8859_1").getBytes().length=1
     */
    fun validateUserName(username: String): Boolean {
        /**
         * 长度6-16
         */
        if (!(username.length >= 6 && username.length <= 16)) {
            return false
        }
        /**
         * 头部不能有空格
         */
        if (username.substring(0, 1) == " ") { // 头部有空格
            println(33)
            return false
        }
        /**
         * 未部不能有空格
         */
        if (username.endsWith(" ")) { // 未部有空格
            return false
        }
        if (username.contains(" ")) { // 不能含有
            return false
        }
        /**
         * 不能有中文
         */
        var pattern1 = Pattern.compile("[^\\u4E00-\\u9FA5]*") // 不是中文
        var m1 = pattern1.matcher(username)
        if (!m1.matches()) {
            return false
        }
        /**
         * 不能有*号
         */
        pattern1 = Pattern.compile("[^\\*]*") // 不是*号
        m1 = pattern1.matcher(username)
        if (!m1.matches()) {
            return false
        }
        /**
         * 不能是纯数字
         */
        pattern1 = Pattern.compile("^[1-9]\\d*$")
        m1 = pattern1.matcher(username)
        return !m1.matches()
    }

    /**
     * - 密码设置规则：
     * - 最短 8 位，最长 32 位
     * - 允许数字、字母、符号（!@#$%^&*()_+-={}[]|\:;"'<>,.?/）
     * - 至少两种组合
     */
    fun validatePassword(password: String): Boolean {
        // 校验排列组合
        val pattern = Pattern.compile("^(?=(?:.*\\d.*\\D|.*\\D.*\\d|.*[a-zA-Z].*[!@#\$%^&*()_+\\-={}\\[\\]|:;\"'<>,.?/\\\\]|[!@#\$%^&*()_+\\-={}\\[\\]|:;\"'<>,.?/\\\\].*[a-zA-Z]|[a-zA-Z].*\\d|\\d.*[a-zA-Z]))[\\w!@#\$%^&*()_+\\-={}\\[\\]|:;\"'<>,.?/\\\\]{8,}\$")
        val matcher = pattern.matcher(password)
        return matcher.matches()
    }

    /**
     * 设备充电枪口别名
     */
    fun validateChargePointSerialNumber(name: String): Boolean {
        // 校验排列组合
        val pattern = Pattern.compile("^[0-9a-zA-Z*\\-_]+\$")
        val matcher = pattern.matcher(name)
        return matcher.matches()
    }

    /**
     * 空格校验
     */
    fun validateSpace(name: String): Boolean {
        // 校验排列组合
        val pattern = Pattern.compile(".*\\s.*")
        val matcher = pattern.matcher(name)
        return matcher.matches()
    }

    /**
     * 校验用户密码：字母，数字，特殊字符，至少两种，6-16个字符
     */
    fun validateUserPassword(passport: String): Boolean {
        var pattern1 = Pattern.compile("[0-9]*") // 数字[0-9]+?
        val m1 = pattern1.matcher(passport)
        pattern1 = Pattern.compile(".*[a-zA-Z].*") // 字母
        val m2 = pattern1.matcher(passport)
        pattern1 = Pattern.compile(".*[^a-zA-Z0-9].*") // 非字母和数字
        val m3 = pattern1.matcher(passport)
        pattern1 = Pattern.compile("[^\\u4E00-\\u9FA5]*") // 不是中文
        val m4 = pattern1.matcher(passport)
        // 长度6-16
        if (!(passport.length >= 6 && passport.length <= 16)) {
            return true
        }
        /**
         * 纯数字
         */
        if (m1.matches()) {
            return true
        }
        /**
         * 必须是：字母和数字
         */
        if (m1.matches() && m2.matches() && m4.matches()) {
            return true
        }
        /**
         * 必须是：数字和特殊符号
         */
        return if (m1.matches() && m3.matches() && m4.matches()) {
            true
        } else m2.matches() && m3.matches() && m4.matches()
        /**
         * 必须是：字母和特殊符号
         */
    }


    fun validateUserPasswords(passport: String): Int {
        var passport = passport
        passport = String(passport.toByteArray())
        val pattern2 = Pattern.compile("[\u4e00-\u9fa5]+")
        val match2 = pattern2.matcher(passport)
        if (match2.find() == true) {
            return 1
        }
        val pattern3 = Pattern.compile("[\\s\u4e00-\u9fa5]")
        val match3 = pattern3.matcher(passport)
        if (match3.find() == true) {
            return 2
        }
        val pattern4 = Pattern.compile("\\*")
        val match4 = pattern4.matcher(passport)
        return if (match4.find()) {
            3
        } else 0
    }


    /**
     * 校验手机
     */
    fun validatePhone(phone: String?): Boolean {
        val pattern1 = Pattern.compile("^1[34578]\\d{9}$")
        val m1 = pattern1.matcher(phone)
        return m1.matches()
    }


    /**
     * 校验邮箱
     */
    fun validateEmail(email: String?): Boolean {
        val pattern = Pattern.compile(
            "^([a-zA-Z0-9_\\-\\.]+)@((\\[[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.)|(([a-zA-Z0-9\\-]+\\.)+))([a-zA-Z]{2,4}|[0-9]{1,3})(\\]?)$"
        )
        val matcher = pattern.matcher(email)
        return matcher.matches()
    }


    /**
     * 判断字段是否为身份证 符合返回ture
     *
     * @param str
     * @return boolean
     */
    fun isIdCard(str: String): Boolean {
        /**
         * 身份证正则表达式
         */
        val IDCARD =
            "((11|12|13|14|15|21|22|23|31|32|33|34|35|36|37|41|42|43|44|45|46|50|51|52|53|54|61|62|63|64|65)[0-9]{4})" +
                    "(([1|2][0-9]{3}[0|1][0-9][0-3][0-9][0-9]{3}" +
                    "[Xx0-9])|([0-9]{2}[0|1][0-9][0-3][0-9][0-9]{3}))"
        if (TextUtils.isEmpty(str)) return false
        return if (str.trim { it <= ' ' }.length == 15 || str.trim { it <= ' ' }.length == 18) {
            Regular(str, IDCARD)
        } else {
            false
        }
    }

    /**
     * 判断字段是否为邮编 符合返回ture
     *
     * @param str
     * @return boolean
     */
    fun isCode(str: String?): Boolean {
        /**
         * 邮编正则表达式  [0-9]\d{5}(?!\d) 国内6位邮编
         */
        val CODE = "[0-9]\\d{5}(?!\\d)"
        return Regular(str, CODE)
    }

    /**
     * 匹配是否符合正则表达式pattern 匹配返回true
     *
     * @param str     匹配的字符串
     * @param pattern 匹配模式
     * @return boolean
     */
    private fun Regular(str: String?, pattern: String): Boolean {
        if (null == str || str.trim { it <= ' ' }.length <= 0) return false
        val p = Pattern.compile(pattern)
        val m = p.matcher(str)
        return m.matches()
    }

    /**
     * 校验IP地址格式
     */
    fun isValidIP(ip: String): Boolean {
        val ipRegex = "([1-9]|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])(\\.(\\d|[1-9]\\d|1\\d{2}|2[0-4]\\d|25[0-5])){3}".toRegex()
        return ip.matches(ipRegex)
    }

    fun isStringInRange(str: String, minNumber: Int, maxNumber: Int): Boolean {
        return try {
            val number = str.toInt()
            number in minNumber..maxNumber
        } catch (e: NumberFormatException) {
            false // If the conversion to int fails, the string is not a valid integer
        }
    }
}