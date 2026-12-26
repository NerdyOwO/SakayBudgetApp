package com.sakaybudget.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

/** "Week plan": the planned fare for each of the next seven days. */
public class SakayWeekWidget extends AppWidgetProvider {
    private static final int[] ROWS = {R.id.w_r0, R.id.w_r1, R.id.w_r2, R.id.w_r3, R.id.w_r4, R.id.w_r5, R.id.w_r6};
    private static final int[] DAYS = {R.id.w_d0, R.id.w_d1, R.id.w_d2, R.id.w_d3, R.id.w_d4, R.id.w_d5, R.id.w_d6};
    private static final int[] AMTS = {R.id.w_a0, R.id.w_a1, R.id.w_a2, R.id.w_a3, R.id.w_a4, R.id.w_a5, R.id.w_a6};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, SakayWeekWidget.class));
        if (ids == null) return;
        for (int id : ids) {
            manager.updateAppWidget(id, build(context));
        }
    }

    private static RemoteViews build(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_week);
        JSONObject data = Widgets.data(context);
        boolean dark = Widgets.night(context);

        int ink = Widgets.color(data, "ink", dark ? 0xFFE3E2E9 : 0xFF1A1B20);
        int mute = Widgets.color(data, "mute", dark ? 0xFFC4C6D0 : 0xFF44474F);
        int hl = Widgets.color(data, "hl", 0xFFFFC93C);
        int onhl = Widgets.color(data, "onhl", 0xFF10243E);
        boolean tagalog = Widgets.tagalog(data);

        Widgets.paint(context, views, data);
        views.setTextViewText(R.id.w_wtitle, tagalog ? "Plano ngayong linggo" : "This week");
        views.setTextColor(R.id.w_wtitle, ink);

        double total = 0;
        JSONArray week = data == null ? null : data.optJSONArray("week");
        for (int i = 0; i < ROWS.length; i++) {
            JSONObject day = week == null ? null : week.optJSONObject(i);
            if (day == null) {
                views.setViewVisibility(ROWS[i], android.view.View.INVISIBLE);
                continue;
            }
            views.setViewVisibility(ROWS[i], android.view.View.VISIBLE);
            double cost = day.optDouble("c", 0);
            boolean on = day.optBoolean("on", false);
            boolean isToday = i == 0;
            total += cost;
            String amount = cost > 0 ? Widgets.peso(cost) : (on ? "\u2014" : (tagalog ? "pahinga" : "rest"));
            views.setTextViewText(DAYS[i], day.optString("d", ""));
            views.setTextViewText(AMTS[i], amount);
            views.setTextColor(DAYS[i], isToday ? onhl : ink);
            views.setTextColor(AMTS[i], isToday ? onhl : (cost > 0 ? ink : mute));
            views.setInt(ROWS[i], "setBackgroundColor", isToday ? hl : 0x00000000);
        }
        views.setTextViewText(R.id.w_wtotal, Widgets.peso(total));
        views.setTextColor(R.id.w_wtotal, ink);

        views.setOnClickPendingIntent(R.id.w_wroot, Widgets.open(context, "plan", 4106));
        return views;
    }
}
