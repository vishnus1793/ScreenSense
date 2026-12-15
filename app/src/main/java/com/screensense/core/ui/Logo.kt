package com.screensense.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.screensense.core.theme.SsColors

/** Same geometry as the launcher icon: a usage ring (purple + teal arcs) around a white "sense" dot. */
@Composable
fun ScreenSenseLogo(logoSize: Dp = 40.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(logoSize).semantics { contentDescription = "ScreenSense logo" }) {
        val d = size.minDimension
        val stroke = d * 9f / 54f          // ring thickness relative to the 54-unit half viewport
        val pad = d / 2f - d * 26f / 108f   // ring radius = 26/108 of the size
        val arc = Size(d - 2 * pad, d - 2 * pad)
        val s = Stroke(width = stroke, cap = StrokeCap.Round)
        drawArc(SsColors.Primary, -70f, 220f, false, Offset(pad, pad), arc, style = s)
        drawArc(SsColors.Secondary, 180f, 80f, false, Offset(pad, pad), arc, style = s)
        drawCircle(Color.White, radius = d * 6f / 108f, center = center)
    }
}
