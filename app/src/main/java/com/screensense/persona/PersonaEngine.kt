package com.screensense.persona

import com.screensense.domain.AppCategory
import com.screensense.export.Fmt
import com.screensense.export.ReportData
import java.time.DayOfWeek
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class Archetype(val title: String, val emoji: String, val tagline: String, val meaning: String, val tip: String) {
    NIGHT_OWL("The Night Owl", "\uD83E\uDD89", "Your phone comes alive after dark.",
        "Evening-leaning routines are common and often reflect a later body clock or quiet time at night. Late screen time can make winding down harder for some people.",
        "If sleep matters to you, try a gentle wind-down time, even 20 minutes earlier, and see how you feel."),
    SOCIAL("The Social Butterfly", "\uD83E\uDD8B", "Connection is what your phone is for.",
        "Heavy social and messaging use often reflects staying close to people and communities. It can also mean many quick check-ins.",
        "Pick one or two moments a day for catching up so conversations stay a choice, not a reflex."),
    FOCUSED("The Focused Builder", "\uD83D\uDEE0\uFE0F", "You treat your phone like a tool.",
        "A high share of productivity or learning apps with longer sessions suggests purposeful, goal-driven use.",
        "Protect it: schedule focus sessions and keep notification noise low."),
    QUICK_CHECKER("The Quick Checker", "\u26A1", "Short, frequent glances, always in the loop.",
        "Many short sessions can mean you like staying up to date. Frequent checking can also fragment attention.",
        "Try batching checks (for example every 30 minutes) for a day and notice whether it feels calmer."),
    STREAMER("The Binge Streamer", "\uD83C\uDFAC", "Video and music are your main wind-down.",
        "Entertainment-heavy use is a common way to relax. The pattern says nothing about the quality of what you watch or listen to.",
        "Decide the stopping point before you start, such as one episode or 30 minutes."),
    GAMER("The Gamer", "\uD83C\uDFAE", "Play takes the biggest slice of your time.",
        "Games are a popular way to unwind, compete and connect. Long play sessions can still crowd out sleep or breaks.",
        "Pair long sessions with short breaks and a set end time."),
    EXPLORER("The Explorer", "\uD83E\uDDED", "Curious about many different apps.",
        "Spreading your time over many apps suggests varied interests and a habit of trying new things.",
        "Review apps you rarely open. Fewer icons can make the useful ones easier to find."),
    MINIMALIST("The Minimalist", "\uD83C\uDF3F", "Light, intentional phone use.",
        "Low total screen time suggests the phone is a small part of your day.",
        "Keep what works. Notice which apps earn their time."),
    MARATHONER("The Marathoner", "\u23F1\uFE0F", "Long, deep sessions.",
        "Long continuous sessions suggest deep engagement, such as reading, video or games. Long stretches without a break can strain eyes and posture.",
        "Try the 20-20-20 habit: every 20 minutes, look at something 20 feet away for 20 seconds."),
    BALANCED("The Balanced Navigator", "\u2696\uFE0F", "A healthy mix, no single habit in charge.",
        "Your time is spread across purposes without one dominant pattern.",
        "Check the trends weekly to spot shifts early.")
}

/** How a type is decided, in plain words. These mirror the thresholds used in PersonaEngine.analyze. */
val Archetype.rule: String get() = when (this) {
    Archetype.NIGHT_OWL -> "Starts at 15% of your usage between 10 PM and 5 AM and is a full match at 40%."
    Archetype.SOCIAL -> "Social plus messaging apps: starts at 30% of your screen time, full match at 60%."
    Archetype.FOCUSED -> "Productive apps from 15% of your time (full at 40%), combined with sessions averaging 3 to 10 minutes."
    Archetype.QUICK_CHECKER -> "8 to 25 app opens per hour of screen time, combined with short sessions (about 1 to 6 minutes)."
    Archetype.STREAMER -> "Entertainment apps: starts at 25% of your screen time, full match at 55%."
    Archetype.GAMER -> "Games: starts at 20% of your screen time, full match at 50%."
    Archetype.EXPLORER -> "6 to 12 apps that each take 3% or more of your time, with no single app dominating."
    Archetype.MINIMALIST -> "Full match under 1 hour of screen time per day, fading out by 3 hours."
    Archetype.MARATHONER -> "25% to 60% of your session time in unbroken sessions of 30 minutes or more."
    Archetype.BALANCED -> "Shown when no other type reaches a 45% match: the more evenly your habits are spread, the higher it scores."
}

