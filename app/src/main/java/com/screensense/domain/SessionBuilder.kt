package com.screensense.domain

import kotlin.math.max
import kotlin.math.min

/**
 * Turns raw foreground events into sessions inside [windowStart, windowEnd].
 * - Sessions are clipped to the window (midnight boundaries).
 * - A PAUSED as the very first event means the app was already open at window start.
 * - A RESUMED for another app while one is open, or a session still open at window end,
 *   is closed there and flagged `estimated`.
 * - Duplicate RESUMED events for the same app are ignored.
 * - Screen-off / device shutdown close the current session.
 * - Same-app sessions separated by <= MERGE_GAP_MS are merged (activity switches inside one app).
 */
object SessionBuilder {
    const val MERGE_GAP_MS = 2_000L

    fun build(events: List<RawEvent>, windowStart: Long, windowEnd: Long): List<Session> {
        val out = mutableListOf<Session>()
        var curPkg: String? = null
        var curStart = 0L
        var curEst = false
        var first = true

        fun close(end: Long, est: Boolean) {
            val p = curPkg ?: return
            val s = max(curStart, windowStart)
            val e = min(end, windowEnd)
            if (e > s) out += Session(p, s, e, curEst || est)
            curPkg = null
        }

        for (ev in events.sortedBy { it.time }) {
            if (ev.time < windowStart || ev.time > windowEnd) continue
            when (ev.type) {
                RawType.RESUMED -> if (curPkg != ev.pkg) {
                    close(ev.time, true)
                    curPkg = ev.pkg; curStart = ev.time; curEst = false
                }
                RawType.PAUSED -> when {
                    curPkg == ev.pkg -> close(ev.time, false)
                    curPkg == null && first -> { curPkg = ev.pkg; curStart = windowStart; curEst = true; close(ev.time, true) }
                }
                RawType.SCREEN_OFF -> close(ev.time, false)
                RawType.SHUTDOWN -> close(ev.time, true)
            }
            first = false
        }
        close(windowEnd, true)
        return merge(out)
    }

    fun merge(sessions: List<Session>): List<Session> {
        val result = mutableListOf<Session>()
        for (s in sessions.sortedBy { it.start }) {
            val i = result.indexOfLast { it.pkg == s.pkg }
            val last = result.getOrNull(i)
            if (last != null && i == result.lastIndex && s.start - last.end <= MERGE_GAP_MS) {
                result[i] = last.copy(end = max(last.end, s.end), estimated = last.estimated || s.estimated)
            } else result += s
        }
        return result
    }
}

object UsageAggregator {
    fun perApp(sessions: List<Session>): Map<String, AppAggregate> =
        sessions.groupBy { it.pkg }.mapValues { (pkg, list) ->
            AppAggregate(pkg, list.sumOf { it.duration }, list.size, list.minOf { it.start }, list.maxOf { it.end })
        }
}
