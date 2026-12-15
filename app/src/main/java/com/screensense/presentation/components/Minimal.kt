package com.screensense.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.screensense.core.theme.SsColors
import com.screensense.core.ui.ScreenSenseLogo
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) =
    Text(text.uppercase(), modifier, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

@Composable
fun Hairline(modifier: Modifier = Modifier) = HorizontalDivider(modifier, thickness = 1.dp, color = SsColors.Hairline)

/** The one filled surface in the UI, reserved for the persona. */
@Composable
fun SoftPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) { Column(Modifier.padding(20.dp), content = content) }

@Composable
fun Wordmark(modifier: Modifier = Modifier) =
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ScreenSenseLogo(28.dp)
        Text("ScreenSense", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
    }

/** Text tabs with a short brand-coloured underline. */
@Composable
fun PeriodTabs(options: List<String>, selectedIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) =
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(22.dp)) {
        options.forEachIndexed { i, label ->
            val sel = i == selectedIndex
            Column(Modifier.selectable(selected = sel, onClick = { onSelect(i) }, role = Role.Tab).padding(vertical = 8.dp)) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = if (sel) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Box(Modifier.height(2.dp).width(if (sel) 20.dp else 0.dp).background(SsColors.Primary))
            }
        }
    }

/** change is a fraction (0.18 = +18%). Less screen time is shown in teal, more in amber; never alarming red. */
@Composable
fun Delta(change: Double?, suffix: String, big: Boolean = false, modifier: Modifier = Modifier) {
    if (change == null) {
        Text("Not enough data to compare", modifier, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    } else {
        val pct = abs(change * 100).roundToInt()
        val (txt, color) = when {
            pct == 0 -> "≈ same" to MaterialTheme.colorScheme.onSurfaceVariant
            change < 0 -> "▼ $pct%" to SsColors.Secondary
            else -> "▲ $pct%" to SsColors.Warning
        }
        Row(modifier, verticalAlignment = Alignment.Bottom) {
            Text(txt, style = if (big) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.labelLarge, color = color)
            Text("  $suffix", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = if (big) 4.dp else 1.dp))
        }
    }
}

@Composable
fun Stat(label: String, value: String, sub: String = "", modifier: Modifier = Modifier) =
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
        if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