data class TypeFit(val archetype: Archetype, val fitPercent: Int, val yours: String, val isPrimary: Boolean)

data class Trait(val name: String, val emoji: String, val score: Int?, val evidence: String, val blurb: String)
enum class Confidence(val label: String) { LOW("Low"), MEDIUM("Medium"), HIGH("High") }

data class Persona(
    val primary: Archetype, val secondary: Archetype?, val fitPercent: Int,
    val traits: List<Trait>, val whyThis: List<String>, val funFacts: List<String>,
    val confidence: Confidence, val confidenceNote: String, val daysAnalyzed: Int,
    /** All 10 types, best match first, each with the numbers that produced its score. */
    val types: List<TypeFit>,
)

/**
 * Turns real usage numbers into a playful "usage personality".
 * Rules are deterministic and documented here: every label, trait score and fun fact is computed from the report data and is
 * shown with its evidence. It describes how you use your phone, not who you are, and it is NOT a psychological assessment.
 */
object PersonaEngine {
    const val DISCLAIMER = "This is a fun, usage-based reflection computed on your device. It is not a psychological test or diagnosis, " +
        "and phone habits cannot tell who you are. Use it as a prompt for curiosity."

    private fun scale(x: Double, lo: Double, hi: Double) = ((x - lo) / (hi - lo)).coerceIn(0.0, 1.0)
    private fun pct(x: Double) = Fmt.percent(x)
    private fun f1(x: Double) = String.format(Locale.US, "%.1f", x)
    private val NIGHT_HOURS = setOf(22, 23, 0, 1, 2, 3, 4)

    private class M(
        val avgDailyMin: Double, val avgSessionMin: Double, val opensPerHour: Double, val night: Double?, val socialComm: Double,
        val ent: Double, val gaming: Double, val prod: Double, val diversity: Int, val topShare: Double, val longShare: Double?,
        val cv: Double?, val partOfDay: Pair<String, Double>?,
    )

    private fun metrics(d: ReportData): M {
        val t = d.totals; val total = t.totalMs.toDouble()
        fun cat(c: AppCategory) = d.categories.firstOrNull { it.category == c }?.share ?: 0.0
        val hourTotal = d.hourly.sumOf { it.totalMs }.toDouble()
        fun hs(hours: Collection<Int>) = d.hourly.filter { it.hour in hours }.sumOf { it.totalMs } / hourTotal
        val parts = if (hourTotal > 0) listOf(
            "Night (10 PM to 5 AM)" to hs(NIGHT_HOURS), "Morning (5 AM to 12 PM)" to hs((5..11).toSet()),
            "Afternoon (12 to 6 PM)" to hs((12..17).toSet()), "Evening (6 to 10 PM)" to hs((18..21).toSet())) else emptyList()
        val sessionsTotal = d.sessions.sumOf { it.durationMs }.toDouble()
        val daily = d.daily.filter { it.totalMs > 0 }.map { it.totalMs.toDouble() }
        val cv = if (daily.size >= 3) { val mean = daily.average(); if (mean > 0) sqrt(daily.sumOf { (it - mean) * (it - mean) } / daily.size) / mean else null } else null
        return M(
            avgDailyMin = t.avgDailyMs / 60000.0,
            avgSessionMin = if (t.sessions > 0) total / t.sessions / 60000.0 else 0.0,
            opensPerHour = if (total > 0) t.launches / (total / 3_600_000.0) else 0.0,
            night = if (hourTotal > 0) hs(NIGHT_HOURS) else null,
            socialComm = cat(AppCategory.SOCIAL) + cat(AppCategory.COMMUNICATION),
            ent = cat(AppCategory.ENTERTAINMENT), gaming = cat(AppCategory.GAMING),
            prod = t.productiveMs / total,
            diversity = d.apps.count { it.share >= 0.03 }, topShare = d.apps.firstOrNull()?.share ?: 0.0,
            longShare = if (sessionsTotal > 0) d.sessions.filter { it.durationMs >= 30 * 60_000 }.sumOf { it.durationMs } / sessionsTotal else null,
            cv = cv, partOfDay = parts.maxByOrNull { it.second },
        )
    }

