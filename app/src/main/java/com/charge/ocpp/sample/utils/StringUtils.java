package com.charge.ocpp.sample.utils;

import android.annotation.SuppressLint;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;
import java.util.TimeZone;
import java.util.regex.Pattern;

public class StringUtils {
    public static boolean isNotBlank(final CharSequence cs) {
        return !isBlank(cs);
    }

    public static boolean isBlank(final CharSequence cs) {
        int strLen;
        if (cs == null || (strLen = cs.length()) == 0) {
            return true;
        }
        for (int i = 0; i < strLen; i++) {
            if (Character.isWhitespace(cs.charAt(i)) == false) {
                return false;
            }
        }
        return true;
    }

    /**
     * 字符串长度不足右边补零
     *
     * @param str 字符串
     * @param len 目标长度
     * @return
     */
    public static String paddingRight(String str, int len) {
        int strLen = str.length();
        StringBuilder sb = new StringBuilder(str);
        while (strLen < len) {
            sb.append("0");
            strLen++;
        }
        return sb.toString();
    }

    /**
     * 字符串转ascii 码
     *
     * @param value
     * @return
     */
    public static String stringToAscii(String value) {
        StringBuffer sbu = new StringBuffer();
        char[] chars = value.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            if (i != chars.length - 1) {
                sbu.append((int) chars[i]).append(",");
            } else {
                sbu.append((int) chars[i]);
            }
        }
        return sbu.toString();
    }


    public static String padLeftZero(int value) {
        if (value == 0) {
            return "00";
        }
        return ("00" + String.valueOf(value)).substring(String.valueOf(value).length());
    }

    public static String padLeftZero(String value) {
        return ("00" + value).substring(value.length());
    }

    public static String padLeftZero(String str, int len) {
        int strLen = str.length();
        StringBuilder sb = new StringBuilder();
        while (strLen < len) {
            sb.append("0");
            strLen++;
        }
        sb.append(str);
        return sb.toString();
    }

    public static String trimLeftAllZero(String str) {
        String pattern = "^(0+)";
        return str.replaceAll(pattern, "");
    }

//    fun trimLeftAllZero(str: String): String {
//        val r = Regex("^(0+)")
//        return r.replace(str,"")
//    }

    /*
     * 判断是否为整数
     * @param str 传入的字符串
     * @return 是整数返回true,否则返回false
     */

    public static boolean isInteger(String str) {
        Pattern pattern = Pattern.compile("^[-\\+]?[\\d]*$");
        return pattern.matcher(str).matches();
    }

    public static String date2String(long time, String format) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        return dateFormat.format(new Date(time));
    }

    /**
     * 生成Socket通信编号
     */
    public static String generateCommunicationNumber() {
        Random random = new Random();
        int randomNumber = random.nextInt(100) + 1;
        return String.valueOf(System.currentTimeMillis()) + randomNumber;
    }

    /**
     * 获取当前UTC时间
     */
    public static String currentUtcString() {
        // 创建一个 SimpleDateFormat 实例并设置 UTC 时区
        @SuppressLint("SimpleDateFormat")
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        // 获取当前时间
        Date currentTime = new Date();
        // 格式化为 UTC 时间字符串
        return dateFormat.format(currentTime);
    }

}
