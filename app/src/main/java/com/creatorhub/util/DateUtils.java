package com.creatorhub.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Formats epoch millis for the UI. */
public final class DateUtils {

    private static final SimpleDateFormat DAY_FORMAT =
            new SimpleDateFormat("d MMM yyyy", Locale.getDefault());

    private DateUtils() {
    }

    public static String formatDate(Long epochMillis) {
        if (epochMillis == null || epochMillis <= 0) {
            return "No deadline";
        }
        return DAY_FORMAT.format(new Date(epochMillis));
    }

    /** Start of today plus {@code days} days, at end of day. */
    public static long daysFromNow(int days) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.set(java.util.Calendar.HOUR_OF_DAY, 23);
        c.set(java.util.Calendar.MINUTE, 59);
        c.set(java.util.Calendar.SECOND, 59);
        c.add(java.util.Calendar.DAY_OF_YEAR, days);
        return c.getTimeInMillis();
    }

    /** Days between now and the deadline (negative when overdue). */
    public static int daysUntil(Long deadlineMillis) {
        if (deadlineMillis == null || deadlineMillis <= 0) {
            return Integer.MAX_VALUE;
        }
        long diffMillis = deadlineMillis - System.currentTimeMillis();
        return (int) Math.ceil(diffMillis / 86_400_000.0);
    }

    public static String shortRuntime(int totalSeconds) {
        if (totalSeconds <= 0) {
            return "0s";
        }
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        if (minutes == 0) {
            return seconds + "s";
        }
        return minutes + "m " + seconds + "s";
    }
}
