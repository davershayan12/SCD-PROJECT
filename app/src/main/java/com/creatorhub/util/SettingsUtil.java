package com.creatorhub.util;

import android.content.Context;
import android.content.SharedPreferences;

/** SharedPreferences wrapper for app settings (Phase 8). */
public final class SettingsUtil {

    private static final String PREFS = "creator_hub_settings";
    private static final String KEY_LEAD_DAYS = "reminder_lead_days";
    private static final String KEY_DEFAULT_VIEW = "default_library_view";

    private SettingsUtil() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** How many days before the deadline the reminder fires. Default 2. */
    public static int reminderLeadDays(Context context) {
        return prefs(context).getInt(KEY_LEAD_DAYS, 2);
    }

    public static void setReminderLeadDays(Context context, int days) {
        prefs(context).edit().putInt(KEY_LEAD_DAYS, days).apply();
    }

    /** Remembered library view mode: 0 = list, 1 = grid. Default list. */
    public static int defaultLibraryView(Context context) {
        return prefs(context).getInt(KEY_DEFAULT_VIEW, 0);
    }

    public static void setDefaultLibraryView(Context context, int view) {
        prefs(context).edit().putInt(KEY_DEFAULT_VIEW, view).apply();
    }
}
