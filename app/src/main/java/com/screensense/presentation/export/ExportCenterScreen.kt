package com.screensense.presentation.export

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.screensense.data.export.ExportFiles
import com.screensense.export.*
import java.io.File
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExportCenterScreen(onBack: () -> Unit, onHistory: () -> Unit, vm: ExportViewModel = hiltViewModel()) {
    val st by vm.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val c = st.config
    var pending by remember { mutableStateOf<ExportResult?>(null) }
    var showPicker by remember { mutableStateOf(false) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
        val r = pending; if (uri != null && r != null) vm.saveTo(uri, r); pending = null }
    val tree = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri -> if (uri != null) vm.saveAllTo(uri) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Back") }
            TextButton(onClick = onHistory, modifier = Modifier.testTag("open_history")) { Text("Export history") }
        }
        Text("Export Center", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        Text("Everything is generated on this device from your local data.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        Section("1. Period")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExportPeriodType.entries.forEach { p ->
                FilterChip(selected = c.period == p, onClick = { if (p == ExportPeriodType.CUSTOM) showPicker = true else vm.setPeriod(p) }, label = { Text(p.label) })
            }
        }
        if (c.period == ExportPeriodType.CUSTOM) Text("${c.customStart ?: "?"} to ${c.customEnd ?: "?"}", color = MaterialTheme.colorScheme.secondary)

        Section("2. File formats")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExportFormat.selectable.forEach { f -> FilterChip(selected = f in c.formats, onClick = { vm.toggleFormat(f) }, label = { Text(f.label) }, modifier = Modifier.testTag("fmt_${f.name}")) }
        }
        SwitchRow("Also bundle all files in one ZIP", c.bundleZip) { v -> vm.option { it.copy(bundleZip = v) } }

        Section("3. Data to include")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExportSection.entries.forEach { s -> FilterChip(selected = s in c.sections, onClick = { vm.toggleSection(s) }, label = { Text(s.label) }) }
        }

        Section("4. Options")
        SwitchRow("Charts (PDF, HTML, Markdown, Text)", c.includeCharts) { v -> vm.option { it.copy(includeCharts = v) } }
        SwitchRow("Application categories", c.includeCategories) { v -> vm.option { it.copy(includeCategories = v) } }
        SwitchRow("Comparison with previous period", c.includeComparison) { v -> vm.option { it.copy(includeComparison = v) } }
        SwitchRow("Recommendations", c.includeRecommendations) { v -> vm.option { it.copy(includeRecommendations = v) } }
        SwitchRow("Raw data (sessions, in CSV / JSON / Excel)", c.includeRawData) { v -> vm.option { it.copy(includeRawData = v) } }
        SwitchRow("Report metadata", c.includeMetadata) { v -> vm.option { it.copy(includeMetadata = v) } }
        Text("App icons are not embedded in exports; app names are.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = vm::preview, enabled = !st.busy, modifier = Modifier.testTag("preview")) { Text("Preview") }
            Button(onClick = vm::generate, enabled = !st.busy, modifier = Modifier.testTag("generate")) { Text("Generate export") }
        }
        if (st.busy) {
            if (st.progress > 0f) LinearProgressIndicator(progress = { st.progress }, modifier = Modifier.fillMaxWidth()) else LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(st.progressText, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        st.message?.let { Text(it, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.testTag("message")) }

        if (st.results.isNotEmpty()) {
            Section("Generated files")
            st.results.forEach { r ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(r.fileName, color = MaterialTheme.colorScheme.onBackground)
                        if (r.ok) {
                            Text("${r.format.label} · ${Fmt.size(r.sizeBytes)} · validated", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Row {
                                TextButton(onClick = { if (!ExportFiles.open(ctx, File(r.path), r.format)) vm.notify("No app found to open ${r.format.label} files. Use Share or Save as.") }) { Text("Open") }
                                TextButton(onClick = { ExportFiles.share(ctx, listOf(File(r.path) to r.format)) }) { Text("Share") }
                                TextButton(onClick = { pending = r; save.launch(r.fileName) }) { Text("Save as…") }
                            }
                        } else Text("Failed: ${r.error}", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            val okFiles = st.results.filter { it.ok }
            if (okFiles.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { ExportFiles.share(ctx, okFiles.map { File(it.path) to it.format }) }) { Text("Share all") }
                OutlinedButton(onClick = { tree.launch(null) }) { Text("Save all to folder…") }
            }
        }
        Spacer(Modifier.height(32.dp))
    }

    if (showPicker) {
        val ps = rememberDateRangePickerState()
        DatePickerDialog(onDismissRequest = { showPicker = false },
            confirmButton = { TextButton(onClick = {
                val s = ps.selectedStartDateMillis; val e = ps.selectedEndDateMillis
                if (s != null && e != null) vm.setCustomRange(Instant.ofEpochMilli(s).atZone(ZoneOffset.UTC).toLocalDate(), Instant.ofEpochMilli(e).atZone(ZoneOffset.UTC).toLocalDate())
                showPicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }) { DateRangePicker(ps, modifier = Modifier.height(480.dp)) }
    }
    st.preview?.let { text ->
        AlertDialog(onDismissRequest = vm::dismissPreview, confirmButton = { TextButton(onClick = vm::dismissPreview) { Text("Close") } },
            title = { Text("Report preview") },
            text = { SelectionContainer { Box(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState())) {
                Text(text, fontFamily = FontFamily.Monospace, fontSize = 10.sp) } } })
    }
}

@Composable private fun Section(t: String) = Text(t, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))

@Composable private fun SwitchRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) =
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground); Switch(checked = value, onCheckedChange = onChange)
    }
