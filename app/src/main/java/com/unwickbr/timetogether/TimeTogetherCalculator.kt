package com.unwickbr.timetogether

import java.util.concurrent.TimeUnit

/** Breakdown of elapsed time since the relationship start date. */
data class ElapsedBreakdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
)

object TimeTogetherCalculator {

    fun breakdown(startMillis: Long, nowMillis: Long): ElapsedBreakdown {
        val elapsed = (nowMillis - startMillis).coerceAtLeast(0L)
        val days = TimeUnit.MILLISECONDS.toDays(elapsed)
        val hours = TimeUnit.MILLISECONDS.toHours(elapsed) % 24
        val minutes = TimeUnit.MILLISECONDS.toMinutes(elapsed) % 60
        val seconds = TimeUnit.MILLISECONDS.toSeconds(elapsed) % 60
        return ElapsedBreakdown(days, hours, minutes, seconds)
    }

    /** Millis elapsed since the start of the current "day cycle" (i.e. since the last anniversary-hour mark). */
    fun millisIntoCurrentDayCycle(startMillis: Long, nowMillis: Long): Long {
        val elapsed = (nowMillis - startMillis).coerceAtLeast(0L)
        return elapsed % TimeUnit.DAYS.toMillis(1)
    }
}
