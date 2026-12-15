package com.screensense.compare

import com.screensense.export.SessionRow
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.max
import kotlin.math.min

/**
 * Today is unfinished, so comparing it with a full yesterday is unfair. We show:
 *  - like-for-like: today so far vs yesterday up to the same time of day (the headline),
 *  - today so far vs the whole of yesterday,
 *  - yesterday vs the day before (both complete).
 * Changes are fractions (0.18 = +18%). They are null when the base is too small to be meaningful.
 */
data class DayComparison(
    val todaySoFarMs: Long, val yesterdaySameTimeMs: Long, val yesterdayFullMs: Long, val dayBeforeFullMs: Long,
    val likeForLike: Double?, val vsYesterdayFull: Double?, val yesterdayVsDayBefore: Double?,
)

object DayCompare {
    const val MIN_BASE_MS = 60_000L            // need at least 1 minute on the base day
    const val MIN_ELAPSED_MS = 15 * 60_000L    // like-for-like is meaningless right after midnight

    fun change(now: Long, base: Long): Double? = if (base >= MIN_BASE_MS) (now - base).toDouble() / base else null

    fun compute(sessions: List<SessionRow>, today: LocalDate, nowMs: Long, zone: ZoneId): DayComparison {
        fun startOf(d: LocalDate) = d.atStartOfDay(zone).toInstant().toEpochMilli()
        val t0 = startOf(today); val y0 = startOf(today.minusDays(1)); val b0 = startOf(today.minusDays(2))
        val elapsed = (nowMs - t0).coerceAtLeast(0)
        // sessions are clipped to the window, so one that crosses midnight counts on both days
        fun overlap(from: Long, to: Long) = sessions.sumOf { max(0L, min(it.end, to) - max(it.start, from)) }
        val todaySoFar = overlap(t0, nowMs)
        val ySame = overlap(y0, min(y0 + elapsed, t0))
        val yFull = overlap(y0, t0)
        val bFull = overlap(b0, y0)
        return DayComparison(
            todaySoFar, ySame, yFull, bFull,
            likeForLike = if (elapsed >= MIN_ELAPSED_MS) change(todaySoFar, ySame) else null,
            vsYesterdayFull = change(todaySoFar, yFull),
            yesterdayVsDayBefore = change(yFull, bFull),
        )
    }
}
