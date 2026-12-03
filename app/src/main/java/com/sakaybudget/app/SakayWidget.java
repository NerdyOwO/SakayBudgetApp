package com.sakaybudget.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Home-screen widget that shows how much of today's fare budget is left. */
public class SakayWidget extends AppWidgetProvider {
    private static final String PREFS = "widget";

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    /** The page sends today's numbers as JSON each time they change. */
    static void save(Context context, String json) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("json", json).apply();
        refresh(context);
    }

    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, SakayWidget.class));
        if (ids == null) return;
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    private static String peso(double value) {
        double abs = Math.abs(value);
        if (abs == Math.rint(abs)) return String.format(Locale.US, "\u20B1%,.0f", abs);
        return String.format(Locale.US, "\u20B1%,.2f", abs);
    }

    private static RemoteViews build(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_sakay);

        String left = "\u20B1\u2014";
        String label = context.getString(R.string.widget_open);
        String sub = "";
        int color = context.getColor(R.color.widget_fg);

        try {
            SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            String json = prefs.getString("json", null);
            if (json != null) {
                JSONObject o = new JSONObject(json);
                boolean tagalog = "tl".equals(o.optString("ui", "en"));
                String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
                double budget = o.optDouble("budget", 0);
                double value = o.optDouble("left", budget);
                boolean fresh = today.equals(o.optString("date", ""));
                if (!fresh) {
                    // The numbers are from an earlier day, so show the full budget until the app updates them.
                    value = budget;
                }
                boolean over = value < 0;
                left = (over ? "-" : "") + peso(value);
                if (over) {
                    label = tagalog ? "lampas ngayon" : "over today";
                    color = context.getColor(R.color.widget_over);
                } else {
                    label = tagalog ? "natitira ngayon" : "left today";
                }
                if (budget > 0) {
                    sub = tagalog ? "sa " + peso(budget) + " na badyet" : "of " + peso(budget) + " budget";
                }
            }
        } catch (Exception ignored) {
            // Keep the placeholder text if the saved numbers cannot be read.
        }

        views.setTextViewText(R.id.w_left, left);
        views.setTextColor(R.id.w_left, color);
        views.setTextViewText(R.id.w_label, label);
        views.setTextViewText(R.id.w_sub, sub);

        Intent open = new Intent(context, MainActivity.class);
        open.putExtra("page", "dashboard");
        open.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap = PendingIntent.getActivity(context, 4104, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.w_root, tap);
        return views;
    }
}
