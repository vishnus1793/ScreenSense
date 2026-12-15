package com.screensense.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.screensense.compare.DayCompare
import com.screensense.compare.DayComparison
import com.screensense.core.theme.SsColors
import com.screensense.data.export.ReportLoader
import com.screensense.data.usage.UsageAccessChecker
import com.screensense.export.*
import com.screensense.persona.Persona
import com.screensense.persona.PersonaEngine
import com.screensense.presentation.components.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import kotlin.math.roundToInt

val DashboardPeriods = listOf(ExportPeriodType.TODAY, ExportPeriodType.YESTERDAY, ExportPeriodType.LAST_7, ExportPeriodType.LAST_30)
private val TabLabels = listOf("Today", "Yesterday", "7 days", "30 days")

data class DashboardState(
    val period: ExportPeriodType = ExportPeriodType.LAST_7, val data: ReportData? = null, val persona: Persona? = null,
    val compare: DayComparison? = null, val loading: Boolean = true, val error: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val loader: ReportLoader, val access: UsageAccessChecker) : ViewModel() {
    private val _state = MutableStateFlow(DashboardState())
    val state = _state.asStateFlow()
    private var job: Job? = null

    fun setPeriod(p: ExportPeriodType) { _state.update { it.copy(period = p) }; load(refreshPersona = false) }
    fun refresh() = load(refreshPersona = true)

    private fun load(refreshPersona: Boolean) {
        job?.cancel()
        job = viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val period = _state.value.period
                val data = withContext(Dispatchers.IO) { loader.load(ExportConfig(period = period)) }
                _state.update { it.copy(data = data) }
                // Today vs yesterday: always computed on the last three days, whatever period is selected.
                val cmp = withContext(Dispatchers.IO) {
                    val zone = ZoneId.systemDefault(); val today = LocalDate.now(zone)
                    val r = loader.load(ExportConfig(period = ExportPeriodType.CUSTOM, customStart = today.minusDays(2).toString(), customEnd = today.toString()), refresh = false)
                    DayCompare.compute(r.sessions, today, System.currentTimeMillis(), zone)
                }
                _state.update { it.copy(compare = cmp) }
                if (refreshPersona || _state.value.persona == null) {
                    // The usage type always looks at the last 30 days so it stays stable when you switch period.
                    val persona = withContext(Dispatchers.IO) { PersonaEngine.analyze(loader.load(ExportConfig(period = ExportPeriodType.LAST_30), refresh = false)) }
                    _state.update { it.copy(persona = persona) }
                }
            } catch (e: Exception) { _state.update { it.copy(error = "Could not load usage: ${e.message}") } }
            finally { _state.update { it.copy(loading = false) } }
        }
    }
}

@Composable
private fun Section(label: String, content: @Composable ColumnScope.() -> Unit) {
    Hairline()
    Column(Modifier.fillMaxWidth().padding(vertical = 24.dp)) { SectionLabel(label); Spacer(Modifier.height(14.dp)); content() }
}

