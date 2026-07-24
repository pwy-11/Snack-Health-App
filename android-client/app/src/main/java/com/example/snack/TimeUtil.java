package com.example.snack;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TimeUtil {
    public static String getRelativeTime(long timeStamp) {
        long now = System.currentTimeMillis();
        long diff = now - timeStamp;

        long min = diff / (1000 * 60);
        long hour = diff / (1000 * 60 * 60);
        long day = diff / (1000 * 60 * 60 * 24);

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.CHINA);
        String timeStr = sdf.format(new Date(timeStamp));

        if (min < 60) {
            return "刚刚 " + timeStr;
        } else if (hour < 24) {
            return "今天 " + timeStr;
        } else if (day == 1) {
            return "昨天 " + timeStr;
        } else {
            return day + "天前 " + timeStr;
        }
    }
}
