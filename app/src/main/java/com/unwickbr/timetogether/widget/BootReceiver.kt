package com.unwickbr.timetogether.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * SystemClock.elapsedRealtime() (used for the widget's Chronometer base) resets on
 * every reboot, and any pending exact alarms are cleared too, so both need to be
 * re-established once the device comes back up.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            TimeTogetherWidgetProvider.updateAllWidgets(context)
            WidgetUpdateScheduler.scheduleNextRollover(context)
        }
    }
}
