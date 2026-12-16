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
import androidx.compose.ui.graphics.Color
import com.screensense.compare.ChangeText
import com.screensense.compare.Direction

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

/** Colour follows meaning, not sign: less screen time (or more productive time) is teal, the opposite amber, never alarming red. */
@Composable
fun changeColor(c: ChangeText, lowerIsBetter: Boolean?): Color = when {
    c.direction == Direction.SAME || lowerIsBetter == null -> MaterialTheme.colorScheme.onSurfaceVariant
    (c.direction == Direction.DOWN) == lowerIsBetter -> SsColors.Secondary
    else -> SsColors.Warning
}

@Composable
fun ChangeLine(change: ChangeText, suffix: String, lowerIsBetter: Boolean? = true, big: Boolean = false, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.Bottom) {
        Text(change.text, style = (if (big) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.labelLarge).copy(fontFeatureSettings = "tnum"), color = changeColor(change, lowerIsBetter))
        Text("  $suffix", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = if (big) 4.dp else 1.dp))
    }
}

@Composable
fun Stat(label: String, value: String, sub: String = "", modifier: Modifier = Modifier, labelLines: Int = 1) =
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, minLines = labelLines, maxLines = labelLines)
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
        if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
    }
