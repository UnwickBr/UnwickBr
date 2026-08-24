package com.unwickbr.timetogether.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.unwickbr.timetogether.TimeTogetherCalculator
import com.unwickbr.timetogether.TimeTogetherPrefs
import java.util.concurrent.TimeUnit

/**
 * Schedules a single exact alarm timed for the next moment the widget's day counter
 * needs to roll over (i.e. the next anniversary-of-the-hour mark). Re-armed each time
 * it fires, so this is effectively a self-rescheduling daily tick, not a busy loop.
 */
object WidgetUpdateScheduler {

    private fun rolloverIntent(context: Context): PendingIntent {
        val intent = Intent(context, TimeTogetherWidgetProvider::class.java).apply {
            action = ACTION_DAILY_ROLLOVER
        }
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun scheduleNextRollover(context: Context) {
        val startMillis = TimeTogetherPrefs.getStartMillis(context) ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()

        val millisIntoDay = TimeTogetherCalculator.millisIntoCurrentDayCycle(startMillis, now)
        val millisUntilRollover = TimeUnit.DAYS.toMillis(1) - millisIntoDay
        val triggerAt = now + millisUntilRollover

        val pendingIntent = rolloverIntent(context)
        // Inexact-but-Doze-aware alarm: a few minutes of drift on a once-a-day rollover is
        // imperceptible, and this needs no special "exact alarm" permission from the user.
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(rolloverIntent(context))
    }

    /** Call right after the user picks/changes the start date. */
    fun rescheduleAndRefreshNow(context: Context) {
        TimeTogetherWidgetProvider.updateAllWidgets(context)
        scheduleNextRollover(context)
    }
}
