package com.sakaybudget.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

import org.json.JSONObject;

/** "Money left today": today's fare budget minus what you planned or spent. */
public class SakayWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, SakayWidget.class));
        if (ids == null) return;
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    private static RemoteViews build(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_sakay);
        JSONObject data = Widgets.data(context);
        boolean dark = Widgets.night(context);

        int ink = Widgets.color(data, "ink", dark ? 0xFFE3E2E9 : 0xFF1A1B20);
        int mute = Widgets.color(data, "mute", dark ? 0xFFC4C6D0 : 0xFF44474F);
        int hl = Widgets.color(data, "hl", 0xFFFFC93C);
        int onhl = Widgets.color(data, "onhl", 0xFF10243E);
        int over = dark ? 0xFFFF8A80 : 0xFFBA1A1A;

        String left = "\u20B1\u2014";
        String label = context.getString(R.string.widget_open);
        String sub = "";
        int leftColor = ink;
        boolean tagalog = Widgets.tagalog(data);

        if (data != null) {
            double budget = data.optDouble("budget", 0);
            double value = data.optDouble("left", budget);
            if (!Widgets.today().equals(data.optString("date", ""))) {
                value = budget; // numbers are from an earlier day: show the full budget until the app updates them
            }
            boolean isOver = value < 0;
            left = (isOver ? "-" : "") + Widgets.peso(value);
            label = isOver ? (tagalog ? "lampas ngayon" : "over today") : (tagalog ? "natitira ngayon" : "left today");
            if (isOver) leftColor = over;
            if (budget > 0) {
                sub = tagalog ? "sa " + Widgets.peso(budget) + " na badyet" : "of " + Widgets.peso(budget) + " budget";
            }
        }

        Widgets.paint(context, views, data);
        views.setTextViewText(R.id.w_left, left);
        views.setTextColor(R.id.w_left, leftColor);
        views.setTextViewText(R.id.w_label, label);
        views.setTextColor(R.id.w_label, ink);
        views.setTextViewText(R.id.w_sub, sub);
        views.setTextColor(R.id.w_sub, mute);
        views.setTextColor(R.id.w_title, mute);
        views.setTextViewText(R.id.w_btn, tagalog ? "+ PAMASAHE" : "+ FARE");
        views.setTextColor(R.id.w_btn, onhl);
        views.setInt(R.id.w_btn, "setBackgroundColor", hl);

        views.setOnClickPendingIntent(R.id.w_root, Widgets.open(context, "dashboard", 4104));
        views.setOnClickPendingIntent(R.id.w_btn, Widgets.open(context, "calc", 4105));
        return views;
    }
}
