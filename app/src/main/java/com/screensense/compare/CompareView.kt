package com.screensense.compare

import com.screensense.export.Fmt

enum class Basis { SAME_TIME, FULL_DAY }
data class CompareRow(val label: String, val today: String, val yesterday: String, val change: ChangeText, val lowerIsBetter: Boolean?)
data class CompareView(val basis: Basis, val headline: String, val basisLine: String, val rows: List<CompareRow>, val note: String?)

/** Turns a DayComparison into display-ready rows. Pure, so every rule below is unit-tested. */
object CompareViewBuilder {
    fun build(c: DayComparison, basis: Basis): CompareView? {
        if (basis == Basis.SAME_TIME && c.elapsedMs < DayCompare.MIN_ELAPSED_MS) return null
        val t = c.today; val y = if (basis == Basis.SAME_TIME) c.yesterdaySame else c.yesterdayFull
        val time = ChangeFormat.times(t.screenMs, y.screenMs)
        val rows = mutableListOf(
            CompareRow("Screen time", Fmt.duration(t.screenMs), Fmt.duration(y.screenMs), time, true),
            CompareRow("App opens", t.opens.toString(), y.opens.toString(), ChangeFormat.counts(t.opens, y.opens), true),
            CompareRow("Productive time", Fmt.duration(t.productiveMs), Fmt.duration(y.productiveMs), ChangeFormat.times(t.productiveMs, y.productiveMs), false),
            CompareRow("Distracting time", Fmt.duration(t.distractingMs), Fmt.duration(y.distractingMs), ChangeFormat.times(t.distractingMs, y.distractingMs), true),
        )
        val ps = t.productiveShare; val ys = y.productiveShare
        if (ps != null && ys != null) rows += CompareRow("Productive share", Fmt.percent(ps), Fmt.percent(ys), ChangeFormat.points((ps - ys) * 100), false)

        val diff = t.screenMs - y.screenMs
        val phrase = if (time.suppressed) ChangeFormat.amountPhrase(diff) else ChangeFormat.phrase(diff.toDouble() / y.screenMs)
        val headline = if (basis == Basis.SAME_TIME) "Screen time is $phrase yesterday at this time." else "Screen time so far is $phrase all of yesterday."
        val basisLine = if (basis == Basis.SAME_TIME) "Both days, 00:00 to ${c.clock}" else "Today 00:00 to ${c.clock}, against all of yesterday"

        val notes = mutableListOf<String>()
        if (basis == Basis.FULL_DAY) notes += "Today is not finished, so this is not like-for-like. Use Same time for a fair comparison."
        if (basis == Basis.SAME_TIME && time.suppressed) notes += "Yesterday had only ${Fmt.duration(y.screenMs)} by ${c.clock}, too little for a fair percentage, so differences are shown in time."
        else if (rows.any { it.change.suppressed }) notes += "Percentages need a base of at least 10 minutes or 10 opens; smaller bases show the plain difference."
        return CompareView(basis, headline, basisLine, rows, notes.joinToString(" ").ifEmpty { null })
    }
}
