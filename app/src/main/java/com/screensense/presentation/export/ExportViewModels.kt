package com.screensense.presentation.export

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.screensense.data.export.ExportFiles
import com.screensense.data.export.ExportManager
import com.screensense.data.local.dao.ExportRecordDao
import com.screensense.data.local.entity.ExportRecordEntity
import com.screensense.export.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import javax.inject.Inject

data class ExportUiState(
    val config: ExportConfig = ExportConfig(),
    val busy: Boolean = false, val progress: Float = 0f, val progressText: String = "",
    val results: List<ExportResult> = emptyList(), val preview: String? = null, val message: String? = null,
)

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val manager: ExportManager, @ApplicationContext private val ctx: Context,
) : ViewModel() {
    private val _state = MutableStateFlow(ExportUiState())
    val state = _state.asStateFlow()

    private fun edit(f: (ExportConfig) -> ExportConfig) = _state.update { it.copy(config = f(it.config), message = null) }
    fun setPeriod(p: ExportPeriodType) = edit { it.copy(period = p) }
    fun setCustomRange(s: LocalDate, e: LocalDate) = edit { it.copy(period = ExportPeriodType.CUSTOM, customStart = s.toString(), customEnd = e.toString()) }
    fun toggleFormat(f: ExportFormat) = edit { c -> c.copy(formats = if (f in c.formats) c.formats - f else c.formats + f) }
    fun toggleSection(s: ExportSection) = edit { c ->
        val next = when {
            s == ExportSection.COMPLETE -> setOf(ExportSection.COMPLETE)
            s in c.sections -> c.sections - s
            else -> c.sections - ExportSection.COMPLETE + s
        }
        c.copy(sections = next.ifEmpty { setOf(ExportSection.COMPLETE) })
    }
    fun option(f: (ExportConfig) -> ExportConfig) = edit(f)
    fun dismissPreview() = _state.update { it.copy(preview = null) }
    fun notify(text: String) = _state.update { it.copy(message = text) }
    fun dismissMessage() = _state.update { it.copy(message = null) }

    fun preview() {
        if (_state.value.busy) return
        viewModelScope.launch {
            _state.update { it.copy(busy = true, progressText = "Preparing preview", progress = 0f, message = null) }
            try { val t = manager.preview(_state.value.config); _state.update { it.copy(preview = t) } }
            catch (e: Exception) { _state.update { it.copy(message = "Preview failed: ${e.message}") } }
            finally { _state.update { it.copy(busy = false) } }
        }
    }

    fun generate() {
        val s = _state.value
        if (s.busy) return
        if (s.config.formats.isEmpty()) { _state.update { it.copy(message = "Select at least one file format.") }; return }
        viewModelScope.launch {
            _state.update { it.copy(busy = true, progress = 0f, results = emptyList(), message = null) }
            try {
                val r = manager.generate(s.config) { p, t -> _state.update { st -> st.copy(progress = p, progressText = t) } }
                val ok = r.count { it.ok }
                _state.update { it.copy(results = r, message = "$ok of ${r.size} file(s) created and validated.") }
            } catch (e: Exception) { _state.update { it.copy(message = "Export failed: ${e.message}") } }
            finally { _state.update { it.copy(busy = false) } }
        }
    }

    fun saveTo(uri: Uri, r: ExportResult) = viewModelScope.launch {
        val msg = try { withContext(Dispatchers.IO) { ExportFiles.copyToUri(ctx, File(r.path), uri) }; "Saved ${r.fileName}." }
        catch (e: Exception) { "Could not save ${r.fileName}: ${e.message}" }
        _state.update { it.copy(message = msg) }
    }

    fun saveAllTo(tree: Uri) = viewModelScope.launch {
        val files = _state.value.results.filter { it.ok }.map { File(it.path) to it.format }
        val msg = try { val n = withContext(Dispatchers.IO) { ExportFiles.copyToTree(ctx, tree, files) }; "Saved $n of ${files.size} file(s) to the chosen folder. Existing files were not overwritten." }
        catch (e: Exception) { "Could not save to folder: ${e.message}" }
        _state.update { it.copy(message = msg) }
    }
}

data class HistoryUi(val message: String? = null, val busy: Boolean = false)

@HiltViewModel
class ExportHistoryViewModel @Inject constructor(dao: ExportRecordDao, private val manager: ExportManager) : ViewModel() {
    val records = dao.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList<ExportRecordEntity>())
    private val _ui = MutableStateFlow(HistoryUi())
    val ui = _ui.asStateFlow()

    fun delete(r: ExportRecordEntity) = viewModelScope.launch {
        val msg = when (manager.deleteRecord(r)) {
            ExportManager.DeleteOutcome.FILE_DELETED -> "Entry removed and the app's copy deleted. Copies you saved elsewhere are not affected."
            ExportManager.DeleteOutcome.FILE_ALREADY_GONE -> "Entry removed. The file was already gone."
            ExportManager.DeleteOutcome.FILE_NOT_DELETED -> "Entry removed, but the file could not be deleted."
        }
        _ui.update { it.copy(message = msg) }
    }

    fun regenerate(r: ExportRecordEntity) {
        if (_ui.value.busy) return
        viewModelScope.launch {
            _ui.update { it.copy(busy = true, message = null) }
            val msg = try {
                val res = manager.generate(manager.decodeConfig(r.configJson)) { _, _ -> }
                "Regenerated ${res.count { it.ok }} of ${res.size} file(s) for ${r.periodStart} to ${r.periodEnd}."
            } catch (e: Exception) { "Regenerate failed: ${e.message}" }
            _ui.update { it.copy(busy = false, message = msg) }
        }
    }
    fun dismiss() = _ui.update { it.copy(message = null) }
}
