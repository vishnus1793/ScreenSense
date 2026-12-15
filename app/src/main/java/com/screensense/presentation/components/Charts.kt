package com.screensense.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.screensense.core.theme.SsColors
import com.screensense.export.DayStat
import com.screensense.export.Fmt
import com.screensense.export.HourStat

data class Slice(val label: String, val valueMs: Long, val color: Color)
val ChartPalette = listOf(SsColors.Primary, SsColors.Secondary, SsColors.Warning, SsColors.Danger, Color(0xFF5CA8FF), Color(0xFFB27CFF), SsColors.TextSecondary)

/** 24 bars, the busiest hour highlighted. Drawn from real session data. */
@Composable
fun HourlyBarChart(hourly: List<HourStat>, modifier: Modifier = Modifier) {
    val max = (hourly.maxOfOrNull { it.totalMs } ?: 0L).coerceAtLeast(1)
    val peak = hourly.maxByOrNull { it.totalMs }?.takeIf { it.totalMs > 0 }
    val desc = if (peak == null) "Hourly usage chart, no data" else "Hourly usage chart. Busiest hour is %02d:00 with %s".format(peak.hour, Fmt.duration(peak.totalMs))
    Column(modifier.semantics { contentDescription = desc }) {
        Canvas(Modifier.fillMaxWidth().height(120.dp)) {
            val gap = 3.dp.toPx(); val bw = (size.width - gap * 23) / 24
            hourly.forEach { h ->
                val bh = (size.height * h.totalMs / max).coerceAtLeast(2.dp.toPx())
                val color = when { h.hour == peak?.hour -> SsColors.Secondary; h.totalMs > 0 -> SsColors.Primary.copy(alpha = 0.75f); else -> SsColors.Primary.copy(alpha = 0.12f) }
                drawRoundRect(color, Offset(h.hour * (bw + gap), size.height - bh), Size(bw, bh), CornerRadius(3.dp.toPx()))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("12a", "6a", "12p", "6p", "11p").forEach { Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

/** Donut with the total in the middle and a legend underneath. */
@Composable
fun DonutChart(slices: List<Slice>, centerText: String, modifier: Modifier = Modifier) {
    val total = slices.sumOf { it.valueMs }.coerceAtLeast(1)
    Row(modifier.semantics { contentDescription = "App usage donut chart. " + slices.joinToString { "${it.label} ${Fmt.percent(it.valueMs.toDouble() / total)}" } },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Box(Modifier.size(120.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 12.dp.toPx(); var start = -90f
                slices.forEach { s ->
                    val sweep = 360f * s.valueMs / total
                    drawArc(s.color, start, (sweep - 2f).coerceAtLeast(0.5f), false, Offset(stroke / 2, stroke / 2), Size(size.width - stroke, size.height - stroke), style = Stroke(stroke))
                    start += sweep
                }
            }
            Text(centerText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            slices.forEach { s ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).padding(0.dp)) { Canvas(Modifier.fillMaxSize()) { drawCircle(s.color) } }
                    Spacer(Modifier.width(8.dp))
                    Text(s.label, Modifier.weight(1f), maxLines = 1, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(Fmt.percent(s.valueMs.toDouble() / total), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** Line + soft fill for 2+ days, a single bar for one day. */
@Composable
fun TrendChart(daily: List<DayStat>, modifier: Modifier = Modifier) {
    val pts = daily.map { it.totalMs }
    val max = (pts.maxOrNull() ?: 0L).coerceAtLeast(1)
    Column(modifier.semantics { contentDescription = "Daily screen time trend over ${daily.size} day(s). Highest day ${Fmt.duration(max)}" }) {
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            val h = size.height - 8.dp.toPx()
            if (pts.size == 1) {
                val bh = (h * pts[0] / max).coerceAtLeast(2.dp.toPx())
                drawRoundRect(SsColors.Primary, Offset(size.width / 2 - 24.dp.toPx(), size.height - bh), Size(48.dp.toPx(), bh), CornerRadius(6.dp.toPx()))
            } else if (pts.size > 1) {
                fun x(i: Int) = size.width * i / (pts.size - 1)
                fun y(v: Long) = 4.dp.toPx() + h * (1f - v.toFloat() / max)
                val line = Path().apply { pts.forEachIndexed { i, v -> if (i == 0) moveTo(x(i), y(v)) else lineTo(x(i), y(v)) } }
                val fill = Path().apply { addPath(line); lineTo(size.width, size.height); lineTo(0f, size.height); close() }
                drawPath(fill, Brush.verticalGradient(listOf(SsColors.Primary.copy(alpha = 0.35f), Color.Transparent)))
                drawPath(line, SsColors.Primary, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                pts.forEachIndexed { i, v -> drawCircle(SsColors.Secondary, 3.5.dp.toPx(), Offset(x(i), y(v))) }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(daily.first().date.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("peak " + Fmt.duration(max), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(daily.last().date.toString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun TraitBar(label: String, score: Int?, evidence: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().semantics { contentDescription = "$label ${score?.let { "$it out of 100" } ?: "not enough data"}. $evidence" }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(score?.toString() ?: "n/a", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Canvas(Modifier.fillMaxWidth().height(4.dp).padding(top = 0.dp)) {
            drawRoundRect(SsColors.TextSecondary.copy(alpha = 0.2f), cornerRadius = CornerRadius(2.dp.toPx()))
            if (score != null) drawRoundRect(SsColors.Primary, size = Size(size.width * score / 100f, size.height), cornerRadius = CornerRadius(2.dp.toPx()))
        }
        Text(evidence, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
    }
}
