package com.sakaybudget.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import java.util.Calendar;

/** Saves the daily reminder choice and books the next alarm. No server is involved. */
public final class Reminders {
    static final String PREFS = "reminder";
    private static final int REQUEST_CODE = 4101;

    private Reminders() {
    }

    /** Called from the page whenever the reminder settings change or the app opens. */
    public static void save(Context context, boolean on, int hour, int minute, String title, String body) {
        SharedPreferences.Editor editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit();
        editor.putBoolean("on", on);
        editor.putInt("hour", hour);
        editor.putInt("minute", minute);
        editor.putString("title", title);
        editor.putString("body", body);
        editor.apply();
        schedule(context);
    }

    /** Books (or cancels) the next reminder from the saved settings. */
    public static void schedule(Context context) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        PendingIntent pending = pendingIntent(context);
        alarms.cancel(pending);

        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!prefs.getBoolean("on", false)) return;

        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, prefs.getInt("hour", 21));
        next.set(Calendar.MINUTE, prefs.getInt("minute", 0));
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) {
            next.add(Calendar.DAY_OF_YEAR, 1);
        }
        // An inexact alarm is fine for a nudge, and it needs no special "exact alarm" permission.
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pending);
    }

    private static PendingIntent pendingIntent(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
