/*
 * Copyright (C) 2021 Dr.NooB
 *
 * This file is a part of Data Tracker <https://github.com/Sergey842248/DataTracker>
 *
 * Fork-specific Daily Quota Widget implementation added by InLem on 2026-12-15.
 * See the repository's MODIFICATIONS.md for project provenance and change details.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.drnoob.datamonitor.Widget;

import static com.drnoob.datamonitor.core.Values.*;
import static com.drnoob.datamonitor.utils.NetworkStatsHelper.*;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;
import android.view.View;
import android.widget.RemoteViews;
import androidx.preference.PreferenceManager;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import com.drnoob.datamonitor.utils.SmartDataAllocationService;
import com.drnoob.datamonitor.R;
import com.drnoob.datamonitor.ui.activities.MainActivity;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DailyQuotaWidget extends AppWidgetProvider {
    private static final String ACTION_REFRESH = "com.future.datatracker.action.REFRESH_DAILY_QUOTA_WIDGET";
    private static final String ACTION_ALLOCATION_UPDATED = "com.future.datatracker.action.DAILY_QUOTA_ALLOCATION_UPDATED";
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        if (ids.length == 0) return;
        boolean smart = PreferenceManager.getDefaultSharedPreferences(context)
                .getBoolean("smart_data_allocation", false);
        if (smart) {
            // Never render a stale stored quota in smart mode. The allocation worker
            // broadcasts ACTION_ALLOCATION_UPDATED after saving the fresh value.
            OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(SmartDataAllocationService.class)
                    .build();
            WorkManager.getInstance(context).enqueueUniqueWork(
                    "smart_data_allocation",
                    ExistingWorkPolicy.REPLACE,
                    request
            );
        } else {
            for (int id : ids) updateWidget(context, manager, id);
        }
        scheduleRefresh(context);
    }

    @Override public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        if (ACTION_ALLOCATION_UPDATED.equals(intent.getAction())) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, DailyQuotaWidget.class));
            for (int id : ids) updateWidget(context, manager, id);
        } else if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())
                || Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())
                || ACTION_REFRESH.equals(intent.getAction())) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(new ComponentName(context, DailyQuotaWidget.class));
            onUpdate(context, manager, ids);
        }
    }

    @Override public void onDisabled(Context context) {
        Intent intent = new Intent(context, DailyQuotaWidget.class).setAction(ACTION_REFRESH);
        PendingIntent pending = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) alarms.cancel(pending);
    }

    private static void scheduleRefresh(Context context) {
        int[] ids = AppWidgetManager.getInstance(context)
                .getAppWidgetIds(new ComponentName(context, DailyQuotaWidget.class));
        if (ids.length == 0) return;
        int interval = PreferenceManager.getDefaultSharedPreferences(context)
                .getInt("widget_refresh_interval", 60000);
        interval = Math.max(60000, interval);
        Intent intent = new Intent(context, DailyQuotaWidget.class).setAction(ACTION_REFRESH);
        PendingIntent pending = PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) alarms.setInexactRepeating(AlarmManager.RTC,
                System.currentTimeMillis() + interval, interval, pending);
    }

    private void updateWidget(Context context, AppWidgetManager manager, int id) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.daily_quota_widget);
        android.content.SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String resetType = prefs.getString(DATA_RESET, "null");
        long todayUsed = 0L, cycleUsed = 0L;
        boolean todayAvailable = false, cycleAvailable = false;
        try {
            Long[] today = getDeviceMobileDataUsage(context, SESSION_TODAY, -1);
            if (today != null && today.length > 2 && today[2] != null) {
                todayUsed = Math.max(0L, today[2]);
                todayAvailable = true;
            }
        } catch (ParseException | RemoteException | RuntimeException e) {
            android.util.Log.e("DailyQuotaWidget", "Unable to read today's mobile data usage", e);
        }

        try {
            int session = SESSION_TODAY, startDate = -1;
            if (DATA_RESET_MONTHLY.equals(resetType)) {
                session = SESSION_MONTHLY;
                startDate = prefs.getInt(DATA_RESET_DATE, 1);
            } else if (DATA_RESET_DAILY.equals(resetType)) {
                startDate = 1;
            } else if (DATA_RESET_CUSTOM.equals(resetType)) {
                session = SESSION_CUSTOM;
            }
            Long[] cycle = getDeviceMobileDataUsage(context, session, startDate);
            if (cycle != null && cycle.length > 2 && cycle[2] != null) {
                cycleUsed = Math.max(0L, cycle[2]);
                cycleAvailable = true;
            }
        } catch (ParseException | RemoteException | RuntimeException e) {
            android.util.Log.e("DailyQuotaWidget", "Unable to read current-cycle mobile data usage", e);
        }

        boolean smart = prefs.getBoolean("smart_data_allocation", false);
        float quotaMb = prefs.getFloat(smart ? DATA_QUOTA : DATA_QUOTA_CUSTOM, -1f);
        if (todayAvailable && quotaMb > 0f) {
            // Daily quota preferences are stored in MiB, matching DailyQuotaAlertReceiver.
            long quota = (long) (quotaMb * 1024d * 1024d);
            long left = Math.max(0L, quota - todayUsed);
            views.setTextViewText(R.id.daily_widget_today_value, fmt(context, left));
            views.setTextViewText(R.id.daily_widget_today_detail,
                    context.getString(R.string.daily_widget_used, fmt(context, todayUsed)));
            views.setTextViewText(R.id.daily_widget_today_remaining,
                    context.getString(R.string.daily_widget_daily_quota, fmt(context, quota)));
            int todayPercent = percent(todayUsed, quota);
            views.setProgressBar(R.id.daily_widget_today_progress, 100, todayPercent, false);
            views.setProgressBar(R.id.daily_widget_today_progress_warning, 100, todayPercent, false);
            boolean todayWarning = todayPercent >= 80;
            views.setViewVisibility(R.id.daily_widget_today_remaining, View.VISIBLE);
            views.setViewVisibility(R.id.daily_widget_today_progress, todayWarning ? View.GONE : View.VISIBLE);
            views.setViewVisibility(R.id.daily_widget_today_progress_warning, todayWarning ? View.VISIBLE : View.GONE);
        } else {
            views.setTextViewText(R.id.daily_widget_today_value, "—");
            views.setTextViewText(R.id.daily_widget_today_detail, context.getString(R.string.daily_widget_quota_not_set));
            views.setViewVisibility(R.id.daily_widget_today_remaining, View.GONE);
            views.setViewVisibility(R.id.daily_widget_today_progress, View.GONE);
            views.setViewVisibility(R.id.daily_widget_today_progress_warning, View.GONE);
        }

        float limitMb = prefs.getFloat(DATA_LIMIT, -1f);
        if (cycleAvailable && limitMb > 0f) {
            // DATA_LIMIT is stored in MB, regardless of the unit selected in the plan editor.
            long limit = getDataLimitBytes(limitMb, context);
            long left = Math.max(0L, limit - cycleUsed);
            views.setTextViewText(R.id.daily_widget_cycle_value, fmt(context, left));
            views.setTextViewText(R.id.daily_widget_cycle_detail,
                    context.getString(R.string.daily_widget_used, fmt(context, cycleUsed)));
            views.setTextViewText(R.id.daily_widget_cycle_remaining,
                    context.getString(R.string.daily_widget_cycle_limit, fmt(context, limit)));
            int cyclePercent = percent(cycleUsed, limit);
            views.setProgressBar(R.id.daily_widget_cycle_progress, 100, cyclePercent, false);
            views.setProgressBar(R.id.daily_widget_cycle_progress_warning, 100, cyclePercent, false);
            boolean cycleWarning = cyclePercent >= 80;
            views.setViewVisibility(R.id.daily_widget_cycle_remaining, View.VISIBLE);
            views.setViewVisibility(R.id.daily_widget_cycle_progress, cycleWarning ? View.GONE : View.VISIBLE);
            views.setViewVisibility(R.id.daily_widget_cycle_progress_warning, cycleWarning ? View.VISIBLE : View.GONE);
        } else {
            views.setTextViewText(R.id.daily_widget_cycle_value, cycleAvailable ? fmt(context, cycleUsed) : "—");
            views.setTextViewText(R.id.daily_widget_cycle_detail, context.getString(R.string.daily_widget_cycle_no_limit));
            views.setViewVisibility(R.id.daily_widget_cycle_remaining, View.GONE);
            views.setViewVisibility(R.id.daily_widget_cycle_progress, View.GONE);
            views.setViewVisibility(R.id.daily_widget_cycle_progress_warning, View.GONE);
        }

        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        int days = daysLeft(prefs, resetType);
        String footer = days >= 0
                ? context.getString(R.string.daily_widget_footer_days, days, time)
                : context.getString(R.string.daily_widget_footer_updated, time);
        views.setTextViewText(R.id.daily_widget_footer, footer);
        Intent open = new Intent(context, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(context, id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setOnClickPendingIntent(R.id.daily_widget_root, pi);
        manager.updateAppWidget(id, views);
    }

    private static String fmt(Context context, long bytes) {
        long value = Math.max(0L, bytes);
        return formatData(context, value / 2L, value / 2L)[2];
    }

    private static int percent(long used, long total) {
        return total <= 0L ? 0 : (int) Math.min(100L, Math.max(0L, Math.round(used * 100d / total)));
    }

    private static int daysLeft(android.content.SharedPreferences prefs, String type) {
        Calendar end = Calendar.getInstance();
        long now = System.currentTimeMillis();
        if (DATA_RESET_MONTHLY.equals(type)) {
            // Match NetworkStatsHelper's lenient monthly-date handling (e.g. day 31
            // rolls into the following month when the current month is shorter).
            int date = Math.max(1, prefs.getInt(DATA_RESET_DATE, 1));
            end.set(Calendar.DAY_OF_MONTH, date);
            end.set(Calendar.HOUR_OF_DAY, 0); end.set(Calendar.MINUTE, 0);
            end.set(Calendar.SECOND, 0); end.set(Calendar.MILLISECOND, 0);
            if (end.getTimeInMillis() <= now) end.add(Calendar.MONTH, 1);
        } else if (DATA_RESET_DAILY.equals(type)) {
            // The next reset may still be later today; only advance when it has passed.
            end.set(Calendar.HOUR_OF_DAY, prefs.getInt("reset_hour", 0));
            end.set(Calendar.MINUTE, prefs.getInt("reset_min", 0));
            end.set(Calendar.SECOND, 0); end.set(Calendar.MILLISECOND, 0);
            if (end.getTimeInMillis() <= now) end.add(Calendar.DAY_OF_MONTH, 1);
        } else if (DATA_RESET_CUSTOM.equals(type)) {
            long date;
            try {
                date = prefs.getLong(DATA_RESET_CUSTOM_DATE_END, 0L);
            } catch (ClassCastException e) {
                date = prefs.getInt(DATA_RESET_CUSTOM_DATE_END, 0);
            }
            if (date <= 0L) return -1;
            end.setTimeInMillis(date);
            end.set(Calendar.HOUR_OF_DAY, prefs.getInt(DATA_RESET_CUSTOM_DATE_END_HOUR, 11));
            end.set(Calendar.MINUTE, prefs.getInt(DATA_RESET_CUSTOM_DATE_END_MIN, 59));
            end.set(Calendar.SECOND, 0); end.set(Calendar.MILLISECOND, 0);
            if (end.getTimeInMillis() <= now) return 0;
        } else return -1;
        return (int) Math.ceil(Math.max(0L, end.getTimeInMillis() - now) / 86400000d);
    }
}
