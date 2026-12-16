package com.screensense.compare

import com.screensense.export.Fmt
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class Direction { UP, DOWN, SAME }
/** `suppressed` = a percentage was withheld because the base was too small; the plain difference is shown instead. */
data class ChangeText(val text: String, val direction: Direction, val suppressed: Boolean = false)

/**
 * House rules for every comparison in the app:
 *  - percent change = (now - base) / base, shown with an explicit sign and a true minus (U+2212);
 *  - under 10% one decimal (+4.3%), from 10% whole numbers (+18%), under 0.5% reads "0%";
 *  - +300% or more is a multiple (x4.2), because "+2327%" is not readable;
 *  - a percentage needs a base of at least 10 minutes (time) or 10 opens (counts); smaller bases show the absolute difference;
 *  - shares (e.g. productive share) change in percentage points (pp), never in percent of a percent.
 */
object ChangeFormat {
    const val MINUS = "\u2212"
    const val MIN_TIME_BASE_MS = 10 * 60_000L
    const val MIN_COUNT_BASE = 10

    private fun f1(x: Double) = String.format(Locale.US, "%.1f", x)
    private fun body(a: Double) = if (a < 10) f1(a) else a.roundToInt().toString()
    private fun sign(neg: Boolean) = if (neg) MINUS else "+"

    fun percent(change: Double): ChangeText {
        val a = abs(change * 100)
        return when {
            a < 0.5 -> ChangeText("0%", Direction.SAME)
            change >= 3.0 -> ChangeText("×" + f1(change + 1), Direction.UP)
            else -> ChangeText(sign(change < 0) + body(a) + "%", if (change < 0) Direction.DOWN else Direction.UP)
        }
    }
    fun points(pp: Double): ChangeText =
        if (abs(pp) < 0.05) ChangeText("0 pp", Direction.SAME) else ChangeText(sign(pp < 0) + f1(abs(pp)) + " pp", if (pp < 0) Direction.DOWN else Direction.UP)
    fun amount(diffMs: Long): ChangeText = when {
        abs(diffMs) < 60_000 -> ChangeText("0m", Direction.SAME)
        else -> ChangeText(sign(diffMs < 0) + Fmt.duration(abs(diffMs)), if (diffMs < 0) Direction.DOWN else Direction.UP)
    }
    fun countDiff(diff: Int): ChangeText =
        if (diff == 0) ChangeText("0", Direction.SAME) else ChangeText(sign(diff < 0) + abs(diff), if (diff < 0) Direction.DOWN else Direction.UP)

    fun times(now: Long, base: Long): ChangeText =
        if (base >= MIN_TIME_BASE_MS) percent((now - base).toDouble() / base) else amount(now - base).copy(suppressed = true)
    fun counts(now: Int, base: Int): ChangeText =
        if (base >= MIN_COUNT_BASE) percent((now - base).toDouble() / base) else countDiff(now - base).copy(suppressed = true)

    /** "18% higher than", "6% lower than", "4.5x as high as", "about the same as" */
    fun phrase(change: Double): String {
        val a = abs(change * 100)
        return when {
            a < 0.5 -> "about the same as"
            change >= 3.0 -> f1(change + 1) + "× as high as"
            change < 0 -> body(a) + "% lower than"
            else -> body(a) + "% higher than"
        }
    }
    fun amountPhrase(diffMs: Long): String = when {
        abs(diffMs) < 60_000 -> "about the same as"
        diffMs > 0 -> Fmt.duration(diffMs) + " higher than"
        else -> Fmt.duration(-diffMs) + " lower than"
    }
}
