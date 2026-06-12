package com.charge.ocpp.sample.utils

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

/**
 * Time: 2023/3/8
 */
object TimeUtils2 {

    const val FORMAT_DATE_DEFAULT_TIME = "MM/dd/yyyy"

    const val FORMAT_DATE_TIME = "yyyy-MM-dd HH:mm:ss"

    const val FORMAT_DATE_FOLDER_NAME = "yyyyMMddHHmmss"

    const val FORMAT_DATE_RANDOM_TIME = "HHmmssSSS"

    private val sdf = SimpleDateFormat()

    /**
     * change the time stamp to the specified format. such as:2011-11-30 08:40
     *
     * @param timestamp time stamp unit: Millisecond
     * @param format    specified format.
     * The default format is yyyy-MM-dd HH:mm" when it is null or empty string.
     * @return
     */
    fun getFormatTimeFromTimestamp(timestamp: Long, format: String?): String {
        if (format == null || format.trim { it <= ' ' } == "") {
            sdf.applyPattern(FORMAT_DATE_TIME)
        } else {
            sdf.applyPattern(format)
        }
        val date = Date(timestamp)
        return sdf.format(date)
    }

    /**
     * change the current time stamp to specified format
     *
     * @param format specified format.
     * The default format is yyyy-MM-dd HH:MM" when it is null or empty string.
     * @return
     */
    fun getCurrentTime(format: String? = null): String? {
        if (format == null || format.trim { it <= ' ' } == "") {
            sdf.applyPattern(FORMAT_DATE_TIME)
        } else {
            sdf.applyPattern(format)
        }
        return sdf.format(Date())
    }

    /**
     * change time string to the date of specified format
     *
     * @param timeStr string of date time
     * @param format  specified format
     * The default format is yyyy-MM-dd HH:MM" when it is null or empty string.
     * @return
     */
    fun getTimeFromString(timeStr: String?, format: String?): Date? {
        if (format == null || format.trim { it <= ' ' } == "") {
            sdf.applyPattern(FORMAT_DATE_TIME)
        } else {
            sdf.applyPattern(format)
        }
        return try {
            sdf.parse(timeStr)
        } catch (e: ParseException) {
            Date()
        }
    }

    /**
     * Gets a time random value.
     *
     * @return HHmmssSSS
     */
    fun getRandomTime(): String? {
        return getCurrentTime(FORMAT_DATE_RANDOM_TIME)
    }

    fun getTimeZone(): TimeZone? {
        val cal = Calendar.getInstance()
        return cal.timeZone
    }

//    fun getTimeZoneRawOffset(): Int {
//        return TimeUtils.getTimeZone().rawOffset
//    }
//
//    /**
//     * 获取当前手机时区
//     */
//    fun getTimeZoneHour(): Int {
//        return getTimeZoneRawOffset() / 60 / 60 / 1000
//    }

    fun millisToSysDefaultString(millis: Long, pattern: String = FORMAT_DATE_DEFAULT_TIME): String {
        val format = SimpleDateFormat(pattern)
        return format.format(Date(millis))
    }

    fun millisToString(millis: Long, pattern: String = "yyyy-MM-dd HH:mm"): String {
        val format = SimpleDateFormat(pattern, Locale.CHINA)
        return format.format(Date(millis))
    }

    fun isBetweenReminderTime(time: Long, reminderTime: Long): Boolean {
        val startTime =
            reminderTime - (reminderTime + TimeZone.getDefault().rawOffset) % (24 * 60 * 60 * 1000L)
        val endTime = startTime + 24 * 60 * 60 * 1000L
        return time in startTime until endTime
    }

    fun getCurrentHour(): Int {
        val curTime = System.currentTimeMillis()
        return getFormatTimeFromTimestamp(curTime, "HH").toInt()
    }

    fun getCurrentDay(): Int {
        val curTime = System.currentTimeMillis()
        return getFormatTimeFromTimestamp(curTime, "dd").toInt()
    }

    fun getCurrentMonth(): Int {
        val curTime = System.currentTimeMillis()
        return getFormatTimeFromTimestamp(curTime, "MM").toInt()
    }

    /**
     * 将当前时间转换成0-86400时间
     * 24*60*60
     */
    fun getTime2Int(time: Long): Int {
        val hh = getFormatTimeFromTimestamp(time, "HH").toInt()
        val mm = getFormatTimeFromTimestamp(time, "mm").toInt()
        return hh * 60 * 60 + mm * 60
    }

    fun getCurrentDayOfWeek(timestamp: Long): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        return when (dayOfWeek) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    /**
     * 将秒转换成字符串
     * 例：600秒->10:00
     */
    fun formatSecondsToMinutesAndSeconds(seconds: Int): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format("%02d:%02d", minutes, remainingSeconds)
    }
}