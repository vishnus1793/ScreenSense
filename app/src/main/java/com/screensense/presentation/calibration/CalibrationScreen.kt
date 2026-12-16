package com.screensense.presentation.calibration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.screensense.calibration.CalibrationAdvisor
import com.screensense.core.theme.SsColors
import com.screensense.data.local.ScreenSenseDatabase
import com.screensense.data.local.entity.AppFilterEntity
import com.screensense.data.usage.UsageCollector
import com.screensense.export.Fmt
import com.screensense.presentation.components.Hairline
import com.screensense.presentation.components.SectionLabel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class CalRow(val pkg: String, val name: String, val sessions: Int, val totalMs: Long, val avgMs: Long, val counted: Boolean, val suggested: Boolean)
data class CalState(val rows: List<CalRow> = emptyList(), val todayMs: Long = 0, val busy: Boolean = true)

@HiltViewModel
class CalibrationViewModel @Inject constructor(private val db: ScreenSenseDatabase, private val collector: UsageCollector) : ViewModel() {
    private val _state = MutableStateFlow(CalState())
    val state = _state.asStateFlow()
    init { load() }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            val zone = ZoneId.systemDefault(); val today = LocalDate.now(zone)
            fun ms(d: LocalDate) = d.atStartOfDay(zone).toInstant().toEpochMilli()
            val sessions = db.sessionDao().between(ms(today.minusDays(6)), ms(today.plusDays(1)))
            val filters = db.appFilterDao().getAll().associateBy { it.packageName }
            val top = sessions.groupBy { it.packageName }.map { (pkg, l) ->
                val days = l.map { Instant.ofEpochMilli(it.startTime).atZone(zone).toLocalDate() }.distinct().size
                Triple(pkg, l, days)
            }.sortedByDescending { (_, l, _) -> l.sumOf { it.duration } }.take(60)
            val rows = top.map { (pkg, l, days) ->
                val total = l.sumOf { it.duration }
                CalRow(pkg, collector.label(pkg), l.size, total, total / l.size, filters[pkg]?.ignored != true, CalibrationAdvisor.looksLikeHelper(l.size, days, total))
            }.sortedWith(compareByDescending<CalRow> { it.suggested && it.counted }.thenByDescending { it.totalMs })
            val todayMs = db.dailySummaryDao().range(today.toString(), today.toString()).firstOrNull()?.totalScreenTime ?: 0L
            _state.update { CalState(rows, todayMs, busy = false) }
        }
    }

    private fun apply(changes: List<Pair<String, Boolean>>) {
        viewModelScope.launch {
            _state.update { it.copy(busy = true) }
            val existing = db.appFilterDao().getAll().associateBy { it.packageName }
            changes.forEach { (pkg, counted) -> db.appFilterDao().upsert(AppFilterEntity(pkg, ignored = !counted, auto = existing[pkg]?.auto ?: false)) }
            collector.recalculateAll()
            load()
        }
    }
    fun setCounted(pkg: String, counted: Boolean) = apply(listOf(pkg to counted))
    fun excludeSuggested() = apply(_state.value.rows.filter { it.suggested && it.counted }.map { it.pkg to false })
}

@Composable
fun CalibrationScreen(onBack: () -> Unit, vm: CalibrationViewModel = hiltViewModel()) {
    val st by vm.state.collectAsStateWithLifecycle()
    val suggested = st.rows.count { it.suggested && it.counted }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentPadding = PaddingValues(top = 48.dp, bottom = 48.dp)) {
        item {
            TextButton(onClick = onBack) { Text("Back") }
            Text("Calibrate", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(8.dp))
            Text("Choose which apps count as screen time. Launchers and keyboards are excluded automatically. Gesture and overlay helpers (pie menus, edge panels, floating buttons) can open hundreds of times a day for a few seconds each, which inflates both time and opens. Android's Digital Wellbeing may differ slightly because it applies its own rules.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp)); SectionLabel("Today with these settings")
            Text(Fmt.duration(st.todayMs), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
            if (st.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp), color = SsColors.Primary)
            if (suggested > 0) {
                Spacer(Modifier.height(12.dp))
                FilledTonalButton(onClick = vm::excludeSuggested, enabled = !st.busy, modifier = Modifier.testTag("exclude_suggested")) { Text("Exclude $suggested suggested app${if (suggested > 1) "s" else ""}") }
            }
            Spacer(Modifier.height(24.dp)); SectionLabel("Apps, last 7 days")
        }
        items(st.rows, key = { it.pkg }) { r ->
            Hairline()
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(r.name, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground, maxLines = 1)
                    Text("${Fmt.duration(r.totalMs)} · ${r.sessions} sessions · avg ${Fmt.duration(r.avgMs)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (r.suggested) Text("Looks like an overlay or gesture helper: very many short sessions.", style = MaterialTheme.typography.bodySmall, color = SsColors.Warning)
                }
                Switch(checked = r.counted, onCheckedChange = { vm.setCounted(r.pkg, it) }, enabled = !st.busy)
            }
        }
        item { Hairline(); Text("Switching an app off recalculates your whole stored history. You can switch it back on any time.", Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
