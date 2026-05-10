package com.speedcalc.ai.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Date/time formatting helpers used by History and Dashboard.
 */
public final class DateUtils {

    private DateUtils() {}

    private static final SimpleDateFormat DATE_FMT =
            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
    private static final SimpleDateFormat TIME_FMT =
            new SimpleDateFormat("hh:mm a", Locale.getDefault());
    private static final SimpleDateFormat DATE_TIME_FMT =
            new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
    private static final SimpleDateFormat DAY_KEY_FMT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public static String formatDate(long millis) { return DATE_FMT.format(new Date(millis)); }
    public static String formatTime(long millis) { return TIME_FMT.format(new Date(millis)); }
    public static String formatDateTime(long millis) { return DATE_TIME_FMT.format(new Date(millis)); }

    public static String dayKey(long millis) { return DAY_KEY_FMT.format(new Date(millis)); }
    public static String todayKey() { return dayKey(System.currentTimeMillis()); }

    /** Format ms duration as e.g. "1m 23s" or "45s". */
    public static String formatDuration(long millis) {
        long totalSec = millis / 1000L;
        long min = totalSec / 60L;
        long sec = totalSec % 60L;
        if (min > 0) return min + "m " + sec + "s";
        return sec + "s";
    }

    /** Start-of-day epoch millis. */
    public static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long startOfToday() { return startOfDay(System.currentTimeMillis()); }

    /** Epoch millis for start of day that is (daysAgo) days before today. */
    public static long startOfNDaysAgo(int daysAgo) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(startOfToday());
        c.add(Calendar.DAY_OF_YEAR, -daysAgo);
        return c.getTimeInMillis();
    }
}