    fun analyze(d: ReportData): Persona? {
        val t = d.totals
        if (t.totalMs <= 0 || t.daysWithData == 0) return null
        val m = metrics(d)

        // ---- traits (0-100) with evidence ----
        val traits = listOf(
            Trait("Sociability", "\uD83D\uDCAC", (100 * scale(m.socialComm, .10, .60)).roundToInt(),
                "Social and messaging apps took ${pct(m.socialComm)} of your screen time.", "Share of time on social and messaging apps."),
            Trait("Focus", "\uD83C\uDFAF", (100 * (.6 * scale(m.prod, .05, .50) + .4 * scale(m.avgSessionMin, 2.0, 15.0))).roundToInt(),
                "Productive apps took ${pct(m.prod)} of your time; your average session was ${f1(m.avgSessionMin)} min.", "Productive time and how long you stay in one session."),
            Trait("Checking habit", "\uD83D\uDC40", (100 * scale(m.opensPerHour, 5.0, 25.0)).roundToInt(),
                "About ${f1(m.opensPerHour)} app opens per hour of screen time.", "How often you jump into apps."),
            Trait("Night-owl tendency", "\uD83C\uDF19", m.night?.let { (100 * scale(it, .05, .40)).roundToInt() },
                m.night?.let { "${pct(it)} of your usage fell between 10 PM and 5 AM." } ?: "Needs session data to measure.", "Share of usage late at night."),
            Trait("Exploration", "\uD83E\uDDED", (100 * (.7 * scale(m.diversity.toDouble(), 3.0, 12.0) + .3 * scale(1 - m.topShare, .4, .9))).roundToInt(),
                "${m.diversity} apps each took 3% or more of your time; your top app took ${pct(m.topShare)}.", "How widely your time is spread across apps."),
            Trait("Routine", "\uD83D\uDD01", m.cv?.let { (100 * (1 - it.coerceIn(0.0, 1.0))).roundToInt() },
                m.cv?.let { "Your daily screen time varied by about ${(it * 100).roundToInt()}% around your average." } ?: "Needs 3 or more days of data.", "How steady your day-to-day usage is."),
        )

        // ---- archetype fit (0..1) ----
        val avgH = m.avgDailyMin
        val fits = listOf(
            Archetype.NIGHT_OWL to (m.night?.let { scale(it, .15, .40) } ?: 0.0),
            Archetype.SOCIAL to scale(m.socialComm, .30, .60),
            Archetype.FOCUSED to (.6 * scale(m.prod, .15, .40) + .4 * scale(m.avgSessionMin, 3.0, 10.0)),
            Archetype.QUICK_CHECKER to (.6 * scale(m.opensPerHour, 8.0, 25.0) + .4 * (1 - scale(m.avgSessionMin, 1.0, 6.0))),
            Archetype.STREAMER to scale(m.ent, .25, .55),
            Archetype.GAMER to scale(m.gaming, .20, .50),
            Archetype.EXPLORER to (.7 * scale(m.diversity.toDouble(), 6.0, 12.0) + .3 * scale(1 - m.topShare, .6, .9)),
            Archetype.MINIMALIST to (1 - scale(avgH, 60.0, 180.0)),
            Archetype.MARATHONER to (m.longShare?.let { scale(it, .25, .60) } ?: 0.0),
        ).sortedByDescending { it.second }
        val best = fits.first()
        val primary = if (best.second >= 0.45) best.first else Archetype.BALANCED
        val balancedFit = (1.0 - best.second).coerceIn(0.0, 1.0)
        val fit = if (primary == Archetype.BALANCED) balancedFit else best.second
        val secondary = fits.firstOrNull { it.first != primary && it.second >= 0.5 }?.first

        val days = t.daysWithData
        val (conf, note) = when {
            days < 3 -> Confidence.LOW to "Based on only $days day(s) of data. Use the app for a week or more for a steadier profile."
            days < 7 -> Confidence.MEDIUM to "Based on $days days of data. It gets steadier after a full week."
            else -> Confidence.HIGH to "Based on $days days of data."
        }
        val types = (fits + (Archetype.BALANCED to balancedFit)).sortedByDescending { it.second }
            .map { (a, f) -> TypeFit(a, (f * 100).roundToInt(), yours(a, m, best), a == primary) }
        return Persona(primary, secondary, (fit * 100).roundToInt(), traits, why(primary, m, d), funFacts(d, m), conf, note, days, types)
    }

