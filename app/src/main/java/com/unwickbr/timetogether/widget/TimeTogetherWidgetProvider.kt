package com.unwickbr.timetogether.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import com.unwickbr.timetogether.MainActivity
import com.unwickbr.timetogether.R
import com.unwickbr.timetogether.TimeTogetherCalculator
import com.unwickbr.timetogether.TimeTogetherPrefs
import java.text.SimpleDateFormat
import java.util.Locale

const val ACTION_DAILY_ROLLOVER = "com.unwickbr.timetogether.widget.ACTION_DAILY_ROLLOVER"

/**
 * Home screen / lock screen widget.
 *
 * The "HH:MM:SS" portion is driven by a native [android.widget.Chronometer], which the
 * Android widget host ticks by itself once a second at zero cost to our process/battery.
 * We only need to touch the widget again when the day boundary rolls over (handled by
 * [WidgetUpdateScheduler] via an exact alarm) or when the start date changes.
 */
class TimeTogetherWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
        WidgetUpdateScheduler.scheduleNextRollover(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_DAILY_ROLLOVER) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, TimeTogetherWidgetProvider::class.java),
            )
            for (id in ids) {
                updateWidget(context, appWidgetManager, id)
            }
            WidgetUpdateScheduler.scheduleNextRollover(context)
        }
    }

    override fun onEnabled(context: Context) {
        WidgetUpdateScheduler.scheduleNextRollover(context)
    }

    override fun onDisabled(context: Context) {
        WidgetUpdateScheduler.cancel(context)
    }

    companion object {
        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_time_together)
            val startMillis = TimeTogetherPrefs.getStartMillis(context)
            val now = System.currentTimeMillis()

            if (startMillis == null) {
                views.setTextViewText(R.id.widget_since_text, context.getString(R.string.widget_setup_hint))
                views.setTextViewText(R.id.widget_days_text, "❤")
                views.setViewVisibility(R.id.widget_time_chronometer, android.view.View.GONE)
                views.setViewVisibility(R.id.widget_units_hint, android.view.View.GONE)
            } else {
                val breakdown = TimeTogetherCalculator.breakdown(startMillis, now)
                val dateLabel = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(java.util.Date(startMillis))
                views.setTextViewText(
                    R.id.widget_since_text,
                    context.getString(R.string.since_label, dateLabel),
                )
                views.setTextViewText(
                    R.id.widget_days_text,
                    "${breakdown.days} ${context.getString(R.string.unit_days)}",
                )

                val millisIntoDay = TimeTogetherCalculator.millisIntoCurrentDayCycle(startMillis, now)
                val chronometerBase = SystemClock.elapsedRealtime() - millisIntoDay
                views.setChronometer(R.id.widget_time_chronometer, chronometerBase, null, true)
                views.setViewVisibility(R.id.widget_time_chronometer, android.view.View.VISIBLE)
                views.setViewVisibility(R.id.widget_units_hint, android.view.View.VISIBLE)
            }

            val openAppIntent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val ids = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, TimeTogetherWidgetProvider::class.java),
            )
            for (id in ids) {
                updateWidget(context, appWidgetManager, id)
            }
        }
    }
}
