package com.screensense.calibration

import com.screensense.export.AppStat

/**
 * Overlay and gesture helpers (pie menus, edge panels, floating buttons) open and close constantly:
 * hundreds of sessions a day, each only a few seconds. That inflates both "opens" and screen time.
 * We only SUGGEST excluding them; the user decides.
 */
object CalibrationAdvisor {
    const val MIN_SESSIONS_PER_DAY = 100
    const val MAX_AVG_SESSION_MS = 15_000L

    fun looksLikeHelper(sessions: Int, activeDays: Int, totalMs: Long): Boolean =
        sessions > 0 && activeDays > 0 && sessions.toDouble() / activeDays >= MIN_SESSIONS_PER_DAY && totalMs / sessions < MAX_AVG_SESSION_MS

    fun flagged(apps: List<AppStat>): List<AppStat> = apps.filter { looksLikeHelper(it.launches, it.daysUsed, it.totalMs) }
}