    /** The user's own numbers behind each type's score. */
    private fun yours(a: Archetype, m: M, best: Pair<Archetype, Double>): String = when (a) {
        Archetype.NIGHT_OWL -> m.night?.let { "${pct(it)} of your usage is between 10 PM and 5 AM." } ?: "Not enough session data to measure."
        Archetype.SOCIAL -> "Social and messaging apps take ${pct(m.socialComm)} of your screen time."
        Archetype.FOCUSED -> "Productive apps ${pct(m.prod)}; average session ${f1(m.avgSessionMin)} min."
        Archetype.QUICK_CHECKER -> "${f1(m.opensPerHour)} opens per hour; average session ${f1(m.avgSessionMin)} min."
        Archetype.STREAMER -> "Entertainment apps take ${pct(m.ent)} of your screen time."
        Archetype.GAMER -> "Games take ${pct(m.gaming)} of your screen time."
        Archetype.EXPLORER -> "${m.diversity} apps at 3% or more; your top app takes ${pct(m.topShare)}."
        Archetype.MINIMALIST -> "You average ${Fmt.duration((m.avgDailyMin * 60_000).toLong())} per day with data."
        Archetype.MARATHONER -> m.longShare?.let { "${pct(it)} of your session time is in sessions of 30 minutes or more." } ?: "Not enough session data to measure."
        Archetype.BALANCED -> "Closest other type: ${best.first.title} at ${(best.second * 100).roundToInt()}%."
    }

    private fun why(a: Archetype, m: M, d: ReportData): List<String> = when (a) {
        Archetype.NIGHT_OWL -> listOf(m.night?.let { "${pct(it)} of your usage happened between 10 PM and 5 AM." } ?: "")
        Archetype.SOCIAL -> listOf("Social and messaging apps took ${pct(m.socialComm)} of your screen time.")
        Archetype.FOCUSED -> listOf("Productive apps took ${pct(m.prod)} of your time.", "Your average session lasted ${f1(m.avgSessionMin)} minutes.")
        Archetype.QUICK_CHECKER -> listOf("You open apps about ${f1(m.opensPerHour)} times per hour of screen time.", "Your average session lasted only ${f1(m.avgSessionMin)} minutes.")
        Archetype.STREAMER -> listOf("Entertainment apps took ${pct(m.ent)} of your screen time.")
        Archetype.GAMER -> listOf("Games took ${pct(m.gaming)} of your screen time.")
        Archetype.EXPLORER -> listOf("${m.diversity} different apps each took 3% or more of your time.", "No single app dominates (top app: ${pct(m.topShare)}).")
        Archetype.MINIMALIST -> listOf("You average ${Fmt.duration((m.avgDailyMin * 60_000).toLong())} per day with data.")
        Archetype.MARATHONER -> listOf(m.longShare?.let { "${pct(it)} of your session time was in sessions of 30 minutes or more." } ?: "")
        Archetype.BALANCED -> listOf("No single pattern clearly dominates your usage in this period.")
    }.filter { it.isNotBlank() }

    private fun funFacts(d: ReportData, m: M): List<String> {
        val t = d.totals; val out = mutableListOf<String>()
        if (m.opensPerHour > 0) out += "You open an app roughly every ${f1(60.0 / m.opensPerHour)} minutes of screen time."
        m.partOfDay?.let { out += "Your busiest part of the day is ${it.first}, with ${pct(it.second)} of your usage." }
        d.apps.firstOrNull()?.let { out += "Most loyal app: ${it.name} showed up on ${it.daysUsed} of ${t.daysWithData} days." }
        d.sessions.maxByOrNull { it.durationMs }?.takeIf { it.durationMs >= 10 * 60_000 }?.let { out += "Your longest session was ${Fmt.duration(it.durationMs)} in ${it.appName}." }
        val wk = d.daily.filter { it.totalMs > 0 && it.date.dayOfWeek in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY) }
        val wd = d.daily.filter { it.totalMs > 0 && it.date.dayOfWeek !in setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY) }
        if (wk.isNotEmpty() && wd.isNotEmpty()) {
            val a = wk.map { it.totalMs }.average(); val b = wd.map { it.totalMs }.average()
            if (b > 0 && kotlin.math.abs(a - b) / b >= 0.05)
                out += "On weekends you use your phone ${(kotlin.math.abs(a - b) / b * 100).roundToInt()}% ${if (a > b) "more" else "less"} than on weekdays (${Fmt.duration(a.toLong())} vs ${Fmt.duration(b.toLong())} per day)."
        }
        if (t.daysWithData >= 3) out += "At this pace, a simple projection puts you at about ${(t.avgDailyMs * 365.0 / 86_400_000.0).roundToInt()} full days of the year on your phone."
        return out
    }
}
