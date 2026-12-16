package com.screensense.presentation.types

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.screensense.core.theme.SsColors
import com.screensense.data.export.ReportLoader
import com.screensense.export.ExportConfig
import com.screensense.export.ExportPeriodType
import com.screensense.persona.Persona
import com.screensense.persona.PersonaEngine
import com.screensense.persona.TypeFit
import com.screensense.persona.rule
import com.screensense.presentation.components.Hairline
import com.screensense.presentation.components.SectionLabel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class TypesState(val persona: Persona? = null, val loading: Boolean = true)

@HiltViewModel
class UsageTypesViewModel @Inject constructor(private val loader: ReportLoader) : ViewModel() {
    private val _state = MutableStateFlow(TypesState())
    val state = _state.asStateFlow()
    init {
        viewModelScope.launch {
            val p = withContext(Dispatchers.IO) { PersonaEngine.analyze(loader.load(ExportConfig(period = ExportPeriodType.LAST_30), refresh = false)) }
            _state.value = TypesState(p, loading = false)
        }
    }
}

@Composable
fun UsageTypesScreen(onBack: () -> Unit, vm: UsageTypesViewModel = hiltViewModel()) {
    val st by vm.state.collectAsStateWithLifecycle()
    val p = st.persona
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentPadding = PaddingValues(top = 48.dp, bottom = 48.dp)) {
        item {
            TextButton(onClick = onBack) { Text("Back") }
            Text("Usage types", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(8.dp))
            Text("Your last 30 days compared with all ten types. Tap a type to see how it is decided and your own numbers behind its score.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (p != null) {
                Spacer(Modifier.height(12.dp))
                Text(p.confidenceNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(24.dp)); SectionLabel("Ranked by your match")
        }
        if (p == null) item {
            Text(if (st.loading) "Loading…" else "Not enough usage yet. Use your phone as usual and check back later.", Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            items(p.types, key = { it.archetype.name }) { t -> TypeRow(t, isSecondary = t.archetype == p.secondary) }
            item {
                Hairline()
                Text(PersonaEngine.DISCLAIMER, Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TypeRow(t: TypeFit, isSecondary: Boolean) {
    var open by rememberSaveable(t.archetype.name) { mutableStateOf(t.isPrimary) }
    val a = t.archetype
    Hairline()
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { open = !open }.padding(vertical = 16.dp).testTag("type_${a.name}")) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("${a.emoji}  ${a.title}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.weight(1f))
            Text("${t.fitPercent}%", style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"), color = if (t.isPrimary) SsColors.Primary else MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End)
        }
        if (t.isPrimary || isSecondary) Text(if (t.isPrimary) "Your type" else "Also close", style = MaterialTheme.typography.labelSmall, color = if (t.isPrimary) SsColors.Secondary else SsColors.Warning)
        Canvas(Modifier.fillMaxWidth().height(4.dp).padding(top = 0.dp)) {
            drawRoundRect(SsColors.TextSecondary.copy(alpha = 0.2f), cornerRadius = CornerRadius(2.dp.toPx()))
            drawRoundRect(if (t.isPrimary) SsColors.Primary else SsColors.Primary.copy(alpha = 0.55f), size = Size(size.width * t.fitPercent / 100f, size.height), cornerRadius = CornerRadius(2.dp.toPx()))
        }
        Text(a.tagline, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AnimatedVisibility(open) {
            Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionLabel("How it is decided"); Text(a.rule, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(4.dp)); SectionLabel("Your numbers"); Text(t.yours, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(4.dp)); SectionLabel("What it can mean"); Text(a.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(4.dp)); SectionLabel("Try this"); Text(a.tip, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
            }
        }
    }
}
