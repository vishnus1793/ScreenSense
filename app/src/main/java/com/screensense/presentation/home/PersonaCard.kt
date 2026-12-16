package com.screensense.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.screensense.core.theme.SsColors
import com.screensense.persona.Confidence
import com.screensense.persona.Persona
import com.screensense.persona.PersonaEngine
import com.screensense.presentation.components.SectionLabel
import com.screensense.presentation.components.SoftPanel
import com.screensense.presentation.components.TraitBar

@Composable
fun PersonaCard(persona: Persona?, modifier: Modifier = Modifier, onExplore: (() -> Unit)? = null) {
    SoftPanel(modifier.testTag("persona_card")) {
        SectionLabel("Your usage type")
        Spacer(Modifier.height(10.dp))
        if (persona == null) {
            Text("Still getting to know you", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(6.dp))
            Text("Use your phone as usual. Your usage type appears here once there is some data.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@SoftPanel
        }
        var expanded by rememberSaveable { mutableStateOf(false) }
        val a = persona.primary
        Text("${a.emoji}  ${a.title}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
        Text(a.tagline, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        val confColor = when (persona.confidence) { Confidence.HIGH -> SsColors.Secondary; Confidence.MEDIUM -> SsColors.Warning; Confidence.LOW -> MaterialTheme.colorScheme.onSurfaceVariant }
        Text("${persona.fitPercent}% match · ${persona.confidence.label.lowercase()} confidence", style = MaterialTheme.typography.labelMedium, color = confColor)
        Text(persona.confidenceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        persona.secondary?.let { Text("Also a bit of ${it.title}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }

        Spacer(Modifier.height(16.dp))
        val shown = if (expanded) persona.traits else persona.traits.filter { it.score != null }.sortedByDescending { it.score }.take(3)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) { shown.forEach { TraitBar(it.name, it.score, it.evidence) } }

        AnimatedVisibility(expanded) {
            Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionLabel("Why this fits")
                persona.whyThis.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground) }
                Spacer(Modifier.height(6.dp)); SectionLabel("What it can mean")
                Text(a.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(6.dp)); SectionLabel("Try this")
                Text(a.tip, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                if (persona.funFacts.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp)); SectionLabel("Did you know")
                    persona.funFacts.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground) }
                }
                Spacer(Modifier.height(6.dp))
                Text(PersonaEngine.DISCLAIMER, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = { expanded = !expanded }, modifier = Modifier.testTag("persona_toggle")) { Text(if (expanded) "Show less" else "See full profile") }
            if (onExplore != null) TextButton(onClick = onExplore, modifier = Modifier.testTag("explore_types")) { Text("Explore all types") }
        }
    }
}
