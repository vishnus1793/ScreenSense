package com.screensense.compare

import com.screensense.domain.ProductivityType
import com.screensense.export.SessionRow
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

/** Usage inside one time window of one day. Opens = sessions that STARTED inside the window. */
data class DayWindow(val screenMs: Long, val opens: Int, val productiveMs: Long, val distractingMs: Long) {
    val productiveShare: Double? get() = if (screenMs >= ChangeFormat.MIN_TIME_BASE_MS) productiveMs.toDouble() / screenMs else null
}

/** Today so far, yesterday up to the same clock time, and all of yesterday. Nothing older is involved. */
data class DayComparison(val today: DayWindow, val yesterdaySame: DayWindow, val yesterdayFull: DayWindow, val elapsedMs: Long) {
    val clock: String get() { val m = elapsedMs / 60_000; return String.format(Locale.US, "%02d:%02d", m / 60, m % 60) }
}

object DayCompare {
    const val MIN_ELAPSED_MS = 60 * 60_000L    // a same-time comparison is meaningless in the first hour of the day

    fun compute(sessions: List<SessionRow>, typeOf: (String) -> ProductivityType, today: LocalDate, nowMs: Long, zone: ZoneId): DayComparison {
        fun startOf(d: LocalDate) = d.atStartOfDay(zone).toInstant().toEpochMilli()
        val t0 = startOf(today); val y0 = startOf(today.minusDays(1))
        val elapsed = (nowMs - t0).coerceAtLeast(0)
        fun window(from: Long, to: Long): DayWindow {
            var screen = 0L; var opens = 0; var prod = 0L; var dist = 0L
            for (s in sessions) {
                val o = max(0L, min(s.end, to) - max(s.start, from))   // sessions are clipped, so one crossing midnight counts on both days
                if (o > 0) {
                    screen += o
                    when (typeOf(s.pkg)) { ProductivityType.PRODUCTIVE -> prod += o; ProductivityType.DISTRACTING -> dist += o; ProductivityType.NEUTRAL -> Unit }
                }
                if (s.start >= from && s.start < to) opens++
            }
            return DayWindow(screen, opens, prod, dist)
        }
        return DayComparison(window(t0, nowMs), window(y0, min(y0 + elapsed, t0)), window(y0, t0), elapsed)
    }
}
