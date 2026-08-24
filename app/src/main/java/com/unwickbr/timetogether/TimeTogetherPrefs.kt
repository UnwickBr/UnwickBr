package com.unwickbr.timetogether

import android.content.Context

/**
 * Simple shared preferences wrapper. Uses a single, small preference file so both
 * the app process and the widget's BroadcastReceiver (which can run in a different
 * process lifecycle) always read/write the same start date.
 */
object TimeTogetherPrefs {

    private const val PREFS_NAME = "time_together_prefs"
    private const val KEY_START_MILLIS = "start_millis"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getStartMillis(context: Context): Long? {
        val value = prefs(context).getLong(KEY_START_MILLIS, -1L)
        return if (value <= 0L) null else value
    }

    fun setStartMillis(context: Context, millis: Long) {
        prefs(context).edit().putLong(KEY_START_MILLIS, millis).apply()
    }
}
