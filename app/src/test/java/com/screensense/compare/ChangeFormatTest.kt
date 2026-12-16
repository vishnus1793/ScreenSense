package com.screensense.compare

import org.junit.Assert.*
import org.junit.Test

class ChangeFormatTest {
    private val m = "\u2212"
    @Test fun percentUsesSignsTrueMinusAndAdaptiveDecimals() {
        assertEquals("+18%", ChangeFormat.percent(0.18).text); assertEquals("${m}6.0%", ChangeFormat.percent(-0.06).text)
        assertEquals("+4.3%", ChangeFormat.percent(0.043).text); assertEquals("${m}50%", ChangeFormat.percent(-0.5).text)
        assertEquals("0%", ChangeFormat.percent(0.004).text); assertEquals(Direction.SAME, ChangeFormat.percent(0.004).direction)
        assertEquals(Direction.DOWN, ChangeFormat.percent(-0.5).direction); assertEquals(Direction.UP, ChangeFormat.percent(0.5).direction)
    }
    @Test fun hugeIncreasesAreMultiples() { assertEquals("×24.3", ChangeFormat.percent(23.27).text); assertEquals("×4.0", ChangeFormat.percent(3.0).text) }
    @Test fun percentagePointsForShares() { assertEquals("+3.2 pp", ChangeFormat.points(3.2).text); assertEquals("${m}12.5 pp", ChangeFormat.points(-12.5).text); assertEquals("0 pp", ChangeFormat.points(0.01).text) }
    @Test fun absoluteAmounts() {
        assertEquals("+1h 48m", ChangeFormat.amount(108 * 60_000L).text); assertEquals("${m}12m", ChangeFormat.amount(-12 * 60_000L).text); assertEquals("0m", ChangeFormat.amount(30_000L).text)
    }
    @Test fun smallBasesNeverGetAPercentage() {
        val t = ChangeFormat.times(112 * 60_000L, 4 * 60_000L)             // the 2327% case
        assertTrue(t.suppressed); assertEquals("+1h 48m", t.text)
        val ok = ChangeFormat.times(60 * 60_000L, 120 * 60_000L)
        assertFalse(ok.suppressed); assertEquals("${m}50%", ok.text)
        assertTrue(ChangeFormat.counts(5, 2).suppressed); assertEquals("+3", ChangeFormat.counts(5, 2).text)
        assertEquals("+7.1%", ChangeFormat.counts(300, 280).text)
    }
    @Test fun phrases() {
        assertEquals("18% higher than", ChangeFormat.phrase(0.18)); assertEquals("6.0% lower than", ChangeFormat.phrase(-0.06))
        assertEquals("about the same as", ChangeFormat.phrase(0.001)); assertEquals("4.5× as high as", ChangeFormat.phrase(3.5))
        assertEquals("1h 48m higher than", ChangeFormat.amountPhrase(108 * 60_000L))
    }
}
