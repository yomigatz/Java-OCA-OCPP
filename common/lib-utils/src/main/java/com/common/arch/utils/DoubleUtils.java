package com.common.arch.utils;

import android.os.SystemClock;

/**
 * 防多次点击工具类
 */
public class DoubleUtils {
    private final static long TIME = 600;

    private static long lastClickTime;

    public static boolean isFastDoubleClick() {
        long time = SystemClock.elapsedRealtime();
        if (time - lastClickTime < TIME) {
            return true;
        }
        lastClickTime = time;
        return false;
    }

    public static boolean isFastDoubleClick(long time1) {
        long time = SystemClock.elapsedRealtime();
        if (time - lastClickTime < time1) {
            return true;
        }
        lastClickTime = time;
        return false;
    }
}
