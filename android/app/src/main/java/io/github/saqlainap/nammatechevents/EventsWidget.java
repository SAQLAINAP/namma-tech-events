package io.github.saqlainap.nammatechevents;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RemoteViews;
import org.json.JSONArray;
import org.json.JSONObject;

/** Home-screen widget: the next few events, written by the web app into Capacitor Preferences under "widget". */
public class EventsWidget extends AppWidgetProvider {

    private static final int[] ROWS = {R.id.w_r1, R.id.w_r2, R.id.w_r3, R.id.w_r4};
    private static final int[] TITLES = {R.id.w_t1, R.id.w_t2, R.id.w_t3, R.id.w_t4};
    private static final int[] METAS = {R.id.w_m1, R.id.w_m2, R.id.w_m3, R.id.w_m4};

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        updateAll(context, manager, ids);
    }

    static void refresh(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, EventsWidget.class));
        updateAll(context, manager, ids);
    }

    static void updateAll(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) manager.updateAppWidget(id, build(context));
    }

    private static RemoteViews build(Context context) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_events);
        String heading = "Up next · Bengaluru tech";
        int shown = 0;
        try {
            SharedPreferences prefs = context.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
            String raw = prefs.getString("widget", null);
            if (raw != null) {
                JSONObject data = new JSONObject(raw);
                heading = data.optString("heading", heading);
                JSONArray items = data.optJSONArray("items");
                if (items != null) {
                    for (int i = 0; i < items.length() && i < ROWS.length; i++) {
                        JSONObject item = items.getJSONObject(i);
                        views.setTextViewText(TITLES[i], item.optString("title"));
                        views.setTextViewText(METAS[i], item.optString("meta"));
                        views.setViewVisibility(ROWS[i], View.VISIBLE);
                        shown++;
                    }
                }
            }
        } catch (Exception ignored) {
            // show the empty state
        }
        for (int i = shown; i < ROWS.length; i++) views.setViewVisibility(ROWS[i], View.GONE);
        views.setTextViewText(R.id.w_head, heading);
        views.setViewVisibility(R.id.w_empty, shown == 0 ? View.VISIBLE : View.GONE);

        Intent open = new Intent(context, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.w_root, tap);
        return views;
    }
}
