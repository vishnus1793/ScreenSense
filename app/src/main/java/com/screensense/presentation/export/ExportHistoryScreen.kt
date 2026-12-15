package com.screensense.presentation.export

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.screensense.data.export.ExportFiles
import com.screensense.export.ExportFormat
import com.screensense.export.Fmt
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportHistoryScreen(onBack: () -> Unit, vm: ExportHistoryViewModel = hiltViewModel()) {
    val records by vm.records.collectAsStateWithLifecycle()
    val ui by vm.ui.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    val fmt = remember { DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm").withZone(ZoneId.systemDefault()) }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Row(Modifier.padding(top = 32.dp)) { TextButton(onClick = onBack) { Text("Back") } }
            Text("Export history", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
        }
        item { if (ui.busy) LinearProgressIndicator(Modifier.fillMaxWidth()); ui.message?.let { Text(it, color = MaterialTheme.colorScheme.secondary) } }
        if (records.isEmpty()) item { Text("No exports yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(records, key = { it.id }) { r ->
            val f = File(r.filePath); val exists = r.status == "SUCCESS" && f.exists()
            val format = runCatching { ExportFormat.valueOf(r.format) }.getOrDefault(ExportFormat.TXT)
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(12.dp)) {
                    Text(r.fileName, color = MaterialTheme.colorScheme.onBackground)
                    Text("${format.label} · ${Fmt.size(r.sizeBytes)} · ${r.periodStart} to ${r.periodEnd}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Created ${fmt.format(Instant.ofEpochMilli(r.createdAt))} · " + when { r.status != "SUCCESS" -> "Failed"; exists -> "Available"; else -> "File no longer available" },
                        style = MaterialTheme.typography.bodySmall, color = if (r.status != "SUCCESS") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow {
                        if (exists) {
                            TextButton(onClick = { ExportFiles.open(ctx, f, format) }) { Text("Open") }
                            TextButton(onClick = { ExportFiles.share(ctx, listOf(f to format)) }) { Text("Share") }
                        }
                        TextButton(onClick = { vm.regenerate(r) }, enabled = !ui.busy) { Text("Regenerate") }
                        TextButton(onClick = { vm.delete(r) }) { Text("Delete") }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
}
