package com.sakaybudget.app;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Shared helpers for the home-screen widgets. The page sends today's numbers and its colours as JSON. */
final class Widgets {
    static final String PREFS = "widget";

    private Widgets() {
    }

    static void save(Context context, String json) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("json", json).apply();
        refreshAll(context);
    }

    static void refreshAll(Context context) {
        SakayWidget.refresh(context);
        SakayWeekWidget.refresh(context);
    }

    static JSONObject data(Context context) {
        try {
            String json = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("json", null);
            return json == null ? null : new JSONObject(json);
        } catch (Exception e) {
            return null;
        }
    }

    static boolean night(Context context) {
        int mode = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    /** A colour sent by the page ("bg", "ink", "mute", "hl", "onhl"), or the fallback if it is missing. */
    static int color(JSONObject data, String key, int fallback) {
        try {
            if (data != null) {
                JSONObject colors = data.optJSONObject("colors");
                if (colors != null) {
                    String value = colors.optString(key, "");
                    if (value.length() > 0) return Color.parseColor(value);
                }
            }
        } catch (Exception ignored) {
            // fall through to the fallback
        }
        return fallback;
    }

    static boolean tagalog(JSONObject data) {
        return data != null && "tl".equals(data.optString("ui", "en"));
    }

    static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    static String peso(double value) {
        double abs = Math.abs(value);
        if (abs == Math.rint(abs)) return String.format(Locale.US, "\u20B1%,.0f", abs);
        return String.format(Locale.US, "\u20B1%,.2f", abs);
    }

    static PendingIntent open(Context context, String page, int requestCode) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra("page", page);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Paints the widget background to match the app's look: rounded (Classic), flat (Signage) or dashed ticket. */
    static void paint(Context context, RemoteViews views, JSONObject data) {
        String look = data == null ? "classic" : data.optString("look", "classic");
        boolean dark = night(context);
        int bg = color(data, "bg", dark ? 0xFF1E1F25 : 0xFFFFFFFF);
        int ink = color(data, "ink", dark ? 0xFFE3E2E9 : 0xFF1A1B20);
        views.setImageViewResource(R.id.w_fill,
                "classic".equals(look) ? R.drawable.widget_fill_round : R.drawable.widget_fill_flat);
        views.setInt(R.id.w_fill, "setColorFilter", bg);
        if ("ticket".equals(look)) {
            views.setViewVisibility(R.id.w_edge, View.VISIBLE);
            views.setInt(R.id.w_edge, "setColorFilter", ink);
        } else {
            views.setViewVisibility(R.id.w_edge, View.GONE);
        }
    }
}