@Composable
private fun TodayVsYesterday(c: DayComparison?) {
    if (c == null) { Text("Comparing…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant); return }
    val headline = c.likeForLike
    if (headline != null) {
        Delta(headline, "vs yesterday at this time", big = true, modifier = Modifier.testTag("compare_headline"))
    } else {
        Delta(c.vsYesterdayFull, "vs all of yesterday", big = true, modifier = Modifier.testTag("compare_headline"))
    }
    Spacer(Modifier.height(18.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Stat("Today so far", Fmt.duration(c.todaySoFarMs), modifier = Modifier.weight(1f))
        Stat("Yesterday, same time", Fmt.duration(c.yesterdaySameTimeMs), modifier = Modifier.weight(1f))
        Stat("Yesterday, full day", Fmt.duration(c.yesterdayFullMs), modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(16.dp))
    Delta(c.yesterdayVsDayBefore, "yesterday vs the day before")
    if (c.likeForLike != null) { Spacer(Modifier.height(4.dp)); Delta(c.vsYesterdayFull, "today so far vs all of yesterday") }
}

@Composable
fun HomeScreen(onNeedPermission: () -> Unit, onOpenExport: () -> Unit, vm: HomeViewModel = hiltViewModel()) {
    val st by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { if (!vm.access.hasAccess()) onNeedPermission() else vm.refresh() }
    val d = st.data
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentPadding = PaddingValues(top = 48.dp, bottom = 48.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Wordmark()
                TextButton(onClick = onOpenExport, modifier = Modifier.testTag("export_button")) { Text("Export") }
            }
            Spacer(Modifier.height(12.dp))
            PeriodTabs(TabLabels, DashboardPeriods.indexOf(st.period).coerceAtLeast(0), { vm.setPeriod(DashboardPeriods[it]) })
            Box(Modifier.fillMaxWidth().height(2.dp)) { if (st.loading) LinearProgressIndicator(Modifier.fillMaxWidth(), color = SsColors.Primary, trackColor = androidx.compose.ui.graphics.Color.Transparent) }
            st.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }

        if (d == null || d.totals.totalMs <= 0) {
            if (!st.loading) item {
                Column(Modifier.padding(vertical = 40.dp)) {
                    Text("Nothing recorded yet", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(6.dp))
                    Text("No usage for ${TabLabels[DashboardPeriods.indexOf(st.period).coerceAtLeast(0)].lowercase()}. Use your phone as usual; ScreenSense reads Android's usage history and fills this in.",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item { Section("Today vs yesterday") { TodayVsYesterday(st.compare) } }
            item { Hairline(); Spacer(Modifier.height(24.dp)); PersonaCard(st.persona) }
            return@LazyColumn
        }
        val t = d.totals
        item {
            Column(Modifier.fillMaxWidth().padding(top = 28.dp, bottom = 32.dp).testTag("hero_card")) {
                SectionLabel("Screen time · ${TabLabels[DashboardPeriods.indexOf(st.period).coerceAtLeast(0)]}")
                Text(Fmt.duration(t.totalMs), style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.onBackground)
                val prev = d.previous
                if (st.period != ExportPeriodType.TODAY && prev != null && prev.totalMs > 0) {
                    Spacer(Modifier.height(4.dp))
                    Delta((t.totalMs - prev.totalMs).toDouble() / prev.totalMs, if (st.period == ExportPeriodType.YESTERDAY) "vs the day before" else "vs previous ${d.range.days} days")
                }
                Spacer(Modifier.height(8.dp))
                Text(buildString {
                    append("${t.sessions} sessions · ${t.launches} opens")
                    if (d.range.days > 1) append(" · ${Fmt.duration(t.avgDailyMs)} a day")
                }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (d.estimatedSessions > 0) Text("${d.estimatedSessions} of ${d.sessions.size} sessions are estimates.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { Section("Today vs yesterday") { TodayVsYesterday(st.compare) } }
        item {
            Section("Balance") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Stat("Productive", Fmt.duration(t.productiveMs), Fmt.percent(t.productiveMs.toDouble() / t.totalMs), Modifier.weight(1f))
                    Stat("Distracting", Fmt.duration(t.distractingMs), Fmt.percent(t.distractingMs.toDouble() / t.totalMs), Modifier.weight(1f))
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val top = d.apps.firstOrNull()
                    Stat("Most used", top?.name ?: "-", top?.let { Fmt.duration(it.totalMs) } ?: "", Modifier.weight(1f))
                    Stat("Opens", t.launches.toString(), if (t.launches > 0) "every ${(t.totalMs / 60000.0 / t.launches).roundToInt().coerceAtLeast(1)} min of use" else "", Modifier.weight(1f))
                }
            }
        }
        item { Hairline(); Spacer(Modifier.height(24.dp)); PersonaCard(st.persona); Spacer(Modifier.height(24.dp)) }
        item {
            val ins = d.insights.filter { it.category != "recommendation" }.take(3)
            val rec = d.insights.firstOrNull { it.category == "recommendation" }
            if (ins.isNotEmpty() || rec != null) Section("Insights") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ins.forEach { Text(it.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground) }
                    rec?.let { Text(it.description, style = MaterialTheme.typography.bodyMedium, color = SsColors.Secondary) }
                }
            }
        }
        item { Section("By hour") { HourlyBarChart(d.hourly) } }
        item {
            Section("Where your time goes") {
                val top = d.apps.take(5); val rest = t.totalMs - top.sumOf { it.totalMs }
                DonutChart(top.mapIndexed { i, a -> Slice(a.name, a.totalMs, ChartPalette[i]) } + if (rest > 0) listOf(Slice("Other", rest, ChartPalette[5])) else emptyList(), Fmt.duration(t.totalMs))
            }
        }
        if (d.daily.isNotEmpty()) item { Section("Trend") { TrendChart(d.daily) } }
        item {
            Section("Top apps") {
                d.apps.take(8).forEachIndexed { i, a ->
                    if (i > 0) Spacer(Modifier.height(14.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.weight(1f)) {
                            Text(a.name, maxLines = 1, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                            Text("${a.category.label} · ${a.launches} opens", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(Fmt.duration(a.totalMs), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LinearProgressIndicator(progress = { a.share.toFloat() }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(2.dp), color = SsColors.Primary, trackColor = SsColors.Hairline, strokeCap = androidx.compose.ui.graphics.StrokeCap.Butt, gapSize = 0.dp, drawStopIndicator = {})
                }
            }
        }
    }
}

